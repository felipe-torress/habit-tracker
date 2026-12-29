package com.example.habittracker.ui.composables.dialogs

sealed class DialogResources {
    abstract val title: String
    abstract val positiveTitle: String
    abstract val description: String?
    abstract val negativeTitle: String?

    /** The positive action loses something, so it takes the color of an error. */
    open val isDestructive: Boolean = false

    data class BasicDialog(
        override val title: String,
        override val positiveTitle: String,
        override val description: String? = null,
        override val negativeTitle: String? = null,
        override val isDestructive: Boolean = false,
    ) : DialogResources()

    data class InputDialog(
        override val title: String,
        override val positiveTitle: String,
        override val description: String? = null,
        override val negativeTitle: String? = null,
        val textFieldPlaceholder: String? = null,
    ) : DialogResources()

    fun isBasicDialog() = this is BasicDialog

    fun isInputDialog() = this is InputDialog
}
