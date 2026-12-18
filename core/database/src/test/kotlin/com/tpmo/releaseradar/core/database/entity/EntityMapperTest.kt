package com.tpmo.releaseradar.core.database.entity

import com.tpmo.releaseradar.core.model.ChangeTag
import com.tpmo.releaseradar.core.model.MigrationStatus
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class EntityMapperTest {
    @Test
    fun `maps WatchedRepoEntity to domain model preserving local state`() {
        val entity =
            WatchedRepoEntity(
                id = 42L,
                owner = "JetBrains",
                name = "kotlin",
                fullName = "JetBrains/kotlin",
                avatarUrl = "https://avatars.githubusercontent.com/u/878437",
                description = "The Kotlin Programming Language",
                starsCount = 50000,
                htmlUrl = "https://github.com/JetBrains/kotlin",
                isPinned = true,
                lastSyncedAtEpochMillis = 1796700000000L,
            )

        val model = entity.asExternalModel()

        assertEquals(42L, model.id)
        assertEquals("JetBrains/kotlin", model.fullName)
        assertTrue(model.isPinned)
        assertEquals(1796700000000L, model.lastSyncedAtEpochMillis)
    }

    @Test
    fun `maps WatchedRepoEntity with null sync timestamp cleanly`() {
        val entity =
            WatchedRepoEntity(
                id = 7L,
                owner = "square",
                name = "okhttp",
                fullName = "square/okhttp",
                avatarUrl = "https://avatars.githubusercontent.com/u/82592",
                description = "HTTP client",
                starsCount = 46000,
                htmlUrl = "https://github.com/square/okhttp",
            )

        val model = entity.asExternalModel()

        assertNull(model.lastSyncedAtEpochMillis)
        assertEquals(false, model.isPinned)
    }

    @Test
    fun `parses valid CSV change tags and ignores unknown tags safely`() {
        val entity =
            ReleaseEntity(
                id = 1001L,
                repoId = 42L,
                tagName = "v2.1.0",
                title = "Kotlin 2.1.0",
                bodyMarkdown = "Breaking changes and security fix",
                isPrerelease = false,
                publishedAtEpochMillis = 1796700000000L,
                htmlUrl = "https://github.com/JetBrains/kotlin/releases/tag/v2.1.0",
                changeTagsCsv = "BREAKING,FUTURE_REMOVED_TAG,SECURITY",
                migrationStatus = "PLANNED",
                userMemo = "Upgrade after AGP bump",
            )

        val model = entity.asExternalModel()

        assertEquals(setOf(ChangeTag.BREAKING, ChangeTag.SECURITY), model.changeTags)
        assertEquals(MigrationStatus.PLANNED, model.migrationStatus)
        assertEquals("Upgrade after AGP bump", model.userMemo)
    }

    @Test
    fun `falls back to empty tags and UNREAD on blank or corrupted local columns`() {
        val entity =
            ReleaseEntity(
                id = 1002L,
                repoId = 42L,
                tagName = "v2.1.1",
                title = "Kotlin 2.1.1",
                bodyMarkdown = "",
                isPrerelease = true,
                publishedAtEpochMillis = 1796786400000L,
                htmlUrl = "https://github.com/JetBrains/kotlin/releases/tag/v2.1.1",
                changeTagsCsv = "",
                migrationStatus = "UNKNOWN_LEGACY_STATUS",
                userMemo = "",
            )

        val model = entity.asExternalModel()

        assertTrue(model.changeTags.isEmpty())
        assertEquals(MigrationStatus.UNREAD, model.migrationStatus)
    }
}
