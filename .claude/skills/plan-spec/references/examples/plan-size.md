# Examples of the size of a plan

The plan grows with the risk, not with the effort. These cases are illustrations,
not facts about the app.

| Case | How to recognize it | What the plan has |
|---|---|---|
| Small | One cause, one place, nothing saved changes | Understanding, solution in a paragraph, affected parts, one or two tasks, tests |
| Medium | A new screen, or a rule with several states | Every section, with one to three decisions |
| Large | Changes saved data, or something that many parts use | Every section, a diagram, and the riskiest task first |
| Too large | It would not be read in one sitting, or has two results that could be delivered apart | A suggestion to split the spec |

<example type="good" size="small">
## What I understood

A reminder keeps ringing after being turned off. Turning it off has to silence it
at once.

## Solution

Turning a reminder off saves the change but never cancels the alarm that is already
set. `ReminderRepository.turnOff()` will cancel it, with the same ID used to create
it.

## Affected parts

| Part | Change |
|---|---|
| `ReminderRepository` | Cancels the alarm |

**Deletes or converts data:** no.

## Tasks

### T-1 · A reminder that is off does not ring

- **Does:** cancels the alarm when the reminder is turned off.
- **Size:** small. One function, in one place
- **Criteria:** C-1, C-2
- **Depends on:** nothing
- **Touches:** `app/src/main/java/…/reminders`

## How each criterion is tested

| Criterion | Test | What it proves |
|---|---|---|
| C-1 | Unit | Turning it off cancels the alarm. Fails today |
| C-2 | Unit | The other reminders stay set |
</example>

<example type="bad" size="small" why="A bug fix with a decision that nobody had to make, a risk that is not real and a refactoring that no criterion asks for">
### D-1 · Whether to cancel the alarm

- **Other option:** do not cancel it.

### T-3 · Move every repository to a new structure
</example>

<example type="split">
The spec has the monthly report and the sharing of the report. The report is useful
without the sharing. I suggest delivering the report first, and leaving the sharing
to its own spec.
</example>
