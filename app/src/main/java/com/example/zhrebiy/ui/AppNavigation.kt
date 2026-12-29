package com.example.zhrebiy.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.zhrebiy.ui.edit.EditScreen
import com.example.zhrebiy.ui.list.ListScreen
import com.example.zhrebiy.ui.result.ResultScreen

private const val LIST = "list"


private fun NavBackStackEntry.isActive() = lifecycle.currentState == Lifecycle.State.RESUMED

@Composable
fun AppNavigation() {
    val nav = rememberNavController()
    val idArgument = listOf(navArgument("id") { type = NavType.LongType })

    NavHost(navController = nav, startDestination = LIST) {
        composable(LIST) { entry ->
            ListScreen(
                onOpen = { id -> if (entry.isActive()) nav.navigate("edit/$id") },
                onRoll = { id -> if (entry.isActive()) nav.navigate("result/$id") },
            )
        }
        composable("edit/{id}", arguments = idArgument) { entry ->
            EditScreen(
                onClose = { if (entry.isActive()) nav.popBackStack() },
                onRoll = { id -> if (entry.isActive()) nav.navigate("result/$id") },
            )
        }
        composable("result/{id}", arguments = idArgument) { entry ->
            ResultScreen(
                onEdit = { id -> if (entry.isActive()) nav.navigate("edit/$id") },
                onBack = { if (entry.isActive()) nav.popBackStack() },
                onToList = { if (entry.isActive()) nav.popBackStack(LIST, inclusive = false) },
            )
        }
    }
}
