# Example of a description

This case is an illustration, not a fact about the app.

<example type="good">
**Title:** `05: Home and completed day`

```markdown
The app now opens on today's habits. Checking the last one celebrates the day, once.

## What I need from you

- **Look at the motion** in the video of C-5: does the light feel soft, and start at the
  finger?
- **Confirm or correct S-1:** two habits at the same time appear in the order they were
  created. The other option is alphabetical order.

## Criteria

5 of 5 passed, at `a1b2c3d`, on a Pixel 7a emulator with Android 14.

| Criterion | Result | Evidence |
|---|---|---|
| C-1 Home shows today's habits | passed | Image below |
| C-2 A check survives closing the app | passed | Video below |
| C-3 The day is celebrated once | passed | Video below |
| C-4 The list starts over at midnight | passed | `DayChangeTest`, 3 tests passed |
| C-5 The light spreads from the finger | passed, needs your look | Video below |

### C-1 · Home shows today's habits

![Home with three habits, one checked](C-1-home.png)

### C-2 · A check survives closing the app

![](C-2-check.mp4)

### C-3 · The day is celebrated once

The last habit is checked, unchecked and checked again. The celebration appears only the
first time.

![](C-3-celebration.mp4)

### C-5 · The light spreads from the finger

![](C-5-light.mp4)

## What changed

- A new Home screen, which is now the first tab
- A new table for the days done, with a migration. Existing habits are kept: the test
  opens a database of the version before
- One decision to know about: a day belongs to the date on the phone. See
  `memory-bank/decisions/05-0001-day-by-local-date.md`

## Not fixed, or not tested

- **Medium:** the "Progress" tab breaks in the middle of the word with the largest font.
  It was like this before.
- **Not tested:** a phone with Android 8, the oldest version accepted
```
</example>

**Why it is good:** it starts with what the requester must do, every criterion of
the spec is in the table, each result has its proof, and what is weak has the same space as what is good.

<example type="bad" why="Nothing can be checked, the assumption is hidden and the codes mean nothing to who did not follow the work">

```markdown
Implements T-1 to T-6. All tests pass and everything was validated. Ready to merge!
S-1 was applied as in the log.
```
</example>
