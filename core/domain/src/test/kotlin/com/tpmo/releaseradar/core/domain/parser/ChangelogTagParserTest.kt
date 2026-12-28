package com.tpmo.releaseradar.core.domain.parser

import com.tpmo.releaseradar.core.model.ChangeTag
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ChangelogTagParserTest {
    private val parser = ChangelogTagParser()

    @Test
    fun `detects breaking change and CVE security advisory`() {
        val tags =
            parser.parse(
                title = "v3.0.0 - Major Release",
                bodyMarkdown =
                    """
                    ## Breaking Changes
                    - Removed support for Java 8.
                    ## Security
                    - Patched CVE-2026-41203 in header parser.
                    """.trimIndent(),
            )

        assertEquals(setOf(ChangeTag.BREAKING, ChangeTag.SECURITY), tags)
    }

    @Test
    fun `detects conventional commit prefixes and bang breaking marker`() {
        val tags =
            parser.parse(
                title = "Release 2.4.0",
                bodyMarkdown =
                    """
                    feat(network)!: drop legacy TLS 1.1 cipher suites
                    fix(database): avoid race condition during ETag upsert
                    """.trimIndent(),
            )

        assertEquals(
            setOf(ChangeTag.BREAKING, ChangeTag.FEATURE, ChangeTag.FIX),
            tags,
        )
    }

    @Test
    fun `breaking fixes retain the fix tag with or without a scope`() {
        val expected = setOf(ChangeTag.BREAKING, ChangeTag.FIX)
        assertEquals(expected, parser.parse("fix!: remove fallback", ""))
        assertEquals(expected, parser.parse("fix(api)!: remove fallback", ""))
    }

    @Test
    fun `detects deprecation and standard markdown headings`() {
        val tags =
            parser.parse(
                title = "2.1.0",
                bodyMarkdown =
                    """
                    ### What's New
                    - Added dark radar theme
                    ### Notes
                    - Old sync API is now deprecated and will be removed in 3.0
                    """.trimIndent(),
            )

        assertEquals(setOf(ChangeTag.FEATURE, ChangeTag.DEPRECATION), tags)
    }

    @Test
    fun `returns empty set for blank or non-technical release notes`() {
        val tags =
            parser.parse(
                title = "Maintenance Release",
                bodyMarkdown = "Updated README badges and contributor list.",
            )

        assertTrue(tags.isEmpty())
    }
}
