package com.example.habittracker.ui.screens.habits.add.task

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
sealed class TaskEntryFlow : Parcelable {
    // A task of the habit being created or edited in the form. It is kept in the form until the form is saved
    @Serializable
    @Parcelize
    sealed class FormTask : TaskEntryFlow(), Parcelable {
        @Serializable
        @Parcelize
        data object Add : FormTask(), Parcelable

        @Serializable
        @Parcelize
        data class Edit(val taskId: String) : FormTask(), Parcelable
    }

    // A task of a habit already saved, from its details. It is saved on its own
    @Serializable
    @Parcelize
    sealed class SavedTask : TaskEntryFlow(), Parcelable {
        @Serializable
        @Parcelize
        data class Add(val habitId: String) : SavedTask(), Parcelable

        @Serializable
        @Parcelize
        data class Edit(val taskId: String) : SavedTask(), Parcelable
    }
}
