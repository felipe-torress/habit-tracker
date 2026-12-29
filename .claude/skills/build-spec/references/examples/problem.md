# Examples of a problem that becomes a task

These cases are illustrations, not facts about the app.

<example type="good">
In `log.md`:

## L-11 · Editing a habit deletes its history

- **When:** 2027-02-03T15:20:00-03:00
- **Type:** problem
- **What happened:** saving a habit that already exists replaces the row, and the
  days already done are deleted with it. Breaks C-4.
- **Evidence:** `HabitDao.kt`, line 24, found in the review of T-2
- **Could have been caught by:** the plan. It had no test that edits a habit with
  history.

In `plan.md`:

### T-6 · Keep the history when a habit is edited

- **Does:** renaming or changing a habit no longer erases its days.
- **Size:** small. One function, in one place
- **Criteria:** C-4
- **Depends on:** T-2
- **Touches:** `data/src/main/java/…/HabitDao.kt`
- **Fixes:** L-11
- **Test:** edit a habit that has three days done, and check that they are still
  there
</example>

<example type="bad" why="No evidence, no criterion, and nothing for retro to learn from">
- **Type:** problem
- **What happened:** bug in the edit, fixed
</example>

<example type="bad" why="It blames the agent instead of naming the step that could have caught it">
- **Could have been caught by:** the developer, by paying more attention
</example>
