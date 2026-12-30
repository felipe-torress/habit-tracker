package com.example.habittracker.ui.screens.habits.form.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.habittracker.navigation.navigateOnce
import com.example.habittracker.navigation.popBackStackIfCurrent
import com.example.habittracker.ui.screens.habits.add.task.TaskEntryFlow
import com.example.habittracker.ui.screens.habits.add.task.navigation.TaskEntry
import com.example.habittracker.ui.screens.habits.form.HabitFormRoute
import kotlinx.serialization.Serializable

// The form of a new habit, or of a saved one when habitId is set. It is one entry, with its two steps inside it
fun NavGraphBuilder.habitFormScreen(navController: NavController) =
    composable<HabitForm> { backStackEntry ->
        HabitFormRoute(
            navigateBack = { navController.popBackStackIfCurrent(backStackEntry) },
            navigateToTaskEntry = { taskEntryFlow: TaskEntryFlow ->
                navController.navigateOnce(TaskEntry(taskEntryFlow))
            },
        )
    }

@Serializable
data class HabitForm(val habitId: String? = null)
