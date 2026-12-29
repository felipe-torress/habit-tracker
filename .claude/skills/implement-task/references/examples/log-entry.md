# Examples of a log entry

These cases are illustrations, not facts about the app.

<example type="good">
## L-07 · T-2 done

- **When:** 2027-01-12T11:50:00-03:00
- **Type:** task done
- **What happened:** Home shows today's habits, and they can be checked and
  unchecked. Two quick taps on the same habit saved it twice. Now the second tap
  undoes the first, as C-2 asks.
- **Evidence:** the build and the unit tests passed. The UI tests were written and
  did not run yet.
- **Assumptions:** S-1
</example>

<example type="good" why="Whoever continues does not try the same thing again">
## L-05 · Waiting for midnight stops while the phone sleeps

- **When:** 2027-01-11T11:30:00-03:00
- **Type:** failed attempt
- **What happened:** T-1 waited until midnight to send the new date. After a long
  sleep, the date was still the old one. Now Home asks for the date again when the
  person returns to it.
- **Evidence:** `DayChangeTest` expected Jan 12 and got Jan 11
</example>

<example type="bad" why="No evidence, and it hides that a test did not run">
- **Type:** task done
- **What happened:** implemented everything, all good
</example>
