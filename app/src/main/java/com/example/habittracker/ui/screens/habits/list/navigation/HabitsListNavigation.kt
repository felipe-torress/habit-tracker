package com.example.habittracker.ui.screens.habits.list.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.example.habittracker.navigation.navigateOnce
import com.example.habittracker.ui.screens.habits.details.navigation.HabitDetails
import com.example.habittracker.ui.screens.habits.form.navigation.HabitForm
import com.example.habittracker.ui.screens.habits.list.HabitsListRoute
import kotlinx.serialization.Serializable

fun NavGraphBuilder.habitsListScreen(
    navController: NavController,
    navOptions: NavOptions,
) = composable<HabitList> {
    HabitsListRoute(
        navigateToAddHabit = { navController.navigateOnce(route = HabitForm(), navOptions = navOptions) },
        navigateToHabitDetails = { habitId ->
            navController.navigateOnce(route = HabitDetails(habitId))
        },
    )
}

@Serializable
object HabitList
