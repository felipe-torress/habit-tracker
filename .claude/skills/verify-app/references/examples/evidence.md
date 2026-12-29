# Examples of evidence

These cases are illustrations, not facts about the app.

<example type="good" result="passed">
C-2: a completed habit is still completed after closing the app.
The flow `complete-habit.yaml` passed. The video shows the habit being checked, the app
closed, and the habit checked when it opens again.
</example>

<example type="good" result="passed" why="The date cannot be changed in the emulator, and the rule has a test that controls it">
C-6: the list starts over at midnight.
`DayChangeTest` passed in the unit test report, with the clock going from 23:59 to 00:00.
</example>

<example type="good" result="passed" why="What can be measured was measured, and the rest goes to a person">
C-5: checking a habit has a light that spreads from the finger.
The video shows it starting at the touch and ending in about 450 ms, as in the spec.
For the requester: does the motion look smooth?
</example>

<example type="bad" result="unknown" why="The video ends before the 'Then'">
C-2: the video shows the habit being checked. Marked as `passed`.
</example>

<example type="bad" result="unknown" why="The test passed, but it would also pass if the days were erased">
C-4: renaming keeps the days. The test only checks the new name. Marked as `passed`.
</example>

<example type="bad" result="failed" why="It was seen failing. Working most of the time does not prove it">
C-3: failed in one of three attempts. Marked as `passed`, because it usually works.
</example>
