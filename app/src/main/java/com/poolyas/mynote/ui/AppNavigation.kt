package com.poolyas.mynote.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

@Composable
fun AppNavigation(isDark: Boolean, onToggleTheme: () -> Unit) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "list") {
        composable("list") {
            NoteListScreen(
                isDark = isDark,
                onToggleTheme = onToggleTheme,
                onOpenNote = { id -> navController.navigate("editor/$id") },
                onNewNote = { navController.navigate("editor/0") }
            )
        }
        composable(
            route = "editor/{noteId}",
            arguments = listOf(navArgument("noteId") { type = NavType.LongType })
        ) {
            NoteEditorScreen(onBack = { navController.popBackStack() })
        }
    }
}
