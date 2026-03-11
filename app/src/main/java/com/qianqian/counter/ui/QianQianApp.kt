package com.qianqian.counter.ui

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.qianqian.counter.QianQianApplication
import com.qianqian.counter.ui.screen.camera.CameraScreen
import com.qianqian.counter.ui.screen.help.HelpScreen
import com.qianqian.counter.ui.screen.history.HistoryScreen
import com.qianqian.counter.ui.screen.history.HistoryViewModel
import com.qianqian.counter.ui.screen.home.HomeScreen
import com.qianqian.counter.ui.screen.result.ResultScreen
import com.qianqian.counter.ui.screen.result.ResultViewModel
import com.qianqian.counter.ui.screen.settings.SettingsScreen
import com.qianqian.counter.ui.screen.settings.SettingsViewModel
import com.qianqian.counter.ui.screen.settlement.SettlementScreen
import com.qianqian.counter.ui.screen.settlement.SettlementViewModel
import com.qianqian.counter.ui.util.AppViewModelFactory

object Routes {
    const val HOME = "home"
    const val CAMERA = "camera"
    const val HISTORY = "history"
    const val RESULT = "result"
    const val SETTINGS = "settings"
    const val HELP = "help"
    const val SETTLEMENT = "settlement"
}

@Composable
fun QianQianApp(
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()
    val context = LocalContext.current.applicationContext as QianQianApplication
    val factory = AppViewModelFactory(context)

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        modifier = modifier,
    ) {
        composable(Routes.HOME) {
            val settingsViewModel: SettingsViewModel = viewModel(factory = factory)
            HomeScreen(
                settingsViewModel = settingsViewModel,
                onStartClick = { navController.navigate(Routes.CAMERA) },
                onHistoryClick = { navController.navigate(Routes.HISTORY) },
                onSettingsClick = { navController.navigate(Routes.SETTINGS) },
                onHelpClick = { navController.navigate(Routes.HELP) },
            )
        }
        composable(Routes.CAMERA) {
            CameraScreen(
                onBack = { navController.popBackStack() },
                onPhotoConfirmed = { imagePath ->
                    navController.navigate("${Routes.RESULT}/${Uri.encode(imagePath)}")
                },
            )
        }
        composable(
            route = "${Routes.RESULT}/{imagePath}",
            arguments = listOf(navArgument("imagePath") { type = NavType.StringType }),
        ) {
            val viewModel: ResultViewModel = viewModel(factory = factory)
            ResultScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onRetake = { navController.navigate(Routes.CAMERA) },
                onSettle = { imagePath, estimatedCount, adjustedCount, confidenceLabel ->
                    navController.navigate(
                        "${Routes.SETTLEMENT}/" +
                            "${Uri.encode(imagePath)}/" +
                            "$estimatedCount/" +
                            "$adjustedCount/" +
                            Uri.encode(confidenceLabel),
                    )
                },
            )
        }
        composable(
            route = "${Routes.SETTLEMENT}/{imagePath}/{estimatedCount}/{adjustedCount}/{confidenceLabel}",
            arguments = listOf(
                navArgument("imagePath") { type = NavType.StringType },
                navArgument("estimatedCount") { type = NavType.StringType },
                navArgument("adjustedCount") { type = NavType.StringType },
                navArgument("confidenceLabel") { type = NavType.StringType },
            ),
        ) {
            val viewModel: SettlementViewModel = viewModel(factory = factory)
            SettlementScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onSaved = {
                    navController.navigate(Routes.HISTORY) {
                        popUpTo(Routes.HOME)
                    }
                },
            )
        }
        composable(Routes.HISTORY) {
            val viewModel: HistoryViewModel = viewModel(factory = factory)
            HistoryScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }
        composable(Routes.SETTINGS) {
            val viewModel: SettingsViewModel = viewModel(factory = factory)
            SettingsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }
        composable(Routes.HELP) {
            HelpScreen(
                onBack = { navController.popBackStack() },
            )
        }
    }
}
