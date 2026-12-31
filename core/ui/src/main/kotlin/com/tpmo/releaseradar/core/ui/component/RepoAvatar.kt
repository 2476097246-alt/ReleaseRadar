package com.tpmo.releaseradar.core.ui.component

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.tpmo.releaseradar.core.ui.theme.ReleaseRadarTheme
import com.tpmo.releaseradar.core.ui.theme.Spacing

private val DefaultAvatarSize = 24.dp

@Composable
fun RepoAvatar(
    avatarUrl: String,
    owner: String,
    modifier: Modifier = Modifier,
) {
    // 获取 Preview 环境
    val isPreview = LocalInspectionMode.current
    // 定义图片加载状态
    var imageLoaded by remember(avatarUrl) {
        mutableStateOf(false)
    }
    Box(
        modifier =
            modifier
                .size(DefaultAvatarSize)
                .clip(MaterialTheme.shapes.small),
    ) {
        // 未加载成功时展示首字母
        if (!imageLoaded) {
            RepoAvatarPlaceholder(
                owner = owner,
                modifier = Modifier.matchParentSize(),
            )
        }
        // URL 有效并且不处于 Preview 时加载网络图片
        if (avatarUrl.isNotBlank() && !isPreview) {
            AsyncImage(
                model = avatarUrl,
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop,
                onLoading = {
                    imageLoaded = false
                },
                onSuccess = {
                    imageLoaded = true
                },
                onError = {
                    imageLoaded = false
                },
            )
        }
    }
}

private fun String.avatarInitial(): String =
    trim()
        .firstOrNull()
        ?.uppercaseChar()
        ?.toString()
        ?: "?"

@Composable
private fun RepoAvatarPlaceholder(
    owner: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier.background(
                color = MaterialTheme.colorScheme.primaryContainer,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = owner.avatarInitial(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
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
private fun RepoAvatarPreview() {
    ReleaseRadarTheme {
        Surface(
            color = MaterialTheme.colorScheme.background,
        ) {
            Row(
                modifier = Modifier.padding(Spacing.lg),
                horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RepoAvatar(
                    avatarUrl = "",
                    owner = "JetBrains",
                )

                RepoAvatar(
                    avatarUrl = "",
                    owner = "square",
                    modifier = Modifier.size(32.dp),
                )

                RepoAvatar(
                    avatarUrl = "",
                    owner = "Kotlin",
                    modifier = Modifier.size(40.dp),
                )

                RepoAvatar(
                    avatarUrl = "",
                    owner = "",
                    modifier = Modifier.size(40.dp),
                )
            }
        }
    }
}
