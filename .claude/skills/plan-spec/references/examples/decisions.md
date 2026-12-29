# Examples of decisions

These cases are illustrations, not facts about the app.

<example type="good">
### D-1 · How the day change reaches the screen

- **Decision:** the date is part of the data flow, so the list updates by itself.
- **Other option:** check the date when the app comes back to the screen.
- **Why:** the other option misses midnight with the app open (C-6).
- **ADR:** yes, 05-0001. Other specs will use the same date
</example>

<example type="good">
### D-2 · Where to remember that the celebration was shown

- **Decision:** save the date of the last celebration on the phone.
- **Other option:** keep it in memory while the app is open.
- **Why:** in memory, opening the app again would repeat it (C-3).
- **ADR:** no. It only affects Home
</example>

<example type="bad" why="The other option is not real, and the reason does not point to the spec">
### D-3 · Whether to save the habits

- **Decision:** use the database, because it is a best practice.
- **Other option:** do not save them.
</example>

<example type="bad" why="It changes what was approved. This is a question, not a decision">
### D-4 · The celebration shows every time, because it is simpler
</example>
