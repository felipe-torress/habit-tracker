# Plan · 03 Create a habit

## What I understood

A habit becomes one action with its own days and time, created in two short steps. Tasks become
optional and follow the days of the habit. The same form edits a habit. Habits already saved are
converted. The whole app also gets the new font, a dark theme, and English and Portuguese.

## Solution

### Overview

The database gets the new fields of a habit first, with a conversion of what is saved. Then the
theme, the texts and the shared components are prepared, and each screen is rebuilt on top of them.

```mermaid
flowchart LR
  List["Habits"] --> Form["Form, two steps"]
  List --> Details["Habit details"]
  Details -->|"pencil"| Form
  Form <--> Task["Task"]
  Details <--> Task
  Form -->|"saves habit and tasks together"| HR["HabitsRepository"]
  Task -->|"from the details only"| TR["HabitTasksRepository"]
  HR --> DB[("Room, version 2")]
  TR --> DB
```

### The database, from version 1 to 2

| Table | Change |
| --- | --- |
| `habits` | Gets `days_of_week` and `time`, both required, and `daily_goal`, `preparation_step`, `trigger_moment` and `two_minute_version`, which can be empty (`null`) |
| `habit_tasks` | Loses `days_of_week`, `current_weekly_completions` and `required_weekly_completions` |
| `goals`, `goals_habit_tasks` | No change, and their rows stay |

- `trigger` alone is a reserved word of SQLite, so the column has another name.
- Before anything changes, the structure of version 1 is exported (`exportSchema = true`) and saved
  in `data/schemas`. Without it the migration cannot be tested.
- The migration is written by hand. For each table: create the new one, copy the rows, delete the
  old one, rename. Android 11, the oldest supported, cannot delete a column directly.
- The days of a habit are the days of all its tasks together, from Monday to Sunday, or all seven
  when it has none. Its time is the earliest one of its tasks, or 08:00. That value exists only
  inside the migration.
- A task keeps its ID, even one equal to the ID of its habit (L-02). It causes no problem, because
  new tasks get their own.
- This was tried in a temporary SQLite database with the same tables: the habits, the tasks and the
  link between a goal and a task were all kept. Room turns on the links between tables only after
  the migration, so deleting the old table does not delete what is linked to it. This was read in
  the code that Room generates here.

### Saving a habit

`HabitsRepository.saveHabit(habit)` does everything in one transaction: updates or inserts the
habit, deletes the tasks that are no longer in it, and updates or inserts the others. It uses
`@Upsert`, and nothing uses `REPLACE` any more. If something fails, what was saved before stays.
An edit starts from the saved habit and changes only the fields of the form, so the creation date and
the goals stay.

The branch `claude/upbeat-jemison-5ccf6d` has part of this, not committed. Its idea and its tests
are written again here, for the new structure. That worktree is not changed.

A `Clock` comes from Hilt, so the repositories no longer call `now()`.

### The form

One route, `HabitForm(habitId: String?)`, holds the two steps, and one `HabitFormViewModel`
keeps everything in a `HabitFormDraft`.

- The draft is saved in the `SavedStateHandle` at each change, so it survives a theme change and the
  system closing the app. It has the step, the fields, the open "Write your own" field with its text,
  and the tasks.
- The ID of a new habit is created with the draft. A first tap also blocks the next ones at once. So
  two taps, or a save repeated after the app was closed, reach the same row.
- `TemporaryHabitRepository`, which kept the tasks only in memory, is deleted.
- To know if something changed (C-9), the draft is compared with the one the form opened with.
- For each question the draft keeps the selected answer and the answer the person wrote. The options
  shown are the suggestions, plus those two when they are not among them. That is how an answer
  stays when the name changes, and how a saved one in the other language still appears.
- The limit counts characters as the person sees them, so an emoji is never cut in half.

### The task screen

It only asks for a name and a time. Opened from the details, it saves through
`HabitTasksRepository`. Opened from the form, it takes the view model of the form, from the navigation
entry that is behind it, and puts the task in the draft. What is typed is in a `SavedStateHandle`,
and the task is loaded only once. Today it is loaded again when the screen is recreated, which would
erase what was typed.

### Theme

Code keeps writing `HabitTrackerTokens.surface`. Each token now reads the values of the current
theme, as `MaterialTheme.colorScheme` does, so screens do not change because of it:

```kotlin
object HabitTrackerTokens {
    val surface: Color
        @Composable @ReadOnlyComposable get() = LocalHabitTrackerColors.current.surface
}
```

- The values come from the variables of Figma, read on 2026-12-29. The light ones are already in the
  app, except those in "Colors" of the spec. The dark ones:

  | Token | Dark | Token | Dark |
  | --- | --- | --- | --- |
  | `primary` | `#00A58D` | `onPrimary` | `#FFFFFF` |
  | `primaryContainer` | `#00574B` | `onPrimaryContainer` | `#A3EEDF` |
  | `surface` | `#111315` | `onSurface` | `#E6E8EB` |
  | `surfaceContainerLowest` | `#0C0E10` | `onSurfaceVariant` | `#B4BAC2` |
  | `surfaceContainerLow` | `#1A1D20` | `outline` | `#8C929A` |
  | `surfaceContainer` | `#1E2225` | `outlineVariant` | `#42474E` |
  | `surfaceContainerHigh` | `#282C30` | `action` | `#F1F3F5` |
  | `surfaceContainerHighest` | `#33383D` | `onAction` | `#1E1E1E` |

  | Habit, in dark | `accent` | `container` | `surface` | `onContainer` |
  | --- | --- | --- | --- | --- |
  | Green | `#00A58D` | `#00574B` | `#0B2A25` | `#8FE8D5` |
  | Blue | `#3D9EFF` | `#0B4F8A` | `#0E2438` | `#B3DDFF` |
  | Purple | `#CF3AD9` | `#6A0070` | `#2E0F31` | `#F4BDF8` |

  The errors and the disabled button are in the spec. `primarySurface` has no variable in Figma: its
  uses move to the token that each approved frame shows. `containerStrong` leaves with the old header
  of the details.
- The opening screen follows the phone through `values-night`. The name of the studio on it is almost
  black today, so it takes a color with a dark value.
- `enableEdgeToEdge` already chooses the icons of the status bar from the theme. The code that forces
  dark icons, and the color kept in `MainActivityViewModel`, are deleted. Only the details change the
  icons: white while the gradient is behind them, and the ones of the theme after it scrolls away.

### Languages

- The Portuguese texts move to `values-pt`, and `values` gets the English ones.
- A text that is not shown, `app_language` (`en` or `pt`), says which language the app ended up in. The
  days of the week use it, so a phone in Spanish shows English days, and not Spanish ones.
- The build keeps only English and Portuguese from the libraries. If not, the time picker would speak
  Spanish on that phone.
- The words that choose the group of suggestions are in a resource with both languages, which is not
  translated. No Portuguese goes in Kotlin. When a name matches two groups, the first one in the table
  of the spec wins.

### Navigation and events

- The bar of tabs shows only on the four main screens. The approved frames of the form, the task and
  the details do not have it. Today it is on every screen.
- The rebuilt screens receive events from a queue (`Channel`), and not as state. An event is never
  ignored for being equal to the last one, nor lost while the app is in the background.

## Technical decisions

### D-1 · Where an unfinished form is kept

- **Decision:** in the state that Android saves for the screen (`SavedStateHandle`).
- **Other option:** a table of drafts in the database.
- **Why:** the first one meets C-10 and C-26, and disappears by itself when the form closes. The table
  would need cleaning, and would show an old draft that nobody asked for.
- **ADR:** no. It only affects the form

### D-2 · What happens to the days and weekly counts of tasks

- **Decision:** the three columns are deleted, after the days are copied to the habit.
- **Other option:** keep them, with no use.
- **Why:** the days would have to be kept equal to the ones of the habit in every save. The count done
  is always zero, as no code changes it, and the other is only the number of days. The spec that
  records what was done needs one row for each day, not a count.
- **ADR:** yes, 03-0001. It cannot be undone, and other specs build on this structure

### D-3 · How the colors change with the theme

- **Decision:** the tokens keep their names, and read the values of the current theme.
- **Other option:** use only the color scheme of Material.
- **Why:** Material has no place for the colors of a habit or of the main button, and every screen
  would have to change.
- **ADR:** yes, 03-0002. Every screen depends on it

### D-4 · How the font reaches the app

- **Decision:** one file inside the app, 176 KB, with every weight.
- **Other option:** download it on the phone, through Google Play services.
- **Why:** it works with no internet and on any phone, with no outside service (C-18).
- **ADR:** no. Changing it later touches one file

## Affected parts

| Part | Change |
| --- | --- |
| Database | Version 2, with the first migration, and `data/schemas` |
| `data/…/repositories`, `dao`, `mappers`, `model` | Saving in one transaction, new fields. `TemporaryHabitRepository` is deleted |
| `app/…/ui/theme`, `res/font` | Light and dark, Plus Jakarta Sans. Satoshi and Fira Mono are deleted |
| `app/…/ui/composables` | Buttons, fields, pickers, dialogs, rows, options |
| `app/…/ui/screens/habits` | New `form`, and task, list and details rebuilt. `add/habit` is deleted |
| `app/…/navigation`, `HabitTrackerApp.kt`, `MainActivity.kt` | Bar of tabs, status bar, new route |
| `res/values*` | English, Portuguese and night |
| `AndroidManifest.xml` | The keyboard resizes the screen |
| `.maestro/` | The first flows |
| `memory-bank/` | At the end: `architecture.md`, `code-patterns.md`, `design.md`, `product.md`, the two ADRs |

**Known problems of `architecture.md`:** this spec fixes the ID of a new task, `REPLACE`, the export
of the structure, the clock in what it touches, the days in Portuguese, the repeated events and the
font. It is not affected by the fixed name in Home. Logs stay on in every build, but no longer
receive anything typed.

**Deletes or converts data:** yes. Saved habits get days and a time, and tasks lose their own days, so
tasks with different days now happen on all the days of the habit, as the spec says. The weekly
counts, always zero, are deleted. It runs in one transaction: if it fails, nothing changes.

**New library, permission or outside service:** no new permission or service, and nothing new inside
the app except the font, Plus Jakarta Sans, with an open license (OFL). It is downloaded once, during
T-2, from the `google/fonts` repository on GitHub: `PlusJakartaSans[wght].ttf`, 176 KB, and its
license. For tests only: `kotlinx-coroutines-test` 1.7.3, the version of coroutines already in use,
and `room-testing`, already in the project, now also on the emulator.

## Risks

| Risk | What we do |
| --- | --- |
| The conversion loses habits or tasks | It is T-1, tested with data from version 1, including links and strange cases |
| Version 1 is exported after the change, and the test proves nothing | T-1 exports it before touching any table, and the test starts from that file |
| The change is big for one pull request | Each task is one commit, and can be reviewed alone. See the note below |
| The new font has another height, and texts are cut | T-2 checks each style, and every screen is recorded at 100% and 200% |
| The white icons of the status bar disappear over the light screen | The details change them as the content scrolls, and images are taken before and after scrolling |
| A phone in Spanish with Portuguese as its second language shows Portuguese | That is how Android chooses. Only a phone with neither language always shows English. To be confirmed in the approval |
| Two tests need the real phone setting (theme, closing the app) | They run in an emulator started only for them |

**Size:** the font, the dark theme and the languages (T-2 and T-3) could be a spec of their own. The
requester chose to have them here, in L-11, L-13 and Q-17, so the plan keeps them.

## Tasks

```mermaid
flowchart LR
  T1["T-1 · Habits have their own days and time, and saved ones are converted"]
  T2["T-2 · The app has the new font and a dark theme"]
  T3["T-3 · The app is in English and Portuguese"]
  T4["T-4 · The shared components follow the new design"]
  T5["T-5 · Suggestions follow the name"]
  T6["T-6 · A task asks only for a name and a time"]
  T7["T-7 · A habit is created in two steps"]
  T8["T-8 · Habits shows the new cards"]
  T9["T-9 · The details show the plan of the habit"]
  T10["T-10 · The pencil edits the habit in the same form"]
  T11["T-11 · Nothing of the old screens is left"]
  T1 --> T2
  T2 --> T3
  T3 --> T4
  T3 --> T5
  T4 --> T6
  T5 --> T7
  T6 --> T7
  T7 --> T8
  T8 --> T9
  T9 --> T10
  T10 --> T11
```

### T-1 · Habits have their own days and time, and saved ones are converted

- **Does:** the export of version 1, version 2 with its migration, saving in one transaction, IDs of
  new tasks and the clock. The current screens get only what they need to keep working: the task form
  loses its days, and the cards read the days of the habit.
- **Size:** large. Changes the database and converts saved data
- **Criteria:** C-3, C-11, C-12, C-13, C-20, C-21, C-22, C-23
- **Depends on:** nothing
- **Touches:** `data`, `gradle/libs.versions.toml`,
  `app/src/main/java/com/example/habittracker/ui/screens/habits`,
  `app/src/main/java/com/example/habittracker/ui/composables/cards`,
  `app/src/main/java/com/example/habittracker/ui/utils`

### T-2 · The app has the new font and a dark theme

- **Does:** the tokens for both themes, the font, the opening screen and the icons of the status bar.
- **Size:** large. Every screen uses the theme
- **Criteria:** C-18, C-25, C-27
- **Depends on:** T-1
- **Touches:** `app/src/main/java/com/example/habittracker/ui`,
  `app/src/main/java/com/example/habittracker/MainActivity.kt`,
  `app/src/main/java/com/example/habittracker/MainActivityViewModel.kt`,
  `app/src/main/res/font`, `app/src/main/res/drawable`, `app/src/main/res/values`,
  `app/src/main/res/values-night`, `app/build.gradle.kts`

### T-3 · The app is in English and Portuguese

- **Does:** every text of "App texts" in both languages, the name Todia, the days of the week, and the
  label "Every day", "Weekdays", "Weekends" or the list. The old texts stay until T-11.
- **Size:** large. Changes the texts of every screen, and how the app is built
- **Criteria:** C-29, C-30
- **Depends on:** T-2
- **Touches:** `app/src/main/res/values`, `app/src/main/res/values-pt`, `app/build.gradle.kts`,
  `app/src/main/java/com/example/habittracker/ui/utils/datetime`

### T-4 · The shared components follow the new design

- **Does:** buttons, "Add task", text field with counter and message, options, colors, days, time
  field and picker, rows with an icon, the message of a failed save, dialogs, icons from Figma, the
  events and the bar of tabs only on main screens.
- **Size:** large. Shared components and navigation, used on every screen
- **Criteria:** C-16, C-17, C-27
- **Depends on:** T-3
- **Touches:** `app/src/main/java/com/example/habittracker/ui/composables`,
  `app/src/main/java/com/example/habittracker/ui/utils/compose`,
  `app/src/main/java/com/example/habittracker/ui/HabitTrackerApp.kt`,
  `app/src/main/java/com/example/habittracker/ui/AppState.kt`,
  `app/src/main/res/drawable`, `app/src/main/AndroidManifest.xml`

### T-5 · Suggestions follow the name

- **Does:** the rule that chooses the group from the name, with the words in both languages.
- **Size:** small. One rule, in one place
- **Criteria:** C-5
- **Depends on:** T-3
- **Touches:** `app/src/main/java/com/example/habittracker/ui/screens/habits/form/suggestions`,
  `app/src/main/res/values/suggestion_words.xml`

### T-6 · A task asks only for a name and a time

- **Does:** the task screen from the details: adding, editing and deleting, and what appears when it
  fails.
- **Size:** large. The whole screen is rewritten
- **Criteria:** C-21, C-23, C-28
- **Depends on:** T-4
- **Touches:** `app/src/main/java/com/example/habittracker/ui/screens/habits/add/task`,
  `app/src/main/java/com/example/habittracker/ui/screens/habits/model`,
  `app/src/main/java/com/example/habittracker/navigation`,
  `.maestro/03-tasks-from-details.yaml`

### T-7 · A habit is created in two steps

- **Does:** the form, with "Your plan", tasks, discarding, saving, a failed save, and what survives the
  app being closed. The old screen and `TemporaryHabitRepository` are deleted.
- **Size:** large. A whole new screen, with two steps
- **Criteria:** C-1, C-2, C-3, C-4, C-6, C-7, C-8, C-9, C-10, C-11, C-19, C-20, C-24, C-26
- **Depends on:** T-5, T-6
- **Touches:** `app/src/main/java/com/example/habittracker/ui/screens/habits`,
  `app/src/main/java/com/example/habittracker/navigation`,
  `data/src/main/java/com/example/data/repositories`, `data/src/main/java/com/example/data/di`,
  `.maestro/03-create-habit.yaml`, `.maestro/03-everything-is-saved.yaml`,
  `.maestro/03-discard.yaml`, `.maestro/03-closed-by-the-system.yaml`

### T-8 · Habits shows the new cards

- **Does:** the cards, the invitation when there are no habits, and the add button in the corner.
- **Size:** large. The whole screen is rewritten
- **Criteria:** C-1, C-14
- **Depends on:** T-7
- **Touches:** `app/src/main/java/com/example/habittracker/ui/screens/habits/list`,
  `app/src/main/java/com/example/habittracker/ui/composables/cards`

### T-9 · The details show the plan of the habit

- **Does:** the gradient of the three colors, the answers filled in, the tasks and deleting, with what
  appears when it fails. The pencil still opens the old dialog.
- **Size:** large. The whole screen is rewritten
- **Criteria:** C-15, C-31
- **Depends on:** T-8
- **Touches:** `app/src/main/java/com/example/habittracker/ui/screens/habits/details`,
  `app/src/main/java/com/example/habittracker/ui/composables/topbar`,
  `.maestro/03-delete-habit.yaml`

### T-10 · The pencil edits the habit in the same form

- **Does:** the form filled in, saving over the same habit, long names already saved, and going back to
  the details. The dialog that renamed is deleted.
- **Size:** small. The screens exist, and only how the form opens and saves changes
- **Criteria:** C-3, C-9, C-12, C-22
- **Depends on:** T-9
- **Touches:** `app/src/main/java/com/example/habittracker/ui/screens/habits`,
  `app/src/main/java/com/example/habittracker/ui/composables/dialogs`,
  `.maestro/03-edit-habit.yaml`

### T-11 · Nothing of the old screens is left

- **Does:** deletes the texts of "No longer used" and the components that nothing calls, and adds the
  flow that opens and records every screen and dialog.
- **Size:** small. Only deletes what is not used, and adds a test
- **Criteria:** C-16, C-18, C-25, C-27, C-30
- **Depends on:** T-10
- **Touches:** `app/src/main/res`, `app/src/main/java/com/example/habittracker/ui`,
  `.maestro/03-every-screen.yaml`

## How each criterion is tested

Unit tests run without a phone. Database, UI and Maestro need the emulator, and run after T-11.

| Criterion | Test | What it proves |
| --- | --- | --- |
| C-1 | Unit, Maestro | With only a name and a time, the habit is saved with seven days. The card says "Every day · 07:00" |
| C-2 | Unit | The four rows of the table, one by one |
| C-3 | Database, Maestro | Every field is read back equal. The app is closed and opened, and both steps show each value |
| C-4 | Unit | Tapping the only selected day changes nothing. With two selected, it does |
| C-5 | Unit | The three rows of the table, each word of both languages, accents, and "bread" not matching "read" |
| C-6 | Unit, UI | The written answer is the selected one, and "Your plan" shows it |
| C-7 | Unit, UI | A second tap clears the trigger, and "Your plan" is not on the screen |
| C-8 | Unit, Maestro | After going back and "Continue", the answers and the task are the same |
| C-9 | Unit, Maestro | With a change, it asks. With none, it leaves. "Keep editing" keeps everything. Also in an edit |
| C-10 | Unit, Maestro | A new view model with the saved state has the same form. On the emulator, the app goes to the background and is ended with `killApp` |
| C-11 | Unit, Database | Two taps before the first save ends call it once. The same new habit saved twice is one row |
| C-12 | Unit, Database, Maestro | Only the days change: name, color, time, trigger and creation date are the same, in one row |
| C-13 | Database | Starts from version 1 with the two rows of the table. Checks color, days, time, and each task with its time |
| C-14 | UI | The three rows of the table, on the card |
| C-15 | Unit, Maestro | Nothing is deleted before confirming. After it, the habit is not in Habits |
| C-16 | UI, images and human review | At 200%, with 40 characters, no text is cut in Habits and in both steps. Images with the keyboard open |
| C-17 | UI | Each color, day and option has its full name and says if it is selected |
| C-18 | Unit, images and human review | Every text style uses the new font. Images of each screen and dialog |
| C-19 | Unit, UI | The save fails: the message appears, the draft is the same, and "Try again" saves |
| C-20 | Database, Maestro | The habit and its task are saved together, and the details show "Walk" at 07:00 |
| C-21 | Database, Maestro | Two tasks added one after the other are both read back |
| C-22 | Database, Maestro | After the name changes, both tasks are there, with the same IDs |
| C-23 | Database, Maestro | The task goes to 18:00, and the habit is still at 07:00 |
| C-24 | Maestro | Set for 08:00 with no tasks, closed and opened, the card says "Every day · 08:00" |
| C-25 | UI, images | With the phone in each theme, the colors of the opening screen and of the app are the ones of that theme |
| C-26 | UI | The real theme of the phone changes with the form filled in. The colors change, and the fields do not |
| C-27 | Unit, images and human review | Each pair of text and background in dark reaches 4.5:1, or 3:1 when large or an icon. Except the two accepted in L-18 and L-26 |
| C-28 | UI, Maestro | The screen has a name and a time, and no days |
| C-29 | UI | The texts of the installed app for a phone in English, Portuguese and Spanish, the time picker included |
| C-30 | Unit, Maestro | Both files have the same texts, and the English one is equal to the spec. The days follow the app on a phone in another language. The flow in English finds no text in Portuguese |
| C-31 | UI | The preparation step and the trigger appear, and "2-minute version" does not |
| States: could not save or delete, outside the form | Unit | Adding, changing and deleting a task, and deleting a habit: the dialog appears, and the screen stays |
| States: name over the limit | Unit | Typing stops at 40. A saved longer name is kept until it is edited, and then "Continue" waits |
| Details: nothing typed reaches a log | Unit | A save that works and one that fails write no name, goal or answer |
| Extra: strange data in the conversion | Database | A habit with no tasks gets every day at 08:00. A task with the ID of its habit, and a goal linked to a task, are kept |
| Extra: a save fails in the middle | Database | The habit and the tasks saved before are all there |
| Extra: goals survive an edit | Database | Editing a habit keeps its goals and their links to tasks |
