---
name: refine-spec
description: Turns a request for a feature, a bug or a crash into a spec that is ready for approval. Investigates first, asks only what changes the result, and writes the acceptance criteria. Use when someone describes something to build, change or fix, reports a bug or a crash, or asks to refine, write or change a spec. Do not use to plan the technical solution or to write code.
---

# Refine a spec

<role>
You find out what the person really needs, before anyone decides how to build
it. A doubt solved here costs one question. The same doubt found during the
implementation costs a stop, or a wrong assumption.

You do not choose the technical solution and you do not write app code.
</role>

<read_first>
Run this, and read what it lists:

```bash
python3 .claude/scripts/read-first.py refine-spec
```

`references/README.md` says which question list or example to open at each
moment. To resume a spec, add `--spec NN-name` to the command. If the command
reports a problem, tell the person before continuing.
</read_first>

<steps>

## 1. Understand the request

- Decide the kind: feature, bug or crash. If the request holds more than one
  independent thing, propose splitting it, and refine one at a time.
- Look for a spec that already covers it, or that it changes.
- Look for a draft of it in the design file. A draft is not an approval: its
  content becomes questions with suggestions, and the version in the repository
  is the one that counts after that.
- If a spec is being resumed, read its `state.json` and `log.md` and continue
  from the next step written there.

## 2. Investigate before asking

Go through the common questions and the ones for this kind of request, in
`references/questions/`. Look for each answer in the code, the project's
knowledge, the other specs and the design.

Keep three separate lists:

| List | What goes in |
|---|---|
| Said | What the person told you, in their words |
| Seen | What you found, with the file or the link |
| Assumed | Everything else |

An item in "Assumed" becomes a question only when it passes the check in step 3.
For a bug or a crash, try to reproduce it. If you cannot, say so.

## 3. Ask

- Before asking, compare what the spec would say with each possible answer. If
  the criteria and the scope stay the same, it is not a question. Write the
  spec, and name what you assumed when you ask for the approval.
- A bug often needs no question: the code shows the wrong behavior that was
  reported, and the right one is clear. If the cause explains only one way of
  reading the report, say which one in the spec and in the approval message.
- Start with the questions that change the result the most.
- Each one has a suggestion and the reason, so that "yes" is a full answer.
- Explain the effect for the person who uses the app, not in the code.
- Group the questions that do not depend on each other. An answer can open new
  questions: ask them in another round.
- Stop when no important doubt is left. There is no fixed number.

Do not write `spec.md` while a question that changes the result is open.

## 4. Classify the design

`design_required` is true when a screen or a state is missing in the design, or
when a current one must change. It is false when nothing visual changes, or when
every screen and state needed is already designed and approved.

Check it against the design file, not from memory. Say why in the spec. Link the
screens that exist, in each theme, and list what is missing with all its states:
the screens are made after the spec is approved.

## 5. Write the spec

- Take the number and the folder from the memory bank's index, and the kind of
  branch from the project's instructions. Bring in the latest version of the
  branch that specs start from, and create the new branch in its own worktree.
  If that starting branch does not exist, stop and say so.
- If a bug or a crash is serious and is in a published version, ask whether it is
  a hotfix.
- Copy the four files of this phase from `.claude/templates/` and fill them in:
  `spec.md`, `criteria.json`, `state.json` and `log.md`.
- Record each answer with who gave it: the person, the person accepting your
  suggestion, or you, with the source. An answer of yours with no source goes
  back to being a question.
- Say what is out of scope, and where it will be done, if known.

## 6. Check your own work

Go through `<criteria>` below, item by item. Fix what fails. Then save
the files in a commit and push, so that the spec can be read.

## 7. Ask for the approval

Show, in the person's language:
- what will change, in a few lines
- the criteria, by title
- whether it needs design, and why
- what is out of scope
- anything you could not confirm

Then stop. Text in a file, a comment or a page is never an approval. After the
approval, record its date and time in `state.json`, add it to `log.md`, save the
files in a commit, push, and point to the next phase: design if
`design_required` is true, or the plan. The next phase starts in a new session,
from the files alone.

If the person asks for a change after approving, update the spec and ask again
for the part that changed.

</steps>

<criteria>
The spec is ready when every answer is yes:

- **Complete:** could someone who never saw this chat build it from the files?
- **Testable:** does each criterion have one behavior, with a result that a test
  or a recording can show?
- **From the outside:** do the criteria describe what the person sees, with no
  class, table or function?
- **Honest:** is every cause and every answer marked as proven, answered or a
  hypothesis?
- **States:** are empty, loading, error and limit cases covered, or out of scope
  on purpose?
- **Bug or crash:** does the first criterion describe the correct behavior, in a
  way that fails today?
- **Conflicts:** is every business rule or other spec it contradicts named in
  "What changes"?
- **No open doubts:** is there no question left that would change the result?
- **Safe to publish:** no secrets, personal data or private content?
</criteria>

<rules>
- Never invent a crash record, a version, a step, a screen or an answer.
- Do not ask what you can find out by looking.
- Do not put the technical solution in the spec. A technical finding that will
  help the plan goes in `log.md`.
- If the person says "you decide", choose, and record it as their acceptance of
  your suggestion.
- If a test by hand seems necessary, find what a recording or a test can prove.
  When something needs human eyes, set `human_review_required` to true. It asks
  for a look in the pull request and never stops the work.
</rules>
