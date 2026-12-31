package com.tpmo.releaseradar.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.tpmo.releaseradar.core.model.ChangeTag

@Immutable
data class TagColors(
    val container: Color,
    val content: Color,
)

@Immutable
data class ChangeTagColors(
    val breaking: TagColors,
    val security: TagColors,
    val feature: TagColors,
    val fix: TagColors,
    val deprecation: TagColors,
) {
    operator fun get(tag: ChangeTag): TagColors =
        when (tag) {
            ChangeTag.BREAKING -> breaking
            ChangeTag.SECURITY -> security
            ChangeTag.FEATURE -> feature
            ChangeTag.FIX -> fix
            ChangeTag.DEPRECATION -> deprecation
        }
}

internal val DarkChangeTagColors =
    ChangeTagColors(
        breaking =
            TagColors(
                container = Color(0xFF351D28),
                content = Color(0xFFFB7185),
            ),
        security =
            TagColors(
                container = Color(0xFF352B19),
                content = Color(0xFFFBBF24),
            ),
        feature =
            TagColors(
                container = Color(0xFF15342C),
                content = Color(0xFF34D399),
            ),
        fix =
            TagColors(
                container = Color(0xFF182D46),
                content = Color(0xFF60A5FA),
            ),
        deprecation =
            TagColors(
                container = Color(0xFF30213F),
                content = Color(0xFFC084FC),
            ),
    )

internal val LightChangeTagColors =
    ChangeTagColors(
        breaking =
            TagColors(
                container = Color(0xFFFFE4E6),
                content = Color(0xFFBE123C),
            ),
        security =
            TagColors(
                container = Color(0xFFFEF3C7),
                content = Color(0xFF92400E),
            ),
        feature =
            TagColors(
                container = Color(0xFFD1FAE5),
                content = Color(0xFF047857),
            ),
        fix =
            TagColors(
                container = Color(0xFFDBEAFE),
                content = Color(0xFF1D4ED8),
            ),
        deprecation =
            TagColors(
                container = Color(0xFFF3E8FF),
                content = Color(0xFF7E22CE),
            ),
    )

internal val LocalChangeTagColors =
    staticCompositionLocalOf {
        LightChangeTagColors
    }

val MaterialTheme.changeTagColors: ChangeTagColors
    @Composable
    @ReadOnlyComposable
    get() = LocalChangeTagColors.current
