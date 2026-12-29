# Example of a report

This case is an illustration, not a fact about the app.

<example type="good">
Validation of spec 05 at commit `a1b2c3d`, on a Pixel 7a emulator with Android 14.
1 failed, 1 unknown, 3 passed.

| Criterion | Result | Evidence |
|---|---|---|
| C-3 The day is celebrated once | failed | `C-3-celebration.mp4` |
| C-4 The list starts over at midnight | unknown | no test ran |
| C-1 Home shows today's habits | passed | `maestro.xml`, `C-1-home.png` |
| C-2 A check survives closing the app | passed | `C-2-check.mp4` |
| C-5 The light spreads from the finger | passed | `C-5-light.mp4` |

**1. Serious: the celebration appears again**
- **Expected:** once a day (C-3)
- **What happened:** it appears each time the last habit is unchecked and checked
- **How to repeat:** complete every habit, uncheck the last one and check it again
- **Could have been caught by:** the test of C-3, which only completes the day once

**2. Medium: the "Progress" tab breaks in the middle of the word**
- **Expected:** a readable name with the largest font
- **How to repeat:** font at 2.0, open Home. Image `font-home.png`
- **Could have been caught by:** the plan, in the questions about large fonts

**Not proven:** C-4 has `DayChangeTest` in the plan, but the file does not exist.
**For the requester to see:** C-5, whether the motion looks smooth.
**Not tested:** nothing else.
</example>

<example type="bad" why="It hides what was not tested, and nothing can be checked">
Everything works well. I tested the main flows and the screens look like Figma.
</example>
