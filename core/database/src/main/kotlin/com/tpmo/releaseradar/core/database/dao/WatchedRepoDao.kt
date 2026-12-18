package com.tpmo.releaseradar.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.tpmo.releaseradar.core.database.entity.WatchedRepoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WatchedRepoDao {
    @Query("SELECT * FROM watched_repos ORDER BY is_pinned DESC, full_name ASC")
    fun observeAll(): Flow<List<WatchedRepoEntity>>

    @Query("SELECT * FROM watched_repos WHERE id = :repoId")
    suspend fun getById(repoId: Long): WatchedRepoEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(repo: WatchedRepoEntity): Long

    @Query(
        """
        UPDATE watched_repos
        SET owner = :owner,
            name = :name,
            full_name = :fullName,
            avatar_url = :avatarUrl,
            description = :description,
            stars_count = :starsCount,
            html_url = :htmlUrl
        WHERE id = :id
        """,
    )
    suspend fun updateRemoteMetadata(
        id: Long,
        owner: String,
        name: String,
        fullName: String,
        avatarUrl: String,
        description: String,
        starsCount: Int,
        htmlUrl: String,
    )

    @Transaction
    suspend fun upsertRemoteRepo(repo: WatchedRepoEntity) {
        val insertedRowId = insertIgnore(repo)
        if (insertedRowId == -1L) {
            updateRemoteMetadata(
                id = repo.id,
                owner = repo.owner,
                name = repo.name,
                fullName = repo.fullName,
                avatarUrl = repo.avatarUrl,
                description = repo.description,
                starsCount = repo.starsCount,
                htmlUrl = repo.htmlUrl,
            )
        }
    }

    @Query("UPDATE watched_repos SET is_pinned = :isPinned WHERE id = :repoId")
    suspend fun updatePinned(
        repoId: Long,
        isPinned: Boolean,
    )

    @Query("UPDATE watched_repos SET last_synced_at = :syncedAtEpochMillis WHERE id = :repoId")
    suspend fun updateLastSyncedAt(
        repoId: Long,
        syncedAtEpochMillis: Long,
    )

    @Query("DELETE FROM watched_repos WHERE id = :repoId")
    suspend fun deleteById(repoId: Long)
}
