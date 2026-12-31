package com.tpmo.releaseradar.core.ui.model

import com.tpmo.releaseradar.core.model.ChangeTag
import com.tpmo.releaseradar.core.model.MigrationStatus

data class ReleaseCardUiModel(
    val releaseId: Long,
    val repoFullName: String,
    val repoOwner: String,
    val avatarUrl: String,
    val tagName: String,
    val publishedTimeText: String,
    val summary: String,
    val isPrerelease: Boolean,
    val changeTags: List<ChangeTag>,
    val migrationStatus: MigrationStatus,
    val hasMemo: Boolean,
)
