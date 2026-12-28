package com.tpmo.releaseradar.core.domain.parser

import com.tpmo.releaseradar.core.model.ChangeTag

class ChangelogTagParser {
    fun parse(
        title: String,
        bodyMarkdown: String,
    ): Set<ChangeTag> {
        val content =
            buildString {
                appendLine(title)
                append(bodyMarkdown)
            }
        if (content.isBlank()) return emptySet()

        return buildSet {
            if (BREAKING_REGEX.containsMatchIn(content)) add(ChangeTag.BREAKING)
            if (SECURITY_REGEX.containsMatchIn(content)) add(ChangeTag.SECURITY)
            if (DEPRECATION_REGEX.containsMatchIn(content)) add(ChangeTag.DEPRECATION)
            if (FEATURE_REGEX.containsMatchIn(content)) add(ChangeTag.FEATURE)
            if (FIX_REGEX.containsMatchIn(content)) add(ChangeTag.FIX)
        }
    }

    private companion object {
        val BREAKING_REGEX =
            Regex(
                pattern =
                    listOf(
                        """\bbreaking[\s-]*changes?\b""",
                        """\bincompatible\b""",
                        """\bremoved\s+support\b""",
                        """\bmigration\s+required\b""",
                        """^[a-z]+(\([^)]+\))?!:""",
                    ).joinToString("|"),
                options = setOf(RegexOption.IGNORE_CASE, RegexOption.MULTILINE),
            )
        val SECURITY_REGEX =
            Regex(
                pattern = """\bsecurity\b|\bvulnerability\b|\bcve-\d{4}-\d+\b|\bxss\b|\bcsrf\b""",
                options = setOf(RegexOption.IGNORE_CASE),
            )
        val DEPRECATION_REGEX =
            Regex(
                pattern = """\bdeprecat(ed|ion|ing)\b""",
                options = setOf(RegexOption.IGNORE_CASE),
            )
        val FEATURE_REGEX =
            Regex(
                pattern =
                    listOf(
                        """^#{1,4}\s*(what'?s\s+new|new\s+features?|features?|added)\b""",
                        """\bfeat(\([^)]+\))?!?:""",
                        """\bnew\s+feature\b""",
                    ).joinToString("|"),
                options = setOf(RegexOption.IGNORE_CASE, RegexOption.MULTILINE),
            )
        val FIX_REGEX =
            Regex(
                pattern =
                    listOf(
                        """^#{1,4}\s*(bug\s*fix(es)?|fix(es)?)\b""",
                        """\bfix(\([^)]+\))?!?:""",
                        """\bbug\s*fix\b""",
                    ).joinToString("|"),
                options = setOf(RegexOption.IGNORE_CASE, RegexOption.MULTILINE),
            )
    }
}
