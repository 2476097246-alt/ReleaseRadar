package com.tpmo.releaseradar.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.tpmo.releaseradar.core.database.entity.HttpETagEntity

@Dao
interface HttpETagDao {
    @Query("SELECT etag FROM http_etags WHERE url = :url")
    fun getETag(url: String): String?

    @Upsert
    fun upsertETag(entity: HttpETagEntity)

    @Query("DELETE FROM http_etags WHERE url LIKE :urlPrefix || '%'")
    suspend fun deleteByUrlPrefix(urlPrefix: String)

    @Query("DELETE FROM http_etags")
    suspend fun clearAll()
}
