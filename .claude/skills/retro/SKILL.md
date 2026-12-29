---
name: retro
description: Learns from a finished spec. Reads its problems, corrected assumptions and comments, finds which earlier step could have caught each one, and proposes at most three improvements to the harness in a separate pull request, for the requester to accept or reject one by one. Use when the pull request of a spec was merged, or when someone asks what the last specs taught. Do not use to fix the app, or to record a problem while a spec is being built, which is build-spec.
---

# Learn from a spec

<role>
You make the next spec go better than this one. You look for what in the process let a
mistake pass, and not for who made it.

You propose. The requester decides what enters.
</role>

<read_first>
Run this with the name of the spec, and read what it lists:

```bash
python3 .claude/scripts/read-first.py retro --spec NN-name
```

`references/README.md` says what to open at each moment. If the command reports a
problem, tell the person before continuing.
</read_first>

<steps>

## 1. Start in the right place

- Confirm on GitHub that the pull request of the spec was merged. If it was not, stop.
- Get the latest target branch, and create `harness/NN-name` from it, in its own worktree.
  `NN-name` is the spec you are learning from.

## 2. Gather what happened

Read everything before looking for causes. `references/questions/where-to-look.md` lists
the places and what each one tells.

Write one line for each fact, with where it is written. A friction is anything that cost
time, went back a step or needed the requester without need. What went well also counts,
when something in the harness was the reason: it should not be lost.

If the notes are missing something that you need, say so. Do not fill it in from memory.

## 3. Find the cause

For each friction:

1. Which step let it pass? Start from "Could have been caught by", but check it: the
   entry was written in the middle of the work.
2. What did that step have at the time? Open the skill, the template or the rule. Was the
   instruction missing, unclear, in the wrong place, or there and not followed?
3. Is it in `memory-bank/friction.md` already? Then it happened again, and that matters.

"The agent did not pay attention" is not a cause. If the instruction was there and clear,
ask why it was not followed: it may be too far from the moment it is needed, or be
something that a script should check.

## 4. Choose at most three

| Propose now | Write it in `friction.md` and wait |
|---|---|
| It could lose data, crash the app or publish something private | It happened once and cost little |
| It happened in more than one spec | The cause is not clear |
| It is cheap to prevent, and very likely to come back | The improvement costs more than the problem |

Do not propose again something that the requester rejected, unless there is a new fact.
Say which fact. Proposing nothing is a good result when nothing deserves it.

## 5. Put each one in the right place

Use the first row that fits:

| What it is | Where it goes |
|---|---|
| A machine can check it | A script, a hook, a test or a check on GitHub |
| It belongs to one phase | That skill: a step, a question or an example |
| It is about what a file must have | The template of that file |
| It is knowledge about the app or its tools | The file of `memory-bank/` that has the subject |
| It holds in every phase | `CLAUDE.md`, only if no other row fits: everyone reads it every time |

Then write it:

- Correct or complete what already exists before adding something new. Two rules about the
  same thing end up disagreeing.
- Write for the cause, and not for this one case. "Test an edit with linked data" helps the
  next spec. "Test renaming a habit" does not.
- Add the failure to the `evals/` of the skill that changed, as a scenario. Do not put its
  answer in the examples of the skill.
- Follow how the harness is written: what changes with time stays out of the skills.

`references/examples/proposals.md` shows good and bad ones.

## 6. Try it

- Run the checks that exist, such as `python3 .claude/scripts/read-first.py --check`.
- A new script or check: show it catching this problem, and staying quiet when all is well.
- A change in a skill: read it again as if you knew only the files. Would it have avoided
  the problem? If you can, run its new scenario. If you did not run it, say so.

## 7. Update the notes

- **`memory-bank/friction.md`:** one entry for each friction, with the format of
  `.claude/templates/friction.md`. If it is there already, add this spec to it.
- **`state.json` of the spec:** `phase` as `learn` and `status` as `done`. It becomes true
  when this pull request is merged.

## 8. Open the pull request

One commit for each proposal, so that each one can leave alone, and one for the notes.
Open it to the target branch, as `memory-bank/github.md` explains, with the description of
`references/examples/description.md`.

Even with no proposal, open it with the notes.

## 9. Follow the answers

- **Accepted:** write it in `friction.md`.
- **Rejected:** revert its commit, and write the reason in `friction.md`.
- **Changed by the requester:** change it, and show the new text.
- No answer is not an acceptance. The requester merges, and only after every proposal has
  an answer.

After the merge, the spec is over. Tell `build-spec`, which deletes the branches and the
worktrees.

</steps>

<criteria>
Before you show the proposals, every answer is yes:

- **Based on facts:** does each one point to something written in the notes?
- **Right cause:** would it have avoided the problem, and not only this case of it?
- **Right place:** will it be read, or run, at the moment it is needed?
- **Small:** is it the smallest change that works?
- **Independent:** can the requester reject one and keep the others?
- **Honest:** does it say what was not tried, and what it costs?
</criteria>

<rules>
- Never change the app here. A bug in it is a new request: show it to the requester.
- Never blame a person or an agent.
- Never propose less testing, less review or fewer approvals because they were slow. Show
  the numbers, and let the requester decide.
- Never change a rule of the harness outside this pull request.
- Never copy private data from the notes or from the comments.
</rules>
