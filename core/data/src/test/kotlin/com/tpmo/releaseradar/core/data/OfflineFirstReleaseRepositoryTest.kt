package com.tpmo.releaseradar.core.data

import com.tpmo.releaseradar.core.data.repository.OfflineFirstReleaseRepository
import com.tpmo.releaseradar.core.database.dao.HttpETagDao
import com.tpmo.releaseradar.core.database.dao.ReleaseDao
import com.tpmo.releaseradar.core.database.dao.WatchedRepoDao
import com.tpmo.releaseradar.core.database.entity.HttpETagEntity
import com.tpmo.releaseradar.core.database.entity.ReleaseEntity
import com.tpmo.releaseradar.core.database.entity.WatchedRepoEntity
import com.tpmo.releaseradar.core.domain.parser.ChangelogTagParser
import com.tpmo.releaseradar.core.domain.repository.SyncResult
import com.tpmo.releaseradar.core.model.ChangeTag
import com.tpmo.releaseradar.core.model.MigrationStatus
import com.tpmo.releaseradar.core.model.WatchedRepo
import com.tpmo.releaseradar.core.network.api.GitHubApi
import com.tpmo.releaseradar.core.network.model.GitHubReleaseDto
import com.tpmo.releaseradar.core.network.model.GitHubSearchResponseDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import retrofit2.Response

class OfflineFirstReleaseRepositoryTest {
    private lateinit var fakeApi: FakeGitHubApi
    private lateinit var fakeRepoDao: FakeWatchedRepoDao
    private lateinit var fakeReleaseDao: FakeReleaseDao
    private lateinit var fakeETagDao: FakeHttpETagDao
    private lateinit var repository: OfflineFirstReleaseRepository

    @BeforeEach
    fun setUp() {
        fakeApi = FakeGitHubApi()
        fakeRepoDao = FakeWatchedRepoDao()
        fakeReleaseDao = FakeReleaseDao()
        fakeETagDao = FakeHttpETagDao()
        repository =
            OfflineFirstReleaseRepository(
                gitHubApi = fakeApi,
                watchedRepoDao = fakeRepoDao,
                releaseDao = fakeReleaseDao,
                httpETagDao = fakeETagDao,
                changelogTagParser = ChangelogTagParser(),
            )
    }

    @Test
    fun `watchRepo saves repo, filters drafts, parses change tags and updates sync time`() =
        runTest {
            fakeApi.releasesResponse =
                Response.success(
                    listOf(
                        GitHubReleaseDto(
                            id = 101L,
                            tagName = "v2.0.0",
                            name = null,
                            body = "## Breaking Changes\nRemoved deprecated API.\nPatched CVE-2026-1001.",
                            isPrerelease = false,
                            isDraft = false,
                            publishedAt = "2026-11-20T10:00:00Z",
                            htmlUrl = "https://github.com/JetBrains/kotlin/releases/tag/v2.0.0",
                        ),
                        GitHubReleaseDto(
                            id = 102L,
                            tagName = "v2.1.0-draft",
                            name = "Draft",
                            body = "WIP",
                            isDraft = true,
                            htmlUrl = "https://github.com/JetBrains/kotlin/releases/tag/v2.1.0-draft",
                        ),
                    ),
                )

            val result = repository.watchRepo(sampleRepo())

            assertEquals(SyncResult.Updated(1), result)
            val releases = repository.observeReleasesByRepo(42L).first()
            assertEquals(1, releases.size)
            assertEquals("v2.0.0", releases.first().title)
            assertEquals(
                setOf(ChangeTag.BREAKING, ChangeTag.DEPRECATION, ChangeTag.SECURITY),
                releases.first().changeTags,
            )
            assertNotNull(fakeRepoDao.getById(42L)?.lastSyncedAtEpochMillis)
        }

    @Test
    fun `syncRepoReleases handles 304 Not Modified without losing local memo`() =
        runTest {
            fakeApi.releasesResponse =
                Response.success(
                    listOf(
                        GitHubReleaseDto(
                            id = 101L,
                            tagName = "v2.0.0",
                            name = "Kotlin 2.0",
                            body = "Initial release",
                            publishedAt = "2026-11-20T10:00:00Z",
                            htmlUrl = "https://github.com/JetBrains/kotlin/releases/tag/v2.0.0",
                        ),
                    ),
                )
            repository.watchRepo(sampleRepo())
            repository.updateMigrationStatus(101L, MigrationStatus.PLANNED)
            repository.updateUserMemo(101L, "Upgrade next sprint")

            fakeApi.releasesResponse = errorResponse(code = 304)
            val secondSync = repository.syncRepoReleases(42L)

            assertEquals(SyncResult.NotModified, secondSync)
            val stored = repository.observeReleasesByRepo(42L).first().single()
            assertEquals(MigrationStatus.PLANNED, stored.migrationStatus)
            assertEquals("Upgrade next sprint", stored.userMemo)
        }

    @Test
    fun `syncRepoReleases reports RateLimited on 403 with zero remaining header`() =
        runTest {
            fakeRepoDao.upsertRemoteRepo(
                WatchedRepoEntity(
                    id = 42L,
                    owner = "JetBrains",
                    name = "kotlin",
                    fullName = "JetBrains/kotlin",
                    avatarUrl = "",
                    description = "",
                    starsCount = 50000,
                    htmlUrl = "https://github.com/JetBrains/kotlin",
                ),
            )
            fakeApi.releasesResponse =
                errorResponse(
                    code = 403,
                    headers =
                        mapOf(
                            "X-RateLimit-Remaining" to "0",
                            "X-RateLimit-Reset" to "1796700000",
                        ),
                )

            val result = repository.syncRepoReleases(42L)

            assertEquals(SyncResult.RateLimited(1796700000L), result)
        }

    @Test
    fun `unwatchRepo removes repo and clears its cached ETag prefix`() =
        runTest {
            fakeApi.releasesResponse = Response.success(emptyList())
            repository.watchRepo(sampleRepo())

            val targetUrl = "https://api.github.com/repos/JetBrains/kotlin/releases?page=1&per_page=20"
            val otherUrl = "https://api.github.com/repos/square/okhttp/releases?page=1&per_page=20"
            fakeETagDao.upsertETag(HttpETagEntity(targetUrl, "W/\"k1\"", 1L))
            fakeETagDao.upsertETag(HttpETagEntity(otherUrl, "W/\"o1\"", 1L))

            repository.unwatchRepo(42L)

            assertNull(fakeRepoDao.getById(42L))
            assertNull(fakeETagDao.getETag(targetUrl))
            assertEquals("W/\"o1\"", fakeETagDao.getETag(otherUrl))
        }

    private fun sampleRepo() =
        WatchedRepo(
            id = 42L,
            owner = "JetBrains",
            name = "kotlin",
            fullName = "JetBrains/kotlin",
            avatarUrl = "https://avatars.githubusercontent.com/u/878437",
            description = "The Kotlin Programming Language",
            starsCount = 50000,
            htmlUrl = "https://github.com/JetBrains/kotlin",
        )

    private fun <T> errorResponse(
        code: Int,
        headers: Map<String, String> = emptyMap(),
    ): Response<T> {
        val rawBuilder =
            okhttp3.Response.Builder()
                .code(code)
                .message("HTTP $code")
                .protocol(Protocol.HTTP_1_1)
                .request(Request.Builder().url("https://api.github.com/").build())
        headers.forEach { (key, value) -> rawBuilder.addHeader(key, value) }
        val emptyBody = "".toResponseBody("application/json".toMediaType())
        return Response.error(emptyBody, rawBuilder.build())
    }
}

private class FakeGitHubApi : GitHubApi {
    var searchResponse: Response<GitHubSearchResponseDto> =
        Response.success(GitHubSearchResponseDto())
    var releasesResponse: Response<List<GitHubReleaseDto>> = Response.success(emptyList())

    override suspend fun searchRepositories(
        query: String,
        sort: String,
        page: Int,
        perPage: Int,
    ): Response<GitHubSearchResponseDto> = searchResponse

    override suspend fun getReleases(
        owner: String,
        repo: String,
        page: Int,
        perPage: Int,
    ): Response<List<GitHubReleaseDto>> = releasesResponse
}

private class FakeWatchedRepoDao : WatchedRepoDao {
    private val repos =
        MutableStateFlow<Map<Long, WatchedRepoEntity>>(emptyMap())

    override fun observeAll(): Flow<List<WatchedRepoEntity>> =
        repos.map { map ->
            map.values.sortedWith(
                compareByDescending<WatchedRepoEntity> { it.isPinned }.thenBy { it.fullName },
            )
        }

    override suspend fun getById(repoId: Long): WatchedRepoEntity? = repos.value[repoId]

    override suspend fun insertIgnore(repo: WatchedRepoEntity): Long {
        if (repos.value.containsKey(repo.id)) return -1L
        repos.value = repos.value + (repo.id to repo)
        return repo.id
    }

    override suspend fun updateRemoteMetadata(
        id: Long,
        owner: String,
        name: String,
        fullName: String,
        avatarUrl: String,
        description: String,
        starsCount: Int,
        htmlUrl: String,
    ) {
        val existing = repos.value[id] ?: return
        repos.value = repos.value + (
            id to
                existing.copy(
                    owner = owner,
                    name = name,
                    fullName = fullName,
                    avatarUrl = avatarUrl,
                    description = description,
                    starsCount = starsCount,
                    htmlUrl = htmlUrl,
                )
        )
    }

    override suspend fun updatePinned(
        repoId: Long,
        isPinned: Boolean,
    ) {
        val existing = repos.value[repoId] ?: return
        repos.value = repos.value + (repoId to existing.copy(isPinned = isPinned))
    }

    override suspend fun updateLastSyncedAt(
        repoId: Long,
        syncedAtEpochMillis: Long,
    ) {
        val existing = repos.value[repoId] ?: return
        repos.value = repos.value + (
            repoId to existing.copy(lastSyncedAtEpochMillis = syncedAtEpochMillis)
        )
    }

    override suspend fun deleteById(repoId: Long) {
        repos.value = repos.value - repoId
    }
}

private class FakeReleaseDao : ReleaseDao {
    private val releases =
        MutableStateFlow<Map<Long, ReleaseEntity>>(emptyMap())

    override fun observeAll(): Flow<List<ReleaseEntity>> =
        releases.map { map ->
            map.values.sortedByDescending { it.publishedAtEpochMillis }
        }

    override fun observeByRepoId(repoId: Long): Flow<List<ReleaseEntity>> =
        releases.map { map ->
            map.values
                .filter { it.repoId == repoId }
                .sortedByDescending { it.publishedAtEpochMillis }
        }

    override suspend fun getById(releaseId: Long): ReleaseEntity? = releases.value[releaseId]

    override suspend fun insertIgnore(releases: List<ReleaseEntity>): List<Long> {
        val mutable = this.releases.value.toMutableMap()
        val results =
            releases.map { entity ->
                if (mutable.containsKey(entity.id)) {
                    -1L
                } else {
                    mutable[entity.id] = entity
                    entity.id
                }
            }
        this.releases.value = mutable
        return results
    }

    override suspend fun updateRemoteFields(
        id: Long,
        tagName: String,
        title: String,
        bodyMarkdown: String,
        isPrerelease: Boolean,
        publishedAt: Long,
        htmlUrl: String,
        changeTagsCsv: String,
    ) {
        val existing = releases.value[id] ?: return
        releases.value = releases.value + (
            id to
                existing.copy(
                    tagName = tagName,
                    title = title,
                    bodyMarkdown = bodyMarkdown,
                    isPrerelease = isPrerelease,
                    publishedAtEpochMillis = publishedAt,
                    htmlUrl = htmlUrl,
                    changeTagsCsv = changeTagsCsv,
                )
        )
    }

    override suspend fun updateMigrationStatus(
        releaseId: Long,
        status: String,
    ) {
        val existing = releases.value[releaseId] ?: return
        releases.value = releases.value + (releaseId to existing.copy(migrationStatus = status))
    }

    override suspend fun updateUserMemo(
        releaseId: Long,
        memo: String,
    ) {
        val existing = releases.value[releaseId] ?: return
        releases.value = releases.value + (releaseId to existing.copy(userMemo = memo))
    }
}

private class FakeHttpETagDao : HttpETagDao {
    private val etags = mutableMapOf<String, HttpETagEntity>()

    override fun getETag(url: String): String? = etags[url]?.etag

    override fun upsertETag(entity: HttpETagEntity) {
        etags[entity.url] = entity
    }

    override suspend fun deleteByUrlPrefix(urlPrefix: String) {
        etags.keys.removeAll { it.startsWith(urlPrefix) }
    }

    override suspend fun clearAll() {
        etags.clear()
    }
}
