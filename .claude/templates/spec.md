# NN · Name

**Design required:** yes or no. The reason in one sentence.

<!-- Example:
**Design required:** yes. Home with no habits has no screen in Figma.
-->

## Why

The problem, for the person who uses the app.

<!-- Example:
To know what is left today, the person opens each habit. Many forget one and only notice at
night.
-->

## What happens today

Only for a bug or a crash. The current behavior, the steps, and the cause:
confirmed, or a hypothesis. For a crash, the cleaned record and the versions.

<!-- Example:
Restarting the phone makes the reminder ring twice.
1. Create a habit with a reminder. 2. Restart the phone. 3. Wait for the time.
Hypothesis: it is scheduled again on each restart, without removing the old one. Read in the
code, not reproduced yet.
-->

## What changes

- One change per line. Name any business rule or spec it contradicts.

<!-- Example:
- The app opens on Home, with the habits of today that are not done yet.
- Checking a habit moves it to a group of completed ones.
- Changes a rule of `product.md`: a day can be reopened (03, C-2). Now, only until midnight.
-->

## Acceptance criteria

### C-1 · Title with the result

```gherkin
Given the starting situation
When one action
Then the result the person sees
```

Add "Human review: …" above the scenario when it needs human eyes.

<!-- Example:
### C-1 · A checked habit is still done after closing the app

```gherkin
Given a habit of today that is not done
When the person checks it, closes the app and opens it again
Then the habit appears as completed
```

### C-2 · The light spreads from the finger

Human review: the motion feels soft.

```gherkin
Given a habit of today that is not done
When the person checks it
Then a light spreads from the point that was touched, for 450 ms
```
-->

## Screens

| Screen | Figma |
| --- | --- |

<!-- Example:
| Home | [9:4](https://www.figma.com/design/FILE_KEY?node-id=9-4) |
| Home in dark | [66:2002](https://www.figma.com/design/FILE_KEY?node-id=66-2002) |
| Home with no habits | To be designed. The link comes in with the design approval |
-->

## States and details

### States

| State | What the person sees |
| --- | --- |

<!-- Example:
| No habits yet | An invitation to create the first one |
| Loading | Nothing for a short wait, then the loader |
| Could not save | The habit goes back to pending, with a message |
-->

### Motion

| What | Lasts | Detail |
| --- | --- | --- |

<!-- Example:
| Checking a habit | 450 ms + 600 ms | Light spreads, then the row moves |
| Reduced motion | | The final state fades in |
-->

### Events

| When | Event |
| --- | --- |

<!-- Example:
| Checks a habit | `habit_complete` |
| Completes the day | `day_complete` |
-->

## App texts

| Key | English | Portuguese | Screen |
| --- | --- | --- | --- |

<!-- Example:
| `home_habits_left` (one) | %d habit left | The same text in Portuguese, singular | 9:4 |
| `home_habits_left` (other) | %d habits left | The same text in Portuguese, plural | 9:4 |
| `home_completed_title` | Completed | The word from the glossary | 9:4 |
-->

## Out of scope

- What stays out, and where it will be done.

<!-- Example:
- Changing the order of the habits. It has no spec yet.
- The number of days in a row, which is in 06.
-->

## Refinement questions

### Q-1 · The question

- **Answer:** …
- **Answered by:** requester | requester, accepting the agent's suggestion | agent, from <source>

<!-- Example:
### Q-1 · If a habit is unchecked and checked again, does the celebration repeat?

- **Answer:** no. Once a day is enough.
- **Answered by:** requester, accepting the agent's suggestion

### Q-2 · Which day counts for a habit checked after midnight?

- **Answer:** the new day.
- **Answered by:** agent, from `product.md`
-->
