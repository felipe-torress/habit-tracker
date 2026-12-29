# Examples of tests

These cases are illustrations, not facts about the app.

## Which kind

| What has to be proven | Smallest kind that proves it |
|---|---|
| A rule or a calculation | Unit |
| What a screen shows for each state | Unit, on the view model |
| What is saved, erased or converted | Database |
| What a screen reader says | UI |
| It is still there after closing the app | Emulator |
| A path through several screens | Emulator |
| Look and motion | Emulator, with images or video, and human review |

## Would it fail if the criterion were broken?

<example type="good">
| C-4 | Database | A habit with three days done is renamed, and the three days are still there |

If renaming erased the days, this test would fail.
</example>

<example type="bad" why="It passes even if the days are erased">
| C-4 | Unit | Renaming a habit calls the repository |
</example>

<example type="bad" why="Behavior depends on a person looking, and a test could prove it">
| C-4 | Human review | The requester renames a habit and looks at the days |
</example>

## What to test when something fails

A test never decides how the app behaves. What it expects comes from the approved
spec: a criterion, or a row of its table of states.

<example type="good" why="The spec says it: its table of states has 'Could not save'">
| States: could not save | Unit | The habit goes back to pending, with a message |
</example>

<example type="bad" why="The spec says nothing about trying again. The agent made up a rule, and the test would fail for a reason that nobody approved">
| Saving fails | Unit | The app tries three more times, then shows a message |
</example>

<example type="good" why="The spec does not say what happens, so the agent asks before planning a test">
The spec does not say what the person sees when saving fails. I suggest that the
habit goes back to pending, with a message. Can I add this to the spec?
</example>

<example type="good" why="It only checks that saved data is not lost, and it is marked as extra, so the requester can remove it">
| Extra: saving fails | Database | The days already done are still there |
</example>
