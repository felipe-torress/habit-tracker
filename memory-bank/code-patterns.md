# Code patterns

How to write code here. `HabitsListScreen.kt` and `HabitsListViewModel.kt` are
the best full example.

## A screen

One folder per screen in `ui/screens`, with these parts:

| File | Role |
|---|---|
| `XScreen.kt` | `XRoute` gets the view model, collects state and handles events. `XScreen` only receives data and callbacks, so previews and tests can use it |
| `XViewModel.kt` | State and callbacks |
| `XUIState.kt` | `sealed interface`: `Loading`, `Success`, and one for each other case the screen shows |
| `navigation/XNavigation.kt` | The route type and the `NavGraphBuilder.xScreen()` function |
| `composables/`, `sections/` | Parts used only by this screen |

Something used by two screens moves to `ui/composables`. Look there before
creating a component.

## State

```kotlin
val uiState: StateFlow<HabitsListUIState> = habitsRepository.getAllHabits()
    .map { habits -> /* to UI state */ }
    .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = HabitsListUIState.Loading,
    )
```

- Private `MutableStateFlow` with an underscore, public `StateFlow`.
- Screens collect with `collectAsStateWithLifecycle()`.
- Navigation leaves the view model as an event, through `UiEvents`, and the route reads it with
  `ObserveEvents`. It is a queue: an event equal to the last one is not ignored, and none is lost in
  the background. The view model never sees the `NavController`.
- What the person types and has not saved goes in the `SavedStateHandle`.
- Screens receive UI data classes, not models from `:data`.

## Look

- Colors come from `HabitTrackerTokens`, or from `ColorUI.tokens` when they
  depend on the habit. `HabitTrackerColors` is the raw palette: only the theme
  reads it. No color values in screens.
- Text styles come from `HabitTrackerTypography`.
- A composable takes `modifier: Modifier = Modifier` and applies it to its
  outer element.

## Texts

- No text a person reads is written in Kotlin, including the descriptions for
  TalkBack.
- Names follow `<screen>_<what it is>`, such as `home_habits_left`. Quantities
  use `<plurals>`.
- A comment above each text says where it appears and how much space it has.
  Translation depends on it.
- English goes in `values/strings.xml` and Portuguese in
  `values-pt/strings.xml`, both in the same change.
- Words come from [glossary.md](glossary.md).

## Data

- Never change the database structure without raising its version, writing a
  migration and testing it with data from the version before.
- Several writes that belong together go in one transaction.
- Use `@Upsert`, or `@Insert` plus `@Update`. `REPLACE` erases linked rows.
- Do not add new calls to `now()` inside the logic. Receive the date or a
  `Clock`.

## Tests

| Kind | Folder | For |
|---|---|---|
| Unit, JUnit 4 | `src/test` | Rules, mappers, view models |
| Database | `src/androidTest` in `:data` | Queries, migrations |
| UI | `src/androidTest` in `:app` | A component or a screen: accessibility, large font, texts |
| Maestro | `.maestro/` | Full paths on the emulator |

- A plan that needs a new test library says so. Check
  `gradle/libs.versions.toml` before assuming one is there.
- A test's name says the behavior. The criterion's code, such as C-3, goes in a
  comment, to link the test to the spec.
- Anything a Maestro flow touches needs a `testTag`. Tags reach Maestro as
  resource IDs, and are built with `TestTagState`:
  `"${testTagState.origin}EditButton"`.

## Style

- ktlint decides the format: 4 spaces, up to 125 columns. It skips files that
  end in `Screen.kt`, so follow the same style there by hand.
- Previews sit at the end of the file, private, inside
  `//region --- Preview ---`, with data from `Mocks`.
- Logs use Timber, and never include something the person typed.
