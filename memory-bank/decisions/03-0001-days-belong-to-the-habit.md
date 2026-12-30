# 03-0001 · The days belong to the habit, and tasks have none

- **When:** 2026-12-29
- **Spec:** 03 Create a habit
- **Replaces:** none

## Situation

In version 1 of the database a habit had only a name and a color. The days and the weekly counts were
in each task, so a habit without tasks could not exist. A habit became one action, with its own days
and time, and tasks became optional.

## Decision

Version 2 puts `days_of_week` and `time` in `habits`, both required, and deletes the days and the two
weekly counts from `habit_tasks`. The migration from 1 to 2 copies the data first:

- The days of a habit are the days of all its tasks together, or all seven when it has none.
- Its time is the earliest one of its tasks, or 08:00 when it has none.
- The tasks, their IDs and the links with goals are kept.

## Other options

- Keep the three columns with no use: the days would have to be kept equal to the ones of the habit in
  every save. The count done was always zero, and the other was only the number of days.

## Consequences

- Easier: one place says when a habit happens.
- Harder: it cannot be undone. Tasks that had different days now happen on all the days of the habit.
- What was done on each day needs a table of its own, with one row for each day, when a spec records it.
