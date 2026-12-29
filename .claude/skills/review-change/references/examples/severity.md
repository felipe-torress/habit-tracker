# Examples of severity

These cases are illustrations, not facts about the app.

<example rating="serious" why="The person loses data just by editing a habit">
Saving uses `REPLACE`. Saving a habit that already exists deletes the row and, with it,
the days linked to it.
</example>

<example rating="serious" why="It brings something that needs approval, even though it works">
The reminder is right, but the change asks for the permission of exact alarms, and the
plan does not mention it.
</example>

<example rating="serious" why="The test stopped checking the criterion">
The test of C-4 compared the days before and after. Now it only checks that the habit
still exists.
</example>

<example rating="medium" why="The app works, but not for people who use a screen reader. If the spec had it as a criterion, it would be serious">
The check button has no description for TalkBack.
</example>

<example rating="medium" why="Nothing is wrong today, but whoever changes one will forget the other">
The rule of what counts as a completed day was copied to a second file.
</example>

<example rating="do not report" why="It is taste, and nobody is affected">
The variable could have a clearer name.
</example>

<example rating="wrong" why="The rating went down because it seems rare. The question is whether data can be lost, and it can">
Two quick taps on "Save" erase the first task. Medium, because few people tap twice.
</example>
