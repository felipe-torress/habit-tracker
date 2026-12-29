# Examples of a report

These cases are illustrations, not facts about the app.

<example type="good">
Review of spec 07 at commit `a1b2c3d`: 1 serious, 1 medium.
I read the 14 files of the change. `code-review` and `security-review` ran.

**1. Serious: renaming a habit erases the days already done**
- **Path:** `EditViewModel.save` calls `HabitDao.insert`, which uses `REPLACE`. The row is
  deleted, and the days linked to it go too.
- **Where:** `HabitDao.kt`, line 24
- **Why serious:** the person loses data. It also breaks C-4.
- **Test that would prove it:** rename a habit with three days done, and check that they
  are still there
- **Could have been caught by:** the plan. It had no test that edits a habit with days.

**2. Medium: the check button has no description for TalkBack**
- **Path:** the button has only an icon, and `contentDescription` is `null`.
- **Where:** `HabitRow.kt`, line 61
- **Why medium:** it affects people who use a screen reader. No criterion asks for it.
- **Test that would prove it:** find the button by its description in the UI test
- **Could have been caught by:** the spec, in the accessibility questions

**Not confirmed:** none.
**Already there before:** `ReminderWorker.kt`, line 40, writes the habit's name in the log.
</example>

<example type="good" why="Nothing was found, and it says what was looked at">
Review of spec 08 at commit `d4e5f6a`: no problems.
I read the 5 files of the change and compared them with C-1 to C-3. I followed what happens
with an empty name, two quick taps and going back before saving. `code-review` ran.
`security-review` was not available: I looked for private data and secrets myself.
</example>

<example type="bad" why="It has no path, line or rating, and the praise hides that part was not read">
The code is clean and well organized. Some points could be better, such as error handling.
I looked at the main files.
</example>
