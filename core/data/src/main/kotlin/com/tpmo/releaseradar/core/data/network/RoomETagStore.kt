package com.tpmo.releaseradar.core.data.network

import com.tpmo.releaseradar.core.database.dao.HttpETagDao
import com.tpmo.releaseradar.core.database.entity.HttpETagEntity
import com.tpmo.releaseradar.core.network.interceptor.ETagStore
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomETagStore
    @Inject
    constructor(
        private val httpETagDao: HttpETagDao,
    ) : ETagStore {
        override fun getETag(url: String): String? = httpETagDao.getETag(url)

        override fun saveETag(
            url: String,
            etag: String,
        ) {
            httpETagDao.upsertETag(
                HttpETagEntity(
                    url = url,
                    etag = etag,
                    updatedAtEpochMillis = System.currentTimeMillis(),
                ),
            )
        }
    }
