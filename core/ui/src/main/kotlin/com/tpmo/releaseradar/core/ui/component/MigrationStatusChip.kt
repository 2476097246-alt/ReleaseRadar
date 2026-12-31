package com.tpmo.releaseradar.core.ui.component

import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.tpmo.releaseradar.core.model.MigrationStatus
import com.tpmo.releaseradar.core.ui.R
import com.tpmo.releaseradar.core.ui.theme.ReleaseRadarTheme
import com.tpmo.releaseradar.core.ui.theme.Spacing
import com.tpmo.releaseradar.core.ui.theme.TagColors

private val StatusIconSize = 14.dp

@Composable
fun MigrationStatusChip(
    status: MigrationStatus,
    modifier: Modifier = Modifier,
) {
    val label = stringResource(status.labelRes())
    val colors = status.colors(MaterialTheme.colorScheme)

    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraSmall,
        color = colors.container,
        contentColor = colors.content,
    ) {
        Row(
            modifier =
                Modifier.padding(
                    horizontal = Spacing.tagHorizontal,
                    vertical = Spacing.tagVertical,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.tagGap),
        ) {
            Icon(
                painter = painterResource(status.iconRes()),
                contentDescription = null,
                modifier = Modifier.size(StatusIconSize),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}

private fun MigrationStatus.colors(scheme: ColorScheme): TagColors =
    when (this) {
        MigrationStatus.UNREAD ->
            TagColors(
                container = scheme.primaryContainer,
                content = scheme.onPrimaryContainer,
            )

        MigrationStatus.PLANNED,
        MigrationStatus.IGNORED,
        ->
            TagColors(
                container = scheme.surfaceVariant,
                content = scheme.onSurfaceVariant,
            )

        MigrationStatus.APPLIED ->
            TagColors(
                container = scheme.tertiaryContainer,
                content = scheme.onTertiaryContainer,
            )
    }

@StringRes
private fun MigrationStatus.labelRes(): Int =
    when (this) {
        MigrationStatus.UNREAD -> R.string.migration_status_unread
        MigrationStatus.PLANNED -> R.string.migration_status_planned
        MigrationStatus.APPLIED -> R.string.migration_status_applied
        MigrationStatus.IGNORED -> R.string.migration_status_ignored
    }

@DrawableRes
private fun MigrationStatus.iconRes(): Int =
    when (this) {
        MigrationStatus.UNREAD -> R.drawable.ic_status_unread
        MigrationStatus.PLANNED -> R.drawable.ic_status_planned
        MigrationStatus.APPLIED -> R.drawable.ic_status_applied
        MigrationStatus.IGNORED -> R.drawable.ic_status_ignored
    }

@Preview(
    name = "Light",
    widthDp = 360,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Preview(
    name = "Dark",
    widthDp = 360,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Preview(
    name = "Large Font",
    widthDp = 360,
    fontScale = 1.5f,
)
@Composable
private fun MigrationStatusChipPreview() {
    ReleaseRadarTheme {
        Surface(
            color = MaterialTheme.colorScheme.background,
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                MigrationStatus.entries.forEach { status ->
                    MigrationStatusChip(status = status)
                }
            }
        }
    }
}
