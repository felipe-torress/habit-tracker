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
| `habits` | A habit: name and color | |
| `habit_tasks` | A task of a habit: days, time, weekly counts | Its habit |
| `goals` | A goal with a reward. No screen uses it yet | Its habit |
| `goals_habit_tasks` | Link between a goal and a task | Either one |

- IDs are random UUID strings.
- Dates, times, lists of days and colors are saved as text, by the converters
  in `database/util`.
- Reads return a `Flow`, so screens update by themselves. Writes are `suspend`.
- While a habit is being created, its tasks live only in memory, in
  `TemporaryHabitRepository`. They are lost if Android closes the app.

## Navigation

- One activity. Each tab is a nested graph, in `navigation/tabs`.
- Routes are `@Serializable` types, declared in the `navigation` folder of
  each screen.
- A route argument that is not a basic type needs an entry in `CustomNavType`.
- The app is locked to portrait.

## Known problems

Found in the code. Check them before building on top, and do not copy them.
Fixing one is part of a spec or a bugfix, not a side change. The pull request
that fixes a problem also removes its line here.

| Problem | Where | What it causes |
|---|---|---|
| A task added to a saved habit gets the habit's ID as its own ID | `LocalHabitTasksRepository.createHabitTask` | Adding a second task this way replaces the first |
| Saving a habit uses `REPLACE`, which deletes the row and everything linked to it. The tasks and goals are then written back, outside a transaction | `HabitDao.insertHabit`, `LocalHabitsRepository.upsertHabit` | Renaming can lose tasks if the app closes in the middle. A new table linked to `habits` with cascade would be erased by a rename |
| The database structure is not exported (`exportSchema = false`) and no migration exists | `HabitTrackerDatabase` | Migrations cannot be tested. Changing the structure without one crashes the app for whoever updates |
| The clock is read in several places | `:data` repositories, `TimePickerDialog` | Tests cannot control the date |
| Days of the week are always written in Portuguese | `DateUtils` | English would show Portuguese days |
| Screen events are read as state | `…Route` functions | The same event sent twice in a row, without leaving the screen, is ignored the second time |
| Logs are turned on in every build | `HabitTrackerApplication` | Task names can reach the log of a published app |
| Home greets a fixed name | `HomeScreen` | Everyone sees the same name |
| The text styles still use Satoshi, and the font of Todia is Plus Jakarta Sans | `Type.kt`, `res/font` | Texts take a different width than in Figma, so lines can break in other places |
