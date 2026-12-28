package com.tpmo.releaseradar.core.data.mapper

import com.tpmo.releaseradar.core.database.entity.ReleaseEntity
import com.tpmo.releaseradar.core.database.entity.WatchedRepoEntity
import com.tpmo.releaseradar.core.domain.parser.ChangelogTagParser
import com.tpmo.releaseradar.core.model.WatchedRepo
import com.tpmo.releaseradar.core.network.model.GitHubReleaseDto
import com.tpmo.releaseradar.core.network.model.GitHubRepoDto
import java.time.Instant

fun GitHubRepoDto.asExternalModel(): WatchedRepo =
    WatchedRepo(
        id = id,
        owner = owner.login,
        name = name,
        fullName = fullName,
        avatarUrl = owner.avatarUrl,
        description = description.orEmpty(),
        starsCount = stargazersCount,
        htmlUrl = htmlUrl,
    )

fun WatchedRepo.asEntity(): WatchedRepoEntity =
    WatchedRepoEntity(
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

fun GitHubReleaseDto.asEntity(
    repoId: Long,
    tagParser: ChangelogTagParser,
): ReleaseEntity {
    val resolvedTitle = name?.takeIf { it.isNotBlank() } ?: tagName
    val resolvedBody = body.orEmpty()
    val tagsCsv =
        tagParser.parse(resolvedTitle, resolvedBody)
            .map { it.name }
            .sorted()
            .joinToString(",")

    return ReleaseEntity(
        id = id,
        repoId = repoId,
        tagName = tagName,
        title = resolvedTitle,
        bodyMarkdown = resolvedBody,
        isPrerelease = isPrerelease,
        publishedAtEpochMillis = publishedAt.toEpochMillisOrZero(),
        htmlUrl = htmlUrl,
        changeTagsCsv = tagsCsv,
    )
}

private fun String?.toEpochMillisOrZero(): Long {
    if (isNullOrBlank()) return 0L
    return runCatching { Instant.parse(this).toEpochMilli() }.getOrDefault(0L)
}
