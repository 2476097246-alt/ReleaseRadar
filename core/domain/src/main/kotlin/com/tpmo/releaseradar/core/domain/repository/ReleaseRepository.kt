package com.tpmo.releaseradar.core.domain.repository

import com.tpmo.releaseradar.core.model.MigrationStatus
import com.tpmo.releaseradar.core.model.ReleaseNote
import com.tpmo.releaseradar.core.model.WatchedRepo
import kotlinx.coroutines.flow.Flow

sealed interface SyncResult {
    data class Updated(val releaseCount: Int) : SyncResult

    data object NotModified : SyncResult

    data class RateLimited(val resetEpochSeconds: Long?) : SyncResult

    data class Error(val message: String, val httpCode: Int? = null) : SyncResult
}

interface ReleaseRepository {
    fun observeWatchedRepos(): Flow<List<WatchedRepo>> // 观察关注仓库

    fun observeAllReleases(): Flow<List<ReleaseNote>> // 观察全部 Release

    fun observeReleasesByRepo(repoId: Long): Flow<List<ReleaseNote>> // 观察指定仓库的 Release

    suspend fun searchRepositories(query: String): Result<List<WatchedRepo>> // 搜索仓库

    suspend fun watchRepo(repo: WatchedRepo): SyncResult // 关注仓库

    suspend fun unwatchRepo(repoId: Long) // 取消关注

    suspend fun syncRepoReleases(repoId: Long): SyncResult // 同步单个仓库

    suspend fun syncAllRepos(): Map<Long, SyncResult> // 同步全部仓库

    suspend fun setRepoPinned(repoId: Long, isPinned: Boolean) // 设置置顶

    suspend fun updateMigrationStatus(releaseId: Long, status: MigrationStatus) // 修改迁移状态

    suspend fun updateUserMemo(releaseId: Long, memo: String) // 修改个人备注
}
