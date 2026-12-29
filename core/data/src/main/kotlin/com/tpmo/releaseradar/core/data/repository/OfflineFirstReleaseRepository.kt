package com.tpmo.releaseradar.core.data.repository

import com.tpmo.releaseradar.core.data.mapper.asEntity
import com.tpmo.releaseradar.core.data.mapper.asExternalModel
import com.tpmo.releaseradar.core.database.dao.HttpETagDao
import com.tpmo.releaseradar.core.database.dao.ReleaseDao
import com.tpmo.releaseradar.core.database.dao.WatchedRepoDao
import com.tpmo.releaseradar.core.database.entity.asExternalModel
import com.tpmo.releaseradar.core.domain.parser.ChangelogTagParser
import com.tpmo.releaseradar.core.domain.repository.ReleaseRepository
import com.tpmo.releaseradar.core.domain.repository.SyncResult
import com.tpmo.releaseradar.core.model.MigrationStatus
import com.tpmo.releaseradar.core.model.ReleaseNote
import com.tpmo.releaseradar.core.model.WatchedRepo
import com.tpmo.releaseradar.core.network.api.GitHubApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.net.HttpURLConnection.HTTP_FORBIDDEN
import java.net.HttpURLConnection.HTTP_NOT_MODIFIED
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfflineFirstReleaseRepository
    @Inject
    constructor(
        private val gitHubApi: GitHubApi,
        private val watchedRepoDao: WatchedRepoDao,
        private val releaseDao: ReleaseDao,
        private val httpETagDao: HttpETagDao,
        private val changelogTagParser: ChangelogTagParser,
    ) : ReleaseRepository {
        override fun observeWatchedRepos(): Flow<List<WatchedRepo>> {
            return watchedRepoDao.observeAll().map { entities ->
                entities.map { entity ->
                    entity.asExternalModel()
                }
            }
        }

        override fun observeAllReleases(): Flow<List<ReleaseNote>> {
            return releaseDao.observeAll().map { entities ->
                entities.map { entity ->
                    entity.asExternalModel()
                }
            }
        }

        override fun observeReleasesByRepo(repoId: Long): Flow<List<ReleaseNote>> {
            return releaseDao.observeByRepoId(repoId).map { entities ->
                entities.map { it.asExternalModel() }
            }
        }

        override suspend fun searchRepositories(query: String): Result<List<WatchedRepo>> {
            val trimmedQuery = query.trim()
            if (trimmedQuery.isEmpty()) {
                return Result.success(emptyList())
            }
            return try {
                val response = gitHubApi.searchRepositories(query = trimmedQuery)
                if (response.isSuccessful) {
                    val items = response.body()?.items.orEmpty()
                    val repos =
                        items.map { dto ->
                            dto.asExternalModel()
                        }
                    Result.success(repos)
                } else {
                    Result.failure(IllegalStateException("GitHub search failed: HTTP ${response.code()}"))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        override suspend fun watchRepo(repo: WatchedRepo): SyncResult {
            watchedRepoDao.upsertRemoteRepo(repo.asEntity())
            return syncRepoReleases(repo.id)
        }

        override suspend fun unwatchRepo(repoId: Long) {
            val repo = watchedRepoDao.getById(repoId) ?: return
            watchedRepoDao.deleteById(repoId)
            if (repo != null) {
                httpETagDao.deleteByUrlPrefix(
                    "https://api.github.com/repos/${repo.owner}/${repo.name}/releases",
                )
            }
        }

        override suspend fun syncRepoReleases(repoId: Long): SyncResult {
            val repo =
                watchedRepoDao.getById(repoId)
                    ?: return SyncResult.Error(message = "Repository not found locally")

            return try {
                val response = gitHubApi.getReleases(owner = repo.owner, repo = repo.name)
                val now = System.currentTimeMillis()
                when {
                    response.code() == HTTP_NOT_MODIFIED -> {
                        watchedRepoDao.updateLastSyncedAt(repo.id, now)
                        SyncResult.NotModified
                    }

                    response.isSuccessful -> {
                        val entities =
                            response.body()
                                .orEmpty()
                                .filterNot { it.isDraft }
                                .map { dto -> dto.asEntity(repoId = repo.id, tagParser = changelogTagParser) }
                        releaseDao.upsertRemoteReleases(entities)
                        watchedRepoDao.updateLastSyncedAt(repo.id, now)
                        SyncResult.Updated(entities.size)
                    }

                    response.code() == HTTP_FORBIDDEN &&
                        response.headers()["X-RateLimit-Remaining"] == "0" -> {
                        val reset = response.headers()["X-RateLimit-Reset"]?.toLongOrNull()
                        SyncResult.RateLimited(reset)
                    }

                    else ->
                        SyncResult.Error(
                            message = "Sync failed: HTTP ${response.code()}",
                            httpCode = response.code(),
                        )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                SyncResult.Error(message = e.message ?: "Network error")
            }
        }

        override suspend fun syncAllRepos(): Map<Long, SyncResult> {
            val repos = watchedRepoDao.observeAll().first()
            return repos.associate { repo -> repo.id to syncRepoReleases(repo.id) }
        }

        override suspend fun setRepoPinned(
            repoId: Long,
            isPinned: Boolean,
        ) {
            watchedRepoDao.updatePinned(repoId, isPinned)
        }

        override suspend fun updateMigrationStatus(
            releaseId: Long,
            status: MigrationStatus,
        ) {
            releaseDao.updateMigrationStatus(releaseId, status.name)
        }

        override suspend fun updateUserMemo(
            releaseId: Long,
            memo: String,
        ) {
            releaseDao.updateUserMemo(releaseId, memo)
        }
    }
