# Examples of small and large tasks

The size decides when the app is built and the tests run. Every task passes the
linter, no matter its size.

| Size | After the task | After the last task |
|---|---|---|
| Large | Build and unit tests | Build, unit tests and emulator tests |
| Small | Only the linter | Build, unit tests and emulator tests |

A task is large when at least one of these is true:

- It changes the database, or converts data that already exists.
- It adds or updates a library, or changes how the app is built.
- It creates a whole screen, or rewrites one.
- It changes something that many parts use, such as navigation, the theme or a
  shared component.

Everything else is small. In doubt, it is small: the check after the last task
still covers it. The number of files or lines does not decide.

These cases are illustrations, not facts about the app.

## Large

<example size="large">
### T-1 · Habits done are saved by day

- **Size:** large. New table and migration, and the other tasks read from it.
</example>

<example size="large">
### T-2 · Home shows what is left today

- **Size:** large. The whole screen is rewritten, with its states and view model.
</example>

<example size="large">
### T-1 · The app can play animations

- **Size:** large. Adds a library, which can break the build.
</example>

<example size="large" why="One line changed, but every screen uses it">
### T-1 · Buttons follow the new shape

- **Size:** large. Changes the shared button, used on every screen.
</example>

## Small

<example size="small">
### T-3 · The streak ignores days off

- **Size:** small. One rule, in one function.
</example>

<example size="small">
### T-4 · The empty list explains what to do

- **Size:** small. New texts on a screen that already exists.
</example>

<example size="small">
### T-5 · Habits done go to the end of the list

- **Size:** small. Only the order of one list changes.
</example>

<example size="small" why="Five files changed, but each one only gets a new text">
### T-6 · Error messages say how to try again

- **Size:** small. Only texts change, in five files.
</example>

## Wrong

<example type="bad" why="Many files is not a reason. Nothing here can break the other tasks">
- **Size:** large. Changes five files.
</example>

<example type="bad" why="Changing saved data is always large, even with little code">
- **Size:** small. Only adds a column.
</example>

<example type="bad" why="No reason, so the requester cannot disagree">
- **Size:** large.
</example>
