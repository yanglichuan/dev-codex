package com.devcodex.app.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.devcodex.app.core.common.appViewModelFactory
import com.devcodex.app.core.di.AppContainer
import com.devcodex.app.ui.components.AppBottomBar
import com.devcodex.app.ui.screens.arena.ArenaScreen
import com.devcodex.app.ui.screens.arena.ArenaViewModel
import com.devcodex.app.ui.screens.codex.CodexScreen
import com.devcodex.app.ui.screens.codex.CodexViewModel
import com.devcodex.app.ui.screens.detail.LanguageDetailScreen
import com.devcodex.app.ui.screens.detail.LanguageDetailViewModel
import com.devcodex.app.ui.screens.lab.LabScreen
import com.devcodex.app.ui.screens.lab.LabTool
import com.devcodex.app.ui.screens.lab.LabViewModel
import com.devcodex.app.ui.screens.settings.SettingsScreen
import com.devcodex.app.ui.screens.settings.SettingsViewModel
import com.devcodex.app.ui.screens.vault.VaultScreen
import com.devcodex.app.ui.screens.vault.VaultViewModel
import com.devcodex.app.ui.theme.LocalAppColors

/**
 * Root navigation container wiring top-level bottom navigation tabs and detail destinations.
 */
@Composable
fun AppNavHost(
    appContainer: AppContainer,
    navController: NavHostController = rememberNavController()
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isTopLevelRoute = TopLevelDestination.entries.any { destination ->
        destination.route.route == currentRoute
    }

    Scaffold(
        containerColor = LocalAppColors.current.canvasBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (isTopLevelRoute) {
                AppBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { destination ->
                        navigateToTopLevel(navController, destination.route.route)
                    }
                )
            }
        }
    ) { innerPadding ->
        AppNavGraph(
            appContainer = appContainer,
            navController = navController,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
private fun AppNavGraph(
    appContainer: AppContainer,
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val sharedLabViewModel: LabViewModel = viewModel(
        factory = appViewModelFactory {
            LabViewModel(appContainer.handbookRepository)
        }
    )

    NavHost(
        navController = navController,
        startDestination = AppRoute.Codex.route,
        modifier = modifier
    ) {
        composable(AppRoute.Codex.route) {
            val codexViewModel: CodexViewModel = viewModel(
                factory = appViewModelFactory {
                    CodexViewModel(
                        handbookRepository = appContainer.handbookRepository,
                        userProgressRepository = appContainer.userProgressRepository
                    )
                }
            )
            CodexScreen(
                viewModel = codexViewModel,
                onOpenLanguage = { languageId, topicId ->
                    navController.navigate(AppRoute.LanguageDetail.createRoute(languageId, topicId))
                },
                onOpenRosettaLab = {
                    sharedLabViewModel.onSelectTool(LabTool.ROSETTA)
                    navigateToTopLevel(navController, AppRoute.Lab.route)
                }
            )
        }
        composable(AppRoute.Lab.route) {
            LabScreen(viewModel = sharedLabViewModel)
        }
        composable(AppRoute.Arena.route) {
            val arenaViewModel: ArenaViewModel = viewModel(
                factory = appViewModelFactory {
                    ArenaViewModel(
                        handbookRepository = appContainer.handbookRepository,
                        userProgressRepository = appContainer.userProgressRepository
                    )
                }
            )
            ArenaScreen(viewModel = arenaViewModel)
        }
        composable(AppRoute.Vault.route) {
            val vaultViewModel: VaultViewModel = viewModel(
                factory = appViewModelFactory {
                    VaultViewModel(
                        handbookRepository = appContainer.handbookRepository,
                        userProgressRepository = appContainer.userProgressRepository
                    )
                }
            )
            VaultScreen(
                viewModel = vaultViewModel,
                onOpenLanguageTopic = { languageId, topicId ->
                    navController.navigate(AppRoute.LanguageDetail.createRoute(languageId, topicId))
                },
                onOpenSettings = {
                    navController.navigate(AppRoute.Settings.route)
                }
            )
        }
        composable(
            route = AppRoute.LanguageDetail.route,
            arguments = listOf(
                navArgument(AppRoute.LanguageDetail.ARG_LANGUAGE_ID) { type = NavType.StringType },
                navArgument(AppRoute.LanguageDetail.ARG_TOPIC_ID) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { entry ->
            val languageId = entry.arguments?.getString(AppRoute.LanguageDetail.ARG_LANGUAGE_ID).orEmpty()
            val topicId = entry.arguments?.getString(AppRoute.LanguageDetail.ARG_TOPIC_ID)
            val detailViewModel: LanguageDetailViewModel = viewModel(
                factory = appViewModelFactory {
                    LanguageDetailViewModel(
                        languageId = languageId,
                        initialTopicId = topicId,
                        handbookRepository = appContainer.handbookRepository,
                        userProgressRepository = appContainer.userProgressRepository
                    )
                }
            )
            LanguageDetailScreen(
                viewModel = detailViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(AppRoute.Settings.route) {
            val settingsViewModel: SettingsViewModel = viewModel(
                factory = appViewModelFactory {
                    SettingsViewModel(
                        preferencesRepository = appContainer.preferencesRepository,
                        userProgressRepository = appContainer.userProgressRepository
                    )
                }
            )
            SettingsScreen(
                viewModel = settingsViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}

private fun navigateToTopLevel(
    navController: NavHostController,
    targetRoute: String
) {
    navController.navigate(targetRoute) {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
