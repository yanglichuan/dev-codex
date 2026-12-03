package com.devcodex.app.ui.navigation

import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Science
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Sealed navigation destinations registered in [AppNavHost].
 */
sealed class AppRoute(val route: String) {
    data object Codex : AppRoute("codex")
    data object Lab : AppRoute("lab")
    data object Arena : AppRoute("arena")
    data object Vault : AppRoute("vault")
    data object Settings : AppRoute("settings")

    data object LanguageDetail : AppRoute("language/{languageId}?topicId={topicId}") {
        const val ARG_LANGUAGE_ID = "languageId"
        const val ARG_TOPIC_ID = "topicId"

        /** Builds a concrete navigation route for [languageId] and optional [topicId]. */
        fun createRoute(languageId: String, topicId: String? = null): String {
            val encodedId = Uri.encode(languageId)
            return if (topicId.isNullOrBlank()) {
                "language/$encodedId"
            } else {
                "language/$encodedId?topicId=${Uri.encode(topicId)}"
            }
        }
    }
}

/**
 * Top-level tabs shown in the bottom navigation bar.
 */
enum class TopLevelDestination(
    val route: AppRoute,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    CODEX(
        route = AppRoute.Codex,
        label = "手册",
        selectedIcon = Icons.Filled.Code,
        unselectedIcon = Icons.Outlined.Code
    ),
    LAB(
        route = AppRoute.Lab,
        label = "实验室",
        selectedIcon = Icons.Filled.Science,
        unselectedIcon = Icons.Outlined.Science
    ),
    ARENA(
        route = AppRoute.Arena,
        label = "闯关",
        selectedIcon = Icons.Filled.Bolt,
        unselectedIcon = Icons.Outlined.Bolt
    ),
    VAULT(
        route = AppRoute.Vault,
        label = "仓库",
        selectedIcon = Icons.Filled.Bookmarks,
        unselectedIcon = Icons.Outlined.Bookmarks
    )
}
