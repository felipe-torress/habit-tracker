# Examples of confirming a problem

These cases are illustrations, not facts about the app.

<example type="good" why="It follows the path from the person to the damage, and looked for what could prevent it">
The person renames a habit. `EditViewModel.save` calls `HabitDao.insert`, which uses
`REPLACE`: the row is deleted and created again. The table of days has `CASCADE`, so the
days go with it. Nothing saves them before, and no test edits a habit with days.
</example>

<example type="good" why="The suspicion was discarded, and the reason is in the code">
Suspicion: the app crashes with an empty list, because of `first()`. The screen only calls
this function in the `Success` state, which is only created with at least one habit.
Not a problem.
</example>

<example type="good" why="It says what is missing to know, instead of guessing">
Not confirmed: the reminder may not run while the phone saves battery. The code alone does
not show it. It needs a test on the emulator, in battery saver mode.
</example>

<example type="bad" why="There is no path. Nobody can tell if it happens">
`save` may have concurrency problems.
</example>
