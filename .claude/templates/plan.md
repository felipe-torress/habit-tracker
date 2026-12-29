# Plan · NN Name

## What I understood

What changes for the person, in two or three lines, in your own words.

<!-- Example:
Home becomes the first screen and shows only what is left today. Checking the last habit
celebrates the day, once.
-->

## Solution

### Overview

How it works, from the data to the screen. Add a diagram when three or more parts
talk to each other.

<!-- Example:
Checking a habit saves the day in the new table. Home listens to that table and to the date
of today, so the list updates by itself, even if midnight passes with the app open.
-->

### One title for each central part

What it does and why. A short snippet only when words are not enough. It shows the
idea, not the final code.

<!-- Example:
### The date of today

`TodayProvider` sends the date when Home opens, when the app comes back to the screen and at
midnight. The rest of the app never asks the phone for the date, so a test can choose it.
-->

## Technical decisions

### D-1 · What had to be decided

- **Decision:** …
- **Other option:** …
- **Why:** …
- **ADR:** yes, NN-0001, or no. The reason in one sentence

<!-- Example:
### D-1 · Where to remember that the celebration was shown

- **Decision:** save the date of the last celebration on the phone.
- **Other option:** keep it in memory while the app is open.
- **Why:** in memory, opening the app again would repeat it (C-3).
- **ADR:** no. It only affects Home
-->

## Affected parts

| Part | Change |
| --- | --- |

<!-- Example:
| `app/…/ui/screens/home/` | New screen and view model |
| `app/src/main/res/values*/strings.xml` | New texts, English and Portuguese |
| Database | New table `completions`, with a migration |
| `memory-bank/architecture.md` | The new table |
-->

**Deletes or converts data:** no, or what, and how it is protected.

**New library, permission or outside service:** none, or which one and why.

<!-- Example:
**Deletes or converts data:** yes. The days done move to a new table. The old column is
deleted only after a test shows that every day was copied.

**New library, permission or outside service:** none.
-->

## Risks

| Risk | What we do |
| --- | --- |

<!-- Example:
| The migration can lose habits | It is T-1, tested with data from the version before |
-->

## Tasks

The graph of what depends on what. `task-graph.py` draws it from the tasks below.
Leave it out when there is only one task.


### T-1 · Title with the result

- **Does:** …
- **Size:** small or large. The reason in one sentence
- **Criteria:** C-1
- **Depends on:** nothing, or the tasks, such as T-1
- **Touches:** the files and folders it changes, each with its full path, such as
  `app/src/main/res/values/strings.xml`

Only in a task that fixes a problem found later, add "**Fixes:** L-NN" and
"**Test:** what proves the fix".

<!-- Example:
### T-2 · Home shows what is left today

- **Does:** the screen with its states, checking and unchecking, and the texts.
- **Size:** large. A whole new screen
- **Criteria:** C-1, C-2, C-4
- **Depends on:** T-1
- **Touches:** `app/src/main/java/com/example/ui/screens/home`,
  `app/src/main/res/values/strings.xml`

### T-6 · Keep the days when a habit is edited

- **Does:** renaming a habit no longer erases the days already done.
- **Size:** small. One function, in one place
- **Criteria:** C-4
- **Depends on:** T-2
- **Touches:** `data/src/main/java/com/example/database/HabitDao.kt`
- **Fixes:** L-11
- **Test:** edit a habit that has three days done, and check that they are still there
-->

## How each criterion is tested

| Criterion | Test | What it proves |
| --- | --- | --- |

<!-- Example:
| C-1 | Unit | Two quick taps check two habits |
| C-2 | Maestro | The habit is still done after closing the app |
| C-3 | Maestro, with video | Slow frames are measured. The requester sees the video |
| States: could not save | Unit | The habit goes back to pending, with a message |
| Extra: saving fails | Database | The days already done are still there |
Extra is only for a test that checks that saved data is not lost or damaged.
-->
