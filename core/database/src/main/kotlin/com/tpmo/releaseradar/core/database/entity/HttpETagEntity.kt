package com.tpmo.releaseradar.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "http_etags")
data class HttpETagEntity(
    @PrimaryKey
    val url: String,
    val etag: String,
    @ColumnInfo(name = "updated_at")
    val updatedAtEpochMillis: Long,
)
