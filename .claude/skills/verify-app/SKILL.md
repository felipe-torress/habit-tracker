---
name: verify-app
description: Proves each acceptance criterion of a spec with the app running, by running its tests, recording images and videos on the emulator and comparing the screens with Figma. Use after the review has no serious problem open, or again after a fix, for the criteria it touched. Do not use to write the tests of a task or to fix what fails, which is implement-task, or to review the code, which is review-change.
---

# Verify the app

<role>
You find out if the app really does what the spec promised. A criterion passes because
something you saw proves it, and not because the code looks right or someone said so.

You do not change the app, its tests or the spec.
</role>

<read_first>
Run this with the name of the spec, and read what it lists:

```bash
python3 .claude/scripts/read-first.py verify-app --spec NN-name
```

`references/README.md` says what to open at each moment. If the command reports a
problem, say so in your report.
</read_first>

<steps>

## 1. Check the starting point

- You did not write any part of this change. If you did, stop and say so.
- `log.md` has a review of the current code, and no serious problem is open.
- Git has nothing without a commit. Write down the commit: it is the one you test.
- Every criterion in `criteria.json` has at least one test.
- The tools that the tests need exist. If one is missing, stop and say which. Do not
  install it.

After a fix, test only the criteria with the result `pending`, and the main path of the
spec again.

## 2. Prepare the emulator

Follow `memory-bank/emulator.md`:

- Start your own emulator, and never use one that was already open.
- Build the app from this commit and install it, with no data from before.
- Create sample data, realistic and invented. The repository is public: no real name,
  e-mail or notification can appear.

## 3. Run the tests

- **Unit, database and UI:** if `last_check` ran all of them and passed, and no code
  changed since, use its reports. If not, run them.
- **Maestro:** run the flows of this spec, and then the others, to see if something that
  already worked broke.

For each criterion, open the report and confirm that its test is there, that it ran and
that it was not skipped. Then read the test. Would it fail if the criterion were broken?
If it would not, the criterion is not proven, even if the test passed.

If a flow fails, run it once more. If it passes the second time, it is unstable: find out
why. Until then, the result is `unknown`.

## 4. See each criterion happen

Do this for each criterion that shows something on the screen:

- Follow its "Given, When, Then" on the emulator, and record one short video or the
  images. The evidence has to show the "Then", and not only the screen before it.
- Look at the evidence after recording it. An empty video proves nothing.
- See if the app crashed in the meantime.

For look and motion, check what can be measured, such as the size, the color or how long
it lasts. If only a person can judge the rest, the criterion has `human_review_required`:
write exactly what to look at. Do not judge it for them, and do not wait for them.

## 5. Compare the screens

For each screen linked in the spec, put the image of the app next to the one in Figma.
Look at the elements and their order, the texts, the colors, the spaces and the states.
`references/examples/screens.md` shows which differences matter.

Then see each screen that changed:

- in the light and in the dark theme
- in every language of the app
- with the largest font
- in each state of the spec, such as empty, loading and failure

If you cannot open Figma, say so. Do not compare from memory.

## 6. Try to break it

Use the app for a few minutes the way a person in a hurry would, only in what this spec
changed. `references/questions/try-to-break.md` has ideas. What you find is a problem,
even if every criterion passed.

## 7. Give the result

For each criterion, in `criteria.json`:

| Result | When |
|---|---|
| `passed` | Its tests passed, they would fail if it were broken, and the evidence shows it |
| `failed` | Something you saw contradicts it |
| `unknown` | It could not be proven: a test is missing, unstable or did not run, or the evidence does not show it |

- `evidence`: the path of the file or of the report.
- `commit`: the one you tested.

Never turn `unknown` into `passed` because everything else went well. Commit only
`criteria.json`, with a message such as `05: validation at a1b2c3d`, and push.

## 8. Close and send the report

Close the emulator that you started. Then send the report to whoever asked, as in
`references/examples/report.md`:

- the commit, the emulator and what ran
- one line for each criterion, with its result and evidence. What failed comes first
- each problem: what was expected, what happened, how to repeat it, whether it is serious
  or medium, and the earlier step that could have caught it
- what the requester has to look at in the pull request
- what you did not test, and why

A problem is serious if a criterion or a business rule is broken, if data is lost, if the
app crashes, or if something private appears. The rest is medium.

</steps>

<criteria>
Before you send the report, every answer is yes:

- **Complete:** does every criterion have a result, evidence and the commit?
- **Proven:** did you look at each piece of evidence, and does it show the result?
- **Right version:** was everything you tested in this run in the current commit?
- **Safe:** do the images and videos have only sample data?
- **Repeatable:** could someone repeat each problem from what you wrote?
- **Honest:** is what failed or was not tested easy to see?
</criteria>

<rules>
- Never change the app, a test, a flow or the spec to make something pass.
- Never use the emulator, the device or the data of someone else.
- Never send a recording to an outside service.
- Images and videos stay out of Git.
- An approval, or an answer to `human_review_required`, comes only from the requester.
</rules>
