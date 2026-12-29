# Examples of assume or stop

The six questions are in `CLAUDE.md`. These cases are illustrations, not facts about
the app.

<example type="good" decision="assume" why="It changes one line, and nobody loses anything if it is wrong">
Two habits have the same time, and the spec does not say which comes first. All six
answers are "no". In `assumptions.md`:

## S-1 · Two habits at the same time: the one created first comes first

- **Status:** waiting
- **When:** 2027-01-12T10:05:00-03:00
- **Question:** when two habits have the same time, which comes first?
- **Why this answer:** the order stays the same from one day to the next.
- **Other option:** alphabetical order.
- **Affects:** T-2, only the order of the list
- **To undo:** change one line and one test
- **Answer:** none yet
</example>

<example type="good" decision="stop" why="It touches saved data, and other parts of the app depend on the answer">
If the person travels and the time zone changes, the spec does not say which day
counts.
</example>

<example type="good" decision="stop" why="It changes the technical approach that was approved">
The plan reuses a function that, in the code, erases the tasks of the habit. Writing
another one would solve it, but it is not what was approved.
</example>

<example type="bad" decision="assume" why="A new text for the person is never a small doubt: the requester approves every text">
There was no text for the error, so I wrote "Something went wrong".
</example>

<example type="bad" decision="stop" why="All six answers are 'no'. It stops the work for something that costs one line">
Should this function be called `getDaysDone` or `getCompletedDays`?
</example>
