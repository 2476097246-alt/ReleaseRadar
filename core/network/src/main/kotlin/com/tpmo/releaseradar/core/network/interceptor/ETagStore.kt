package com.tpmo.releaseradar.core.network.interceptor

import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

interface ETagStore {
    fun getETag(url: String): String?

    fun saveETag(
        url: String,
        etag: String,
    )
}

@Singleton
class InMemoryETagStore
    @Inject
    constructor() : ETagStore {
        private val cache = ConcurrentHashMap<String, String>()

        override fun getETag(url: String): String? = cache[url]

        override fun saveETag(
            url: String,
            etag: String,
        ) {
            cache[url] = etag
        }
    }

interface AuthTokenProvider {
    fun getAccessToken(): String?
}

@Singleton
class GuestAuthTokenProvider
    @Inject
    constructor() : AuthTokenProvider {
        override fun getAccessToken(): String? = null
    }
