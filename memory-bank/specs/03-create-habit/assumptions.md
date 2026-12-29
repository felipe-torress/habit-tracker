# Assumptions · 03 Create a habit

Small doubts settled without asking, for the requester to confirm in the pull
request. Doubts with a high impact are not here: they stop the work.

## S-1 · Until the new form exists, a new habit gets every day and its earliest task time

- **Status:** waiting
- **When:** 2026-12-29T00:41:36-03:00
- **Question:** a habit now needs days and a time, and the screen that creates one until T-8 asks for
  neither, and its tasks no longer have days. What is saved?
- **Why this answer:** every day is what the new form starts with, and the earliest task is the rule
  of the conversion. That screen always has at least one task. It is deleted in T-8, so no published
  version does this.
- **Other option:** add days and a time to the old screen, which is work to be thrown away.
- **Affects:** T-1, `TemporaryHabitRepository.saveTemporaryHabit`
- **To undo:** nothing after T-8. A habit created before that, in a test build, keeps those values
  until edited
- **Answer:** none yet

## S-2 · The old cards and details keep the weekly indicator, at zero of the days of the habit

- **Status:** waiting
- **When:** 2026-12-29T00:41:36-03:00
- **Question:** the weekly counts of a task were deleted. What do the current screens show?
- **Why this answer:** they look as before: the count was always zero, and the goal was the number of
  days. T-7 and T-9 rebuild both screens without it, as Q-5 says.
- **Other option:** remove the indicator now.
- **Affects:** T-1, `HabitCard` and the task card of the details
- **To undo:** delete the indicator from both cards
- **Answer:** none yet

## S-3 · Colors not in Figma for dark take the nearest value that the spec already uses

- **Status:** waiting
- **When:** 2026-12-29T00:52:00-03:00
- **Question:** three dark colors have no value in Figma: `primarySurface`, and `containerStrong` of each
  habit. Which values does the app use in dark?
- **Why this answer:** `primarySurface` is the light green surface of a habit, which is the same role in
  light, so the dark green surface `#0B2A25` is used. `containerStrong` leaves with the old header of the
  details in T-9, so its dark value is the dark `container` of each habit until then.
- **Other option:** ask Figma for the values, and change the two tables of the palette.
- **Affects:** T-2, `HabitTrackerTokens.kt`, and the screens that use `primarySurface` until T-4 and T-7
- **To undo:** change the values in `darkHabitTrackerPalette`
- **Answer:** none yet

## S-4 · The Black weight of the old font is Plus Jakarta Sans 800, and the `onAccent` of dark is white

- **Status:** waiting
- **When:** 2026-12-29T00:52:00-03:00
- **Question:** Plus Jakarta Sans goes up to 800, and Figma does not give the weights of the text styles
  here. Which weight does the headline use, and is white the text over a habit color in dark?
- **Why this answer:** the old headline used Black (900), the highest weight of Plus Jakarta Sans is
  800 (ExtraBold). The text over a habit color is white in light, and the dark table of the spec does
  not change it.
- **Other option:** a weight of the spec's "Sizes and weights" in Figma, when they are checked
- **Affects:** `Type.kt`, `headline4`, and `onAccent` in `darkHabitTrackerPalette`
- **To undo:** change the weight in `Type.kt`, and the palette value
- **Answer:** none yet

## S-5 · The OFL license of the font lives in `licenses/`

- **Status:** waiting
- **When:** 2026-12-29T00:52:00-03:00
- **Question:** where does the license of the font go in the repository?
- **Why this answer:** the font is in `res/font`, where only font files may be. A folder at the root keeps
  the license out of the app. Nothing in the repository had one before.
- **Other option:** `app/src/main/assets/licenses/`, which goes into the app
- **Affects:** `licenses/PlusJakartaSans-OFL.txt`
- **To undo:** move the file
- **Answer:** none yet

## S-6 · The details have no status bar treatment of their own until T-9

- **Status:** waiting
- **When:** 2026-12-29T00:52:00-03:00
- **Question:** T-2 deletes the color of the status bar kept in `MainActivityViewModel`, which the details
  screen set. Is it accepted that the details have no status bar treatment of their own until T-9?
- **Why this answer:** `HabitDetailsScreen.kt` is in the "Touches" of T-2 (`ui`), and "Theme" in `plan.md`
  already says that this color is deleted. The effect read a habit token, which no longer works outside a
  composable. T-9 rebuilds the details header and sets the icons of the status bar again.
- **Other option:** keep the color in the view model with a fixed value until T-9
- **Affects:** `HabitDetailsScreen.kt`, `MainActivity.kt`, `MainActivityViewModel.kt`, `HabitTrackerApp.kt`
- **To undo:** restore the effect from commit 76d122e
- **Answer:** none yet
