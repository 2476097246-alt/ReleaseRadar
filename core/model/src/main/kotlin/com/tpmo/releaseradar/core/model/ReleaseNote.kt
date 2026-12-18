package com.tpmo.releaseradar.core.model

enum class ChangeTag {
    BREAKING,
    SECURITY,
    DEPRECATION,
    FEATURE,
    FIX,
}

enum class MigrationStatus {
    UNREAD,
    PLANNED,
    APPLIED,
    IGNORED,
}

data class ReleaseNote(
    val id: Long,
    val repoId: Long,
    val tagName: String,
    val title: String,
    val bodyMarkdown: String,
    val isPrerelease: Boolean,
    val publishedAtEpochMillis: Long,
    val htmlUrl: String,
    val changeTags: Set<ChangeTag> = emptySet(),
    val migrationStatus: MigrationStatus = MigrationStatus.UNREAD,
    val userMemo: String = "",
)
