package com.tpmo.releaseradar.feature.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun ReleaseDetailScreen(
    releaseId: Long,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "版本详情",
            style = MaterialTheme.typography.headlineMedium,
        )

        Text(
            text = "Release ID: $releaseId",
            style = MaterialTheme.typography.bodyLarge,
        )

        Button(
            onClick = onBack,
        ) {
            Text("返回")
        }
    }
}
