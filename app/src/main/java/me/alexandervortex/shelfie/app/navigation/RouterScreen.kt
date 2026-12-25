package me.alexandervortex.shelfie.app.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import me.alexandervortex.shelfie.core.ui.component.ConfirmationUI
import me.alexandervortex.shelfie.feature.catalogue.CatalogueScreen
import me.alexandervortex.shelfie.feature.catalogue.CatalogueViewModel
import me.alexandervortex.shelfie.feature.preview.PreviewScreen
import me.alexandervortex.shelfie.feature.preview.PreviewScreenViewModel
import me.alexandervortex.shelfie.feature.settings.SettingsScreen
import me.alexandervortex.shelfie.feature.settings.SettingsViewModel
import me.alexandervortex.shelfie.feature.viewer.ViewerScreen
import me.alexandervortex.shelfie.feature.viewer.ViewerViewModel

@Composable
fun RouterScreen(data: Uri? = null) {
    val navController = rememberNavController()

    LaunchedEffect(data) {
        if (data != null) {
            navController.navigate(AddBookRoute(data).route) {
                popUpTo(CatalogueRoute.route) { inclusive = false }
                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = CatalogueRoute.route
    ) {

        composable(
            route = AddBookRoute.route,
            arguments = listOf(getUri()),
        ) {
            val uriString = it.getUri()
            val uri = if (uriString.isNotEmpty()) uriString.toUri() else null
            PreviewScreen(
                uri = uri,
                viewModel = hiltViewModel<PreviewScreenViewModel>(),
                navController = navController
            )
        }

        dialog(
            route = SettingsRoute.route,
        ) {
            SettingsScreen(
                viewModel = hiltViewModel<SettingsViewModel>(),
            )
        }

        dialog(
            route = ConfirmationRoute.route,
            arguments = listOf("resultKey", "title", "subtitle", "approveText", "declineText")
                .map { name -> navArgument(name) { type = NavType.StringType } }
        ) { entry ->
            val arguments = requireNotNull(entry.arguments)
            val resultKey = requireNotNull(arguments.getString("resultKey"))

            ConfirmationUI(
                title = arguments.getString("title").orEmpty(),
                subtitle = arguments.getString("subtitle").orEmpty(),
                approveText = arguments.getString("approveText").orEmpty(),
                declineText = arguments.getString("declineText").orEmpty(),
                onApprove = {
                    if (navController.currentBackStackEntry == entry) {
                        navController.previousBackStackEntry?.savedStateHandle?.set(resultKey, true)
                        navController.popBackStack()
                    }
                },
                onDecline = { navController.popBackStack() }
            )
        }

        composable(
            route = CatalogueRoute.route
        ) {
            CatalogueScreen(
                vm = hiltViewModel<CatalogueViewModel>(),
                nav = navController,
                backStackEntry = it,
            )
        }

        composable(
            route = MediaViewerRoute.route,
            arguments = listOf(getId()),
            deepLinks = listOf(navDeepLink {
                uriPattern = MediaViewerRoute.uriPattern
            }),
        ) {

            val viewModel = hiltViewModel<ViewerViewModel>()
            ViewerScreen(
                id = it.getId(),
                viewModel = viewModel,
                navController
            )
        }
    }
}
