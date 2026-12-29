package com.example.habittracker.ui.screens.habits.add.task

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.habittracker.R
import com.example.habittracker.ui.composables.dialogs.CommonDialogResources
import com.example.habittracker.ui.composables.dialogs.DialogResources

sealed interface TaskEntryDialogType {
    sealed class Confirmation : TaskEntryDialogType {
        data object Delete : Confirmation()
    }

    /** Leaving with something typed or changed */
    data object Discard : TaskEntryDialogType

    /** Adding, changing or deleting a task failed. "OK" only closes it, and what was typed stays */
    data object Failed : TaskEntryDialogType

    companion object {
        @Composable
        fun deleteTaskDialog(): DialogResources.BasicDialog {
            return CommonDialogResources.deleteDialog().copy(
                title = stringResource(R.string.task_delete_title),
                description = stringResource(R.string.task_entry_screen_delete_task_dialog_description),
            )
        }
    }

    @Composable
    fun getDialogResources(dialogType: TaskEntryDialogType): DialogResources {
        return when (dialogType) {
            Confirmation.Delete -> deleteTaskDialog()
            Discard -> CommonDialogResources.discardDialog()
            Failed -> CommonDialogResources.genericDialog()
        }
    }
}
