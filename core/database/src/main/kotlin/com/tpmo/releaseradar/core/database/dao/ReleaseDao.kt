package com.tpmo.releaseradar.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.tpmo.releaseradar.core.database.entity.ReleaseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ReleaseDao {
    @Query("SELECT * FROM releases ORDER BY published_at DESC")
    fun observeAll(): Flow<List<ReleaseEntity>>

    @Query("SELECT * FROM releases WHERE repo_id = :repoId ORDER BY published_at DESC")
    fun observeByRepoId(repoId: Long): Flow<List<ReleaseEntity>>

    @Query("SELECT * FROM releases WHERE id = :releaseId")
    suspend fun getById(releaseId: Long): ReleaseEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(releases: List<ReleaseEntity>): List<Long>

    @Query(
        """
        UPDATE releases
        SET tag_name = :tagName,
            title = :title,
            body_markdown = :bodyMarkdown,
            is_prerelease = :isPrerelease,
            published_at = :publishedAt,
            html_url = :htmlUrl,
            change_tags = :changeTagsCsv
        WHERE id = :id
        """,
    )
    suspend fun updateRemoteFields(
        id: Long,
        tagName: String,
        title: String,
        bodyMarkdown: String,
        isPrerelease: Boolean,
        publishedAt: Long,
        htmlUrl: String,
        changeTagsCsv: String,
    )

    @Transaction
    suspend fun upsertRemoteReleases(releases: List<ReleaseEntity>) {
        val insertResults = insertIgnore(releases)
        releases.forEachIndexed { index, entity ->
            if (insertResults[index] == -1L) {
                updateRemoteFields(
                    id = entity.id,
                    tagName = entity.tagName,
                    title = entity.title,
                    bodyMarkdown = entity.bodyMarkdown,
                    isPrerelease = entity.isPrerelease,
                    publishedAt = entity.publishedAtEpochMillis,
                    htmlUrl = entity.htmlUrl,
                    changeTagsCsv = entity.changeTagsCsv,
                )
            }
        }
    }

    @Query("UPDATE releases SET migration_status = :status WHERE id = :releaseId")
    suspend fun updateMigrationStatus(
        releaseId: Long,
        status: String,
    )

    @Query("UPDATE releases SET user_memo = :memo WHERE id = :releaseId")
    suspend fun updateUserMemo(
        releaseId: Long,
        memo: String,
    )
}
