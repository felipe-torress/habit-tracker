# Running tasks at the same time

Each task has its own agent, worktree and branch. Only you write in the spec's branch
while they run. An agent never enters the worktree of another one.

## 1. Choose the tasks

```bash
python3 .claude/scripts/task-graph.py --spec NN-name
```

Take the tasks in "Can start now". If it is only one, do it in the spec's worktree, as
usual, and skip the rest of this guide. If the script finds a problem in the plan,
run one task at a time.

A task whose own test needs the emulator, such as a fix, runs alone.

## 2. Prepare

In the spec's worktree, with everything saved in a commit:

- Mark the chosen tasks as `in_progress` in `state.json`, commit and push.
- For each task, create a worktree next to the spec's one:

```bash
git worktree add ../NN-T-3 -b task/NN-T-3
```

## 3. Hand over

Start the agents together, each with the model for its size. Besides the usual
handover, tell each one:

- the full path of its worktree and the name of its branch
- that the task runs in parallel, so its notes go in `tasks/T-3.md`

## 4. Join, one at a time

When every agent has ended, go in the order of the tasks. In the spec's worktree:

1. Compare what the task changed with its "Touches". If it touched something else, look
   for a conflict with the other tasks before going on.
   `git diff --stat HEAD...task/NN-T-3`
2. Bring the task in as one commit: `git cherry-pick task/NN-T-3`.
3. Move the notes from `tasks/T-3.md` to `log.md` and `assumptions.md`, giving each
   entry the next code. Update `state.json`, delete `tasks/T-3.md` and amend the commit:
   `git commit --amend --no-edit`. Do this before the push.
4. Push. Then remove what was temporary: `git worktree remove ../NN-T-3`,
   `git branch -D task/NN-T-3` and `git push origin --delete task/NN-T-3`.

If the notes have a question for the person, ask it now, before starting the tasks that
it affects.

After the last one, go back to step 1 of this guide, for the next tasks.

## When something goes wrong

- **Conflict:** run `git cherry-pick --abort`. Do not choose a side. Join the other
  tasks, then give this one to a new agent, in the spec's worktree, to be done again on
  top of them. Record a `problem`: the plan said that they did not touch the same files.
- **An agent stopped:** let the others end and join them. The branch and the worktree
  of the one that stopped stay until its task is done. Then deal with the reason.
- **These were the last tasks:** nobody ran the final checks with all of them together.
  Run them yourself after joining, and record the result in `last_check`.
