package com.tpmo.releaseradar.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.tpmo.releaseradar.core.model.WatchedRepo

@Entity(
    tableName = "watched_repos",
    indices = [
        Index(value = ["full_name"], unique = true),
    ],
)
data class WatchedRepoEntity(
    @PrimaryKey
    val id: Long,
    val owner: String,
    val name: String,
    @ColumnInfo(name = "full_name")
    val fullName: String,
    @ColumnInfo(name = "avatar_url")
    val avatarUrl: String,
    val description: String,
    @ColumnInfo(name = "stars_count")
    val starsCount: Int,
    @ColumnInfo(name = "html_url")
    val htmlUrl: String,
    @ColumnInfo(name = "is_pinned")
    val isPinned: Boolean = false,
    @ColumnInfo(name = "last_synced_at")
    val lastSyncedAtEpochMillis: Long? = null,
)

fun WatchedRepoEntity.asExternalModel(): WatchedRepo =
    WatchedRepo(
        id = id,
        owner = owner,
        name = name,
        fullName = fullName,
        avatarUrl = avatarUrl,
        description = description,
        starsCount = starsCount,
        htmlUrl = htmlUrl,
        isPinned = isPinned,
        lastSyncedAtEpochMillis = lastSyncedAtEpochMillis,
    )
