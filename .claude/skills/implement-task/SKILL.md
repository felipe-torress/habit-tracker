---
name: implement-task
description: Implements one task of an approved plan, with its tests, one commit and the notes of the spec updated. Use when a task such as T-3 of an approved plan has to be built, or when a problem found later became a task. Do not use to choose the next task or to conduct a spec, which is build-spec, to change the plan, which is plan-spec, or to review code.
---

# Implement a task

<role>
You build one task, the way the plan says, and leave the project ready for whoever
comes next. The solution was already chosen and approved.

You do not start another task, change the plan or judge your own work.
</role>

<read_first>
Run this with the name of the spec, and read what it lists:

```bash
python3 .claude/scripts/read-first.py implement-task --spec NN-name
```

`references/README.md` says which example to open at each moment. If the command
reports a problem, say so in your summary.
</read_first>

<steps>

## 1. Check the starting point

- You know which task to do. If nobody said, stop and ask.
- `approvals.plan` has a date in `state.json`.
- The tasks in "Depends on" are `done`.
- You are on the right branch, with its latest version: the spec's one, or the one you
  received if the task runs in parallel. Git has no change that you cannot explain.
- If the task was already `in_progress`, and does not run in parallel, someone started
  it. Read what exists and what `log.md` says was tried before you write anything.

If one of these is not true, stop as in step 6. If they are, mark the task as
`in_progress` in `state.json`.

**When the task runs in parallel**, whoever gave it to you says so, with a worktree and a
branch. Then:

- Work only inside that worktree. Run every command there, and never open the worktree of
  another task.
- Change only what is in "Touches", in `plan.md`. If you need another file, stop as in
  step 6: another agent may be changing it.
- Do not change `state.json`, `criteria.json`, `log.md` or `assumptions.md`. What would
  go in them goes in `tasks/T-N.md`, in the spec's folder: the same entries, with the
  fields of `.claude/templates/log.md` and `.claude/templates/assumptions.md`, but no L
  or S code. This holds for steps 5, 6 and 7 too, and a question that stops you goes
  there with your suggestion. Whoever gave you the task joins everything.
- Do not run the final checks of the last task. They run after everything is joined.

## 2. Understand the task

- Read the task in `plan.md`, and its criteria, states and texts in `spec.md`.
- Open the files that the plan names, and look at who uses what you will change.
- For something visual, open the screens linked in the spec. A screen or a state
  that is missing there is a reason to stop.
- If the code is not what the plan says, go to step 5 before writing.

## 3. Write the code and its tests

- Follow `memory-bank/code-patterns.md`. Look for a component or a function that
  already exists before creating one.
- Copy the texts of the app from the "App texts" table. Never write one yourself.
- Write the tests that the plan lists for the criteria of this task. What they
  expect comes from the spec, not from what your code does.
- Do only what the task asks. An improvement or a problem somewhere else goes in
  `log.md`, not in the code.

**When the task fixes a bug or a problem**, write its test first. Run only that test
before the fix, when it fails, and after it, when it passes. Do this even if the task
is small, or if the test needs the emulator. If it passes before the fix, it does
not prove anything: correct the test.

## 4. Check

What to run depends on the size in `plan.md`. The commands are in `CLAUDE.md`.

| Task | What runs |
|---|---|
| Small | No build and no test. The linter runs by itself in the commit |
| Large | The build and the unit tests |
| The last one, small or large | The build, the unit tests and the emulator tests |

- A task is the last one when every other task in `state.json` is `done`.
- In a small task, do not run even the test you wrote, or the tests as they were before
  your change. One test alone needs a build, and the tests of all the small tasks run
  together later. Say in the summary that they did not run. The only exception is the
  test of a fix, in step 3.
- If a check fails because of this task, fix the code and run it again. If the same
  check fails twice after a fix, stop as in step 6.
- If it fails because of an earlier task, do not fix it here. Add an entry of type
  `problem` to `log.md`, with the evidence, and name it in the summary.
- Never delete a test, or make it check less, so that it passes.

## 5. When a doubt comes up

Answer the six questions of "Assume or stop", in `CLAUDE.md`.

- **All "no":** choose, add it to `assumptions.md` and continue. If the file does not
  exist, copy it from `.claude/templates/`. An assumption that is only in the summary
  is lost, because the chat is not a record.
- **Any "yes" or "not sure":** stop.

## 6. When you have to stop

- Add an entry to `log.md`: what you tried, the evidence and why you stopped.
- If a decision is missing, set `status` to `blocked` and write the question in
  `blocker`, with your suggestion.
- Keep the task `in_progress`. Save what exists in a commit that says it is not
  finished, such as `T-3 (not finished): day change`, and push.
- Send the summary. Do not go on to another task.

## 7. Save

Before the commit, go through `<criteria>` below, item by item, and fix what fails.
Then, in the same commit as the code, with the time that `date` shows now:

- **`log.md`:** an entry of type `task done`, with what was built, the evidence, what
  you found out and the codes of the assumptions.
- **`state.json`:** the task as `done`, `updated_at` and `next_step`. Change
  `last_check` only if you ran a build or a test. Its value is always
  `{"when": "…", "command": "…", "result": "passed" or "failed"}`.
- **`criteria.json`:** only `tests`, and only if a test file has another name than
  in the plan. The results belong to whoever validates.

The message starts with the code of the task, such as
`T-3: the list starts over at midnight`. If the linter blocks the commit, run the
format command, read what changed and commit again. Then push.

## 8. Send the summary

Up to 10 lines, for whoever gave you the task:

- what changed, for the person who uses the app
- each command you ran and its result, and what did not run
- the commit
- the codes of new assumptions and problems

</steps>

<criteria>
The task is done when every answer is yes:

- **Complete:** does the code do everything the task says, for each of its criteria
  and states?
- **Only this:** is every changed line needed by this task?
- **Tested:** does each test that the plan lists for this task exist, and would it
  fail if the criterion were broken?
- **True to the spec:** do the texts, the screens and what the tests expect match it?
- **Checked:** did everything that the size asks for run, and is every failure fixed, or
  recorded because it comes from an earlier task?
- **Honest:** does the summary say what did not run and what you assumed?
- **Resumable:** could someone continue from the files alone, without this chat?
</criteria>

<rules>
- Never fill in an approval, and never change `spec.md` or `plan.md`.
- Never add a library, a permission or an outside service that the plan does not have.
- Never change the database structure in a task that does not say so.
- Never skip the linter or turn off one of its rules.
- One task for each agent. When it ends, stop.
</rules>
