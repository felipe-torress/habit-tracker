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

## S-7 · The days of the week get the language from the app, through three composables outside the touches of T-3

- **Status:** waiting
- **When:** 2026-12-29T00:55:00-03:00
- **Question:** is it accepted that `HabitCard.kt`, `screens/habits/details/composables/HabitTaskCard.kt` and
  `DayOfWeekPicker.kt` now pass `appLocale()` to the day functions? They are not in "Touches" of T-3.
- **Why this answer:** the day functions had a fixed Portuguese locale, and C-30 needs the days in English on
  an English phone. The functions have no context, so the locale must come from the composable that calls
  them. The change is one line in each.
- **Other option:** keep the days in Portuguese until T-6 to T-9 rebuild those screens
- **Affects:** the three files above, and `ui/utils/datetime/DateUtils.kt`, which now has `localeOf` and `appLocale()`
- **To undo:** restore the fixed `Locale("pt", "BR")` in `DateUtils.kt` and remove the argument in the three files
- **Answer:** none yet

## S-8 · The old texts that the spec does not replace stay in Portuguese, in the default and in `values-pt`

- **Status:** waiting
- **When:** 2026-12-29T00:55:00-03:00
- **Question:** on an English phone, 23 old texts still show Portuguese until T-11 removes their screens. Is that accepted?
- **Why this answer:** these names are in "No longer used" or in the old screens, and the spec gives no English for them.
  Writing English would invent texts. Removing them now would crash the old screens on an English phone.
- **Other option:** the requester gives English texts for these 23 names, and they go in `values/strings.xml`
- **Affects:** the old screens until T-11: `add_habit_screen_*`, `rename_habit_*`, `task_entry_screen_*` names not replaced,
  `habit_details_screen_toolbar_title`, `habit_details_screen_task_card_weekly_goal` and a few more
- **To undo:** none needed: T-11 removes them
- **Answer:** none yet

## S-10 · The full name of a day for TalkBack starts with a capital letter

- **Status:** waiting
- **When:** 2026-12-29T00:54:03-03:00
- **Question:** the "Days of the week" table shows "Monday, Tuesday, …" and "Segunda-feira, terça-feira, …". Is each full name
  written with a capital first letter, as "Segunda-feira" in that table, and the days of a list in lower case, as "terça-feira"?
- **Why this answer:** the table capitalizes the first name of each language and the lower case in the list follows the
  Portuguese style of a list. A name read alone by TalkBack takes the capital, as "Monday" does in English.
- **Other option:** the whole name in lower case, as the Java platform gives it, which would read "segunda-feira" alone
- **Affects:** `DaysLabel.kt` (`toFullName`), and the TalkBack text of the days in T-7 and later
- **To undo:** remove the `capitalize()` call in `toFullName`
- **Answer:** none yet

## S-11 · Pasting more than the limit keeps the beginning, when there is still room

- **Status:** waiting
- **When:** 2026-12-29T01:03:32-03:00
- **Question:** "Typing stops at 40". What happens to a longer paste?
- **Why this answer:** it is cut at the limit, as typing would be. A field already at the limit, or over it,
  does not change unless the text gets shorter, so nothing typed before is pushed out.
- **Other option:** refuse the whole paste
- **Affects:** `limitText`, every field with a limit
- **To undo:** change the last case of `limitText`
- **Answer:** none yet

## S-12 · On a phone narrower than the seven days, the days wrap

- **Status:** waiting
- **When:** 2026-12-29T01:03:32-03:00
- **Question:** seven touch areas of 48 need 336. With the margins of 16 on each side of the form, they fit in one
  row on a phone 368 dp wide or more. A phone of 360 has 328. What gives?
- **Why this answer:** the spec asks for at least 48 in every touch area, and says that everything wraps.
- **Other option:** smaller touch areas, so that the days stay in one row
- **Affects:** `DayOfWeekPicker`, on the form of T-8
- **To undo:** give each day an equal part of the row, in `DayOfWeekPicker`
- **Answer:** none yet

## S-13 · "Delete habit" is at the bottom when the content is short

- **Status:** waiting
- **When:** 2026-12-29T01:43:16-03:00
- **Question:** the spec says that "Delete habit" is the last item and scrolls with the content. In frame 6b, with little
  content, it is at the bottom of the screen. Where does it go?
- **Why this answer:** both hold: it is the last item and scrolls, and with short content it is at the bottom.
- **Other option:** always right after "Add task"
- **Affects:** `HabitDetailsScreen.kt`
- **To undo:** remove the minimum height of the content
- **Answer:** none yet

## S-14 · The name in the details does not grow with the font

- **Status:** waiting
- **When:** 2026-12-29T01:43:16-03:00
- **Question:** the spec limits the time and the days at 200%, and not the name. In frame 8d a name in two lines stays at 32.
  And a name in one line?
- **Why this answer:** it stays at 44, so that the header does not reach the part where the gradient fades out.
- **Other option:** let a short name grow up to the width of the screen
- **Affects:** `Header.kt` of the details
- **To undo:** give the name in one line a larger limit
- **Answer:** none yet

## S-15 · On a phone of another width, the gradient stays centered

- **Status:** waiting
- **When:** 2026-12-29T01:43:16-03:00
- **Question:** the gradient is defined for a screen 412 wide. What happens on others?
- **Why this answer:** it takes the width of the screen, with the same center, radius and height, so the text stays over it.
- **Other option:** stretch it with the width
- **Affects:** `HeaderGradient.kt`
- **To undo:** scale the radius across with the width
- **Answer:** none yet

## S-16 · The tasks of a habit keep the order they were added

- **Status:** waiting
- **When:** 2026-12-29T01:57:00-03:00
- **Question:** how do the tasks of a habit keep the order they were added, since the query had no `ORDER BY`?
- **Why this answer:** the table has no position column. `rowid` grows with each insert, and an upsert of an existing
  task keeps its row, so an edit does not move a task. The migration test already reads `ORDER BY rowid`.
- **Other option:** add a position column, which changes the database structure and needs a migration
- **Affects:** `HabitTaskDao.kt` (`getHabitTasksFromHabit`)
- **To undo:** add a position column and sort by it, with a migration
- **Answer:** none yet

## S-17 · A text typed for one question is confirmed when another question opens

- **Status:** waiting
- **When:** 2026-12-29T02:09:32-03:00
- **Question:** the spec says a typed text becomes the answer when the person saves or goes back a step. Does it also
  become the answer when "Write your own" opens for another question?
- **Why this answer:** otherwise the text is lost without a sign, which is what the review reports. The text is confirmed
  exactly as on a save or a back, so the rule is the same.
- **Other option:** keep the text and ask the person again, or discard it
- **Affects:** `HabitFormViewModel.onWriteOwnClick`
- **To undo:** drop the confirmation and keep the field open for one question only
- **Answer:** none yet

## S-20 · The top bar of the form is 52 high

- **Status:** waiting
- **When:** 2026-12-29T04:19:00-03:00
- **Question:** the frames start the content 4 under the area of the arrow, and the bar of Material is 64 high. What gives?
- **Why this answer:** with 52 the content and the small title are where the frames have them. The arrow sits 2 lower.
- **Other option:** keep the bar of 64, as on the task screen, with everything 12 lower than in the frames
- **Affects:** `HabitFormScreen.kt`, both steps
- **To undo:** remove `expandedHeight`
- **Answer:** none yet

## S-21 · The label "Time" changes on the task screen too

- **Status:** waiting
- **When:** 2026-12-29T04:19:00-03:00
- **Question:** the form and the task screen share the time section. Does the label of frame 2a apply to both?
- **Why this answer:** frame 4a has the same height of label and the same 10 to the field.
- **Other option:** a parameter, so that only the form changes
- **Affects:** `TimeSection.kt`
- **To undo:** restore the style and the 8 of spacing
- **Answer:** none yet

## S-22 · Gaps are measured from what is drawn, and touch areas reach into them

- **Status:** waiting
- **When:** 2026-12-29T04:19:00-03:00
- **Question:** an option is drawn 36 high and a day 44, with touch areas of 48. Where do the gaps of the frames start?
- **Why this answer:** at what is drawn, as in Figma, and the touch areas keep 48. At 200%, where an option is taller than
  its touch area, it reaches 6 into the gap above and below. The 2 that frames 2a and 3d add above "Time" and above the
  question about hard days are copied.
- **Other option:** gaps from the touch areas, up to 12 larger than in the frames
- **Affects:** `NewHabitStep.kt`, `MakeItEasierStep.kt`, `IgnoreTouchPadding.kt`
- **To undo:** remove the modifier
- **Answer:** none yet

## S-23 · The selected answer of another group is an option only while it is selected

- **Status:** waiting
- **When:** 2026-12-29T04:19:00-03:00
- **Question:** after the name changes, a selected suggestion of the old group stays. And when the person taps it?
- **Why this answer:** the plan says that the options are the suggestions, the selected answer and the written one. Once
  cleared, it is none of them, and leaves the options. An answer the person wrote stays.
- **Other option:** keep it as an option until the form is left, as a written answer
- **Affects:** `withOwnAnswer`
- **To undo:** keep the earlier selection in the draft
- **Answer:** none yet

## S-24 · A saved answer is the person's own only when it is not a suggestion of the saved name

- **Status:** waiting
- **When:** 2026-12-29T04:32:05-03:00
- **Question:** a habit is edited and one of its saved answers is a suggestion of the name when the form opens, or it is not. Which options does the form show for it, and what happens when the person clears it?
- **Why this answer:** the spec says that a saved answer that is not among the suggestions appears as an option, selected, and stays an option after it is cleared, as an answer of the person. A suggestion is not the person's own, so it is only selected, and it leaves the options when cleared (S-23). The check uses the suggestions of the name when the habit is loaded.
- **Other option:** write every saved answer as the person's own. That is simpler, but a suggestion would then stay an option after a clear, which contradicts S-23, and "Write your own" would open with a suggestion's text.
- **Affects:** `HabitFormDraft.fromHabit` and `HabitFormViewModel.loadHabit`, and the new `HabitSuggestions` interface with its Hilt binding (`HabitSuggestionsModule`), which reads the arrays of the suggestions
- **To undo:** write every saved answer as `HabitAnswer(selected, written = selected)`, and delete `HabitSuggestions`
- **Answer:** none yet

## S-25 · While a saved habit loads, the loader shows, and a failed load shows the dialog of the details over it

- **Status:** waiting
- **When:** 2026-12-29T04:32:05-03:00
- **Question:** the spec says "Loading: as today" and "Could not load a habit: as today". Should the form show its top bar while it loads and while the dialog is open?
- **Why this answer:** the details show the same loader without a top bar, and the same dialog. The form does the same, so the two screens behave alike. Nothing can be typed or saved in that time.
- **Other option:** show the top bar with its arrow during the load, so the person can leave without the back of the phone
- **Affects:** `HabitFormRoute` (the `when` on `HabitFormUIState` and the `GenericDialog` of the load failure)
- **To undo:** wrap the loader in `HabitFormScreen`'s `Scaffold`, with its top bar and arrow
- **Answer:** none yet

## S-26 · The title and its line on the task screen are 3 apart, and the buttons of the edit are 12 apart

- **Status:** waiting
- **When:** 2026-12-29T04:32:05-03:00
- **Question:** the frames give the title box 62 high, with the line at y 42 under a 39-high title, and the two buttons of 4c at 764 and 832. The code uses 3 dp between the title and its line, and 12 dp between the buttons. Are these the gaps the frames mean?
- **Why this answer:** they are the measures of the metadata of 4a and 4c, which agree. The text boxes may add a little space on a device, which was not measured.
- **Other option:** use the line height of the text instead of a fixed gap
- **Affects:** `TaskEntryScreen.kt`, the content of the task screen and the group of its buttons
- **To undo:** set the gap of the title block and the buttons to the values the frame shows on a device
- **Answer:** none yet

## S-27 · The test that puts the app back in English restores the language it had

- **Status:** waiting
- **When:** 2026-12-29T04:56:40-03:00
- **Question:** EnglishScreensTest sets the app language with `cmd locale set-app-locales` and reads the old one with `cmd locale get-app-locales`. When the old list is empty, it puts it back with an empty `--locales ""`. Is that the right way to reset the app to the phone's language?
- **Why this answer:** the emulator notes only show how to set a language, not how to clear it. The test is written so that it does not depend on the phone's language. It has not run yet.
- **Other option:** clear the app's data after the test, with `pm clear`, which is simpler, but it erases what the person keeps in the app
- **Affects:** `EnglishScreensTest.kt`, its rule `appLanguage`
- **To undo:** delete the reset of the language and leave the test to set `en-US` only
- **Answer:** none yet

## S-28 · The longest name in the flow is the 40-character name of the form, and the frames that need an error or an old name are left out

- **Status:** waiting
- **When:** 2026-12-29T04:56:40-03:00
- **Question:** `03-every-screen.yaml` names the first habit "Walk the dog around the lake before work" (40 characters) so that 8d has a long name. The frames 3e, 7b and the dialog for a habit that could not be opened are not in the flow, because the app cannot reach them on the emulator. Is it right to leave them out and say so in the header?
- **Why this answer:** a name of 40 characters is the most the form saves, so it is the real long name. A saved name longer than 40 can only come from an old version, and a failed save or load needs a fault the flow cannot make. Those cases have unit and UI tests (C-19, the rule of saved names).
- **Other option:** a shorter name, which would show less of the 200% layout, or an image of 7b taken from the unit tests
- **Affects:** `.maestro/03-every-screen.yaml`, its header and the names of the images
- **To undo:** change the name in the flow and in its header, and remove the mention of the three frames
- **Answer:** none yet

## S-29 · Three palette colors and one red that only the old code read are removed

- **Status:** waiting
- **When:** 2026-12-29T04:56:40-03:00
- **Question:** `containerStrong` is removed with the colors it read, `vividGreen200`, `vividBlue200` and `vividPurple200`, and `red500` is removed because the code of develop read it and nothing reads it now. Should the palette keep them, as the Figma palette?
- **Why this answer:** the palette values are plain constants that nothing reads now. Keeping them would leave lint and reviewers with dead values. Other palette values that were unused before this spec (`softBlue`, `green50` and others) are not removed, because this spec did not leave them.
- **Other option:** keep the palette whole, as the source of the Figma variables
- **Affects:** `HabitTrackerColors.kt`, `HabitTrackerTokens.kt`
- **To undo:** add the four constants back, and add `containerStrong` to `HabitColorTokens` and to both palettes with the old values
- **Answer:** none yet

## S-30 · Enter from a physical keyboard acts when the key is released

- **Status:** waiting
- **When:** 2026-12-29T06:43:58-03:00
- **Question:** Should Enter end the typing on the release of the key?
- **Why this answer:** On the press, the focus went to the back arrow and the release pressed it (L-74). L-79 is open and may change this.
- **Other option:** act on the press and stop the arrow from taking the focus
- **Affects:** T-13, `TextField.kt`
- **To undo:** remove `onPreviewKeyEvent` from the field
- **Answer:** none yet

## S-31 · Each option chip has 6 dp above and below

- **Status:** waiting
- **When:** 2026-12-29T06:43:58-03:00
- **Question:** Frame 8c shows the rows apart at 200%. How much?
- **Why this answer:** It leaves the 100% look as it was, 36 + 12 = 48 dp, and keeps the rows apart when the chips grow.
- **Other option:** a larger gap between the rows of the group
- **Affects:** T-13, `OptionChip.kt`
- **To undo:** remove the padding
- **Answer:** none yet

## S-32 · The long name of `03-every-screen` is another one

- **Status:** waiting
- **When:** 2026-12-29T06:43:58-03:00
- **Question:** Which 40-character name can the flow type?
- **Why this answer:** The keyboard app corrected a word of the name in S-28. The new one is "Go for a walk around the lake after work".
- **Other option:** turn off the correction on the emulator
- **Affects:** T-13, `.maestro/03-every-screen.yaml`
- **To undo:** put the old name back
- **Answer:** none yet

## S-33 · The English walk accepts the texts of Material and deletes its habit

- **Status:** waiting
- **When:** 2026-12-29T06:43:58-03:00
- **Question:** Are the texts of the time picker, which come from Material, English texts of the app for C-30? Should the test confirm the deletion?
- **Why this answer:** They are on a screen of the app and Android translates them. The habit left behind made a later test find two habits.
- **Other option:** check only the texts of the app; clear the data between tests
- **Affects:** T-13, `EnglishScreensTest.kt`
- **To undo:** revert those lines
- **Answer:** none yet

## S-34 · The flows need Gboard

- **Status:** waiting
- **When:** 2026-12-29T13:46:00-03:00
- **Question:** May the flows end the typing by the id of the done key of Gboard?
- **Why this answer:** it is what a person taps, and it does not change with the language. `pressKey: Enter` fails at random (L-83)
- **Other option:** find the key by its description, "Done", which changes with the language of the keyboard
- **Affects:** T-13, the 8 flows of `.maestro` that type
- **To undo:** change the selector in those flows
- **Answer:** none yet

## S-35 · A text typed and not confirmed stays as an option when another one is tapped

- **Status:** waiting
- **When:** 2026-12-29T14:25:13-03:00
- **Question:** the field of a question is open with a text, and the person taps or clears an option of that question. What happens to the text?
- **Why this answer:** the spec only says what happens on a save and on a back. The tap is the later choice, and the text is not lost without a sign, as in S-17. It is the one own answer of that question, so it replaces the one written before.
- **Other option:** discard the typed text and keep the earlier own answer
- **Changed by T-15:** a tap that only clears the selected answer, with a different, non-empty text in the field, is not a choice
  against that text (L-103). The field stays open, the cleared answer stays as an option, and a save or a back turns the text into
  the answer. The person has one own answer for each question, so when the cleared one was their own, the confirmed text takes
  its place then, as the spec says. With the same text, or an empty field, or another option chosen, it is as written above.
- **Affects:** T-14 and T-15, `HabitFormViewModel.onAnswerClick`
- **To undo:** keep `written` as it was
- **Answer:** none yet

## S-36 · The arrow and the back of the phone wait for the save

- **Status:** waiting
- **When:** 2026-12-29T14:25:13-03:00
- **Question:** what do they do while the habit is saved?
- **Why this answer:** on the second step they changed the draft that was being saved. The save ends quickly and leaves by itself, and a failed one frees them again.
- **Other option:** let them leave the form while the save goes on
- **Affects:** T-14, `HabitFormViewModel.onBackClick`
- **To undo:** remove the check of `_isSaving`
- **Answer:** none yet

## S-37 · A task confirmed during a save is kept in the draft

- **Status:** removed
- **Removed:** by T-15. No save starts from the moment a task screen is asked for until the form is shown again, and no task
  screen opens during a save. So no task can be confirmed during a save, and there is nothing left to confirm here.
- **When:** 2026-12-29T14:25:13-03:00
- **Question:** a task screen opened just before the save confirms a task. Is it written?
- **Why this answer:** if the save fails, nothing is lost (C-19). If it succeeds, the form leaves and that task is not saved. It takes two taps at almost the same time.
- **Other option:** ignore it, so that the draft never changes during a save
- **Affects:** T-14, `addTask`, `editTask` and `deleteTask`
- **To undo:** call `updateDraft` in them
- **Answer:** none yet

## S-38 · TalkBack calls a suggestion a check box

- **Status:** waiting
- **When:** 2026-12-29T14:25:13-03:00
- **Question:** which role keeps a selected option tappable?
- **Why this answer:** it is the one of the days, and it keeps the name and the "selected" state. Only one option of a question can be selected, which this role does not say.
- **Other option:** a button, or a radio button with its own click action for the accessibility services
- **Affects:** T-14, `OptionChip.kt`
- **To undo:** change the role
- **Answer:** none yet

## S-39 · The arrow and the back of the phone wait for a task screen that is opening

- **Status:** waiting
- **When:** 2026-12-29T14:49:27-03:00
- **Question:** what do they do from the moment a task screen is asked for until the form is shown again?
- **Why this answer:** a form that is covered should not decide to leave: its way back would only happen after the task
  screen closes. It lasts only while the screen changes. "Save habit" also waits, so that no task is lost (L-102).
- **Other option:** let them leave, and keep the pending way back in the view model
- **Affects:** T-15, `HabitFormViewModel.onBackClick`
- **To undo:** remove the check of `isTaskOpening` there
- **Answer:** none yet
