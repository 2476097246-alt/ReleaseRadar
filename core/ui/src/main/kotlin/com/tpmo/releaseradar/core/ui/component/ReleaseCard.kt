package com.tpmo.releaseradar.core.ui.component

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.tpmo.releaseradar.core.model.ChangeTag
import com.tpmo.releaseradar.core.model.MigrationStatus
import com.tpmo.releaseradar.core.ui.R
import com.tpmo.releaseradar.core.ui.model.ReleaseCardUiModel
import com.tpmo.releaseradar.core.ui.theme.ReleaseRadarTheme
import com.tpmo.releaseradar.core.ui.theme.Spacing

// 文件级尺寸
private val UnreadIndicatorSize = 6.dp
private val MemoIconSize = 18.dp

// 公共组件
@Composable
fun ReleaseCard(
    item: ReleaseCardUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface,
            ),
        border =
            BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
            ),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(Spacing.cardPadding),
            verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            ReleaseCardHeader(item = item)

            ReleaseCardVersion(item = item)

            if (item.summary.isNotBlank()) {
                ReleaseCardSummary(summary = item.summary)
            }

            ReleaseCardFooter(
                status = item.migrationStatus,
                hasMemo = item.hasMemo,
            )
        }
    }
}

// 私有组件
@Composable
private fun ReleaseCardHeader(
    item: ReleaseCardUiModel,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        // 头像
        RepoAvatar(
            avatarUrl = item.avatarUrl,
            owner = item.repoOwner,
        )
        // 仓库名
        Text(
            text = item.repoFullName,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        // 发布时间
        Text(
            text = item.publishedTimeText,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun UnreadIndicator(modifier: Modifier = Modifier) {
    Box(
        modifier =
            modifier
                .size(UnreadIndicatorSize)
                .background(
                    color = MaterialTheme.colorScheme.primary,
                    shape = CircleShape,
                ),
    )
}

@Composable
private fun ReleaseVersionLabel(
    tagName: String,
    isUnread: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
    ) {
        // 版本号
        Text(
            text = tagName,
            modifier = Modifier.weight(1f, fill = false),
            style =
                MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Medium,
                ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (isUnread) {
            UnreadIndicator()
        }
    }
}

@Composable
private fun PreReleaseChip(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraSmall,
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Text(
            text = stringResource(R.string.release_prerelease),
            style = MaterialTheme.typography.labelSmall,
            modifier =
                Modifier.padding(
                    horizontal = Spacing.tagHorizontal,
                    vertical = Spacing.tagVertical,
                ),
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReleaseCardVersion(
    item: ReleaseCardUiModel,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Spacing.tagGap),
        verticalArrangement = Arrangement.spacedBy(Spacing.tagGap),
    ) {
        ReleaseVersionLabel(
            tagName = item.tagName,
            isUnread = item.migrationStatus == MigrationStatus.UNREAD,
            modifier = Modifier.align(Alignment.CenterVertically),
        )
        if (item.isPrerelease) {
            PreReleaseChip(
                modifier = Modifier.align(Alignment.CenterVertically),
            )
        }
        item.changeTags.forEach { tag ->
            ChangeTagChip(
                tag = tag,
                modifier = Modifier.align(Alignment.CenterVertically),
            )
        }
    }
}

@Composable
private fun ReleaseCardSummary(
    summary: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = summary,
        modifier = modifier.fillMaxWidth(),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun ReleaseCardFooter(
    status: MigrationStatus,
    hasMemo: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // 迁移状态
        MigrationStatusChip(
            status = status,
        )
        // 弹性空白区域
        Spacer(
            modifier = Modifier.weight(1f),
        )
        // 备注标记
        if (hasMemo) {
            MemoIndicator()
        }
    }
}

@Composable
private fun MemoIndicator(modifier: Modifier = Modifier) {
    Icon(
        painter = painterResource(R.drawable.ic_memo),
        contentDescription = stringResource(R.string.release_has_memo),
        modifier = modifier.size(MemoIconSize),
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

// 演示函数:场景一：正式版本，未读，两个标签、正常摘要
private val PreviewRelease =
    ReleaseCardUiModel(
        releaseId = 1L,
        repoFullName = "JetBrains/kotlin",
        repoOwner = "JetBrains",
        avatarUrl = "",
        tagName = "v2.1.0",
        publishedTimeText = "2 小时前",
        summary = "Compiler improvements and important security fixes.",
        isPrerelease = false,
        changeTags =
            listOf(
                ChangeTag.BREAKING,
                ChangeTag.SECURITY,
            ),
        migrationStatus = MigrationStatus.UNREAD,
        hasMemo = false,
    )

// 演示函数:场景二：预发布版本，计划升级、存在备注
private val PreviewPrerelease =
    PreviewRelease.copy(
        releaseId = 2L,
        repoFullName = "square/okhttp",
        repoOwner = "square",
        tagName = "v5.0.0-alpha.14",
        publishedTimeText = "5 小时前",
        summary = "Improved connection pooling and fixed HTTP/2 stream handling.",
        isPrerelease = true,
        changeTags =
            listOf(
                ChangeTag.FEATURE,
                ChangeTag.FIX,
            ),
        migrationStatus = MigrationStatus.PLANNED,
        hasMemo = true,
    )

// 演示函数:场景三：超长仓库名、超长版本号、全部标签、超长摘要
private val PreviewLongNameRelease =
    PreviewRelease.copy(
        releaseId = 3L,
        repoFullName = "JetBrains/compose-multiplatform-core",
        tagName = "v2026.12.08-beta.123456",
        summary =
            "This release introduces significant improvements to Compose " +
                "Multiplatform performance, fixes several memory leaks, " +
                "updates the Kotlin compiler integration and removes " +
                "deprecated APIs from previous releases.",
        publishedTimeText = "昨天",
        isPrerelease = true,
        changeTags = ChangeTag.entries.toList(),
        migrationStatus = MigrationStatus.UNREAD,
    )

// 演示函数:场景四：没有任何变更标签、空摘要
private val PreviewNoTagsRelease =
    PreviewRelease.copy(
        releaseId = 4L,
        repoFullName = "square/retrofit",
        repoOwner = "square",
        tagName = "v3.0.0",
        summary = "",
        publishedTimeText = "3 天前",
        changeTags = emptyList(),
        migrationStatus = MigrationStatus.APPLIED,
    )

// 演示函数:场景五：已忽略、中文摘要、有备注
private val PreviewIgnoredRelease =
    PreviewRelease.copy(
        releaseId = 5L,
        repoFullName = "google/guava",
        repoOwner = "google",
        tagName = "v33.4.0",
        publishedTimeText = "5 天前",
        summary = "修复了部分集合操作中的边界情况，并改进了并发场景下的稳定性。",
        changeTags =
            listOf(
                ChangeTag.FIX,
            ),
        migrationStatus = MigrationStatus.IGNORED,
        hasMemo = true,
    )

// Preview
@Preview(
    name = "Light",
    widthDp = 360,
    heightDp = 800,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Preview(
    name = "Dark",
    widthDp = 360,
    heightDp = 800,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Preview(
    name = "Compact Large Font",
    widthDp = 320,
    heightDp = 800,
    fontScale = 1.3f,
)
@Preview(
    name = "All Cards",
    widthDp = 360,
    heightDp = 1500,
)
@Composable
private fun ReleaseCardPreview() {
    val scrollState = rememberScrollState()
    val releases =
        listOf(
            PreviewRelease,
            PreviewPrerelease,
            PreviewLongNameRelease,
            PreviewNoTagsRelease,
            PreviewIgnoredRelease,
        )
    ReleaseRadarTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Column(
                modifier =
                    Modifier
                        .verticalScroll(scrollState)
                        .padding(Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(Spacing.cardGap),
            ) {
                releases.forEach { release ->
                    ReleaseCard(
                        item = release,
                        onClick = {},
                    )
                }
            }
        }
    }
}
