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
