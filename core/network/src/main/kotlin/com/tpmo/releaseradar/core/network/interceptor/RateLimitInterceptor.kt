package com.tpmo.releaseradar.core.network.interceptor

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

data class GitHubRateLimit(
    val limit: Int,
    val remaining: Int,
    val resetEpochSeconds: Long,
) {
    val isExhausted: Boolean
        get() = remaining <= 0
}

@Singleton
class RateLimitTracker
    @Inject
    constructor() {
        private val _rateLimit = MutableStateFlow<GitHubRateLimit?>(null)
        val rateLimit: StateFlow<GitHubRateLimit?> = _rateLimit.asStateFlow()

        fun update(rateLimit: GitHubRateLimit) {
            _rateLimit.value = rateLimit
        }
    }

class RateLimitInterceptor
    @Inject
    constructor(
        private val tracker: RateLimitTracker,
    ) : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val response = chain.proceed(chain.request())

            val limit = response.header("X-RateLimit-Limit")?.toIntOrNull()
            val remaining = response.header("X-RateLimit-Remaining")?.toIntOrNull()
            val reset = response.header("X-RateLimit-Reset")?.toLongOrNull()

            if (limit != null && remaining != null && reset != null) {
                tracker.update(
                    GitHubRateLimit(
                        limit = limit,
                        remaining = remaining,
                        resetEpochSeconds = reset,
                    ),
                )
            }

            return response
        }
    }
