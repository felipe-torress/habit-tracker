# Examples of criteria

These cases are illustrations, not facts about the app.

<example type="good">
### C-3 · The celebration shows once a day

Given I finished all habits and saw the celebration today
When I uncheck "Read"
And I check "Read" again
Then the celebration does not open
</example>

<example type="bad" why="It describes the code, and has two behaviors">
Given the HabitDao has completions
When the flow emits
Then the flag is saved and the animation is smooth
</example>
