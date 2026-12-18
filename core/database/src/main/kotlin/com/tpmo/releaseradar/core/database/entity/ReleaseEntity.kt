package com.tpmo.releaseradar.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.tpmo.releaseradar.core.model.ChangeTag
import com.tpmo.releaseradar.core.model.MigrationStatus
import com.tpmo.releaseradar.core.model.ReleaseNote

@Entity(
    tableName = "releases",
    foreignKeys = [
        ForeignKey(
            entity = WatchedRepoEntity::class,
            parentColumns = ["id"],
            childColumns = ["repo_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["repo_id", "published_at"]),
    ],
)
data class ReleaseEntity(
    @PrimaryKey
    val id: Long,
    @ColumnInfo(name = "repo_id")
    val repoId: Long,
    @ColumnInfo(name = "tag_name")
    val tagName: String,
    val title: String,
    @ColumnInfo(name = "body_markdown")
    val bodyMarkdown: String,
    @ColumnInfo(name = "is_prerelease")
    val isPrerelease: Boolean,
    @ColumnInfo(name = "published_at")
    val publishedAtEpochMillis: Long,
    @ColumnInfo(name = "html_url")
    val htmlUrl: String,
    @ColumnInfo(name = "change_tags")
    val changeTagsCsv: String = "",
    @ColumnInfo(name = "migration_status")
    val migrationStatus: String = MigrationStatus.UNREAD.name,
    @ColumnInfo(name = "user_memo")
    val userMemo: String = "",
)

fun ReleaseEntity.asExternalModel(): ReleaseNote =
    ReleaseNote(
        id = id,
        repoId = repoId,
        tagName = tagName,
        title = title,
        bodyMarkdown = bodyMarkdown,
        isPrerelease = isPrerelease,
        publishedAtEpochMillis = publishedAtEpochMillis,
        htmlUrl = htmlUrl,
        changeTags =
            changeTagsCsv
                .split(",")
                .mapNotNull { raw -> runCatching { ChangeTag.valueOf(raw) }.getOrNull() }
                .toSet(),
        migrationStatus =
            runCatching { MigrationStatus.valueOf(migrationStatus) }
                .getOrDefault(MigrationStatus.UNREAD),
        userMemo = userMemo,
    )
