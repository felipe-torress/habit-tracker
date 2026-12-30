package com.example.habittracker.ui.screens.habits.list

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.habittracker.R
import com.example.habittracker.ui.composables.cards.HabitCard
import com.example.habittracker.ui.composables.loading.HabitTrackerPullToRefreshBox
import com.example.habittracker.ui.composables.topbar.TopBar
import com.example.habittracker.ui.screens.habits.model.HabitUIData
import com.example.habittracker.ui.theme.HabitTrackerTokens
import com.example.habittracker.ui.theme.HabitTrackerTypography
import com.example.habittracker.ui.utils.compose.ObserveEvents
import com.example.habittracker.ui.utils.previews.Mocks
import com.example.habittracker.ui.utils.testTags.TestTagState
import com.example.habittracker.ui.theme.HabitTrackerTheme

@Composable
fun HabitsListRoute(
    viewModel: HabitsListViewModel = hiltViewModel(),
    navigateToAddHabit: () -> Unit,
    navigateToHabitDetails: (habitId: String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ObserveEvents(events = viewModel.uiEvent.flow) { event ->
        when (event) {
            is HabitsListViewModel.HabitsListEvent.NavigateToAddHabit -> navigateToAddHabit()
            is HabitsListViewModel.HabitsListEvent.NavigateToHabitDetails -> navigateToHabitDetails(event.habitId)
        }
    }

    HabitsListScreen(
        uiState = uiState,
        onRefresh = viewModel::refresh,
        onAddHabitClick = viewModel::onAddHabitClick,
        onHabitClick = viewModel::onHabitClick,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitsListScreen(
    uiState: HabitsListUIState,
    onRefresh: () -> Unit,
    onAddHabitClick: () -> Unit,
    onHabitClick: (habitId: String) -> Unit,
) {
    val testTagState = TestTagState("HabitsListScreen")

    Scaffold(
        topBar = {
            TopBar(
                title = stringResource(id = R.string.habits_tab_title),
            )
        },
        floatingActionButton = {
            AddHabitButton(
                showText = uiState is HabitsListUIState.NoHabits,
                onClick = onAddHabitClick,
                testTagState = testTagState,
            )
        },
    ) { paddingValues ->
        val pullToRefreshState = rememberPullToRefreshState()

        HabitTrackerPullToRefreshBox(
            isRefreshing = uiState is HabitsListUIState.Loading,
            onRefresh = onRefresh,
            state = pullToRefreshState,
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            Content(
                uiState = uiState,
                onHabitCardClick = onHabitClick,
                testTagState = testTagState
            )
        }
    }
}

// With no habits, the button shows its text. With one or more, only the icon, with its name for TalkBack.
@Composable
private fun AddHabitButton(
    showText: Boolean,
    onClick: () -> Unit,
    testTagState: TestTagState,
) {
    val shape = RoundedCornerShape(16.dp)
    val iconPainter = painterResource(R.drawable.ic_plus_24dp)
    val addText = stringResource(R.string.habits_add)

    if (showText) {
        ExtendedFloatingActionButton(
            onClick = onClick,
            shape = shape,
            containerColor = HabitTrackerTokens.action,
            contentColor = HabitTrackerTokens.onAction,
            // The button hides its text from TalkBack, and takes its name from the icon
            icon = { Icon(painter = iconPainter, contentDescription = addText) },
            text = { Text(text = addText, style = HabitTrackerTypography.button) },
            modifier = Modifier.testTag("${testTagState.origin}AddHabitButton"),
        )
    } else {
        FloatingActionButton(
            onClick = onClick,
            shape = shape,
            containerColor = HabitTrackerTokens.action,
            contentColor = HabitTrackerTokens.onAction,
            modifier = Modifier.testTag("${testTagState.origin}AddHabitButton"),
        ) {
            Icon(painter = iconPainter, contentDescription = addText)
        }
    }
}

@Composable
private fun Content(
    uiState: HabitsListUIState,
    onHabitCardClick: (habitId: String) -> Unit,
    testTagState: TestTagState
) {
    AnimatedContent(
        targetState = uiState,
        label = "HabitsListScreen",
        modifier = Modifier.fillMaxSize()
    ) { state ->
        when (state) {
            is HabitsListUIState.Success -> {
                HabitsList(
                    habits = state.habits,
                    onHabitCardClick = onHabitCardClick,
                    testTagState = testTagState
                )
            }

            is HabitsListUIState.NoHabits -> NoHabitsPlaceholder(testTagState = testTagState)

            else -> Box(modifier = Modifier.fillMaxSize())
        }
    }
}

// The button is 56 high and 16 from the bottom, with 16 more above it
private val AddButtonSpace = 88.dp

@Composable
private fun HabitsList(
    habits: List<HabitUIData>,
    onHabitCardClick: (habitId: String) -> Unit,
    testTagState: TestTagState,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        // The bottom space keeps the last card clear of the add button, which floats over the list
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = AddButtonSpace),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
            .fillMaxSize()
            .testTag("${testTagState.origin}HabitsList"),
    ) {
        itemsIndexed(
            items = habits,
            key = { index, item -> Pair(item.id, index) }
        ) { index, habit ->
            HabitCard(
                title = habit.name,
                daysOfWeek = habit.daysOfWeek,
                time = habit.time,
                taskCount = habit.tasks.size,
                preparationStep = habit.preparationStep,
                trigger = habit.trigger,
                color = habit.color,
                onHeaderClick = { onHabitCardClick(habit.id) },
                testTagState = testTagState.index(index)
            )
        }
    }
}

@Composable
private fun NoHabitsPlaceholder(
    testTagState: TestTagState,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(HabitTrackerTokens.primaryContainer),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_habits_24dp),
                    contentDescription = null,
                    tint = HabitTrackerTokens.onPrimaryContainer,
                    modifier = Modifier.size(40.dp),
                )
            }

            Text(
                text = stringResource(R.string.habits_empty_title),
                style = HabitTrackerTypography.subtitle1,
                color = HabitTrackerTokens.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("${testTagState.origin}EmptyTitle"),
            )

            Text(
                text = stringResource(R.string.habits_empty_description),
                style = HabitTrackerTypography.bodySmall,
                color = HabitTrackerTokens.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("${testTagState.origin}EmptyDescription"),
            )
        }
    }
}

//region --- Preview ---
private data class HabitsListScreenPreviewData(
    val uiState: HabitsListUIState = HabitsListUIState.Success(habits = listOf(Mocks.habitUIData_1)),
)

private class HabitsListScreenPreviewParameterProvider : PreviewParameterProvider<HabitsListScreenPreviewData> {
    override val values = sequenceOf(
        HabitsListScreenPreviewData(),
        HabitsListScreenPreviewData(uiState = HabitsListUIState.NoHabits),
    )
}

@Preview
@Composable
private fun HabitsListScreenPreview(@PreviewParameter(HabitsListScreenPreviewParameterProvider::class) previewData: HabitsListScreenPreviewData) {
    HabitsListScreen(
        uiState = previewData.uiState,
        onAddHabitClick = {},
        onHabitClick = {},
        onRefresh = {}
    )
}
@Preview
@Composable
private fun AddHabitButtonPreview() {
    HabitTrackerTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .background(HabitTrackerTokens.surface)
                .padding(16.dp),
        ) {
            AddHabitButton(showText = true, onClick = {}, testTagState = TestTagState("AddHabitButtonPreview"))
            AddHabitButton(showText = false, onClick = {}, testTagState = TestTagState("AddHabitButtonPreview"))
        }
    }
}

@Preview
@Composable
private fun HabitsListItemsPreview() {
    HabitTrackerTheme {
        Box(modifier = Modifier.background(HabitTrackerTokens.surface)) {
            HabitsList(
                habits = listOf(Mocks.habitUIData_1, Mocks.habitUIData_purple, Mocks.habitUIData_green),
                onHabitCardClick = {},
                testTagState = TestTagState("HabitsListItemsPreview"),
            )
        }
    }
}

@Preview
@Composable
private fun NoHabitsPlaceholderPreview() {
    HabitTrackerTheme {
        Box(modifier = Modifier.background(HabitTrackerTokens.surface)) {
            NoHabitsPlaceholder(testTagState = TestTagState("NoHabitsPlaceholderPreview"))
        }
    }
}

@Preview
@Composable
private fun HabitsListContentPreview() {
    HabitTrackerTheme {
        Box(modifier = Modifier.background(HabitTrackerTokens.surface)) {
            Content(
                uiState = HabitsListUIState.Success(habits = listOf(Mocks.habitUIData_1)),
                onHabitCardClick = {},
                testTagState = TestTagState("HabitsListContentPreview"),
            )
        }
    }
}
//endregion
