package com.tpmo.releaseradar.navigation

import kotlinx.serialization.Serializable

sealed interface TopLevelRoute

@Serializable
data object RadarRoute : TopLevelRoute

@Serializable
data object DiscoverRoute : TopLevelRoute

@Serializable
data object SettingsRoute : TopLevelRoute

@Serializable
data class ReleaseDetailRoute(
    val releaseId: Long,
)
