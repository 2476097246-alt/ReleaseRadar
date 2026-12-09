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
            if (!originalRequest.method.equals("GET", ignoreCase = true)) {
                return chain.proceed(originalRequest)
            }

            val cacheKey = originalRequest.url.toString()
            val requestBuilder = originalRequest.newBuilder()

            if (originalRequest.header(HEADER_IF_NONE_MATCH) == null) {
                etagStore.getETag(cacheKey)?.let { cachedETag ->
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

        private companion object {
            const val HEADER_ETAG = "ETag"
            const val HEADER_IF_NONE_MATCH = "If-None-Match"
        }
    }
