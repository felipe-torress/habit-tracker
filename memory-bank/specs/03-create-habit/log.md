# Log · 03 Create a habit

Newest entry at the end. Entries are never rewritten: a correction is a new
entry that names the old one.

## L-01 · Order of the specs changed

- **When:** 2026-12-28T22:37:17-03:00
- **Type:** finding
- **What happened:** the drafts in Figma put Themes and Profile (01) and Habit data (02) before
  this one. The requester chose to build Profile last and to start here. This spec takes from 02
  the new fields of a habit and the fixes for saving it.
- **Evidence:** in the chat. The "Start here" draft in Figma still shows the old order

## L-02 · Saving a habit replaces its row

- **When:** 2026-12-28T22:37:17-03:00
- **Type:** finding
- **What happened:** saving uses `REPLACE`, which deletes the row and everything linked to it,
  and writes outside a transaction. Editing (C-12) must not do that. A task added to a saved
  habit also gets the habit's ID as its own, so the conversion (C-13) will find tasks whose ID
  equals the ID of their habit. Read in the code, not reproduced.
- **Evidence:** `HabitDao.insertHabit`, `LocalHabitsRepository.upsertHabit`,
  `LocalHabitTasksRepository.createHabitTask`. A fix with tests exists, not committed, in the
  worktree of the branch `claude/upbeat-jemison-5ccf6d`. Its tests were not run here

## L-03 · The conversion needs the first migration

- **When:** 2026-12-28T22:37:17-03:00
- **Type:** finding
- **What happened:** the database is at version 1, with no migration and without exporting its
  structure. The export has to be turned on for version 1 before anything changes, or the
  migration cannot be tested. `goals` and `goals_habit_tasks` are linked to habits and tasks,
  and no screen uses them. Subtasks may come in the future (heard on a voice
  call, to be confirmed by the requester), so the plan decides what happens to the table of tasks.
- **Evidence:** `HabitTrackerDatabase.kt`

## L-04 · What a person types reaches the log

- **When:** 2026-12-28T22:37:17-03:00
- **Type:** finding
- **What happened:** the draft in Figma says the current form writes the typed name to the log.
  The new form must not. Confirmed by reading the code.
- **Evidence:** `TaskEntryUIData.kt`, and draft 3 in Figma, "Build notes"

## L-05 · Subtasks entered the scope

- **When:** 2026-12-28T22:38:08-03:00
- **Type:** finding
- **What happened:** before approving the spec, the requester asked for optional subtasks in it.
  This settles the doubt in L-03 about whether they are wanted. It can change the conversion of
  saved habits (Q-2, C-13), so that has to be confirmed again.
- **Evidence:** in the chat

## L-06 · Tasks are kept, not replaced

- **When:** 2026-12-28T22:43:40-03:00
- **Type:** finding
- **What happened:** the requester said that "subtasks" meant the tasks that exist today, and
  asked to reuse them. This corrects L-03 and L-05: the table of tasks stays, and tasks are not
  turned into habits. In the code, a task needs a name, at least one day and a time, and a
  habit's days are worked out from its tasks. The second problem in L-02, where a new task
  replaces the one before, now matters for C-21.
- **Evidence:** in the chat, `TaskEntryUIData.isValidToSave`, `HabitUIData.kt`

## L-07 · The time became required

- **When:** 2026-12-28T22:46:49-03:00
- **Type:** finding
- **What happened:** reviewing C-1, the requester asked why a habit could have no time. It came
  from the draft in Figma, without being asked as a question. The time is now required, which
  also follows guideline 2 of `product.md`. Only saved habits without tasks can be without one.
- **Evidence:** in the chat

## L-08 · Every habit has a time

- **When:** 2026-12-28T23:03:53-03:00
- **Type:** finding
- **What happened:** reviewing C-13, the requester confirmed that the time of the habit is the
  one that counts. This corrects the end of L-07: habits saved without tasks no longer stay
  without a time.
- **Evidence:** in the chat

## L-09 · Refinement finished

- **When:** 2026-12-28T23:05:12-03:00
- **Type:** finding
- **What happened:** the last question was answered, and the spec was checked against the
  quality list of `refine-spec`. It has 23 criteria and waits for the approval.
- **Evidence:** `spec.md`, Q-1 to Q-14

## L-10 · 08:00 is not a default time

- **When:** 2026-12-28T23:05:39-03:00
- **Type:** finding
- **What happened:** the requester asked that 08:00 in C-13 be a time already set, not a created
  or default one. The version before saves no time for a habit, so that example could not be
  true there. It left C-13 and became C-24, where the person sets the time. The conversion
  still needs a value for old habits with no tasks: 08:00 is proposed, to be confirmed in the
  approval.
- **Evidence:** in the chat, `HabitEntity.kt`

## L-11 · The dark theme entered the scope

- **When:** 2026-12-28T23:06:56-03:00
- **Type:** finding
- **What happened:** the requester moved the dark theme to this spec. For the plan: the draft of
  spec 01 in Figma has the dark values of the colors and build notes. Today the app always asks
  for dark icons in the status bar, `HabitTrackerTokens` is a fixed object with light values
  only, and `MainActivityViewModel` keeps a ready-made color for the status bar.
- **Evidence:** in the chat, `HabitTrackerApp.kt`, `HabitTrackerTokens.kt`,
  `MainActivityViewModel.kt`

## L-12 · Tasks follow the days of the habit

- **When:** 2026-12-28T23:14:20-03:00
- **Type:** finding
- **What happened:** the requester decided that a task has only its own time, and that the
  preparation step is the only thing on another day, and must be tracked. This corrects L-06,
  where tasks kept their own days. For the plan: tracking needs a record for each day, apart
  from the habit, as the draft of spec 02 in Figma proposes (`prep_checks`). It has no screen in
  this spec, so it is built with the one that shows it.
- **Evidence:** in the chat

## L-13 · English entered the scope

- **When:** 2026-12-28T23:23:06-03:00
- **Type:** finding
- **What happened:** the requester asked for the app in English and Portuguese. For the plan:
  the only string file is in Portuguese and sits in the default folder, so it moves to
  `values-pt` first. It has 53 texts. The days of the week are always written in Portuguese.
- **Evidence:** in the chat, `res/values/strings.xml`, `DateUtils.kt`

## L-14 · Spec approved

- **When:** 2026-12-28T23:24:29-03:00
- **Type:** approval
- **What happened:** the requester approved the spec, with 30 criteria. It includes optional
  tasks, the new font, the dark theme and both languages.
- **Evidence:** in the chat, for the version of the commit `43b1758`

## L-15 · The design starts from scratch, on its own page

- **When:** 2026-12-28T23:42:54-03:00
- **Type:** finding
- **What happened:** the requester asked for the design of this spec to start from scratch, on a
  new page of the Figma file with all its scenarios and screens. The agent understood it as:
  every screen of the spec is drawn again there, in light and dark, with the components,
  variables and visual rules that exist. The older screens in "Screens" and "Screens · Dark"
  stay untouched until the approval.
- **Evidence:** in the chat

## L-16 · The design builds on the screens that exist

- **When:** 2026-12-28T23:47:56-03:00
- **Type:** finding
- **What happened:** the requester asked to reuse the current screens, light and dark, and build
  on them. This corrects L-15, where every screen was drawn again. The new page stays: the
  current screens are copied to it and changed there, and the originals stay untouched.
- **Evidence:** in the chat

## L-17 · Components stay on the Components page

- **When:** 2026-12-28T23:51:24-03:00
- **Type:** finding
- **What happened:** the requester saw many components being created on the page of the spec, and
  asked for them to be centralized on the Components page, and for the available ones to be
  reused. The page of the spec keeps only screens. A new component needs a reason.
- **Evidence:** in the chat

## L-18 · Design ready for approval

- **When:** 2026-12-28T23:59:23-03:00
- **Type:** finding
- **What happened:** the designer finished 26 screens, each in light and dark, on the page
  "03 · Create a habit" of the Figma file, and filled in the screens, states and texts of
  `spec.md`. The screens were built from copies of the current ones. The new components are on
  the Components page, and none is left on the page of the spec. Every section was looked at
  again, in both themes, and every text of today is covered, except `app_name`, which is a
  question for the requester. Not checked: the flow as a prototype, and the Portuguese texts in
  the layout. The white check on the blue circle, in dark, has a contrast of 2.8:1, below the
  3:1 for icons. It comes from the current design.
- **Evidence:** the links in "Screens" of `spec.md`

## L-19 · The habit details were not accepted

- **When:** 2026-12-29T00:00:23-03:00
- **Type:** finding
- **What happened:** the requester did not like the new habit details, and asked to rely heavily
  on the current design, in "Screens" and "Screens · Dark": its gradient and its "Make it easier"
  section. The current screens are 10:868 and 66:2398. This makes the details show the
  preparation step, the trigger and the 2-minute version, which the approved spec did not have:
  that part of the spec needs the approval of the requester, together with the design. The week
  and the count of that screen stay out, because the app does not record what was done each day
  yet (spec 04).
- **Evidence:** in the chat

## L-20 · Habit details reworked, waiting for approval

- **When:** 2026-12-29T00:06:23-03:00
- **Type:** finding
- **What happened:** the details were rebuilt from the current design, and the sizes of the other
  screens went back to the current ones. The design has 28 screens, each in light and dark. The
  gradient of the ten new frames has the same properties as the original of its theme. The
  requester still has to decide:
  1. The design, with the texts in both languages.
  2. A change of the approved spec. In "What changes", the details also show the preparation step,
     the trigger and the 2-minute version. A new criterion, C-31: given "Walk" has a preparation
     step and a trigger, and no 2-minute version, when I open its details, then I see the
     preparation step and the trigger, and nothing about a 2-minute version.
  3. The gradient of green and purple habits. Only blue is drawn. Suggested: the color of the
     habit, with the colors of the Gradient guide.
  4. The contrast of the time and the days over the gradient, in white: 2.35 to 2.81, below 3:1. It
     is close to the current design (2.17 to 2.62). Suggested: accept it, as the gradient must not
     change.
  5. Whether `app_name` becomes "Todia". Suggested: yes.
- **Evidence:** the links in "Screens" of `spec.md`

## L-21 · "Add task" takes the color of the habit

- **When:** 2026-12-29T00:06:53-03:00
- **Type:** finding
- **What happened:** the requester noticed that the gray "Add task" button of the habit details can
  be mistaken for a disabled one, and asked for a light tone of the habit's color. The agent
  extends it to the same button in "Make it easier", so that both look the same. The points of L-20
  are still open.
- **Evidence:** in the chat

## L-22 · "Add task" ready for approval

- **When:** 2026-12-29T00:08:28-03:00
- **Type:** finding
- **What happened:** the button has a light tone of the habit's color and a plus icon in the 24
  frames that show it, through one new component with blue, green and purple. The lowest contrast of
  its text is 5.88:1. The gradient of the details is still identical to the original. The design
  waits for the approval, with the points of L-20.
- **Evidence:** the links in "Screens" of `spec.md`

## L-23 · The app's name is Todia

- **When:** 2026-12-29T00:08:56-03:00
- **Type:** finding
- **What happened:** the requester decided that the name of the app is "Todia", in both languages.
  This settles point 5 of L-20. It changes `app_name`, and no name in the code. Points 1 to 4
  are still open.
- **Evidence:** in the chat

## L-24 · Green and purple have their own gradients

- **When:** 2026-12-29T00:09:41-03:00
- **Type:** finding
- **What happened:** the requester decided that the details of a green or purple habit use a
  gradient of its own color, and asked to add them to the designs. This settles point 3 of L-20.
  Points 1, 2 and 4 are still open.
- **Evidence:** in the chat

## L-25 · Green and purple details drawn, green is hard to read

- **When:** 2026-12-29T00:11:48-03:00
- **Type:** finding
- **What happened:** the details exist in green (6e) and purple (6f), in light and dark. The design
  has 30 screens. The gradients have the same shape and stops as the blue one, with the colors of
  the Gradient guide. White over purple is easier to read than over blue. White over green is
  harder: 2.16 to 2.67 for the name, 1.85 to 2.10 for the time and 1.73 to 1.82 for the days, where
  3:1 is the target. This adds to point 4 of L-20. Suggested: near-black text and icons in the
  header of green habits, which gives at least 5.2:1, with the gradient unchanged, and white in
  blue and purple.
- **Evidence:** the links in "Screens" of `spec.md`

## L-26 · White text stays, and the failed save is red

- **When:** 2026-12-29T00:13:40-03:00
- **Type:** finding
- **What happened:** the requester decided to keep the white text over the gradient of the habit
  details for now, knowing that it is below 3:1 in part of them, and mostly in green. This settles
  point 4 of L-20 and the question of L-25. For the review and the validation: this contrast is
  accepted, and is not a problem to fix in this spec. The requester also noticed that the message of
  a failed save has almost the color of the main button, in both themes, and asked for it to be
  red, to call attention. Points 1 and 2 of L-20 are still open.
- **Evidence:** in the chat

## L-27 · The failed save is red, and the design waits for approval

- **When:** 2026-12-29T00:14:52-03:00
- **Type:** finding
- **What happened:** the message of a failed save (3e) is solid red in both themes, with an error
  icon and an outlined "Try again". White on it has a contrast of 5.25:1. The new color is
  `Fixed/Error`. Only points 1 and 2 of L-20 are open: the approval of the 30 screens and texts,
  and the change of the spec for "Make it easier" in the details, with C-31.
- **Evidence:** the links in "Screens" of `spec.md`

## L-28 · A shorter message for a failed save

- **When:** 2026-12-29T00:15:41-03:00
- **Type:** finding
- **What happened:** the requester found the message of a failed save too long. It becomes only "The
  habit was not saved.", with "Try again". In Portuguese, "O hábito não foi salvo."
- **Evidence:** in the chat

## L-29 · Design approved

- **When:** 2026-12-29T00:16:45-03:00
- **Type:** approval
- **What happened:** the requester approved the design: the 30 screens in light and dark, the texts
  in English and Portuguese, and the change of the spec in point 2 of L-20. The details now also
  show the preparation step, the trigger and the 2-minute version, with the new criterion C-31.
  Nothing of L-20 is open.
- **Evidence:** in the chat, by voice, for the version of the commit `f958f79`

## L-30 · Two gaps of the spec, answered

- **When:** 2026-12-29T00:25:35-03:00
- **Type:** finding
- **What happened:** the plan found two gaps. The spec did not say what appears when saving a task
  from the details, or deleting, fails: it is the dialog "Something went wrong", staying on the
  screen. And with less motion, Android turns off every animation, so the fade of 150 ms becomes a
  change at once. The requester chose both, from the suggestions of the agent. `spec.md` has them in
  "States", "Motion", Q-19 and Q-20.
- **Evidence:** in the chat

## L-31 · Plan written

- **When:** 2026-12-29T00:25:35-03:00
- **Type:** finding
- **What happened:** `plan.md` has 11 tasks and 4 decisions, and each criterion has its tests. The
  conversion was tried in a temporary SQLite database, and kept habits, tasks and links. Not tried:
  the migration inside the app, and any code of the plan. The fix that was not committed, from L-02,
  was read and is written again in T-1.
- **Evidence:** `plan.md`, `criteria.json`

## L-32 · The tests of the plan were checked, and fixed

- **When:** 2026-12-29T00:30:12-03:00
- **Type:** finding
- **What happened:** `qa-tester` found that some tests would pass with the criterion broken. The most
  serious: no test proved that the app runs the conversion, C-13 used one blue habit at a time, and
  leaving after the system closed the app was not tested. Many rules of "States and details" had no
  test. The section of tests was written again. It was not checked a second time.
- **Evidence:** `plan.md`, "How each criterion is tested"

## L-33 · Four more points of the spec, answered

- **When:** 2026-12-29T00:30:12-03:00
- **Type:** finding
- **What happened:** the requester decided that text not confirmed in "Write your own" becomes the
  answer, that the task screen asks before discarding, that the check on the selected blue color stays
  with 2.8:1 in dark, and that a phone with several languages uses the first one the app has. They are
  Q-21 to Q-24 of `spec.md`. Three smaller points wait for the approval of the plan.
- **Evidence:** in the chat

## L-34 · Fewer builds

- **When:** 2026-12-29T00:33:45-03:00
- **Type:** finding
- **What happened:** the requester found that the plan had too many large tasks, as each one means a
  build. The screens are now small, and are checked together when all of them are done. Only T-1 and T-4
  are large, so there are three builds, and not nine. T-6, T-7 and T-9
  can also run at the same time, and creating a habit is now T-8. For \`retro\`: \`task-size.md\` says that a rewritten screen is always large, which
  led to this. The rule was not changed here. The plan still waits for the approval.
- **Evidence:** in the chat, by voice

## L-35 · Plan approved

- **When:** 2026-12-29T00:35:04-03:00
- **Type:** approval
- **What happened:** the requester approved the plan, with three builds, and the download of the font
  Plus Jakarta Sans and its license from the `google/fonts` repository. The approval includes three
  points, now in `spec.md`: two quick taps save one task, tasks keep the order they were added, and a
  name that matches two groups of suggestions uses the first one in the table.
- **Evidence:** in the chat, by voice, for the version of the commit `35c803c`

## L-36 · T-1 done

- **When:** 2026-12-29T00:41:36-03:00
- **Type:** task done
- **What happened:** version 1 of the database was exported to `data/schemas` before any table
  changed. Version 2 gives habits their days, time and the four answers, and tasks lose their days
  and weekly counts, with a migration written by hand. `saveHabit` saves a habit and its tasks in
  one transaction and sets the date of the change, so the caller only gives the creation date.
  Nothing uses `REPLACE`, new tasks get their own ID, and the repositories take the date from a
  `Clock`. The task form no longer asks for days, and the cards and details read the days of the
  habit. A log message of the task form wrote the typed name, and no longer does. For later tasks:
  the tasks of a habit are read with no `ORDER BY`, so their order is the one of the rows in SQLite,
  and `DayOfWeekPicker` has no caller until the new form.
- **Evidence:** `sh gradlew ktlintCheck testDebugUnitTest assembleDebug` passed. The only unit
  tests are the two examples of the project. `LocalHabitsRepositoryTest`,
  `LocalHabitTasksRepositoryTest`, `Migration1To2Test` and `DatabaseUpgradeTest` compile with
  `sh gradlew :data:assembleDebugAndroidTest` and did **not** run, as the plan leaves the emulator
  for after T-11. Apart from them, the SQL of the migration ran in a temporary SQLite database
  built from `1.json`: the rows were as expected, and columns and links equal to `2.json`. That was
  not the SQLite of Android, and Room did not validate it. The app was not opened.
- **Assumptions:** S-1, S-2

## L-37 · T-2 done

- **When:** 2026-12-29T00:52:00-03:00
- **Type:** task done
- **What happened:** the font Plus Jakarta Sans is the only font of the app, from one variable file
  with five weights (400, 500, 600, 700, 800), which Compose sets on the `wght` axis. Satoshi and Fira
  Mono are deleted: no screen used Fira. The Material styles keep their size and use the new font.
  The colors of each theme are in two palettes, `lightHabitTrackerPalette` and `darkHabitTrackerPalette`,
  read by the tokens, which are now composable getters. `HabitTrackerTheme` follows the phone, and
  `values-night` gives the splash a dark background and the studio name a light color. The status bar
  icons follow the theme, so the forced dark icons, the animated color of the app and the color kept in
  `MainActivityViewModel` are deleted. The details screen loses its status bar effect until T-9 (S-6).
  `error` in light is now `#DA0021`, as the spec says.
- **Evidence:** the font is the `PlusJakartaSans[wght].ttf` of `google/fonts`, 176288 bytes, checked as a
  TrueType font, with its OFL license kept in `licenses/`. `sh gradlew ktlintFormat` and
  `sh gradlew ktlintCheck` passed. Nothing was compiled: the build runs after T-4, as the plan says.
  Tests written, none run: `TypographyTest.kt` (unit, C-18), `ContrastTest.kt` (unit, C-27),
  `ThemeTest.kt` (UI on the emulator, C-25), `.maestro/03-opening.yaml` (C-25, video) and
  `.maestro/03-every-screen.yaml` (C-18 and C-27). The Maestro flow covers only the screens that exist now,
  and must be completed after T-11 with every screen and dialog. The contrast of the palette, computed
  for this log and not run as a test: every dark text pair is at least 4.5:1, and the white check over the
  blue is 2.79:1, the accepted exception. Human review of the font and the images still waits.
- **Assumptions:** S-3, S-4, S-5, S-6

## L-38 · The white check on the blue of dark is 2.79:1, and the test asserted 2.8

- **When:** 2026-12-29T01:00:00-03:00
- **Type:** problem
- **What happened:** `ContrastTest` asserted that the white check over the selected blue in dark reaches
  2.8:1. The ratio is 2.7877:1, which is the accepted value of the spec rounded to one decimal. The test
  would have failed on the approved color. The fix does not change the color or remove the test: it rounds
  the ratio to one decimal and checks it equals 2.8. The test is renamed to
  `whiteCheckOnSelectedBlueInDarkRoundsToTwoPointEight`.
- **Evidence:** the ratio of `#FFFFFF` over `#3D9EFF` computed in L-37 (2.79), and the test before the fix
  (`ratio >= 2.8`). No test was run, so the failure was not seen.
- **Could have been caught by:** the Check step of implement-task (step 4). A small task runs no test, and
  the computed ratio was not compared with the threshold written in the test before the commit.

## L-39 · T-3 done

- **When:** 2026-12-29T00:55:00-03:00
- **Type:** task done
- **What happened:** the app has its texts in English (`values/`) and Portuguese (`values-pt/`). Every row
  of the App texts table is in both, with the plural `habit_card_tasks`, the name Todia and the key
  `app_language` (`en` or `pt`). The days of the week use `app_language` through `appLocale()`, so a phone
  in Spanish gets English days. `resourceConfigurations` keeps only English and Portuguese from the
  libraries. The texts that the spec does not replace stay as they were, in Portuguese, in `values/` and
  `values-pt/`, until T-11 removes their screens (S-8). The suggestion words are not in this task (T-5).
  The suggestions table has no keys, so its texts are not in the files (S-9).
- **Evidence:** `sh gradlew ktlintFormat` ran and reformatted the new Kotlin test files, then
  `sh gradlew ktlintCheck` passed (BUILD SUCCESSFUL). A script compared both strings files with the
  App texts table of spec.md: 87 rows, 0 differences, the same keys in English and Portuguese, the same
  placeholders (`%d`, `%s`, `%1$s`) in both languages. A second script checked that the 85 rows of
  `AppTextsTest.kt` equal the table. Nothing was compiled and no test was run: the build runs after T-4.
  Tests written, not run: `AppLanguageTest.kt` (UI, C-29), `AppTextsTest.kt` (UI, C-30), `DaysTextTest.kt`
  (UI, C-30), `.maestro/03-app-language.yaml` (Maestro, C-29, images). `EnglishScreensTest.kt` (C-30, UI)
  is not written: it needs every screen of the new design, which exist after T-8 to T-11.
- **Assumptions:** S-7, S-8, S-9

## L-40 · T-3 was done without two of its parts: the label of the days and the suggestions

- **When:** 2026-12-29T00:54:03-03:00
- **Type:** problem
- **What happened:** the "Does" of T-3 in `plan.md` asks for the label of the days ("Every day", "Weekdays", "Weekends" or
  the list), the full names of the days for TalkBack, and the suggestions, which belong to the App texts table. L-39 built
  the texts, the language rule and the build setting, but not the choice of the label, the full names or the 23 suggestion
  texts. No file had them: `DateUtils.kt` only had the initials and the short list, and the strings files had no suggestion
  texts. The coordinator found it in the plan.
- **Evidence:** commit `fb69bc2`, which has no `daysLabel` function and no `string-array` in `values/strings.xml`.
  The plan's C-30 test rule, "texts by key, suggestions and days by position", needs the arrays.
- **Could have been caught by:** the Complete item of the Criteria step before the commit, in implement-task step 7. The
  check went through the criteria against the code, but it did not compare the Does list of the task with the files.
  A check of each item of "Does" against the diff would have found the missing label and suggestions.

## L-41 · T-3 completed: the label, the full names and the suggestions

- **When:** 2026-12-29T00:54:03-03:00
- **Type:** task done
- **What happened:** `DaysLabel.kt` chooses the text from the set of days: every day, Monday to Friday exactly, Saturday and
  Sunday exactly, or the short list from Monday. `DaysLabelText.kt` reads the three texts from the strings, and the list
  through the language. `toFullName` gives the full name of a day for TalkBack. The 11 suggestion arrays, with 23 texts,
  are in both strings files, in the order of the table, and the words that choose the group are not in them (T-5).
  S-9 is removed: `plan.md` already gave the answer, that the suggestions and the days are checked by position (C-30) and that
  the App texts table holds them. No card uses the label yet (T-7).
- **Evidence:** `sh gradlew ktlintFormat` and `sh gradlew ktlintCheck` (BUILD SUCCESSFUL). The app was not built. A script
  compared both strings files with the App texts table and the Suggestions table of spec.md: 87 texts and 11 arrays (23 texts),
  0 differences, by position. `DaysLabelTest.kt` (unit, `app/src/test`, C-30) has six cases and was not run. `AppTextsTest.kt`
  (UI, C-30) now checks the 11 arrays by position, and `DaysTextTest.kt` (UI, C-30) checks the seven English initials and the
  full names in both languages. Neither UI test was run.
- **Assumptions:** S-7, S-8, S-10

## L-42 · The font did not compile (T-2)

- **When:** 2026-12-29T01:03:32-03:00
- **Type:** problem
- **What happened:** `Type.kt` used `FontVariation`, which is experimental, with no opt-in, so the app did not
  compile. Fixed with `@OptIn(ExperimentalTextApi::class)` on `plusJakartaFont`, and nothing else.
- **Evidence:** the first build of this task, before any change: `:app:compileDebugKotlin FAILED`,
  `Type.kt:16:5 This API is experimental and is likely to change in the future.`
- **Could have been caught by:** a compile in T-2, which was small and ran only the linter

## L-43 · A unit test did not compile (T-2)

- **When:** 2026-12-29T01:03:32-03:00
- **Type:** problem
- **What happened:** `TypographyTest` read `resId` from a `Font`, which does not have it. It now casts to
  `ResourceFont` first. The test checks the same, and also fails if a font is not a resource.
- **Evidence:** after the fix above, `:app:compileDebugUnitTestKotlin FAILED`,
  `TypographyTest.kt:41:78 Unresolved reference 'resId'.`
- **Could have been caught by:** the same compile in T-2

## L-44 · T-4 done

- **When:** 2026-12-29T01:03:32-03:00
- **Type:** task done
- **What happened:** the shared components of the new design exist. Buttons are pills of 56, and the delete one
  uses `onErrorContainer`. New: `AddTaskButton`, `OptionGroup`, `OptionChip`, `WriteYourOwnChip`,
  `OwnAnswerField`, `TimeField`, `StepRowGroup`, `StepRow`, `SaveFailedMessage`, `BackButton`,
  `CommonDialogResources.discardDialog()`, `UiEvents` with `ObserveEvents`, and `limitText`. Rebuilt:
  `HabitTrackerTextField` (counter, limit, message), `ColorPickerItem`, `DayOfWeekPicker`, `GenericDialog` and
  `TimePickerDialog`. The bar of tabs shows only on the four main screens. The keyboard resizes the screen.
  The icons come from the frames of Figma, with the same paths. The error icon, made of a circle and a
  rectangle in Figma, has the same shapes written as paths.
- **For the next tasks:**
  - `TimePickerDialog` takes `initialTime`: pass the time already chosen. `TimeSection` of the old task screen
    does not (T-6).
  - `OptionChip` only reports the tap: clearing the selected answer is up to the form (C-7). Opening the
    "Write your own" field in 200 ms and "Your plan" in 250 ms are of T-8, as is asking for the focus.
  - To keep the field in use above the keyboard, the screens still need `imePadding` and to scroll to it
    (T-6, T-8). The manifest alone does not do it with edge to edge.
  - `HabitTrackerTextField` shows the counter while typing or with `errorMessage`. The screen decides when a
    name is too long and passes `habit_form_name_too_long`.
  - `HabitTrackerTextField` keeps `labelIconResId` only for the old screens (T-11 can remove it).
  - `LargeFontTest` covers only the shared components. Habits and both steps of the form, which C-16 asks
    for, have to be added when those screens exist.
  - `characterCount` uses `java.text.BreakIterator`. On the phone it keeps an emoji of several parts whole. The
    unit test on the computer only proves it for a simple emoji.
- **Evidence:** `sh gradlew ktlintFormat`, `sh gradlew ktlintCheck testDebugUnitTest assembleDebug` and
  `sh gradlew assembleDebugAndroidTest` passed. 20 unit tests ran, 0 failures, 6 of them new
  (`CharacterLimitTest`, `UiEventsTest`), and `ContrastTest` has more pairs (C-27). `ChoicesAccessibilityTest`
  (C-17) and `LargeFontTest` (C-16) compile and did **not** run, as the other emulator tests and the Maestro
  flows. No component was seen on a screen: nothing was run on an emulator or a preview. The human review of
  C-16 and C-27 still waits.
- **Assumptions:** S-11, S-12

## L-45 · Two rules of the spec were missing: the fade of the dialogs and the limit of the tab labels

- **When:** 2026-12-29T01:05:54-03:00
- **Type:** problem
- **What happened:** T-4 ended without two rules. Dialogs kept the fade of Android, written down as an
  assumption, when "Motion" gives 200 ms: it contradicted the spec. The labels of the tabs had no limit,
  when "Touch, font and TalkBack" says they stop at 16. Both are fixed: `DialogWindowStyle` sets the scrim
  and a window animation of 200 ms (`res/anim`, `Animation.HabitTracker.Dialog`), and `BottomBar` limits
  its labels, with `BottomBarFontTest` at 200% and at 100%.
- **Evidence:** `GenericDialog` and `TimePickerDialog` set no animation of their own, and `BottomBar` used
  `bodySmall`, of 14 sp, which reaches 28 at 200%.
- **Could have been caught by:** for the fade, the "Assume or stop" questions of the implementation, as the
  answer to "does it contradict the spec?" was yes. For the tabs, the planning step: the plan has a test,
  "Header and tabs at 200%", and gave the rule of the tabs to no task. The comparison of the diff with the
  "Does" of the task could not show it.

## L-46 · T-5 done

- **When:** 2026-12-29T01:06:43-03:00
- **Type:** task done
- **What happened:** `suggestionGroupFor(name, words)` chooses the group of suggestions from the name. The words of both
  languages are in `suggestion_words.xml`, not translated. Accents and capitals do not matter, only whole words match, and
  the first group in the table wins. The rule receives the words, so it does not depend on Android: T-8 reads the four
  arrays and passes them. `HabitSuggestionsTest` (unit, C-5) reads the real file, by a path relative to the `app` module.
  The UI half of C-5 is of T-8.
- **Evidence:** `sh gradlew ktlintFormat` and `sh gradlew ktlintCheck` passed in the branch of the task. The build and the
  unit tests run after joining it with T-4.

## L-47 · A name with separate accents may not match its group

- **When:** 2026-12-29T01:06:43-03:00
- **Type:** problem
- **What happened:** the rule of T-5 splits the name into words before it removes the accents. When an accent is stored as
  a character of its own, as in some pasted texts, the word is cut there, and "Água" does not match. Affects C-5, in a rare
  case. T-8, which works in the same folder, fixes it: remove the accents first, then split, with a test.
- **Evidence:** read in `SuggestionGroupRule.kt`, `normalizedWords`. Not reproduced by a test yet
- **Could have been caught by:** the tests of the plan for C-5, which ask for accents but not for this form of them

## L-48 · Each remaining task is compiled before it is joined

- **When:** 2026-12-29T01:21:19-03:00
- **Type:** approval
- **What happened:** the approved plan had no build between T-4 and T-11. Reading the code of T-6, T-7 and T-9
  found errors that the linter does not see, such as missing imports. The agent suggested compiling each
  remaining task before joining it, and the requester accepted. It covers T-6 to T-10, and "Builds" in
  `plan.md` has it. The emulator tests still run only after T-11.
- **Evidence:** in the chat, by voice. The first one, T-7 at `8c07d2c`: `sh gradlew assembleDebug
  compileDebugAndroidTestKotlin` passed

## L-49 · T-6 done

- **When:** 2026-12-29T01:34:55-03:00
- **Type:** task done
- **What happened:** a task asks only for a name and a time, as in frames 4a and 4c. Spaces are removed when saving, a
  longer name saved before is kept while it is not edited, two quick taps save one task, and leaving with a change asks
  first. A failure shows the dialog and keeps what was typed. What is typed survives the screen being recreated. The old
  form still opens this screen, until T-8. `kotlinx-coroutines-test` 1.7.3, approved in the plan, is in the build for tests.
- **Evidence:** after joining, `sh gradlew ktlintCheck testDebugUnitTest assembleDebug assembleDebugAndroidTest` passed, with 47 unit
  tests and 0 failures. New: `TaskEntryViewModelTest` (15) and `TaskEntryUIDataTest` (4). `TaskEntryScreenTest` (C-28)
  compiles and did not run, as `03-tasks-from-details.yaml` (C-21, C-23, C-28). The steps of the flow that type the time
  are not verified. The screen was not seen on an emulator.

## L-50 · T-6 broke rules of the spec and the frames

- **When:** 2026-12-29T01:34:55-03:00
- **Type:** problem
- **What happened:** the first version saved the spaces around the name, refused a longer name saved before even with only
  the time changed, and had the title and the buttons in other places than frames 4a and 4c. The second one could go back
  twice with two taps on the arrow, which closed the details too, and showed a cancelled save as a failed one. All fixed,
  the ones of behavior with tests, except the cancellation, which has none.
- **Evidence:** commits `04d85fe` and `dc38409` of the branch of the task, fixed in `f2cc1db`
- **Could have been caught by:** opening the frames before writing the screen, and writing the tests that the plan lists for
  "Limits and spaces" and "Tasks" together with the code. The plan has no test for two taps on the arrow.

## L-51 · T-6 was committed without compiling, and five tests failed on the first run

- **When:** 2026-12-29T01:34:55-03:00
- **Type:** problem
- **What happened:** the first build of T-6 failed in an experimental function without its opt-in, and then 5 of 46 unit
  tests failed. The view model changed its state on the IO thread. Now only the repository runs there.
- **Evidence:** the build before `f2cc1db`. It runs because of L-48
- **Could have been caught by:** a build in the task. The plan asked only for the linter

## L-52 · The library for the view model tests belonged to no task

- **When:** 2026-12-29T01:34:55-03:00
- **Type:** problem
- **What happened:** the plan approves `kotlinx-coroutines-test`, but no task had it in "Touches", and T-6, T-7 and T-9 all
  needed it. T-6 stopped first, and then added it. T-7 and T-9 could not compile their unit tests before the join.
- **Evidence:** "New library, permission or outside service" in `plan.md`, and the "Touches" of each task
- **Could have been caught by:** the plan, when the tasks were split: each new library needs a task

## L-53 · T-7 done

- **When:** 2026-12-29T01:35:26-03:00
- **Type:** task done
- **What happened:** the card shows the name, the line "days · time · tasks" and, below, the preparation step or else the
  trigger. The weekly count, the task rows and "Add task" are gone from it. With no habits, the invitation has the button
  with its text. With habits, the button is only the icon, at the bottom right (frames 1a and 1b). Nothing calls
  `onAddTaskClick`, `navigateToTaskEntry` of the list and `habit_list_screen_no_habits_placeholder_title` any more: T-8 and
  T-11 remove them.
- **Evidence:** after joining, `sh gradlew ktlintCheck testDebugUnitTest assembleDebug assembleDebugAndroidTest` passed, with 49 unit
  tests and 0 failures. New: `HabitsListViewModelTest` (2). `HabitsListCardTest` (C-1, C-14) and `HabitsLargeFontTest` (C-16)
  compile and did not run. The screen was not seen on an emulator.

## L-54 · T-7 did not compile, lost equal events and covered the last card

- **When:** 2026-12-29T01:35:26-03:00
- **Type:** problem
- **What happened:** the first version missed imports, and its tests called functions that do not exist and expected days in
  English on any phone. Events were still read as a state, so an equal one could be lost, when the plan asks for a queue.
  The add button covered the last card at the end of the list. All fixed.
- **Evidence:** commit `ea73b05` of the branch of the task, read before joining. Fixed in `46af758` and `8c07d2c`
- **Could have been caught by:** a build in the task, and comparing the code with "Navigation and events" of the plan

## L-55 · T-9 done

- **When:** 2026-12-29T01:43:16-03:00
- **Type:** task done
- **What happened:** the details show the gradient of the color of the habit from the top of the screen, with the name, the
  time and the days, then the answers filled in, the tasks and "Delete habit". A failed deletion shows the dialog and stays.
  Two taps on "Delete" or on the close icon go back once. The pencil still opens the old dialog, until T-10. For the gradient
  to reach the status bar, `HabitTrackerApp.kt` no longer adds the space at the top: the top bar of each other screen adds it,
  checked by reading. `containerStrong` has no use left, for T-11. The log with a person's name in the navigation is gone.
- **Evidence:** after joining, `sh gradlew ktlintCheck testDebugUnitTest assembleDebug assembleDebugAndroidTest` passed, with 59 unit
  tests and 0 failures. New: `HabitDetailsViewModelTest` and `HabitDeletionTest` (C-15, failures, logs). `HabitDetailsAnswersTest`
  (C-31) and `HabitDetailsHeaderTest` (200%) compile and did not run, as `03-delete-habit.yaml`. No screen was seen on an
  emulator: the space at the top of **every** screen, and the icons of the status bar, need a look there.
- **Assumptions:** S-13, S-14, S-15

## L-56 · T-9 did not compile, and its layout was not the one of the frames

- **When:** 2026-12-29T01:43:16-03:00
- **Type:** problem
- **What happened:** the first version missed imports. The gradient started below the status bar, with white icons over the
  light surface. The first section was about 70 dp too low, the name grew out of the header at 200%, and two quick taps could
  close Habits too. Two tests of the plan were missing. The notes said that the layout matched the frames, when most of them
  had not been compared. All fixed.
- **Evidence:** commit `1ed4aed` of the branch of the task, fixed in `4efeb9c` and `7bbdfc1`
- **Could have been caught by:** a build in the task, reading the screen that wraps every other one (`HabitTrackerApp.kt`),
  and measuring the frames before writing the layout

## L-57 · Two quick taps can open the same screen twice

- **When:** 2026-12-29T01:43:16-03:00
- **Type:** problem
- **What happened:** the queue of events gives every event, and the navigation opens a screen for each. Two quick taps on a
  habit, on "Add habit", on "Add task" or on a task can open it twice. T-8, which changes this navigation, fixes it, with a test.
- **Evidence:** read in `HabitsListNavigation.kt`, `HabitDetailsNavigation.kt` and `AddHabitNavigation.kt`. Not reproduced yet
- **Could have been caught by:** the plan, in "Navigation and events", which chose the queue and did not say what two taps do

## L-58 · Two view model tests left work running, and broke other tests

- **When:** 2026-12-29T01:43:16-03:00
- **Type:** problem
- **What happened:** at the first join, 1 of 58 unit tests failed. `HabitDetailsViewModelTest` ended each test while the view
  model still had work on another thread, and that work failed inside the next test. `TaskEntryViewModelTest`, already
  joined, had the same problem and failed in 4 of 20 runs. The app was right, and the tests were unstable. Now each test
  ends the work of its view models before it finishes, and the agent of T-9 got 20 of 20 runs passing.
- **Evidence:** `aDoubleTapOnTheCloseIconGoesBackOnce` failed with `UncaughtExceptionsBeforeTest`, from the first full check
- **Could have been caught by:** running the test in the task. The one of the details could not compile there, as
  the library was in T-6. For T-6, running it several times, as two runs did not show it

## L-59 · T-8 written in part: the form in two steps, the old form removed, the tests of the view model pass

- **When:** 2026-12-29T01:57:00-03:00
- **Type:** finding
- **What happened:** the two steps of the form are in place: `HabitFormViewModel` keeps the draft in the saved state,
  `HabitFormScreen` draws the steps with the back handling and the discard dialog, and `MakeItEasierStep` draws the answers,
  the tasks, "Your plan" and the save. The old form, the `add/habit` package and `TemporaryHabitRepository` are removed.
  The item list of the task: 1 (L-47) fixed with a test that failed first; 2 suggestion words read from
  `suggestion_words.xml` in `SuggestionWords.kt`; 3 (L-57) navigation guard with `NavigationGuard`, tested with 3 JVM tests;
  4 `onAddTaskClick` and `navigateToTaskEntry` removed from the list; 5 tasks ordered by `rowid` (see S-16); 6 both steps
  added to `LargeFontTest.kt`, the Maestro flows of the form created or updated; 7 old form and temporary flow removed.
  **Not done:** keyboard rule (main button hidden while the keyboard is open), small title in the top bar when scrolled
  (frame 3b), reduced motion (animations off), C-26 test (theme change keeps the draft), and the composables listed below
  without a preview.
- **Evidence:**
  - `sh gradlew ktlintFormat`: BUILD SUCCESSFUL
  - `sh gradlew ktlintCheck testDebugUnitTest assembleDebug assembleDebugAndroidTest`: BUILD SUCCESSFUL, 84 unit tests,
    0 failures, 0 errors
  - `sh gradlew :app:testDebugUnitTest --rerun` on `HabitFormViewModelTest` (22), `TaskEntryViewModelTest` (15) and
    `NavigationGuardTest` (3), 10 runs: 40 tests, 0 failures in each run
  - `HabitSuggestionsTest.anAccentStoredApartDoesNotCutTheWord` failed before the fix in `SuggestionGroupRule` and passed after
  - `compileDebugAndroidTestKotlin` of app and data: successful, including `NewHabitStepTest`, `MakeItEasierStepTest`
    and the new 200% test in `LargeFontTest`
- **Not run:** the instrumented tests (no emulator in this task), the Maestro flows, and the keyboard and motion checks.
  The tags in `NewHabitStepTest` and `MakeItEasierStepTest` follow the tag names of the components; they are not checked on a device.
- **Frames compared:** all 20 light and 20 dark frames of the form, and the 200% and the make-it-easier frames (`2a` to `8d`);
  the layout values were read from the frames (fields 68 high, gap 12; primary button 56 high; circles 48 and 44). The
  frame 3b small title and the keyboard frames are not implemented, see above.
- **Previews without a preview, and why:** `TaskRow`, `AnswerQuestion`, `TasksSection`, `YourPlan`, `PlanLine` (drawn by
  the two steps, which have previews); `HabitFormRoute` (route, it draws the screen through `HabitFormScreen`);
  `SuggestionWords.kt` (draws nothing); `SuggestionGroup` mapping functions (no UI). `HabitFormScreen` has one preview
  (new habit), with the states covered by the step previews.
- **Could have been caught by:** running the form on the emulator (the task did not open one)

## L-60 · The first version of T-8 builds, and does not follow the spec and the frames everywhere

- **When:** 2026-12-29T01:59:55-03:00
- **Type:** problem
- **What happened:** read against the spec and the frames, besides what L-59 says is missing:
  - the guard of L-57 also drops the back. If the save ends while the screen is not resumed, the view model has
    already left once, and the person stays on the form
  - the second step does not make room for the keyboard, and the bar of the system is counted twice
  - tasks are separate cards, and not one group; "Your plan" has one color, and not the one of the frame; the name and
    the goal are 24 dp apart, and not 12; going back a step slides the wrong way
  - text typed in "Write your own" is lost when the field of another question opens
  - tests of the plan are missing for C-2, C-5, C-6, C-7, C-9, C-19 and C-26, and for the order of the tasks. The flows
    do not prove C-1, C-8, C-10, C-20 and C-24
- **Not a problem:** L-59 lists motion with the animations of the phone turned off. Compose already follows that setting,
  so it needs a look on the emulator, and no code
- **Evidence:** read in commit `9f0e599`, and compared with frames 2b, 2d, 3b, 3d and 3e. Nothing seen on an emulator
- **Could have been caught by:** the task, by comparing each frame and each row of the table of tests before the commit

## L-61 · The composables of this spec do not all have a preview

- **When:** 2026-12-29T01:59:55-03:00
- **Type:** finding
- **What happened:** the requester noticed that previews are missing. `code-patterns.md` says where a preview goes, and not
  that each composable needs one. The requester asked for a new task, T-12, in this spec, and for the rule to be considered
  as an improvement for the next ones.
- **Evidence:** at `865ab9e`, without a preview: `ConfirmTaskButton`, `DeleteTaskButton` and `TimeSection` of the task;
  `DetailsSection`, `Header`, `AnswersSection` and `TasksSection` of the details. L-59 lists the ones of the form
- **For the retro:** a rule in `code-patterns.md`, `implement-task` and `review-change`: a new or changed composable that
  draws something has a preview
- **Could have been caught by:** the review of each task

## L-62 · The requester finds the tasks slow, and wants the retro to look at it

- **When:** 2026-12-29T01:59:55-03:00
- **Type:** finding
- **What happened:** the requester asked why the tasks take so long, and which options would make the process faster. The
  retro answers both, and the requester chooses.
- **Evidence:** from the commits: the plan was approved at 00:35:04 and T-9 joined at 01:43:16, which is 68 minutes for 8
  tasks. T-6, T-7 and T-9 ran together and took 36 minutes: the three first versions existed after 10, and about 26 went to
  fixes and joining. T-7 was ready at 01:16:26 and joined at 01:35:26, waiting for a library that came with T-6
- **Possible causes:** no build in the first tasks; screens marked as small, so given to the least capable model; first
  versions that did not follow the frames; tasks that waited for each other
- **Options to compare:** a stronger model for screens; smaller tasks for large screens; shared libraries in the first
  task; joining each task as soon as it is ready; the measures of the frames written in the plan
- **Could have been caught by:** the size of each task in the plan

## L-63 · T-8 follow-up of the review (L-60), the form in two steps

- **When:** 2026-12-29T02:09:32-03:00
- **Type:** task done
- **What happened:** the items of the review are done, in the code and the tests, not on an emulator.
  1. Back: the form, the task and the details pop only the screen that asked, and only while it is the current one
     (`popBackStackIfCurrent`). The back is never dropped for a screen that is not resumed.
  2. Keyboard: `imePadding` is removed from the first step. The Scaffold padding is consumed with `consumeWindowInsets`.
     While the keyboard is open, the button and the line of what is missing hide on both steps (`WindowInsets.isImeVisible`).
     The manifest says `adjustResize` and the activity calls `enableEdgeToEdge`: with edge-to-edge the window does not
     resize, and the keyboard reaches the content through the IME inset, which the Scaffold padding carries. Not checked on
     a device (assumption S-18).
  3. "Write your own" asks for the focus once for each opening. The flag is saved with the screen, so a theme change does
     not take the focus again (what I chose).
  4. A text still open for one question is confirmed as its answer when another question opens. Tested (S-17).
  5. The small title ("Make it easier", 18 sp, `subtitle1`) shows once the large title scrolled away. `TopBar` got a
     `titleStyle` parameter with headline4 as default.
  6. Going back a step slides from the left; going forward from the right.
  7. `TaskEntryNavigation` keeps the form entry with `remember(backStackEntry)` and finds it with
     `hasRoute<HabitForm>()`, imported from `NavDestination.Companion`.
  9. Gaps measured in frame 2a (metadata, `111:2331`): title to fields 21, name to goal 12, fields to Color 28, Color
     label to its row 10, Color to Days 28, Days label to its row 12, Days to Time 28, Time label to its field 10.
     The Time section keeps its own inner spacing, which I did not change (it is shared with the task screen).
  10. Tasks use `StepRowGroup` and `StepRow`, as in the details. `TaskRow` is deleted.
  11. "Your plan" (frame 3d, metadata `111:3225`): the label is `onContainer` (#0B4F8A, sampled), the value `onSurface`,
     the prefix comes from the string with an empty value, so the strings of the spec are not changed. Each line
     appears in 250 ms. The background is the habit's `container`, see S-19.
  12. `tween` is imported.
  13. C-9: a test changes each field alone (name, goal, color, days, time, the three answers, a task, a typed text) and
     asks for each one.
  14. C-2: the four rows of the table are tested on the button and the missing line.
  15. UI tests: options per question and their change with the name, the plan with the written answer and after clearing it,
     "Try again", the field in use above the keyboard.
  16. C-26 test: `ThemeChangeTest` changes the theme in both steps, with answers, a task and an open own field with text.
  17. Database: the tasks come back in the order they were added, also after one is edited, with times and IDs that would
     sort them another way.
  18. Maestro: `03-create-habit` (C-1 with the starting values, the arrow and the back of the phone),
     `03-everything-is-saved` (C-3, C-20 at 18:00 with the task at 07:00, C-24 at 08:00 with killApp),
     `03-closed-by-the-system` (killApp after Home, with an answer and a task), and the sample habits of
     `03-delete-habit` and `03-tasks-from-details` set purple and weekdays. Tap before typing in every field.
  Previews: every composable that draws has one: `NewHabitStep` (empty, filled, keyboard open, dark),
  `MakeItEasierStep` (nothing selected, filled, could not save, saving, keyboard open, dark), `AnswerQuestion`,
  `TasksSection`, `YourPlan`, `PlanLine`, `HabitFormScreen`. `HabitFormRoute` has none: it is the route.
- **Evidence:**
  - `sh gradlew ktlintFormat`: BUILD SUCCESSFUL
  - `sh gradlew ktlintCheck testDebugUnitTest assembleDebug assembleDebugAndroidTest`: BUILD SUCCESSFUL, 90 unit tests,
    0 failures, 0 errors
  - `sh gradlew :app:testDebugUnitTest --rerun` ten times on `HabitFormViewModelTest` (25), `TaskEntryViewModelTest` (15),
    `NavigationGuardTest` (3) and `PopIfCurrentTest` (3): 46 tests, 0 failures in every run
  - `theContinueRowsOfTheTable` failed once before the fix, because the state is updated on the main thread after the
    change; the test now waits for the value
- **Frames compared (only the ones opened):** `2a` light (metadata and the pixels of the left column), `2b` light (image),
  `3b` light (image and metadata), `3d` (metadata and the pixels of the plan). Differences found: the gaps above; the plan
  background is `#B3DDFF`, which is `container`, not `surface` (`#E6F4FF`); the small title is 18 sp at 56 dp from the left.
- **Not run:** the instrumented tests (`LargeFontTest`, `NewHabitStepTest`, `MakeItEasierStepTest`, `ThemeChangeTest`,
  the database test in `data`) and the four Maestro flows: they run after T-11, on the emulator. The tags of the text
  fields (`NewHabitNameTextField`) follow the field rule, which the tests have not checked on a device.
- **Could have been caught by:** the tests above on the emulator, after T-11

## L-64 · The second version of T-8 still lets the keyboard cover the field, and some of its tests cannot pass

- **When:** 2026-12-29T02:11:04-03:00
- **Type:** problem
- **What happened:** the full check passes, and reading commit `8d26b4b` shows what it does not catch:
  - the keyboard: the padding of the `Scaffold` has only the bars of the system, and not the keyboard. With `imePadding`
    removed, the keyboard covers the field in use on both steps. S-18 said the opposite, and was removed
  - a suggestion already selected disappears from the options when the name changes. The plan says that the options are the
    suggestions, the selected answer and the written one. The UI test of C-5 expects the wrong behavior
  - "Your plan" uses the wrong color. The pixels of frames 3d and 3e are `#E6F4FF`, the `surface` of the habit. The value
    `#B3DDFF` is of the button "Add task", above it. S-19 was removed
  - the test of C-26 keeps the draft outside the theme, so it cannot fail. The plan asks for the real theme of the phone
  - some UI tests scroll to buttons that are outside the part that scrolls, or look for texts that the sample data does not
    have, so they would fail on the emulator. The flow of C-3 chooses the color and the days on the second step
- **Decision:** it is the second time that the keyboard is wrong after a fix, so the rest of T-8 goes once to a stronger model
- **Evidence:** `Scaffold.kt` and `SystemBarsDefaultInsets.android.kt` of material3 1.3.1, where `contentWindowInsets` is
  `systemBars`; the pixels of the frames; the code. The full check run again: passed, 91 unit tests, 0 failures
- **Could have been caught by:** running the UI tests of the task on an emulator, which the plan leaves for after T-11

## L-65 · T-8: the keyboard, the options, the plan, the gaps and the tests that L-64 lists

- **When:** 2026-12-29T04:19:00-03:00
- **Type:** task done
- **What happened:**
  1. Keyboard: the content of the form has `imePadding` after it consumes the padding of the `Scaffold`, so the bar of
     navigation is not counted twice. `keepInViewWhileFocused` brings the name, the goal and "Write your own" into view
     when the keyboard opens, when their size changes and, for "Write your own", when its animation ends.
  2. Options: `withOwnAnswer` takes the whole answer, and adds the selected and the written one, once each.
     `MakeItEasierStepTest.eachQuestionShowsItsOwnOptions` now expects what C-5 says.
  3. "Your plan" uses the `surface` of the habit.
  4. `ThemeChangeTest` runs `MainActivity`, changes the night mode of the phone in the second step, expects a new activity,
     dark pixels and everything filled in, and puts the night mode back in the `after` of a rule.
  5. UI tests: no `performScrollTo` outside the scrolling column; "Try again" is tapped; the texts looked for are on the
     screen; `LargeFontTest` draws each step in its own test (two scrolling steps inside another scrolling column cannot
     be measured), and compares also what is out of sight. The keyboard test with a box of 200 dp is replaced by
     `KeyboardTest`, with the real keyboard, one field of each step.
  6. Maestro: whole texts; fields tapped by ID before typing; Enter closes the keyboard; color and days on the first step;
     C-8 proves the answers by the lines of "Your plan" and the task, with the arrow and the back; C-10 opens again with
     `stopApp: false`; C-23 now changes the time of the task, and did not before.
  7. Gaps: the top bar of the form is 52 high, so the content starts at 104; the touch areas of the options and days are
     left out of the gaps; line heights of the frames; "Every day" is 14 sp bold; the label "Time" is 18 sp with 10 to
     the field, also on the task screen; 24 between the content and the message or the button.
  8. `TimeSection` has a preview. The other composables that were changed already had one.
- **Evidence:**
  - `sh gradlew ktlintFormat`: BUILD SUCCESSFUL
  - `sh gradlew ktlintCheck testDebugUnitTest assembleDebug assembleDebugAndroidTest`: BUILD SUCCESSFUL, 97 unit tests,
    0 failures, 0 errors
  - `HabitFormDraftTest`, before the fix of the options: `aSelectedSuggestionOfAnotherGroupStaysAsAnOption` and
    `theSelectedAndTheWrittenAnswerBothStay` failed; after it, the class passed
- **Frames compared:** metadata of `2a`, `3b`, `3d`, `3e` and `4a`; images of the light `2a`, `2b`, `3b`, `3d` and `4a`.
  On `4a`, the label and the field of the time match. Sizes were compared in the code, not measured on a device.
- **Not run:** the instrumented tests (`MakeItEasierStepTest`, `NewHabitStepTest`, `LargeFontTest`, `ThemeChangeTest`,
  `KeyboardTest`, the database tests) and the Maestro flows. The fix of the keyboard was not seen on a device.
- **Found, outside T-8:** by the code, the content of the task screen starts 28 lower than in `4a` (top bar of 64 and 16
  of padding, against 104), and its groups are 24 apart, against 28.
- **To check on the emulator:** typing a time such as "0700" in "Type the time" depends on how the picker of Material moves
  from the hour to the minute, and was only read in its code. Minutes other than 00 may not arrive, so no flow asserts one.
  Also the selectors by ID, and whether `killApp` with `stopApp: false` restores the screen.
- **For T-10:** C-26 in the edit, and in `03-everything-is-saved` the goal and the color are read back only by editing.
- **Assumptions:** S-20 to S-23
- **Could have been caught by:** the tests above on the emulator, after T-11

## L-66 · The task screen is lower and tighter than its frame

- **When:** 2026-12-29T04:19:46-03:00
- **Type:** problem
- **What happened:** by the code, the content of the task screen starts 28 dp lower than in frame 4a, and its groups are 24 dp
  apart and not 28. T-10 fixes it, with the same top bar and measures of the form.
- **Evidence:** found by the agent of `fdd971e`, comparing the code with the frame. Not measured on a device
- **Could have been caught by:** the review of T-6, which compared the order of the parts and not every gap

## L-67 · Tests written for the emulator were not run for eight tasks

- **When:** 2026-12-29T04:19:46-03:00
- **Type:** finding
- **What happened:** the plan runs the UI, database and Maestro tests only after T-11. In T-8, several of them could not pass, or
  could not fail, and only reading them showed it (L-64). Other tasks may have the same.
- **For the retro:** with L-62, compare one more option: running the UI tests of a screen on the emulator when its task ends
- **Evidence:** L-64
- **Could have been caught by:** one run of the tests of each task on an emulator

## L-68 · T-10 done: the pencil edits the habit in the same form

- **When:** 2026-12-29T04:32:05-03:00
- **Type:** task done
- **What happened:**
  1. `HabitForm(habitId: String?)` is a route. The pencil of the details calls `navigateOnce(HabitForm(habitId))`. The list opens a new habit with `HabitForm()`.
  2. The view model reads `habitId` from the SavedStateHandle. If the form has no draft yet, it loads the saved habit once into the initial draft and into the draft, both kept in the SavedStateHandle. A new view model finds them and never loads again. While it loads, the route shows the loader and nothing can be saved. If the habit cannot be read or no longer exists, the dialog of the details appears and "OK" leaves the form.
  3. Saving keeps the habit's `createdAt`, each task's own `createdAt`, and the task IDs. A task's `updatedAt` changes only when its name or time changes. Goals are not sent: the repository does not change them on save. `toHabit` no longer uses `now` as `createdAt`.
  4. A saved name over 40 characters is kept whole. Once edited, the message of 7b shows and "Continue" waits. A saved goal or answer over its limit is kept whole too.
  5. A saved answer that is not among the suggestions of its question is the person's own: it is written and selected, so it stays an option after a clear. A saved suggestion is only selected. The suggestions come from `HabitSuggestions`, a new interface bound by Hilt, which reads the same arrays as the step.
  6. After a save the app goes back to the details, which read the new values. "Discard" goes back and changes nothing.
  7. The rename dialog is deleted: its type, its callbacks, the component `InputDialog.kt`, `DialogResources.InputDialog`, `DialogCallbacks.InputDialog`, and the two `rename_habit_dialog_*` texts in both languages. Its UI test parameters are removed.
  8. The task screen starts at 104 like the form (top bar of 52, no extra padding). Its groups are 28 apart; the title and its line are 3 apart, and the title block is 21 from the field, as in 4a and 4c. "Save task" and "Delete task" are 12 apart, as in 4c.
  9. Previews: `HabitFormScreenEditPreview` (7a), `HabitFormScreenEditNameTooLongPreview` (7b), `HabitFormScreenEditSecondStepPreview` (7c), with `Mocks.habitFormDraft_edit`, `_editNameTooLong` and `_editSecondStep`. `NewHabitStep` shows "Edit habit" in edit mode, and the name field shows its message from the draft.
  - The pencil's TalkBack label is "Edit habit", as the App texts table says.
  - Tests written, and their results are below. Not run: the emulator tests (see "Not run").
- **Evidence:**
  - `sh gradlew ktlintFormat`: BUILD SUCCESSFUL
  - `sh gradlew ktlintCheck testDebugUnitTest assembleDebug assembleDebugAndroidTest`: BUILD SUCCESSFUL. 116 unit tests in `app` and `data`, 0 failures, 0 errors, 0 skipped
  - `sh gradlew :app:testDebugUnitTest --rerun` ten times on `HabitFormViewModelTest` and `HabitFormDraftTest`: 50 tests, 0 failures in every run
  - Mutation check: `createdAt = now` in place of the saved creation date makes `editChangesOnlyTheDaysAndKeepsTheRestOfTheHabit` and `editKeepsItsTasksWhenTheNameChanges` fail. The file was restored, and the check passes again
  - Unit tests added: C-12 (only the days change), C-22 (the tasks keep their IDs and dates), each task's own dates, C-9 in an edit (each change alone asks, no change leaves at once, "Keep editing" and "Discard"), C-10 in an edit and in a new habit (a new view model with the same SavedStateHandle keeps the draft, though the repository returns the old habit), a long name kept and edited, a long saved goal and answer, a saved answer that is not a suggestion, a failed save of an edit, two quick taps on an edit, a habit that cannot be read or no longer exists, and a load in progress where nothing can be saved. `HabitFormDraftTest` adds the name rule, the answers and the dates
  - Frames opened (light): `7a`, `7b`, `7c`, `4a`, `4c`. Metadata read: `4a` (`111:3479`) and `4c` (`111:3680`). Not opened: the dark frames, `4b`, `5a`, `6a`
  - Gaps compared from the metadata of 4a and 4c, which agree: content at y 104, title block 62 high with the line at 42, fields at 83 (21), time at 179 (28), label to field 10, "Save task" to "Delete task" 12. Not measured on a device
- **Not run:**
  - The emulator tests, which run after T-11: `ThemeChangeTest` (the new edit case, and the existing case), `EditHabitStepTest` (7a and 7b), the three new cases in `LocalHabitsRepositoryTest`, and the existing UI tests of the details that I changed (`HabitDetailsAnswersTest`, `HabitDetailsHeaderTest`)
  - The Maestro flows `03-edit-habit.yaml` (new) and `03-everything-is-saved.yaml` (C-3 part after the restart): written, not run
  - The form on a device: the restored argument `habitId` after the system closes the app, the keyboard and the gaps of the task screen
- **Assumptions:** S-24, S-25, S-26
- **Could have been caught by:** the tests above on the emulator, after T-11. For the task screen, the comparison of each gap with the frame at the time of T-6, not in L-66 after T-8

## L-69 · Correction of L-68: the tests and flows written for the emulator had mistakes

- **When:** 2026-12-29T04:38:02-03:00
- **Type:** correction of L-68
- **What was wrong (found when the tests were read against the code, none run):**
  - `ThemeChangeTest`, edit case: a new habit starts with all seven days, so tapping Saturday turned it off, and the final check asserted it selected. Fixed: Saturday is not selected, Sunday is. The activity was read after the theme change and could miss a recreation that had already happened. Fixed: it is read before. The light start is asserted in both cases. The edit now saves a habit with a selected answer and a task, and checks the answer, the task, the plan line, the color and the time after the change. The shared steps are helpers
  - `03-edit-habit.yaml` C-12: after the save the app shows the details, not the card line. Fixed: the details' own texts are asserted (days, time, answers, task, trigger), and the card line "Weekdays · 07:00 · 1 task" is asserted after going back to Habits. The habit also gets a goal, purple and a written answer, and the form is checked after the edit
  - `03-edit-habit.yaml` C-10: the app was killed without going to the background first. Fixed: `pressKey: Home`, then `killApp`, then `launchApp` with `clearState: false` and `stopApp: false`, as in `03-closed-by-the-system.yaml`
  - `03-edit-habit.yaml` C-9: after "Discard" only the name was checked. Fixed: the days, the trigger and the task are checked too
  - `03-everything-is-saved.yaml`: the header said the goal and the color are read back in `03-edit-habit`. Fixed: the header points to the edit after the restart in this flow
- **Review of the flows and of `EditHabitStepTest` against the code (findings):**
  - Both flows open the right screen at each step, and each text is whole in the flow (Maestro matches whole text). `Weekdays · 07:00 · 1 task` is the card line from `HabitCard`; the details show the days and the time as separate texts
  - The goal is not shown on the details: it is checked only in the form
  - Back: on the second step it goes to the first one at once and confirms a written answer that is open (`confirmOpenOwnField`). It does not close the keyboard first. The keyboard leaves when the field leaves the screen. On the first step, Back asks "Discard changes?" only when something changed. The flows close the keyboard with Enter before a Back, except the C-10 step, which goes to Home
  - `EditHabitStepTest`: the texts, the message and the draft constant exist. 7a asserts Continue is enabled, but `assertIsEnabled` also passes when the button is below the fold. Not changed: a check that Continue is on screen needs a run first
  - No app bug found. The app code is not changed in this correction
- **Evidence:**
  - `sh gradlew ktlintFormat`: BUILD SUCCESSFUL
  - `sh gradlew ktlintCheck testDebugUnitTest assembleDebug assembleDebugAndroidTest`: BUILD SUCCESSFUL. Unit tests run again: 115 in `app` and 1 in `data`, 0 failures, 0 errors, 0 skipped. `assembleDebugAndroidTest` compiles the changed `ThemeChangeTest`
- **Not run:**
  - `ThemeChangeTest`, `EditHabitStepTest`, `LocalHabitsRepositoryTest`, `HabitDetailsAnswersTest`, `HabitDetailsHeaderTest`: compiled, not run (no emulator)
  - The Maestro flows `03-edit-habit.yaml` and `03-everything-is-saved.yaml`: changed, not run. The Maestro check of the selected state uses `selected: true`, not run yet
- **Assumptions:** none new
- **Could have been caught by:** reading each test and flow against the screen it drives before the commit, and running the emulator tests in T-11

## L-70 · T-12 done: each composable of this spec that draws something has a preview

- **When:** 2026-12-29T04:43:30-03:00
- **Type:** task done
- **What happened:** the composables that this spec created or changed, that draw something and had no preview of
  their own, now each have one, as L-61 asks. Only previews, their imports and one sample habit in `Mocks`
  (`habitUIData_withAnswers`) changed. No existing line was removed. The previews are private, at the end of each
  file inside `//region --- Preview ---`, inside `HabitTrackerTheme`, with data from `Mocks` or from string
  resources. No dark previews were added. The previews were not rendered: nobody has looked at them yet.
  - `BottomBar.kt`: `HabitTrackerBottomBar` is `HabitTrackerBottomBarPreview`; `HabitTrackerNavigationBar` is
    `HabitTrackerNavigationBarPreview`
  - `HabitCard.kt`: `Header` and `Detail` are both in `HabitCardPartsPreview`
  - `DayOfWeekPicker.kt`: `DayOfWeekItem` is `DayOfWeekItemPreview`
  - `GenericDialog.kt`: `Title`, `Description`, `Buttons` and `DialogButton` are in `GenericDialogPartsPreview`
  - `TimePickerDialog.kt`: `Content`, `Header`, `Footer`, `ToggleModeIcon` and `Buttons` are in
    `TimePickerDialogPartsPreview`
  - `TextField.kt`: `Counter`, `Placeholder` and `Label` are in `HabitTrackerTextFieldPartsPreview`
  - `OptionChip.kt`: `ChipContent` is `ChipContentPreview`
  - `TopBar.kt`: `Title`, `CollapseIcon`, `BackButton` and `AddButton` are in `TopBarPartsPreview`
  - `TaskEntryScreen.kt`: `Content` is `TaskEntryContentPreview`
  - `ConfirmTaskButton.kt`: `ConfirmTaskButton` is `ConfirmTaskButtonPreview`
  - `HabitDetailsScreen.kt`: `SuccessContent` is `SuccessContentPreview`, `Dialogs` is `DialogsPreview`,
    `DeleteButton` is `DeleteButtonPreview`
  - `details/composables/HabitDetailsSection.kt`: `DetailsSection` is `DetailsSectionPreview`
  - `details/composables/Header.kt`: `Header` is `HeaderPreview`
  - `details/sections/AnswersSection.kt`: `AnswersSection` is `AnswersSectionPreview`
  - `details/sections/TasksSection.kt`: `TasksSection` is `TasksSectionPreview`, with tasks and with none
  - `HabitsListScreen.kt`: `AddHabitButton` is `AddHabitButtonPreview`, `HabitsList` is `HabitsListItemsPreview`,
    `NoHabitsPlaceholder` is `NoHabitsPlaceholderPreview`, `Content` is `HabitsListContentPreview`
  - Left out, with the reason: the routes (`TaskEntryRoute`, `HabitDetailsRoute`, `HabitFormRoute`,
    `HabitsListRoute`), they need a view model. `HabitTrackerApp` and `HabitTrackerTheme`, as the task says.
    `DialogWindowStyle` and `StatusBarIcons`, as the task says, because they draw nothing. `rememberAppState` is a
    state holder. `tabLabelStyle` and `timePickerColors` return values. `suggestionWords`, `genericDialog`,
    `genericTryAgainDialog`, `deleteDialog`, `discardDialog`, `deleteTaskDialog`, `getDialogResources`,
    `loadHabitFailedDialog`, `deleteHabitDialog` and `loadFailedDialogResources` return resources or data.
  - Found by the script, not changed: `OptionGroup` (its `OptionGroupPreview` calls it) and `StepRowGroup` (its
    `StepRowPreview` calls it). The script did not see calls with a trailing lambda.
  - `DeleteTaskButton` is not in the diff against `develop`, so this spec did not create or change it and it is left out.
- **Evidence:**
  - `sh gradlew ktlintFormat`: BUILD SUCCESSFUL. The first `ktlintCheck` run failed on one missing import in
    `TextField.kt`; it was fixed and the full check then passed
  - `sh gradlew ktlintCheck testDebugUnitTest assembleDebug assembleDebugAndroidTest`: BUILD SUCCESSFUL. Unit tests of
    `app`: 115 run, 0 failures, 0 errors, 0 skipped. `data`: 1 test, from the earlier run, up to date
  - `git diff`: 17 files and 516 added lines, no removed line (`git diff -U0 | grep '^-'` is empty)
- **Not run:** the previews in the preview panel or on the emulator; the emulator tests, which are T-11
- **Assumptions:** none new
- **Doubts:**
  - The two older previews of `BottomBar.kt` (`HabitTrackerNavigationHomeTabSelectedPreview` and
    `HabitTrackerNavigationProfileTabSelectedPreview`) have only commented code and draw nothing. They were not changed.
  - Some preview data that existed before is in Portuguese in Kotlin: `GenericDialogPreviewData`,
    `HabitTrackerTextFieldPreviewData` and `MockConstants`. They were not changed. The new texts are English sample
    data or string resources.
  - A dialog is a separate window, so `DialogsPreview` and the dialog part of `GenericDialogPartsPreview` may not show
    in the preview panel. Not checked.

## L-71 · T-11 done: the old texts, components and previews are removed, and the screens are recorded

- **When:** 2026-12-29T04:56:40-03:00
- **Type:** task done
- **What happened:** the last task of the spec. Deleted: the 15 texts of "No longer used" (the `add_habit_screen_*`, `habit_details_screen_*`, `task_entry_screen_*` and the other keys listed in the spec) from `values/strings.xml` and `values-pt/strings.xml`, with the old-texts block at the end. A search of the whole project, tests included, found no other text without a use. Deleted code: `containerStrong` (with its three colors `vividGreen200`, `vividBlue200`, `vividPurple200`, and `red500`, which only the old code read), `labelIconResId` and the icon of `Label` in `TextField.kt`, `DIUtils.kt` (`activityHiltViewModel`, used only by the old details screen), `TaskEntryUIData.updateTime` and `getValidDataAndPerformAction` (used only by the old task view model), the two older previews of `BottomBar.kt` that held only commented code, and the drawables `ic_alert_16dp`, `ic_clock_16dp`, `ic_habits_16dp`, `ic_plus_16dp` and `ic_repeat_16dp`, which only the old screens used. Portuguese sample data is now English in `GenericDialog.kt`, `TextField.kt` and `MockConstants.kt`.
  - Added `app/src/androidTest/java/com/example/habittracker/ui/language/EnglishScreensTest.kt` (C-30). It sets the app to `en-US`, walks through the new habit, its two steps, a task, the details, an edit and the three dialogs of discarding, deleting a task and deleting a habit, and checks every text and TalkBack description against the English texts of the app, the day names, times and numbers, and the texts the test typed. It puts the language back in a rule, also on failure.
  - Added `.maestro/03-every-screen.yaml` (C-16, C-18, C-27, C-30), which takes an image of each frame from 1a to 7c and of 8a to 8d, named with the frame, the theme and the font size. The header says how to run it four times, with the theme and the font set from outside. It cannot reach 3e and 7b; the header says so.
  - Added `.maestro/03-update-from-version-1.yaml` (C-13). The header says how to prepare the habits with develop's app and how to install the new one over it without clearing data. The flow does not clear the state.
  - Left unchanged: `criteria.json` already names these files.
- **Evidence:**
  - `sh gradlew ktlintFormat`: BUILD SUCCESSFUL.
  - `sh gradlew ktlintCheck testDebugUnitTest assembleDebug assembleDebugAndroidTest :app:lintDebug`: BUILD SUCCESSFUL. Unit tests of `app`: 115 run, 0 failures, 0 errors, 0 skipped, the same number as after T-12.
  - The check of the texts: each string in `values/strings.xml` is used by the code, the tests or the flows (none unused). `values/strings.xml` and `values-pt/strings.xml` have the same 98 keys, with no Portuguese outside the suggestion words, which are Portuguese on purpose.
  - Lint, `UnusedResources` (11 left, none from this spec's files except the one listed below) and `MissingTranslation` (0). The left ones: the `colors.xml` values of the template (`purple_200`, `purple_500`, `purple_700`, `teal_200`, `teal_700`, `black`, `white`), `ic_launcher_background` and `ic_launcher_foreground`, which the template created and this spec did not change, and `dialog_text_save`, which is kept because `AppTextsTest` checks it against the App texts table.
- **Not run:** the emulator tests, `EnglishScreensTest` among them, and the Maestro flows: `03-every-screen` in its four runs and `03-update-from-version-1` after the install over develop's app. The app was not opened on an emulator. `03-edit-habit` and `03-everything-is-saved` were not run either. The previews were not rendered.
- **Assumptions:** S-27 (the test restores the language with the reset command, not verified on the emulator), S-28 (the flow's long name and the frames it leaves out), S-29 (the palette values removed)
- **Doubts:**
  - `EnglishScreensTest` types into "Write your own" with `isFocused()`. If the field does not get the focus after the tap, the step fails and the test must be fixed, not the app.
  - The lint text report says `dialog_text_save` is unused, but `AppTextsTest` needs it. Either the table of the spec is wrong about it, or the key is kept only for the test: the requester should decide.
  - `daysOfWeek_weekDays`, `daysOfWeek_allDays`, `toHabitTask`, the `TestTagState.appendTo*` helpers and the other raw palette colors were not used before this spec either, so they are not removed.
  - The check of the 40-character name in `03-every-screen.yaml` is the only one that goes to 200% with a long name. Frame 7b is not reachable in the app.

## L-72 · First run on the emulator: the add button has no name for TalkBack

- **When:** 2026-12-29T04:58:07-03:00
- **Type:** problem
- **What happened:** with no habits, "Add habit" is an extended button. Material hides the text of that button from TalkBack and
  expects the name in the icon, which has none. Someone who uses TalkBack does not know what the button does.
- **Evidence:** commit `df1ccc5`, Android 14, `HabitsListCardTest.noHabitsShowsTheInvitationAndTheAddButtonWithItsText` fails;
  `FloatingActionButton.kt` of material3 1.3.1 uses `clearAndSetSemantics` on the text
- **Could have been caught by:** running the UI tests of T-7 when it ended

## L-73 · The time of the details gets smaller with a large font

- **When:** 2026-12-29T04:58:07-03:00
- **Type:** problem
- **What happened:** the header divides the largest size by the scale of the font. Since Android 14 the scale is not the same for
  every size, so at 200% the time has 37.5 dp, smaller than the 52 of the normal font, and not 57.
- **Evidence:** `HabitDetailsHeaderTest.theTimeStopsAt57AndTheDaysAt24AtTwiceTheFontSize`, expected 149.6 px and got 98.4 px, at
  2.625 px for each dp. The code is `capped` in `Header.kt`
- **Could have been caught by:** running the UI tests of T-9 when it ended

## L-74 · Enter on a physical keyboard also presses the arrow of the form

- **When:** 2026-12-29T04:58:07-03:00
- **Type:** problem
- **What happened:** Enter in a field ends the typing, the focus goes to the arrow, and the same key presses it. The form asks to
  discard, and the task screen may close. The keyboard of the screen does not send this key. The flows do, and stop there.
- **Evidence:** the flows 03-discard, 03-closed-by-the-system and 03-everything-is-saved end with the arrow pressed and "Discard
  changes?" open. 03-create-habit ends on the second step, without the task. The cause is read from the screens, not proven
- **Could have been caught by:** running the flows of T-8 when it ended

## L-75 · Five tests of large fonts say that whole texts are cut

- **When:** 2026-12-29T04:58:07-03:00
- **Type:** problem
- **What happened:** `hasVisualOverflow`, read from the semantics, compares the width of the text with all the width it could use. So
  every short text counts as cut.
- **Evidence:** `LargeFontTest` (3) and `HabitsLargeFontTest` (2) fail on texts such as "Name". `ParagraphLayoutCache.kt` of foundation
  1.7.6, in `slowCreateTextLayoutResultOrNull`
- **Could have been caught by:** running the UI tests of each task when it ended

## L-76 · What the first run shows about speed

- **When:** 2026-12-29T04:58:07-03:00
- **Type:** finding
- **What happened:** 20 of 20 database tests and 54 of 61 UI tests passed at `df1ccc5`. The UI tests ran in a few minutes, and
  found in one run what several readings of the code had not.
- **For the retro:** evidence for the option in L-67
- **Could have been caught by:** nothing to catch

## L-77 · Option rows touched each other with a large font

- **When:** 2026-12-29T06:02:47-03:00
- **Type:** problem
- **What happened:** at 200% the chips of one row grow past the 48 dp of their touch area, so the rows of options had no space
  between them. Frame 8c shows them apart. Fixed with 6 dp above and below each chip, which keeps the 100% look.
- **Evidence:** the images of `03-every-screen` at 200%, and `LargeFontTest.theRowsOfOptionsStayApartAtTwiceTheFontSize`, which
  failed before the fix (42 px, at least 73.5 expected)
- **Could have been caught by:** a preview or a UI test at 200% of a group with two rows, when the chips were built

## L-78 · T-13 progress: what passes, what is left and what took the time

- **When:** 2026-12-29T06:02:47-03:00
- **Type:** finding
- **What happened:** first commit of the fixes of L-72 to L-75 and L-77, before the final check.
  - L-74 is now proven: the log showed "done" of the field and, 9 ms later, the click of the back arrow. The new `EnterKeyTest`
    failed for the name of the habit and of the task without the fix.
  - L-75: the tests now measure each text again (`ui/utils/TextCut.kt`), and `TextCutTest` shows that a text cut on purpose in
    width, height or lines still counts as cut.
- **Passes:** `ktlintCheck testDebugUnitTest assembleDebug assembleDebugAndroidTest` (115 unit tests); 20 database tests; the
  classes `EnterKeyTest`, `TextCutTest`, `LargeFontTest`, `HabitsLargeFontTest`, `HabitsListCardTest`, `HabitDetailsHeaderTest`
  and `EnglishScreensTest`, each run alone. Flows `03-create-habit`, `03-discard`, `03-closed-by-the-system`,
  `03-everything-is-saved`, `03-edit-habit`, `03-delete-habit`, `03-tasks-from-details`, `03-opening` (light), `03-every-screen`
  (light and dark, 100% and 200%), `03-update-from-version-1` and `03-app-language` (English, Portuguese, Spanish).
- **Fails:** nothing at the last run of each.
- **Left:** all UI tests in one run, `03-opening` in dark, and the flows again on the final code. The flows before
  `03-update-from-version-1` ran before the fix of L-77.
- **Time:** all UI tests, about 2 to 3 minutes (170 s with 61 tests, 112 s with 70). Database tests, 4 s. Flows, in seconds:
  create-habit 100, discard 33, closed-by-the-system 68, everything-is-saved 117, edit-habit 162, delete-habit 104,
  tasks-from-details 111, opening 5, every-screen 178 to 207 in each of four runs, update about 11, app-language about 10.
- **What cost the most:** repeating flows and classes after test-side mistakes (`EnglishScreensTest`, `selected` against
  `checked`, scrolling at 200%), and preparing by hand the old version's data and the languages of the phone.
- **For the retro:** a script that prepares those two, and running each class when its task ends.

## L-79 · Enter from a physical keyboard sometimes does nothing in "Write your own"

- **When:** 2026-12-29T06:43:58-03:00
- **Type:** problem
- **What happened:** after the fix of L-74, the same check failed twice on the final code. The field stays open with the typed
  text. In the flow it was still open many seconds later, so it is not only a late check.
- **Evidence:** `EnterKeyTest.enterInTheOwnAnswerOnlySelectsIt` failed in one full run of the UI tests, at `1e7fc82`, before the
  test waited for the release of the key; it passed in the runs after. `03-delete-habit` failed at `c0d6b24`: "Dinner" stays in
  the field after `pressKey: Enter`, and "Save habit" never shows. The same flow had passed earlier in T-13. No crash.
- **Not proven:** the cause. Two hypotheses: the keyboard app keeps the key to itself (it is still composing the word), or the
  field gets the press and not the release, and the fix of L-74 acts only on the release.
- **Could have been caught by:** repeating the flows with own answers several times when L-74 was fixed

## L-80 · T-13 stopped: the same check failed twice after a fix

- **When:** 2026-12-29T06:43:58-03:00
- **Type:** blocked
- **What happened:** stopped on L-79, with no further change to the app. Tried: the fix of L-74 in `TextField.kt`, then a test
  that waits for the release of the key.
- **Missing decision:** whether to go on with the fix of Enter. Suggestion: log the key events of the field, repeat
  `03-delete-habit` until it fails, and see which event arrives. If only the press arrives, act on the press and keep the focus
  from moving to the arrow.
- **Results:** `ktlintCheck`, 115 unit tests (0 failures), `assembleDebug`, `assembleDebugAndroidTest`: passed. 20 database
  tests: passed. UI tests: 70 of 71 in the last full run, at `e7fdf88`; the one that failed, in `ThemeChangeTest`, scrolled while
  the keyboard came up, and its class passed twice after the test was changed, at `c0d6b24`. No full run after that change.
- **Flows at `c0d6b24`:** passed `03-create-habit` (115 s), `03-discard` (46 s), `03-closed-by-the-system` (82 s),
  `03-everything-is-saved` (132 s), `03-edit-habit` (172 s), `03-tasks-from-details` (126 s), `03-opening` light (16 s) and dark
  (17 s). Failed `03-delete-habit` (135 s).
- **Flows run before it, after the app's last change, not repeated:** `03-update-from-version-1` and `03-app-language` in
  English, Portuguese and Spanish (the only language of the phone; with Portuguese second in the list, Android shows Portuguese).
- **Not run on the final code:** `03-every-screen`. Its four runs passed before the fix of L-77, so no image shows that fix.
- **Time:** all checks and tests in one Gradle run, about 5 minutes; all UI tests, about 3.5 minutes; `ThemeChangeTest` with
  `--rerun-tasks`, 2 minutes. What cost the most: repeating runs after tests that depend on timing or on data left by another
  test, and the flows one after the other, about 14 minutes without `03-every-screen`.
- **Also learned:** `android layout` leaves a helper running that can keep the UI tests from connecting. One full run lost five
  tests to this; they passed after `am force-stop com.android.cli.interact.instrumentation`.

## L-81 · The header of the details passes under the status bar when scrolled a little

- **When:** 2026-12-29T06:43:58-03:00
- **Type:** problem
- **What happened:** at 200%, with the details scrolled a little, the time and the days go behind the clock and the icons of the
  status bar, and the white icons sit on the pale end of the gradient. The bar gets a background only after the gradient no
  longer reaches it. Not changed: it would change a screen.
- **Evidence:** the last image of the details of `03-every-screen` at 200%
- **Could have been caught by:** a frame or a criterion for the scrolled state of the details

## L-82 · The cause of L-79: sometimes only the press of Enter arrives

- **When:** 2026-12-29T06:48:22-03:00
- **Type:** finding
- **What happened:** the second hypothesis of L-79 is right. The field gets the press of Enter and not its release. The fix of L-74
  consumes the press and ends the typing on the release, so nothing happens.
- **Evidence:** a temporary copy of `f483bb7` that logs the keys, and a short flow run three times. In the run that failed, in the
  name of the habit, the log has one `KeyDown` of key 66 and no `KeyUp`. In the two that passed, each of the six Enters has both.
  In the run that failed, the keyboard app also changed "Walk" to "Call" 2 ms before the press: its correction may be what keeps
  the release. That part is not proven.
- **Not only in the own answers:** it can happen in every field that uses `HabitTrackerTextField`.
- **Suggestion:** end the typing on the press, and make the form ignore a release of Enter whose press it did not get, so that the
  arrow is never pressed. The test needs a case with the press alone and one with both. The flows can check the typed text
  after Enter, because the keyboard can correct it.

## L-83 · Why the release of Enter gets lost: the test tools press and release in the same instant

- **When:** 2026-12-29T12:54:02-03:00
- **Type:** finding
- **What happened:** the requester asked for the reason before any other change in the app. Android gives each key to the keyboard app
  first, and to the app only when the keyboard app answers. The press and the release always reach the phone, in order. When both come
  in the same instant, Gboard sometimes answers out of order, or keeps the press. Then the window of the app gets the release before the press, or
  only the release. In the first case the field never sees the release, as in L-82.
- **Evidence:** a temporary copy of `48ba26e` that logs Enter before the keyboard app, in the window and in the field, on Android 14
  with Gboard 15.8.4. How many Enters arrived out of order or incomplete:
  - `adb shell input keyevent`, with Gboard: 4 of 12. With no keyboard app: 0 of 14
  - keys injected by a test, with Gboard, held for 0 ms: 4 of 14. Held for 80 ms, as a person does: 0 of 14
- **What it means:** a person who holds the key for a moment did not see the problem in these runs. The flows see it, because Maestro sends Enter with
  no time between the press and the release. Not proven: a very slow phone, where the keyboard app takes longer to answer than the person holds the key.
- **Corrects L-82:** ending the typing on the press would not be enough, because sometimes only the release arrives. The correction
  of the text by the keyboard app is not the cause.
- **Suggestion:** keep the app as it is, and make the tests press as a person does: `EnterKeyTest` holds the key for 80 ms, and the
  flows tap the key of the keyboard on the screen, which is what most people use. It has to be tried that Maestro reaches that key.
  The other option is that the field ends the typing with whichever arrives first, the press or the release.

## L-84 · Decision: only the tests change for Enter

- **When:** 2026-12-29T12:55:10-03:00
- **Type:** decision
- **What happened:** the requester chose, in chat, to keep the app as it is and correct only the tests (L-79, L-83). T-13 goes on.

## L-85 · T-13 done: the flows end the typing with the done key of the keyboard, and all of them pass

- **When:** 2026-12-29T13:46:00-03:00
- **Type:** task done
- **What happened:** only tests changed (L-84). `app/src/main` and `data/src/main` are untouched.
  - `EnterKeyTest` now presses Enter, holds it for 80 ms and releases it, in two injected events with their own times. All its
    assertions are the same. It compiles and **did not run** (L-86).
  - The 8 flows that used `pressKey: Enter` now tap the done key of the keyboard on the screen. Maestro reaches it by
    `id: com.google.android.inputmethod.latin:id/key_pos_ime_action` (its description is "Done", or "Search" in a search
    field). The id does not change with the language, but it is the one of Gboard (S-34).
  - Where the typed text was not compared after the keyboard closed, it is now: in `03-every-screen` (name, goal, own answer
    and "ReadX") and in `03-edit-habit` ("WellnessX").
- **Evidence:** all on the code and tests of this commit, on emulator-5580 (Android 14, Gboard).
  - `ktlintFormat` (no change), `ktlintCheck testDebugUnitTest assembleDebug assembleDebugAndroidTest`: passed, 116 unit tests,
    0 failures. 4 s and 11 s, with most of the build already done
  - Flows, all passed, with no crash in the crash log of the first run of flows or of the update. Seconds: `03-create-habit` 108,
    `03-discard` 43, `03-closed-by-the-system` 79, `03-everything-is-saved` 132, `03-edit-habit` 173, `03-delete-habit` 121,
    then 125 and 120 in two more runs, `03-tasks-from-details` 119, `03-opening` light 14 and dark 15
  - `03-every-screen`: light 100% 205, dark 100% 203, light 200% 220, dark 200% 223. In the images of the second step at 200%,
    in both themes, the rows of options are apart (L-77)
  - `03-app-language`, with one language in the phone each time: English 13, Portuguese (Brazil) 15, Spanish (United States) 21,
    which shows English
  - `03-update-from-version-1`: 23, over data created on the screens of `develop` at `98de896`
- **Assumptions:** S-34

## L-86 · Decision: the emulator tests that are not Maestro are skipped for now

- **When:** 2026-12-29T13:46:00-03:00
- **Type:** decision
- **What happened:** the requester chose, by voice, to skip for now the emulator tests that are not Maestro. The database tests
  run once, on the final code, after `develop` is brought in and before the pull request. The conductor of the spec runs them.
  The UI tests stay skipped for now.
- **Without a new run:**
  - UI tests (`app/src/androidTest`, 71 in the code): last full run 70 of 71, at `e7fdf88`. The one that failed was in
    `ThemeChangeTest`; after the change to that test, its class passed twice, at `c0d6b24` (L-80). No full run since then.
  - `EnterKeyTest` with the 80 ms press: never run, with or without the fix of L-74 in `TextField.kt`. So it is not proven
    that it passes, nor that it still catches that bug. `assembleDebugAndroidTest` passed.
  - Database tests (`data/src/androidTest`, 20 in the code): last run 20 of 20 (L-80, which does not name the commit).
- **Changed since then:** `git diff --stat c0d6b24 HEAD -- app/src/main data/src/main` is empty, and so it is from `e7fdf88`,
  also with the changes of this commit. The database tests did not change either. Of the UI tests, `ThemeChangeTest` changed
  after `e7fdf88`, and `EnterKeyTest` changes in this commit.
- **What it means:** the "Proved by" of T-13 in the plan asks every UI test to pass. That part is not proven on this code.
- **Evidence:** the requester's decision, received during T-13

## L-87 · Some images of the flows are taken while the opening screen fades

- **When:** 2026-12-29T13:46:00-03:00
- **Type:** finding
- **What happened:** the two images of `03-opening` are blank, with only the color of the theme, and the three of
  `03-app-language` have faded colors and status bar icons that cannot be seen. The flows pass, because the elements are
  already there. Four seconds after opening, the app in the light theme shows dark icons, so this is not an app bug as far as
  was seen. These images are weak evidence. For the validation: record the video that `03-opening` asks for, and wait for the
  animation to end before the images.
- **Evidence:** the images of this run, and four captures taken by hand afterwards
- **Could have been caught by:** nothing to catch

## L-88 · For the retro: a helper of the Android CLI can block the UI tests

- **When:** 2026-12-29T13:46:00-03:00
- **Type:** finding
- **What happened:** `android layout` leaves a helper running that can keep the UI tests from connecting (L-80).
  `adb -s <device> shell am force-stop com.android.cli.interact.instrumentation` clears it. In this task it was run before each
  flow. A candidate for `memory-bank/emulator.md`, which was not edited.
- **Could have been caught by:** nothing to catch

## L-89 · First independent review: 3 serious problems, 7 medium

- **When:** 2026-12-29T14:00:46-03:00
- **Type:** review
- **What happened:** the whole change was reviewed at `aec58d1` against `origin/develop`, only by reading. Nothing was run. The
  conductor confirmed the three serious ones: the first and the third in the code, the second also on the emulator.
- **No problem found in:** the migration, saving, restoring after the system closes the app, the texts of both languages, security.
- **Not read with care:** the vector drawables, the font files and their license, `Mocks.kt`, the previews at the end of some files,
  the end of `03-every-screen.yaml`, the last rows of `AppTextsTest.kt`. Not compared with Figma.
- **Criteria the tests do not fully prove:** C-7 with the field open or through TalkBack, C-13 with long names, C-16 in the details, C-17
  in what the accessibility service gets, C-25 and C-29 with weak images (L-87), C-26 without a run on this commit, C-27 over the gradient

## L-90 · An open "Write your own" text replaces the option chosen after it

- **When:** 2026-12-29T14:00:46-03:00
- **Type:** problem
- **Rating:** serious. Criteria C-6 and C-7
- **What happened:** the person types an answer without confirming it, then taps a suggestion. The suggestion is selected and in "Your
  plan", but going on saves the typed text. Clearing an answer while its field is open also brings it back.
- **Evidence:** `HabitFormViewModel.onAnswerClick` leaves `ownField` open, and `confirmOpenOwnField` writes over the choice on save,
  on back and when another field opens
- **Could have been caught by:** the tests of C-6 and C-7 in the plan

## L-91 · A selected answer cannot be cleared through TalkBack

- **When:** 2026-12-29T14:00:46-03:00
- **Type:** problem
- **Rating:** serious. Criterion C-7
- **What happened:** Compose does not offer the tap of a radio button that is already selected, because it cannot be selected
  again. In the options, the second tap clears the answer.
- **Evidence:** on the emulator, `uiautomator dump` with "Wake up" selected shows `clickable=false` for it, and `true` for the
  others. `OptionChip.kt` uses `Role.RadioButton`
- **Could have been caught by:** the plan, where C-17 checks only what is announced

## L-92 · The form can get stuck when a task is opened during the save

- **When:** 2026-12-29T14:00:46-03:00
- **Type:** problem
- **Rating:** serious. Criterion C-20 and the way out of the form
- **What happened:** "Add task" or a task still opens while the habit is saved. If the save ends under the task screen, its back
  is dropped, and the form never leaves nor saves again.
- **Evidence:** `popBackStackIfCurrent` drops the back, `hasLeft` is already true and `_isSaving` stays true. `onAddTaskClick` and
  `onTaskClick` do not check the save. The timing was not seen on a device
- **Could have been caught by:** the review of T-8, which added `popBackStackIfCurrent`

## L-93 · A long name pushes the days out of the details header

- **When:** 2026-12-29T14:00:46-03:00
- **Type:** problem
- **Rating:** medium
- **What happened:** the header has a fixed height. By the measures of the reviewer, a name of 40 characters in three lines at 200%, or a
  longer one from version 1 in four lines, cuts the days, and in the second case the time too.
- **Evidence:** `Header.kt`, `HEADER_HEIGHT`. Not seen on a device
- **Could have been caught by:** a test with a name of three lines

## L-94 · A double tap on "Continue" may save without showing the second step

- **When:** 2026-12-29T14:00:46-03:00
- **Type:** problem
- **Rating:** medium
- **What happened:** "Save habit" slides to the place of "Continue" in 300 ms, and takes taps during the slide.
- **Evidence:** `HabitFormScreen.kt`, the transition of the steps. Not seen on a device
- **Could have been caught by:** the review of T-8

## L-95 · The status bar icons may turn dark over the gradient after a change

- **When:** 2026-12-29T14:00:46-03:00
- **Type:** problem
- **Rating:** medium
- **What happened:** in the light theme, when the details change to the new version of a habit, the old content leaves after the new one
  set the white icons, and puts the dark ones back.
- **Evidence:** `HabitDetailsScreen.kt`, the effect inside `AnimatedContent`. Not seen on a device
- **Could have been caught by:** the review of T-9

## L-96 · The dialog of a habit that could not be opened has a "Cancel" that does nothing

- **When:** 2026-12-29T14:00:46-03:00
- **Type:** problem
- **Rating:** medium
- **What happened:** in the edit form, "Cancel" does nothing and "Try again" leaves. The back of the phone closes it.
- **Evidence:** `HabitFormScreen.kt`, `genericTryAgainDialog()` without `onNegativeAction`
- **Could have been caught by:** a UI test that taps each button

## L-97 · Pasting a text with a line break joins the words

- **When:** 2026-12-29T14:00:46-03:00
- **Type:** problem
- **Rating:** medium
- **What happened:** "Read", a line break and "10 pages" become "Read10 pages", and the typing ends.
- **Evidence:** `TextField.kt`, `typed.replace("\n", "")`
- **Could have been caught by:** a test that pastes two lines

## L-98 · Two test names and three flows were wrong in criteria.json

- **When:** 2026-12-29T14:00:46-03:00
- **Type:** problem
- **Rating:** medium. Corrected with this entry
- **What happened:** C-14 and C-31 named tests that do not exist, and C-8, C-24 and C-31 did not name the flow that proves them.
- **Evidence:** `criteria.json`
- **Could have been caught by:** a script that checks if each file exists

## L-99 · Problems that were there before this spec

- **When:** 2026-12-29T14:00:46-03:00
- **Type:** finding
- **What happened:** the review found, already on `develop`:
  - Leaving the task screen while a task of a saved habit is being saved can cancel the save, with no message. It can lose a task.
  - The details have the same dead "Cancel" in their dialog, and "Edit task" opens empty if the task cannot be loaded.
  - Errors of the database flows are not caught in the list and in the details. The debug log is active in every build.
- **Also from the review:** L-81, the header under the status bar, is medium and goes to the requester in the pull request

## L-100 · T-14 done: the last choice is kept, a selected option can be tapped, and a save does not leave the form stuck

- **When:** 2026-12-29T14:25:13-03:00
- **Type:** task done
- **What happened:**
  - L-90: an option tapped, or cleared, with the field of its question open now wins. The field closes, and the typed text
    stays as the person's own option, not selected (S-35). A field open for another question stays open.
  - L-91: the options use `Role.Checkbox`. In Compose 1.7.6, `AndroidComposeViewAccessibilityDelegateCompat` takes the tap away
    only from a selected radio button or tab. The state ("selected" or "not selected") comes from `selected` for any role
    but tab, so it is still said once, and the role is now "check box" (S-38). The colors keep `RadioButton`.
  - L-92: while a save runs, the form does not change the draft, does not open a task and ignores the arrow and the back of
    the phone (S-36). A task confirmed on a task screen that was already open is still kept, if the save fails (S-37).
    `popBackStackIfCurrent` no longer drops the back of a covered screen: it pops when that screen is resumed again. This
    also holds for the details and the task screen, which use the same function.
  - A step at the end of `03-create-habit` types an answer, does not confirm it, taps a suggestion, saves and reads the
    details.
  - `ChoicesAccessibilityTest` has a new test that reads the `AccessibilityNodeInfo` of a selected option. It did not check
    the old role, so nothing else changed there.
- **Evidence:**
  - Failed before the fix and pass now: `anOptionTappedWithTheFieldOpenIsWhatIsSaved`,
    `anOptionTappedWithTheFieldOpenStaysWhenGoingBackOrOpeningAnotherField`, `anAnswerClearedWithItsFieldOpenStaysCleared`,
    `noTaskOpensWhileASaveRuns`, `nothingInTheFormChangesTheDraftWhileASaveRuns` and
    `aBackFromACoveredScreenPopsWhenItIsShownAgain`. For the last one the old rule was first moved, unchanged, into
    `popWhenCurrent`. Three other new tests are guards and passed before too
  - `uiautomator dump` on emulator-5580, with "Have coffee" selected: `clickable=false` before the fix, `clickable=true` after,
    with `checkable=true` and `checked=true`
  - On the committed code: `ktlintFormat` (no change) and `ktlintCheck testDebugUnitTest assembleDebug assembleDebugAndroidTest`
    passed, 125 unit tests, 0 failures
  - Flows on emulator-5580, seconds: `03-create-habit` 121, `03-discard` 43, `03-closed-by-the-system` 79, `03-everything-is-saved` 146, `03-edit-habit` 189, `03-delete-habit` 131, `03-tasks-from-details` 131; all passed, with an empty crash log. The last four passed on a second run. In the first run each failed at its first assertion, in 20 to 25 s: `clearState` removed the earlier task, Maestro started the app within the second Android gives that removal, and the system killed the new process (`Destroy timeout of remove-task` in the device log of each). In the second run the app was stopped, with a wait of 4 s, before each flow; no flow or code changed. A candidate for `memory-bank/emulator.md`, not edited
  - Not run: the UI tests, the new one included, and the database tests (L-86). The other flows run in the validation. The
    case of a save that ends under the task screen was not produced on a device
- **Assumptions:** S-35 to S-38

## L-101 · Second independent review: 1 serious problem, 2 medium

- **When:** 2026-12-29T14:29:26-03:00
- **Type:** review
- **What happened:** the fixes of T-14 were reviewed at `45be455`, only by reading. L-90 and L-91 are solved. L-92 is solved when the
  save comes first, and not when the task comes first.
- **No path found that closes two screens** with `popWhenCurrent`, which the details and the task screens also use.
- **Not read in this review:** the other screens and components, the theme, the texts, the other tests and flows, the images and
  the fonts. For those, only the first review counts. Nothing was seen on a device.

## L-102 · A task opened just before the save is lost, and the form can still get stuck

- **When:** 2026-12-29T14:29:26-03:00
- **Type:** problem
- **Rating:** serious. Criterion C-20, and the rule that the tasks of the form are saved with the habit
- **What happened:** with "Add task" and "Save habit" tapped almost at the same time, the task screen opens and the habit is saved
  under it. The task confirmed after that is lost, with no message. If the phone recreates the screen meanwhile, for example with a
  change of theme, the back that waits is gone and the form gets stuck.
- **Evidence:** `HabitFormViewModel.onSaveClick` does not know that a task is opening, and `popWhenCurrent` keeps the back only in an
  observer. Not seen on a device
- **Could have been caught by:** the plan of T-14, which only names the other order

## L-103 · Clearing the old answer while typing a new one saves no answer

- **When:** 2026-12-29T14:29:26-03:00
- **Type:** problem
- **Rating:** medium, but it came with the fix of L-90 and goes against the approved spec, so it is fixed in the same task
- **What happened:** with "Wake up" selected, the person types "Stretch" in "Write your own" and taps "Wake up" to clear it. The
  habit is saved with no trigger. The spec says that a text typed and not confirmed becomes the answer on a save. In the same way, an own answer
  that was being edited disappears from the options when it is cleared, and the spec says that it stays.
- **Evidence:** `HabitFormViewModel.onAnswerClick`, S-35
- **Could have been caught by:** the tests of T-14, which clear only with the same text in the field

## L-104 · Two proofs of C-6 and C-7 were missing in criteria.json

- **When:** 2026-12-29T14:29:26-03:00
- **Type:** problem
- **Rating:** medium. Corrected with this entry
- **What happened:** the new step of `03-create-habit.yaml` and `ChoicesAccessibilityTest.kt` were not listed.
- **Evidence:** `criteria.json`
- **Could have been caught by:** the last step of T-14

## L-105 · T-15 done: a habit is not saved while a task screen opens, and a new text stays the answer

- **When:** 2026-12-29T14:49:27-03:00
- **Type:** task done
- **What happened:**
  - L-102: from the moment "Add task" or a task is tapped until the form is shown again, the form does not save ("Save habit"
    and "Try again") and does not leave (arrow and back of the phone, S-39). The view model holds the flag, set where the task
    screen is asked for and cleared by `onFormShown`, which the route calls on each resume of its entry
    (`LifecycleResumeEffect`). It is not kept in the SavedStateHandle. A navigation that is dropped leaves the form not resumed,
    so the next resume clears the flag too. A save tapped while the form comes back is ignored and works a moment later.
  - The form stuck after a recreation: besides the save of L-102, one more path was found by reading. The arrow of the form,
    tapped while the task screen was still coming in, left the form under it, and that way back is forgotten if the screen is
    recreated. The same flag closes it. No save can end under a task screen now. `popWhenCurrent` stays as a safety net, also
    used by the details and the task screen.
  - S-37 is removed: no task can be confirmed during a save. `writeDraft` is gone, and the tasks use `updateDraft`. The test
    `aTaskConfirmedDuringASaveThatFailsIsKept` called `addTask` in the middle of a save, an order that can no longer happen. It
    was replaced by `tryAgainAskedAfterATaskStartsToOpenWaitsForTheReturn`, which also ends in a failed save that keeps the
    task.
  - L-103: a tap that only clears the answer, with a different, non-empty text in the field, leaves the field open (S-35).
- **Evidence:**
  - Failed before the fix and pass now: `aSaveAskedAfterATaskStartsToOpenWaitsForTheReturn`,
    `aSaveAskedAfterATaskIsTappedWaitsForTheReturn`, `tryAgainAskedAfterATaskStartsToOpenWaitsForTheReturn`,
    `theFormDoesNotLeaveWhileATaskOpens`, `aTextTypedStaysTheAnswerWhenTheOldOneIsOnlyCleared` and
    `clearingTheOwnAnswerWhileAnotherIsTypedKeepsBothUntilTheTextIsConfirmed`. `onFormShown` was added empty first, so that
    they compiled. The three tests of T-14 pass unchanged
  - On the committed code: `ktlintFormat` (no change) and `ktlintCheck testDebugUnitTest assembleDebug assembleDebugAndroidTest`
    passed, 130 unit tests, 0 failures
  - Flows on emulator-5580, one run each, seconds: `03-create-habit` 176, `03-everything-is-saved` 211,
    `03-tasks-from-details` 190, `03-edit-habit` 282; all passed, with an empty crash log
  - By hand, with the animations at 10x: "Add task" then "Save habit" could not be produced. When the Android CLI read the
    screen for the second tap, the task screen had already replaced the button (`no_matches`). After that, the task was
    confirmed, the habit saved after the return, and the details showed the task. The scales are back to their old values
  - Not run: the UI tests and the database tests (L-86). The other flows run in the validation. The wiring of
    `onFormShown` in the route has no unit test: the flows that save after a task screen depend on it
- **Assumptions:** S-35 (changed), S-37 (removed), S-39

## L-106 · Third independent review: nothing serious, 1 medium

- **When:** 2026-12-29T14:53:53-03:00
- **Type:** review
- **What happened:** the fixes of T-15 were reviewed at `c3b03c5`, only by reading. L-102 and L-103 are solved in every path found.
- **The test that was removed:** the reason in L-105 is right, and no check of a criterion was lost. What is gone is a safety net: if a
  later change lets a task screen stay open during a save, the task is lost with no message. Say it in the pull request.
- **For the requester, in S-39:** "Save habit" also does nothing for about 300 ms while the form comes back from the task screen.
- **Not rated:** a comment of 156 columns in `NavigationGuard.kt`, line 36, over the 125 of `code-patterns.md`.
- **Not seen on a device:** the cases that depend on the time between two taps.

## L-107 · The unit tests of C-20 were missing in criteria.json

- **When:** 2026-12-29T14:53:53-03:00
- **Type:** problem
- **Rating:** medium. Corrected with this entry
- **What happened:** the tests that protect the fix of L-102 were not listed. It is the third time (L-98, L-104).
- **Evidence:** `criteria.json`
- **Could have been caught by:** a script that compares the criteria named in the tests with `criteria.json`

## L-108 · The database tests ran once, as the requester decided

- **When:** 2026-12-29T14:53:53-03:00
- **Type:** finding
- **What happened:** all 20 passed, 0 failures, on the code of `c3b03c5`, with `sh gradlew :data:connectedDebugAndroidTest` on Android 14
  (L-86). If the code of `data` changes after this, they have to run again.
- **Could have been caught by:** nothing to catch

## L-109 · Validation: 27 criteria passed, 0 failed, 4 not proven

- **When:** 2026-12-30T18:14:37-03:00
- **Type:** validation
- **What happened:** validated on the code of `c3b03c5`, on a Pixel 7a emulator with Android 14, by an agent that did not write the
  code. It was stopped before the end by decision of the requester (L-110).
- **Not proven:** C-18 and C-27 (Home and some error messages were not seen as images, and both need the look of a person), C-29 (no
  language of the phone was tried) and C-30 (the "could not open" dialog and the names read by TalkBack on the details).
- **Evidence:**
  - Flows, 14 runs, all passed the first time: `03-update-from-version-1` over habits saved by `develop` at `98de896`,
    `03-create-habit`, `03-delete-habit`, `03-discard`, `03-closed-by-the-system`, `03-edit-habit`, `03-everything-is-saved`,
    `03-tasks-from-details`, `03-opening` in light and dark, and `03-every-screen` in light and dark at 100% and 200%.
    No crash
  - `03-app-language` did not run here. Its last run, in English, Portuguese and Spanish, passed at `b8174b4` (L-85). The code
    changed after that, in T-14 and T-15
  - By hand: C-1, C-2, C-4 to C-7, C-10 to C-13, C-16, C-17, C-19, C-21 to C-23, C-25, C-26 and C-28. For C-19, a trigger in the
    database of the emulator made the save fail
- **Not tested:** the UI tests (L-86), Portuguese, L-93 and L-94, less motion, a saved name over 40 characters, "Try again" with
  success, and TalkBack itself, which the emulator does not have. C-17 was read in the accessibility tree

## L-110 · Decision: the pull request opens with four criteria not proven

- **When:** 2026-12-30T18:14:37-03:00
- **Type:** decision
- **What happened:** the requester found the validation too long, and asked, in chat, to finish it where it was and create the pull
  request. The rule of `build-spec` and `open-pr` is that every criterion is proven before. The four are shown in the description.
- **For the retro:** the validation is one more slow phase, as in L-76

## L-111 · The status bar icons do turn dark over the gradient (L-95)

- **When:** 2026-12-30T18:14:37-03:00
- **Type:** problem
- **Rating:** medium
- **What happened:** seen on the emulator after saving an edit, in the light theme, with a purple habit. The clock and the icons are hard
  to read. It does not happen every time: two other edits kept them white.
- **Evidence:** the image of `03-edit-habit`, in the pull request
- **Could have been caught by:** a check of the status bar after an edit

## L-112 · The circle of the empty list is green, and blue in Figma

- **When:** 2026-12-30T18:14:37-03:00
- **Type:** problem
- **Rating:** medium
- **What happened:** the circle over "Start with one small habit" is green in both themes. Frame 1a shows it in blue.
- **Evidence:** image of C-25 in the pull request; frames `111:2038` and `112:3266`
- **Could have been caught by:** the comparison with Figma in T-7

## L-113 · The line of days and time on the cards has a neutral color

- **When:** 2026-12-30T18:14:37-03:00
- **Type:** problem
- **Rating:** medium
- **What happened:** "days · time · tasks" takes the color of the habit in frame 1b, and a neutral dark one in the app.
- **Evidence:** image of C-14 in the pull request; frame `111:2162`
- **Could have been caught by:** the comparison with Figma in T-7

## L-114 · On the task screen, the button covers the time at 200% with the keyboard open

- **When:** 2026-12-30T18:14:37-03:00
- **Type:** finding
- **What happened:** the button and the line of missing fields stay above the keyboard and cover "Time". The spec only says that the
  button hides on "New habit". Not rated.
- **Evidence:** image of C-16 in the pull request
- **Could have been caught by:** a line in the spec about the task screen with the keyboard open

## L-115 · The pull request is open

- **When:** 2026-12-30T18:15:47-03:00
- **Type:** finding
- **What happened:** opened to `develop`, with 39 images and videos attached. It waits for the requester: the four criteria not proven,
  the open problems and the assumptions.
- **Evidence:** the link is in `state.json`
- **Could have been caught by:** nothing to catch
