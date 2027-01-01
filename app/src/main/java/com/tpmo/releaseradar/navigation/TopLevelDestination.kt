package com.tpmo.releaseradar.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.tpmo.releaseradar.R

enum class TopLevelDestination(
    val route: TopLevelRoute,
    @StringRes val labelRes: Int,
    @DrawableRes val iconRes: Int,
    @DrawableRes val selectedIconRes: Int,
) {
    RADAR(
        route = RadarRoute,
        labelRes = R.string.nav_radar,
        iconRes = R.drawable.ic_nav_radar,
        selectedIconRes = R.drawable.ic_nav_radar_selected,
    ),
    DISCOVER(
        route = DiscoverRoute,
        labelRes = R.string.nav_discover,
        iconRes = R.drawable.ic_nav_discover,
        selectedIconRes = R.drawable.ic_nav_discover_selected,
    ),
    SETTINGS(
        route = SettingsRoute,
        labelRes = R.string.nav_settings,
        iconRes = R.drawable.ic_nav_settings,
        selectedIconRes = R.drawable.ic_nav_settings_selected,
    ),
}
