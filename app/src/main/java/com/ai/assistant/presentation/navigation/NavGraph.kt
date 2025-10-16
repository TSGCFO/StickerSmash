package com.ai.assistant.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ai.assistant.presentation.chat.ChatScreen
import com.ai.assistant.presentation.history.HistoryScreen
import com.ai.assistant.presentation.settings.SettingsScreen

/**
 * Navigation routes for the app.
 */
sealed class Screen(val route: String) {
    object Chat : Screen("chat?conversationId={conversationId}") {
        fun createRoute(conversationId: String?) =
            "chat?conversationId=${conversationId ?: ""}"
    }
    object History : Screen("history")
    object Settings : Screen("settings")
}

/**
 * Main navigation graph for the AI Assistant app.
 */
@Composable
fun AiAssistantNavGraph(
    navController: NavHostController = rememberNavController(),
    startDestination: String = Screen.Chat.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Chat Screen
        composable(
            route = Screen.Chat.route,
            arguments = listOf(
                navArgument("conversationId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val conversationId = backStackEntry.arguments?.getString("conversationId")

            ChatScreen(
                conversationId = conversationId,
                onNavigateToHistory = {
                    navController.navigate(Screen.History.route)
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                }
            )
        }

        // History Screen
        composable(route = Screen.History.route) {
            HistoryScreen(
                onNavigateBack = { navController.popBackStack() },
                onConversationClick = { conversationId ->
                    navController.navigate(Screen.Chat.createRoute(conversationId))
                },
                onNewConversation = {
                    navController.navigate(Screen.Chat.createRoute(null))
                }
            )
        }

        // Settings Screen
        composable(route = Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
