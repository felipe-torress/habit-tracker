# Examples of the next step

These cases are illustrations, not facts about the app.

<example type="good">
"next_step": "Fix DayChangeTest in T-3, using the date sent by TodayProvider. Then run the command in last_check"
</example>

<example type="bad" why="It only makes sense to who was in the chat">
"next_step": "Continue with the fix"
</example>

A blocker has the question, a suggestion and where the details are:

<example type="good">
"blocker": {
  "task": "T-3",
  "needs": "decision",
  "question": "If the person travels and the time zone changes, which day counts?",
  "suggestion": "The day where they are now. Habits already done keep their day",
  "log_entry": "L-08"
}
</example>

<example type="bad" why="No question to answer, and no suggestion">
"blocker": "Time zone problem"
</example>
