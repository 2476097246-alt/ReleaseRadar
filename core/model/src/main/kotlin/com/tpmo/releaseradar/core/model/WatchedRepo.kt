package com.tpmo.releaseradar.core.model

data class WatchedRepo(
    val id: Long,
    val owner: String,
    val name: String,
    val fullName: String,
    val avatarUrl: String,
    val description: String,
    val starsCount: Int,
    val htmlUrl: String,
    val isPinned: Boolean = false,
    val lastSyncedAtEpochMillis: Long? = null,
)
