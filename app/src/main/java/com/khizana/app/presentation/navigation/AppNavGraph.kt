package com.khizana.app.presentation.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.khizana.app.core.designsystem.KhizanaPalette
import com.khizana.app.core.designsystem.KhizanaTheme
import com.khizana.app.presentation.avatar_editor.AvatarEditorRoute
import com.khizana.app.presentation.home_closet.HomeClosetRoute
import com.khizana.app.presentation.onboarding.LoginRoute
import com.khizana.app.presentation.onboarding.ProfileSetupRoute
import com.khizana.app.presentation.settings.SettingsRoute
import com.khizana.app.presentation.size_matcher.QuickSizeMatcherRoute
import com.khizana.app.presentation.stylist.DailyStylistRoute
import com.khizana.app.presentation.travel.TravelBagRoute
import com.khizana.app.presentation.wardrobe.GarmentDetailRoute
import com.khizana.app.presentation.wardrobe.SmartAddGarmentRoute
import kotlinx.serialization.Serializable

sealed interface KhizanaRoute {
    @Serializable
    data object Splash : KhizanaRoute

    @Serializable
    data object Login : KhizanaRoute

    @Serializable
    data object ProfileSetup : KhizanaRoute

    @Serializable
    data object Home : KhizanaRoute

    @Serializable
    data object AvatarEditor : KhizanaRoute

    @Serializable
    data object AddGarment : KhizanaRoute

    @Serializable
    data class GarmentDetail(val garmentId: String) : KhizanaRoute

    @Serializable
    data object SizeMatcher : KhizanaRoute

    @Serializable
    data object DailyStylist : KhizanaRoute

    @Serializable
    data object TravelBag : KhizanaRoute

    @Serializable
    data object Settings : KhizanaRoute
}

@Composable
fun KhizanaNavGraph(
    rootState: AppRootState,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()

    val sessionRouteKey = when (rootState) {
        AppRootState.Loading -> "loading"
        AppRootState.Unauthenticated -> "login"
        is AppRootState.NeedsOnboarding -> "onboarding:${rootState.user.uid}"
        is AppRootState.Ready -> "home:${rootState.user.uid}"
    }

    LaunchedEffect(sessionRouteKey) {
        val target: KhizanaRoute? = when (rootState) {
            AppRootState.Loading -> null
            AppRootState.Unauthenticated -> KhizanaRoute.Login
            is AppRootState.NeedsOnboarding -> KhizanaRoute.ProfileSetup
            is AppRootState.Ready -> KhizanaRoute.Home
        }
        if (target != null) {
            navController.navigate(target) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = KhizanaRoute.Splash,
        enterTransition = { fadeIn() },
        exitTransition = { fadeOut() },
        modifier = modifier,
    ) {
        composable<KhizanaRoute.Splash> {
            SplashLoadingScreen()
        }

        composable<KhizanaRoute.Login> {
            LoginRoute(
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
            )
        }

        composable<KhizanaRoute.ProfileSetup> {
            ProfileSetupRoute(
                onSetupCompleted = {
                    navController.navigate(KhizanaRoute.Home) {
                        popUpTo(KhizanaRoute.ProfileSetup) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }

        composable<KhizanaRoute.Home> {
            val ready = rootState as? AppRootState.Ready
            if (ready != null) {
                HomeClosetRoute(
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = onToggleTheme,
                    onOpenAvatarEditor = { navController.navigate(KhizanaRoute.AvatarEditor) },
                    onEditMeasurements = { navController.navigate(KhizanaRoute.ProfileSetup) },
                    onOpenAddGarment = { navController.navigate(KhizanaRoute.AddGarment) },
                    onOpenGarmentDetail = { garmentId ->
                        navController.navigate(KhizanaRoute.GarmentDetail(garmentId))
                    },
                    onOpenSizeMatcher = { navController.navigate(KhizanaRoute.SizeMatcher) },
                    onOpenDailyStylist = { navController.navigate(KhizanaRoute.DailyStylist) },
                    onOpenTravelBag = { navController.navigate(KhizanaRoute.TravelBag) },
                    onOpenSettings = { navController.navigate(KhizanaRoute.Settings) },
                )
            } else {
                SplashLoadingScreen()
            }
        }

        composable<KhizanaRoute.AvatarEditor> {
            AvatarEditorRoute(
                onNavigateBack = { navController.popBackStack() },
            )
        }

        composable<KhizanaRoute.AddGarment> {
            SmartAddGarmentRoute(
                onNavigateBack = { navController.popBackStack() },
            )
        }

        composable<KhizanaRoute.GarmentDetail> {
            GarmentDetailRoute(
                onNavigateBack = { navController.popBackStack() },
            )
        }

        composable<KhizanaRoute.SizeMatcher> {
            QuickSizeMatcherRoute(
                onNavigateBack = { navController.popBackStack() },
            )
        }

        composable<KhizanaRoute.DailyStylist> {
            DailyStylistRoute(
                onNavigateBack = { navController.popBackStack() },
            )
        }

        composable<KhizanaRoute.TravelBag> {
            TravelBagRoute(
                onNavigateBack = { navController.popBackStack() },
            )
        }

        composable<KhizanaRoute.Settings> {
            SettingsRoute(
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                onNavigateBack = { navController.popBackStack() },
                onOpenAvatarEditor = { navController.navigate(KhizanaRoute.AvatarEditor) },
                onEditMeasurements = { navController.navigate(KhizanaRoute.ProfileSetup) },
                onSignOut = onSignOut,
            )
        }
    }
}

@Composable
private fun SplashLoadingScreen() {
    val colors = KhizanaTheme.colors
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "خزانة",
                style = MaterialTheme.typography.displayLarge,
                color = colors.textPrimary,
            )
            CircularProgressIndicator(
                color = KhizanaPalette.ElectricBlueStart,
                trackColor = colors.surfaceMuted,
            )
        }
    }
}
