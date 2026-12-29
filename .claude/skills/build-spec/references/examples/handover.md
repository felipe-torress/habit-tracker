# Examples of a handover

These cases are illustrations, not facts about the app.

<example type="good">
Do task T-3 of the spec in `memory-bank/specs/05-home-and-day-complete/`, using
`implement-task`. The task is in `plan.md`. L-05 in `log.md` has an attempt that
did not work.

Do only this task. Send back a summary of up to 10 lines: what changed, the
command you ran with its result, the commit, and any assumption you made.
</example>

<example type="good" why="It says where to work, so two agents never meet">
Do task T-3 of the spec in `memory-bank/specs/05-home-and-day-complete/`, using
`implement-task`. It runs in parallel with T-4.

Work only in the worktree `/full/path/to/05-T-3`, on the branch `task/05-T-3`. Your
notes go in `tasks/T-3.md`, inside the spec's folder.

Do only this task. Send back a summary of up to 10 lines: what changed, the
command you ran with its result, the commit, and any assumption you made.
</example>

<example type="good" why="It gives the reviewer the place and the commit, and no opinion">
Review the change of the spec in `memory-bank/specs/05-home-and-day-complete/`, at commit
`a1b2c3d`, using `review-change`. Do not change any file.

Send back the report, with the most serious problem first.
</example>

<example type="bad" why="It depends on the chat, and has no limit or expected return">
Continue what we discussed and finish the day change.
</example>

<example type="bad" why="It tells the reviewer what to conclude">
Review the change. I already checked it and it looks fine, so just confirm.
</example>
