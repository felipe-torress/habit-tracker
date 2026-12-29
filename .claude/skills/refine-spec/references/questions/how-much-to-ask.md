# How much to ask

Ask what changes the result, and stop when no important doubt is left. The
amounts below are a reference, not a limit.

## Find your case

| Case | How to recognize it | Usual amount |
|---|---|---|
| [None](#none) | The code shows the problem, and the right behavior is clear | 0 |
| [Small](#small) | The right behavior is clear, except for one detail | 1 |
| [Medium](#medium) | A new screen, with several states | About 5, in one round |
| [Large](#large) | Many rules, and they affect saved data | About 8, in two rounds |

The case can change while you investigate. An answer that opens new doubts moves
the request to a larger one.

## Examples

These cases are illustrations, not facts about the app.

### None

<example size="none">
**Request:** the reminder still rings after I turn it off.

**Questions:** none.

**Why:** the code shows that turning it off never cancels the alarm, and the
expected result is clear. No answer would change the criteria.

**In the spec:** the cause was read in the code and not reproduced yet.
</example>

### Small

<example size="small">
**Request:** the Save button stays disabled after fixing the name.

**Questions:** 1
- Should the error disappear while typing, or on save?

**Why:** a small bug with a clear expected result, except for the moment.
</example>

### Medium

<example size="medium">
**Request:** Home with today's habits and the celebration.

**Questions:** 5, about
- the day change
- reopening the day
- empty states
- the order of the list
- repeating the celebration

**Why:** a new screen with several states. Each question changes the result.
</example>

### Large

<example size="large">
**Request:** streak with a weekly pause.

**Questions:** 8, in two rounds. The second round came from the answers.

**Why:** many rules affect saved data, so asking was better than assuming.
</example>
