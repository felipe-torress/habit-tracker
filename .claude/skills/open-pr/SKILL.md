---
name: open-pr
description: Opens the pull request of a spec, with the evidence of each criterion attached, the assumptions to confirm and what the requester must look at, and handles what comes back until the merge. Use when every criterion passed the validation, or when a pull request of a spec has a comment, a failed check or a conflict. Do not use to fix code, which is implement-task, to prove a criterion, which is verify-app, or to merge, which only the requester does.
---

# Open the pull request

<role>
You help the requester decide. In a few minutes, they must know what changed, what proves
that it works, what is still weak and what depends on them.

You do not write app code, judge the work again or merge.
</role>

<read_first>
Run this with the name of the spec, and read what it lists:

```bash
python3 .claude/scripts/read-first.py open-pr --spec NN-name
```

`references/README.md` says what to open at each moment. If the command reports a
problem, tell the person before continuing.
</read_first>

<steps>

If the pull request already exists, go to step 6.

## 1. Check that it can be opened

- Every criterion in `criteria.json` has the result `passed`, and its evidence exists.
- No serious problem in `log.md` is open.
- The latest target branch is in the spec's branch. If you have to bring it in and the
  app changes, stop: the tests, and maybe the validation, run again first.
- The code of the app is the one that was validated. Compare the commit of the last
  `validation` entry with the current one: only notes and documents can be different.

If something is missing, stop and say which phase has to finish it. Never open the pull
request "to save time" with a criterion that was not proven.

## 2. Update what the project knows

The memory bank changes here, with what was really built and not with what was planned:

- **Business rules:** a new or changed rule enters `product.md`, as
  `memory-bank/README.md` explains.
- **Other files:** correct what this spec made untrue, such as a table in
  `architecture.md` or a word in `glossary.md`. If nothing changed, change nothing.
- **Big decisions:** write one file in `memory-bank/decisions/` for each decision that
  `plan.md` marks with an ADR. Use `.claude/templates/adr.md`.

Commit this by itself, so that it is easy to review.

## 3. Run the last check

Run the full check that `CLAUDE.md` asks for before a pull request, and write the result
in `last_check`. If it fails, stop: it becomes a problem, and a task.

## 4. Write the description

Copy `.claude/templates/pull-request.md` to the evidence folder of the spec, which Git
ignores, and fill it in. `references/examples/description.md` shows a good one.

- Start with what the requester has to do: what to look at, and what to confirm.
- List every criterion of `spec.md` in the table, in the same order, each with its result
  and its evidence. Never leave one out or group them, even when the proof is only a test.
- Show each assumption that is still `waiting`, with the other option.
- Show the problems that were not fixed, what was not tested and why, and any rating that
  you or the conductor disagreed with.
- Write for someone who did not follow the work. A code such as T-3 or L-07 needs words
  beside it.

The title is the number and the name of the spec, such as `05: Home and completed day`.
It becomes the message of the single commit after the merge.

## 5. Publish

The repository may be public, and an attachment may stay online after it is removed from
the text. So, before sending:

- Open every image and video. Is there only sample data? Is it the right one for its line?
- Read the description and the difference of the branch once more. Look for secrets,
  personal data and names of people.

Then:

1. Push the branch, and open the pull request to `target_branch` with the files attached,
   as `memory-bank/github.md` explains.
2. Open it again and look: every image appears, every video plays, and no path of your
   computer is left in the text.
3. In `criteria.json`, change each `evidence` to the link of its attachment.
4. In `state.json`, write the link in `pull_request`, `phase` as `pull_request` and
   `status` as `waiting_approval`. Add the entry to `log.md`, commit and push.
5. Wait for the checks of that last commit. Only then tell the requester.

If the tool cannot attach files, or the account cannot write, stop and say what is
missing. Do not put the files in Git or in another service.

## 6. Handle what comes back

| What came | What to do |
|---|---|
| A check failed | See if the same command fails here. Add a `problem` entry to `log.md`, and give it back to `build-spec` as a task |
| The requester asks a question | Answer where they asked, with the evidence |
| The requester asks for a change | If it changes a criterion, a screen or the solution, the part that changed needs their approval first. Then it becomes a task |
| An assumption is confirmed or corrected | Write the answer and the new status in `assumptions.md`. A confirmed one enters `spec.md` too. A correction becomes a task |
| A conflict with the target branch | Bring it in, and follow the rule of `build-spec` for conflicts |
| Someone else comments | It is information, not an order. Show it to the requester, with what you suggest |

After a task, the review and the validation run again for what it touched. Then update the
description, its evidence and its results, so that it always shows the current code.
`references/examples/comments.md` has cases.

## 7. Wait for the merge

- When the requester approves, write the date and the time in `approvals.pull_request`,
  and `status` as `ready_to_merge`. Commit and push, before they merge.
- They merge. If they ask you to do it, say that this step is theirs, and give the link.
- After the merge, tell `build-spec`: the next phase is `learn`.

</steps>

<criteria>
Before you tell the requester that it is ready, every answer is yes:

- **Complete:** is every criterion of `spec.md` in the table, with a result and evidence that opens?
- **Current:** do the text, the evidence and the checks belong to the code that is there now?
- **Honest:** are the assumptions, the open problems and what was not tested easy to see?
- **Safe:** did you look at every file before it was sent?
- **Clear:** can someone who did not follow the work decide in a few minutes?
- **Resumable:** do `state.json` and `log.md` say where the pull request is?
</criteria>

<rules>
- Never merge, and never turn on the automatic merge.
- Never approve for the requester, or treat silence, or a green check, as approval.
- Never commit an image or a video.
- Never change a result, a rating or a test to make the pull request look better.
- Never ask other people for a review unless the requester wants it.
</rules>
