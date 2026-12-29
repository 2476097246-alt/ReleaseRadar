package com.tpmo.releaseradar.core.network

import com.tpmo.releaseradar.core.network.api.GitHubApi
import com.tpmo.releaseradar.core.network.interceptor.AuthTokenProvider
import com.tpmo.releaseradar.core.network.interceptor.ETagInterceptor
import com.tpmo.releaseradar.core.network.interceptor.GitHubHeadersInterceptor
import com.tpmo.releaseradar.core.network.interceptor.InMemoryETagStore
import com.tpmo.releaseradar.core.network.interceptor.RateLimitInterceptor
import com.tpmo.releaseradar.core.network.interceptor.RateLimitTracker
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class GitHubNetworkTest {
    private lateinit var mockWebServer: MockWebServer
    private lateinit var etagStore: InMemoryETagStore
    private lateinit var rateLimitTracker: RateLimitTracker
    private var fakeToken: String? = null
    private lateinit var api: GitHubApi

    @BeforeEach
    fun setUp() {
        mockWebServer = MockWebServer()
        mockWebServer.start()

        etagStore = InMemoryETagStore()
        rateLimitTracker = RateLimitTracker()
        val tokenProvider =
            object : AuthTokenProvider {
                override fun getAccessToken(): String? = fakeToken
            }

        val okHttpClient =
            OkHttpClient.Builder()
                .addInterceptor(GitHubHeadersInterceptor(tokenProvider))
                .addInterceptor(ETagInterceptor(etagStore))
                .addInterceptor(RateLimitInterceptor(rateLimitTracker))
                .build()

        val json =
            Json {
                ignoreUnknownKeys = true
                coerceInputValues = true
            }

        api =
            Retrofit.Builder()
                .baseUrl(mockWebServer.url("/"))
                .client(okHttpClient)
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .build()
                .create(GitHubApi::class.java)
    }

    @AfterEach
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun `stores ETag on 200 and sends If-None-Match returning 304 on next call`() =
        runTest {
            val sampleJson =
                """
                [
                  {
                    "id": 1001,
                    "tag_name": "v2.1.0",
                    "name": "Kotlin 2.1.0",
                    "body": "Breaking change in compiler plugin",
                    "prerelease": false,
                    "draft": false,
                    "published_at": "2026-11-20T10:00:00Z",
                    "html_url": "https://github.com/JetBrains/kotlin/releases/tag/v2.1.0"
                  }
                ]
                """.trimIndent()

            mockWebServer.enqueue(
                MockResponse()
                    .setResponseCode(200)
                    .addHeader("ETag", "W/\"abc-123\"")
                    .setBody(sampleJson),
            )
            mockWebServer.enqueue(
                MockResponse()
                    .setResponseCode(304),
            )

            val firstResponse = api.getReleases(owner = "JetBrains", repo = "kotlin")
            assertEquals(200, firstResponse.code())
            assertEquals("v2.1.0", firstResponse.body()?.first()?.tagName)
            val firstRequest = mockWebServer.takeRequest()
            assertNull(firstRequest.getHeader("If-None-Match"))
            assertNull(firstRequest.getHeader(ETagInterceptor.HEADER_ENABLE_ETAG_CACHE))

            val secondResponse = api.getReleases(owner = "JetBrains", repo = "kotlin")
            assertEquals(304, secondResponse.code())
            assertNull(secondResponse.body())
            val secondRequest = mockWebServer.takeRequest()
            assertEquals("W/\"abc-123\"", secondRequest.getHeader("If-None-Match"))
            assertNull(secondRequest.getHeader(ETagInterceptor.HEADER_ENABLE_ETAG_CACHE))
        }

    @Test
    fun `searchRepositories skips ETag caching and strips internal cache header`() =
        runTest {
            val body = """{"total_count":0,"items":[]}"""
            mockWebServer.enqueue(MockResponse().addHeader("ETag", "W/\"search-etag-1\"").setBody(body))
            mockWebServer.enqueue(MockResponse().setBody(body))

            repeat(2) {
                val response = api.searchRepositories(query = "kotlin")
                assertEquals(200, response.code())
                val request = mockWebServer.takeRequest()
                assertNull(request.getHeader(ETagInterceptor.HEADER_ENABLE_ETAG_CACHE))
                assertNull(request.getHeader("If-None-Match"))
                assertNull(etagStore.getETag(requireNotNull(request.requestUrl).toString()))
            }
        }

    @Test
    fun `parses rate limit headers into StateFlow on 403`() =
        runTest {
            mockWebServer.enqueue(
                MockResponse()
                    .setResponseCode(403)
                    .addHeader("X-RateLimit-Limit", "60")
                    .addHeader("X-RateLimit-Remaining", "0")
                    .addHeader("X-RateLimit-Reset", "1796700000"),
            )

            val response = api.getReleases(owner = "square", repo = "okhttp")
            assertEquals(403, response.code())

            val limit = rateLimitTracker.rateLimit.value
            assertEquals(60, limit?.limit)
            assertEquals(0, limit?.remaining)
            assertTrue(limit?.isExhausted == true)
            assertEquals(1796700000L, limit?.resetEpochSeconds)
        }

    @Test
    fun `attaches required GitHub headers and toggles Bearer token by login state`() =
        runTest {
            mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody("[]"))
            mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody("[]"))

            fakeToken = null
            api.getReleases(owner = "square", repo = "retrofit")
            val guestRequest = mockWebServer.takeRequest()
            assertEquals("application/vnd.github+json", guestRequest.getHeader("Accept"))
            assertEquals("2022-11-28", guestRequest.getHeader("X-GitHub-Api-Version"))
            assertEquals("ReleaseRadar-Android", guestRequest.getHeader("User-Agent"))
            assertNull(guestRequest.getHeader("Authorization"))

            fakeToken = "gho_test_token_123"
            api.getReleases(owner = "square", repo = "retrofit")
            val authedRequest = mockWebServer.takeRequest()
            assertEquals("Bearer gho_test_token_123", authedRequest.getHeader("Authorization"))
        }

    @Test
    fun `tolerates unknown JSON fields and null values with default fallbacks`() =
        runTest {
            val dirtyJson =
                """
                [
                  {
                    "id": 2002,
                    "tag_name": "v1.0.0",
                    "name": null,
                    "body": null,
                    "prerelease": null,
                    "draft": false,
                    "unknown_future_field": "should_be_ignored",
                    "html_url": "https://github.com/square/okhttp/releases/tag/v1.0.0"
                  }
                ]
                """.trimIndent()

            mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(dirtyJson))

            val response = api.getReleases(owner = "square", repo = "okhttp")
            assertEquals(200, response.code())

            val release = response.body()?.first()
            assertEquals("v1.0.0", release?.tagName)
            assertNull(release?.name)
            assertNull(release?.body)
            assertFalse(release?.isPrerelease ?: true)
        }

    @Test
    fun `encodes search query and pagination parameters accurately`() =
        runTest {
            val searchJson =
                """
                {
                  "total_count": 1,
                  "items": [
                    {
                      "id": 3003,
                      "full_name": "JetBrains/kotlin",
                      "name": "kotlin",
                      "owner": {
                        "login": "JetBrains",
                        "avatar_url": "https://avatars.githubusercontent.com/u/878437"
                      },
                      "stargazers_count": 50000,
                      "html_url": "https://github.com/JetBrains/kotlin"
                    }
                  ]
                }
                """.trimIndent()

            mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody(searchJson))

            val response = api.searchRepositories(query = "kotlin", page = 2, perPage = 10)
            assertEquals(200, response.code())
            assertEquals("JetBrains/kotlin", response.body()?.items?.first()?.fullName)

            val requestUrl = mockWebServer.takeRequest().requestUrl
            assertEquals("/search/repositories", requestUrl?.encodedPath)
            assertEquals("kotlin", requestUrl?.queryParameter("q"))
            assertEquals("stars", requestUrl?.queryParameter("sort"))
            assertEquals("2", requestUrl?.queryParameter("page"))
            assertEquals("10", requestUrl?.queryParameter("per_page"))
        }
}
