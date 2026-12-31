package com.tpmo.releaseradar.core.ui.component

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.tpmo.releaseradar.core.model.ChangeTag
import com.tpmo.releaseradar.core.ui.theme.ReleaseRadarTheme
import com.tpmo.releaseradar.core.ui.theme.Spacing
import com.tpmo.releaseradar.core.ui.theme.changeTagColors

@Composable
fun ChangeTagChip(
    tag: ChangeTag,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.changeTagColors[tag]
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraSmall,
        color = colors.container,
        contentColor = colors.content,
    ) {
        Text(
            text = tag.name,
            style = MaterialTheme.typography.labelSmall,
            modifier =
                Modifier.padding(
                    horizontal = Spacing.tagHorizontal,
                    vertical = Spacing.tagVertical,
                ),
        )
    }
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
@Composable
private fun ChangeTagChipPreview() {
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
                ChangeTag.entries.forEach { tag ->
                    ChangeTagChip(tag = tag)
                }
            }
        }
    }
}
