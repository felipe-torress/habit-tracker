package com.example.habittracker.ui.composables.input

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.habittracker.R
import com.example.habittracker.ui.theme.HabitTrackerTheme
import com.example.habittracker.ui.theme.HabitTrackerTokens
import com.example.habittracker.ui.utils.testTags.TestTagState

/**
 * The open field of "Write your own", with the round button that confirms. The key of the keyboard confirms too.
 *
 * @param focusRequester Asks for the focus, to open the keyboard with the field.
 */
@Composable
fun OwnAnswerField(
    value: String,
    onValueChange: (String) -> Unit,
    onConfirm: () -> Unit,
    maxCharacters: Int,
    testTagState: TestTagState,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester = FocusRequester.Default,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth(),
    ) {
        HabitTrackerTextField(
            value = value,
            onValueChange = onValueChange,
            label = stringResource(R.string.habit_easier_write_own),
            maxCharacters = maxCharacters,
            onDone = onConfirm,
            testTagState = testTagState.type("OwnAnswer"),
            modifier = Modifier
                .weight(1f)
                .focusRequester(focusRequester),
        )
        FilledIconButton(
            onClick = onConfirm,
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = HabitTrackerTokens.action,
                contentColor = HabitTrackerTokens.onAction,
            ),
            modifier = Modifier
                .size(56.dp)
                .testTag("${testTagState.origin}UseAnswerButton"),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_check_24dp),
                contentDescription = stringResource(R.string.a11y_use_answer),
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

//region --- Preview ---
@Preview
@Composable
private fun OwnAnswerFieldPreview() {
    HabitTrackerTheme {
        OwnAnswerField(
            value = "Feed the cat",
            onValueChange = {},
            onConfirm = {},
            maxCharacters = 60,
            testTagState = TestTagState("Preview"),
        )
    }
}
//endregion
