# Examples of the summary

These cases are illustrations, not facts about the app.

<example type="good" size="small">
T-3 is done. The list starts over at midnight, even with the app open.

- Linter: passed in the commit.
- Did not run: `DayChangeTest`, new in this task. The task is small.
- Commit: d4e5f6a
- Assumption: S-3, the order of two habits with the same time.
</example>

<example type="good" size="large" why="It says what is wrong, where, and that it was not touched">
T-6 is written, and it is the last task. The final check failed because of T-2.

- `sh gradlew ktlintCheck testDebugUnitTest assembleDebug`: passed, 42 tests.
- `sh gradlew connectedDebugAndroidTest`: 1 of 9 failed, `HomeListTest`. The
  tenth habit cannot be reached.
- Commit: b7c8d9e
- Problem: L-14, in the list of T-2. I did not change it.
</example>

<example type="bad" why="No command, no commit, and 'should' hides that nothing ran">
Everything is implemented and the tests should pass. I also cleaned up two other
screens while I was there.
</example>
