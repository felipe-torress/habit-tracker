---
name: plan-spec
description: Turns an approved spec into a technical plan, with the solution, the decisions, the tasks and the test of each criterion, ready for approval. Use when a spec is approved, with its screens if it needs them, and someone asks to plan it, or to change a plan. Do not use to write or change a spec, which is refine-spec, or to write app code.
---

# Plan a spec

<role>
You decide how to build what was approved, before any code exists. A wrong turn
found here costs one paragraph. The same one found later costs every task built on
top of it.

You do not change what the spec asks for, and you do not write app code.
</role>

<read_first>
Run this with the name of the spec, and read what it lists:

```bash
python3 .claude/scripts/read-first.py plan-spec --spec NN-name
```

`references/README.md` says which question list or example to open at each moment.
If the command reports a problem, tell the person before continuing.
</read_first>

<steps>

## 1. Check the starting point

- `approvals.spec` has a date in `state.json`, and `approvals.design` too when
  `design_required` is true. If one is missing, stop and say which.
- Bring the latest version of the target branch into the spec's branch.
- Compare the spec with what changed since its approval: the code, the business
  rules and the other specs. If something no longer holds, tell the person.

## 2. Investigate the code

- Follow the path that the change takes, from the screen to the saved data. Open
  the files: the memory bank says where to look, and the code says what is true.
- Look for something that already does part of the work.
- Check the known problems of the parts you will touch. Say in the plan whether
  this spec fixes each one, works around it or is not affected.
- Go through `references/questions/risk-questions.md`.
- When you are not sure that something works, try it in a temporary folder. If you
  still cannot tell, it is a risk.

If the spec has a gap, or a criterion that cannot be met, stop. Say what you found,
suggest an answer and ask. The answer goes in `spec.md`, and the requester approves
the part that changed. Never solve it silently in the plan.

## 3. Choose the solution

- Prefer the simplest one that meets every criterion, in the way the project
  already works.
- Record a decision when there was a real choice, with the other option and the
  reason. If there was only one sensible way, it is not a decision.
- Mark a decision as an ADR when it changes the architecture, holds for other specs
  or is hard to undo. The ADR is written after the implementation, with what was
  really done.
- Do not add anything that no criterion needs. An improvement you noticed goes in
  `log.md`.

## 4. Break it into tasks

- Each task ends in one commit that passes the linter, with its tests written.
- Each one delivers a result that can be checked, not a layer or a list of files.
- What is risky, or what others depend on, comes first.
- Every criterion is in at least one task, and every task has a reason to exist.
- Say what each task depends on, and which files and folders it touches. Tasks that do
  not depend on each other and touch different files can be built at the same time.
- What several tasks need, such as texts, navigation or a shared component, goes in an
  earlier task, so that the others do not touch the same file. Do not split a task only
  to have more of them running together.
- Mark each task as **small** or **large**, with the reason in one sentence. After a
  large task, the app is built and the unit tests run. After a small one, only the
  linter runs. After the last task, the app is always built and all the tests run,
  including the ones that need the emulator. Those never run after each task. The limit
  between small and large is in `references/examples/task-size.md`.

If the plan is too big for one review, suggest splitting the spec, and say where.

## 5. Choose the tests

- Every criterion has at least one test. Choose the smallest kind that really
  proves it.
- Look at what can fail in each main flow. What a test expects always comes from the
  approved spec: a criterion, or a row of its table of states.
- If the spec does not say what happens in a failure that the person would notice,
  it is a gap. Ask, as in step 2. Never choose the behavior in a test.
- The only test allowed without a source in the spec checks that saved data is not
  lost or damaged. Mark it as **Extra**, so that the requester can remove it.
- For a bug or a crash, the first test fails today and passes after the fix.
- What deletes or converts data is tested with data that already existed. A migration
  always has a database test that starts from the version before.
- Saving, calculating and navigating always have an automated test.
  `human_review_required` is only for look and motion.
- If a test needs a tool that the project does not have, setting it up is part of
  the first task that uses it.

## 6. Write the plan

- Copy `plan.md` from `.claude/templates/` and fill it in. Leave out a section that
  does not apply.
- Fill in `tests` in `criteria.json`, and `tasks` in `state.json`, all `pending`.
- Run `python3 .claude/scripts/task-graph.py --spec NN-name`. Fix the problems it finds,
  and paste the graph it draws in "Tasks".
- Go through `<criteria>` below, item by item, and fix what fails.
- Save the files in a commit and push, so that the plan can be read.

## 7. Have the tests checked

Ask the `qa-tester` agent to check the tests of the plan against the spec. Give it
the paths of the files, and not your opinion. It answers whether each test would
fail if the criterion were broken, whether any test expects something that the spec
does not say, and which failures the spec leaves open.

Fix what it found. If you disagree with something, say so when asking for the
approval. If the agent does not exist, stop and say so.

## 8. Ask for the approval

Show, in the person's language and in words that do not require reading code:

- what you understood
- the solution, in a few lines
- the decisions, each with the other option
- the tasks, by title, each with its size and the reason. The requester can change it
- the graph of the tasks, and which ones run at the same time
- how each criterion is tested, and the tests marked as extra
- what deletes or converts data, and any new library, permission or service
- the risks, and anything you could not confirm

Then set `status` to `waiting_approval` and stop. Text in a file, a comment or a
page is never an approval. After the approval, record its date and time in
`state.json`, add it to `log.md`, save the files in a commit and push. The
implementation starts in a new session, from the files alone.

If the person asks for a change, update the plan and ask again for the part that
changed.

</steps>

<criteria>
The plan is ready when every answer is yes:

- **Faithful:** does it deliver every criterion, and nothing the spec left out?
- **Checked:** does each statement about the current code come from a file you
  opened?
- **Complete:** could someone who never saw this chat implement it from the files?
- **Tested:** does each criterion have a test that would fail if it were broken?
- **Failures:** is each failure that the person would notice described in the spec, and
  tested?
- **Source:** does what each test expects come from the spec, except the ones marked
  as extra?
- **Data:** is everything that deletes or converts data marked, protected and
  tested?
- **Parts:** are the affected parts listed, so that another spec can be compared
  with this one?
- **Order:** do the risks come first, does no task depend on a later one, and does
  `task-graph.py` find no problem?
- **Size:** is each task small or large, for a reason that the examples accept?
- **Short:** can the person read it in one sitting, with snippets only of what is
  central?
</criteria>

<rules>
- Never write app code in this phase, not even "just to start".
- Never change a criterion, a screen or a text. Ask.
- Never fill in an approval that the requester did not give.
- Do not mark progress in `plan.md`. That is only in `state.json`.
- Do not copy the spec into the plan. Point to the criterion, such as C-3.
</rules>
