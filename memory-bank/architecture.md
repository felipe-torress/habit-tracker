# Architecture

How the app is today. Big decisions are explained in `decisions/`.

## Modules

```mermaid
flowchart LR
  subgraph app[":app"]
    Screen --> ViewModel
  end
  subgraph data[":data"]
    Repository --> DAO --> Room[(Room)]
  end
  ViewModel --> Repository
```

| Module | Holds | Must not |
|---|---|---|
| `:app` (`com.example.habittracker`) | Screens, view models, navigation, theme | Use a DAO or an entity. Only repositories and the classes in `com.example.data.model` |
| `:data` (`com.example.data`) | Room database, repositories, mappers, models | Depend on `:app` or on Compose |

There is no domain module and no use cases. View models call repositories.

Hilt connects everything. Repositories are interfaces, bound to their `Local…`
version in `RepositoriesModule`. Versions are in `gradle/libs.versions.toml`.

## Data

A row travels as entity → model → UI data: `HabitEntity` → `Habit` →
`HabitUIData`. Mappers are extension functions, such as `asHabit()` and
`toHabitUIData()`.

| Table | One row for | Deleted with |
|---|---|---|
| `habits` | A habit: name, color, days and time, and the optional daily goal, preparation step, trigger and 2-minute version | |
| `habit_tasks` | A task of a habit: name and time. It happens on the days of its habit | Its habit |
| `goals` | A goal with a reward. No screen uses it yet | Its habit |
| `goals_habit_tasks` | Link between a goal and a task | Either one |

- IDs are random UUID strings.
- Dates, times, lists of days and colors are saved as text, by the converters
  in `database/util`.
- Reads return a `Flow`, so screens update by themselves. Writes are `suspend`.
- The database is at version 2. The structure of each version is in `data/schemas`, and the
  migrations are in `database/migrations`. See
  [03-0001](decisions/03-0001-days-belong-to-the-habit.md).
- A habit and its tasks are saved together, in one transaction, by
  `HabitsRepository.saveHabit`.
- The date and time come from a `Clock` that Hilt provides.
- An unfinished form lives in the `SavedStateHandle` of `HabitFormViewModel`, with its tasks. It
  survives the system closing the app, and disappears when the form closes.

## Navigation

- One activity. Each tab is a nested graph, in `navigation/tabs`.
- Routes are `@Serializable` types, declared in the `navigation` folder of
  each screen.
- A route argument that is not a basic type needs an entry in `CustomNavType`.
- `HabitForm(habitId)` creates a habit, or edits it when there is an ID. The task screen opened from
  the form uses the view model of the form, and saves nothing by itself.
- The bar of tabs shows only on the four main screens.
- `NavigationGuard.kt` keeps a quick second tap from opening or closing a screen twice.
- The app is locked to portrait.

## Known problems

Found in the code. Check them before building on top, and do not copy them.
Fixing one is part of a spec or a bugfix, not a side change. The pull request
that fixes a problem also removes its line here.

| Problem | Where | What it causes |
|---|---|---|
| The clock is read directly when the time picker opens with no time | `TimePickerDialog` | Tests cannot control the time it starts with |
| Logs are turned on in every build. Nothing the person types is logged | `HabitTrackerApplication` | A new log could reach a published app |
| Leaving the task screen while a task of a saved habit is being saved can cancel the save | `TaskEntryViewModel` | The task can be lost, with no message |
| Errors when reading the database are not caught | View models of the list and of the details | The app can close |
| Home greets a fixed name | `HomeScreen` | Everyone sees the same name |
