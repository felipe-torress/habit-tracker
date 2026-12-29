# Examples of causes

How to write the cause of a bug or a crash.
These cases are illustrations, not facts about the app.

<example type="good">
Hypothesis: the reminder rings twice because it is scheduled again each time the
phone restarts, without removing the old one (`ReminderScheduler.kt`, an
invented file). Read in the code, not reproduced yet.
</example>

<example type="bad" why="A guess written as a fact">
The reminder rings twice because the phone restarted.
</example>
