What changes for the person, in one or two sentences.

<!-- Example:
The app now opens on the habits of today. Checking the last one celebrates the day, once.
-->

## What I need from you

<!-- What to look at, and what to confirm. If there is nothing, write "Only the review and
the merge". Example:
- **Look at the motion** in the video of C-4: does it feel soft?
- **Confirm or correct S-1:** two habits at the same time appear in the order they were
  created. The other option is alphabetical order.
-->

## Criteria

N of N passed, at `commit`, on which emulator and version of Android.

| Criterion | Result | Evidence |
|---|---|---|

<!-- Every criterion of spec.md, in the same order. When the proof is only a test, write
its name and its result. Example:
| C-1 Home shows today's habits | passed | Image below |
| C-2 A check survives closing the app | passed | Video below |
| C-3 The list starts over at midnight | passed | `DayChangeTest`, 3 tests passed |
| C-4 The light spreads from the finger | passed, needs your look | Video below |
-->

### C-1 · Title of the criterion

<!-- One part like this for each criterion with an image or a video. The path of the file
becomes the attachment. A video goes alone in its paragraph, with no description. Example:
### C-1 · Home shows today's habits

![Home with three habits, one checked](C-1-home.png)

### C-2 · A check survives closing the app

![](C-2-check.mp4)
-->

## What changed

<!-- Three to six items, with what they mean. Say if data is deleted or converted, and if
there is a new library or permission. Link the decisions. Example:
- A new Home screen, which is now the first tab
- A new table for the days done, with a migration. Existing habits are kept: the test opens
  a database of the version before
- One decision to know about: a day belongs to the date of the phone. See
  `memory-bank/decisions/05-0001-day-by-phone-date.md`
-->

## Not fixed, or not tested

<!-- Each open problem with its rating, and what was not tested and why. If there is
nothing, write "Nothing". Do not delete this section. Example:
- **Medium:** the name of a tab breaks in the middle of the word with the largest font. It
  was like this before.
- **Not tested:** a phone with the oldest version of Android that the app accepts
-->
