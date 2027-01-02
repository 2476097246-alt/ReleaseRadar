package com.tpmo.releaseradar.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.tpmo.releaseradar.feature.detail.ReleaseDetailScreen
import com.tpmo.releaseradar.feature.discover.DiscoverScreen
import com.tpmo.releaseradar.feature.radar.RadarScreen
import com.tpmo.releaseradar.feature.settings.SettingsScreen

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = RadarRoute,
        modifier = modifier,
    ) {
        composable<DiscoverRoute> {
            DiscoverScreen()
        }

        composable<SettingsRoute> {
            SettingsScreen()
        }

        composable<RadarRoute> {
            RadarScreen(
                onReleaseClick = { releaseId ->
                    navController.navigate(
                        ReleaseDetailRoute(releaseId = releaseId),
                    )
                },
            )
        }

        composable<ReleaseDetailRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<ReleaseDetailRoute>()
            ReleaseDetailScreen(
                releaseId = route.releaseId,
                onBack = {
                    navController.popBackStack()
                },
            )
        }
    }
}
