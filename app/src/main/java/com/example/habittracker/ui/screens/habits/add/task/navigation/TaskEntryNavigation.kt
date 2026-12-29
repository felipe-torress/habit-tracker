package com.example.habittracker.ui.screens.habits.add.task.navigation

import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.example.habittracker.navigation.CustomNavType
import com.example.habittracker.navigation.popBackStackOnce
import com.example.habittracker.ui.screens.habits.add.task.TaskEntryFlow
import com.example.habittracker.ui.screens.habits.add.task.TaskEntryRoute
import com.example.habittracker.ui.screens.habits.form.HabitFormTasks
import com.example.habittracker.ui.screens.habits.form.HabitFormViewModel
import com.example.habittracker.ui.screens.habits.form.navigation.HabitForm
import kotlinx.serialization.Serializable
import kotlin.reflect.typeOf

fun NavGraphBuilder.taskEntryScreen(navController: NavController) =
    composable<TaskEntry>(
        typeMap = mapOf(
            typeOf<TaskEntryFlow>() to CustomNavType.TaskEntryFlowType,
        ),
    ) { backStackEntry ->
        val taskEntryRoute: TaskEntry = backStackEntry.toRoute()
        // A task added or changed in the form is kept by the form, which is the entry behind this one
        val formTasks: HabitFormTasks? = navController.previousBackStackEntry
            ?.takeIf { it.destination.route == HabitForm::class.qualifiedName }
            ?.let { formEntry -> hiltViewModel<HabitFormViewModel>(formEntry) }
        TaskEntryRoute(
            taskEntryFlow = taskEntryRoute.taskEntryFlow,
            formTasks = formTasks,
            navigateBack = { navController.popBackStackOnce() },
        )
    }

@Serializable
data class TaskEntry(val taskEntryFlow: TaskEntryFlow)
