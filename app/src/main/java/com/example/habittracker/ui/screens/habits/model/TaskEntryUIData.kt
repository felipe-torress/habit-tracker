package com.example.habittracker.ui.screens.habits.model

import com.example.data.model.HabitTask
import com.example.habittracker.ui.composables.input.characterCount
import timber.log.Timber
import java.time.LocalTime

data class TaskEntryUIData(
    val name: String = "",
    val time: LocalTime? = null,
) {
    /**
     * A name and a time are needed. The limit applies only when the name was changed: a longer name saved
     * before stays, and only the time can change. [savedName] is "" for a new task.
     */
    fun isValidToSave(savedName: String = ""): Boolean {
        val nameFits = name == savedName || !isNameTooLong()
        return name.isNotBlank() && nameFits && time != null
    }

    fun isNameTooLong(): Boolean {
        return name.characterCount() > MAX_NAME_LENGTH
    }

    fun updateName(newName: String): TaskEntryUIData {
        return copy(name = newName)
    }

    fun updateTime(newTime: LocalTime?): TaskEntryUIData {
        return copy(time = newTime)
    }

    suspend fun getValidDataAndPerformAction(block: suspend (name: String, time: LocalTime) -> Unit) {
        if (isValidToSave()) {
            block(name, time!!)
        } else {
            // Nothing typed goes to the log
            Timber.e("Task entry is not valid to save")
        }
    }

    companion object {
        /** The same limit as the name of a habit: it is typed in characters the person sees */
        const val MAX_NAME_LENGTH = 40
    }
}

fun HabitTask.toTaskEntryUIData(): TaskEntryUIData {
    return TaskEntryUIData(
        name = name,
        time = time,
    )
}
