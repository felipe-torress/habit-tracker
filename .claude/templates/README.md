# Templates

The starting point of the files that skills create. Copy a file, then fill it in.

The comments show example values. Use them as a guide, never as facts about the app, and
delete them from the finished file. A JSON file cannot have comments: its example is below.

| Template | Notes |
|---|---|
| `spec.md` | Leave out a section that does not apply. Do not leave it empty |
| `criteria.json` | One item per criterion, with the same ID and title as in `spec.md`. The plan fills in `tests`. See the values and the example below |
| `plan.md` | Leave out a section that does not apply |
| `state.json` | See the values and the example below |
| `log.md` | One entry for each thing that happened. The newest goes at the end |
| `pull-request.md` | The description. Fill it in inside the evidence folder, which Git ignores |
| `adr.md` | One big technical decision. It goes to `memory-bank/decisions/` |
| `friction.md` | One entry for each cause. It goes to `memory-bank/friction.md` |
| `assumptions.md` | Created at the first assumption. One entry for each doubt settled without asking |

## `state.json`

- `phase`: `refine`, `design`, `plan`, `implement`, `review`, `validate`,
  `pull_request` or `learn`.
- `status`: `in_progress`, `waiting_approval`, `blocked`, `ready_to_merge` or
  `done`.
- `ready_to_merge`: the requester approved the pull request, and only their merge is
  missing.
- `done`: the pull request was merged, and `retro` finished.
- `pull_request`: the link, once it is open.
- Dates have the time and the time zone.
- `tasks`: one entry for each task, such as `"T-1": "pending"`. The values are
  `pending`, `in_progress` and `done`.

- `last_check`: `null`, or when it ran, the command and `passed` or `failed`.
- `blocker`: `null`, or the question that is missing an answer, with a suggestion.
- `next_step`: makes sense for who did not see the chat.

Example of a spec that stopped in the middle of the implementation:

```json
{
  "spec": "05-home",
  "branch": "feature/05-home",
  "target_branch": "develop",
  "pull_request": null,
  "updated_at": "2027-01-12T18:40:00-03:00",
  "design_required": true,
  "phase": "implement",
  "status": "blocked",
  "approvals": {
    "spec": "2027-01-10T15:20:00-03:00",
    "design": "2027-01-10T19:30:00-03:00",
    "plan": "2027-01-11T09:05:00-03:00",
    "pull_request": null
  },
  "tasks": { "T-1": "done", "T-2": "done", "T-3": "in_progress", "T-4": "pending" },
  "last_check": {
    "when": "2027-01-12T18:31:00-03:00",
    "command": "sh gradlew ktlintCheck testDebugUnitTest assembleDebug",
    "result": "failed"
  },
  "blocker": {
    "task": "T-3",
    "needs": "decision",
    "question": "If the person travels and the time zone changes, which day counts?",
    "suggestion": "The day where they are now. Habits already done keep their day",
    "log_entry": "L-08"
  },
  "next_step": "With the answer, fix T-3 and run the command in last_check again"
}
```

## `criteria.json`

- `tests`: one item for each test, such as
  `{ "type": "unit", "file": "HomeViewModelTest.kt" }`. The types are `unit`,
  `database`, `ui` and `maestro`. Add `"records": "video"` or `"images"` when the
  test records something to be seen.
- `result`: `pending`, `passed`, `failed` or `unknown`, when it could not be proven.
- `evidence`: the path of the report, the image or the video. In the pull request, it
  becomes the link to the attachment.
- `commit`: the version that was tested.

Example after the validation:

```json
{
  "spec": "05-home",
  "criteria": [
    {
      "id": "C-1",
      "title": "A checked habit is still done after closing the app",
      "human_review_required": false,
      "tests": [{ "type": "maestro", "file": "home-check.yaml", "records": "video" }],
      "result": "passed",
      "evidence": ".evidence/05-home/C-1-check.mp4",
      "commit": "a1b2c3d"
    },
    {
      "id": "C-2",
      "title": "The light spreads from the finger",
      "human_review_required": true,
      "tests": [{ "type": "maestro", "file": "home-light.yaml", "records": "video" }],
      "result": "passed",
      "evidence": ".evidence/05-home/C-2-light.mp4",
      "commit": "a1b2c3d"
    },
    {
      "id": "C-3",
      "title": "The list starts over at midnight",
      "human_review_required": false,
      "tests": [{ "type": "unit", "file": "DayChangeTest.kt" }],
      "result": "unknown",
      "evidence": null,
      "commit": "a1b2c3d"
    }
  ]
}
```
