package com.tpmo.releaseradar.core.network.interceptor

import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class GitHubHeadersInterceptor
    @Inject
    constructor(
        private val tokenProvider: AuthTokenProvider,
    ) : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val requestBuilder =
                chain.request().newBuilder()
                    .header("Accept", "application/vnd.github+json")
                    .header("X-GitHub-Api-Version", "2022-11-28")
                    .header("User-Agent", "ReleaseRadar-Android")

            tokenProvider.getAccessToken()?.takeIf { it.isNotBlank() }?.let { token ->
                requestBuilder.header("Authorization", "Bearer $token")
            }

            return chain.proceed(requestBuilder.build())
        }
    }
