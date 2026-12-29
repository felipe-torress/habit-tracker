package com.example.habittracker.ui.screens.habits.details.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.example.habittracker.navigation.navigateOnce
import com.example.habittracker.navigation.popBackStackIfCurrent
import com.example.habittracker.ui.screens.habits.add.task.navigation.TaskEntry
import com.example.habittracker.ui.screens.habits.details.HabitDetailsRoute
import kotlinx.serialization.Serializable

fun NavGraphBuilder.habitDetailsScreen(navController: NavController) =
    composable<HabitDetails> { backStackEntry ->
        val habitDetailsRoute: HabitDetails = backStackEntry.toRoute()
        HabitDetailsRoute(
            habitId = habitDetailsRoute.habitId,
            navigateBack = { navController.popBackStackIfCurrent(backStackEntry) },
            navigateToTaskEntry = { taskEntryFlow ->
                navController.navigateOnce(TaskEntry(taskEntryFlow))
            },
        )
    }

@Serializable
data class HabitDetails(val habitId: String)
