package com.tpmo.releaseradar.core.network.interceptor

import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class ETagInterceptor
    @Inject
    constructor(
        private val etagStore: ETagStore,
    ) : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val originalRequest = chain.request()
            val enabled = originalRequest.header(HEADER_ENABLE_ETAG_CACHE) == "true"
            val requestBuilder = originalRequest.newBuilder().removeHeader(HEADER_ENABLE_ETAG_CACHE)
            if (!enabled || !originalRequest.method.equals("GET", ignoreCase = true)) {
                return chain.proceed(requestBuilder.build())
            }

            val cacheKey = originalRequest.url.toString()

            if (originalRequest.header(HEADER_IF_NONE_MATCH) == null) {
                etagStore.getETag(cacheKey)?.takeIf { it.isNotBlank() }?.let { cachedETag ->
                    requestBuilder.header(HEADER_IF_NONE_MATCH, cachedETag)
                }
            }

            val response = chain.proceed(requestBuilder.build())
            if (response.isSuccessful) {
                response.header(HEADER_ETAG)?.takeIf { it.isNotBlank() }?.let { newETag ->
                    etagStore.saveETag(cacheKey, newETag)
                }
            }

            return response
        }

        companion object {
            const val HEADER_ENABLE_ETAG_CACHE = "X-ETag-Cache"
            const val HEADER_ENABLE_ETAG_CACHE_ENTRY = "$HEADER_ENABLE_ETAG_CACHE: true"
            private const val HEADER_ETAG = "ETag"
            private const val HEADER_IF_NONE_MATCH = "If-None-Match"
        }
    }
