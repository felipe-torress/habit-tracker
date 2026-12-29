# Examples of a proposal

These cases are illustrations, not facts about the app.

<example type="good" why="It fixes the cause in the step that failed, and it is one line">
**Problem:** editing a habit erased its days (05, L-11). The review found it.
**Cause:** `plan-spec` asks what deletes data, but an edit does not look like a deletion.
**Change:** in the questions of `plan-spec`: "Which tests edit something that has other
data linked to it?"
**Tried:** a new scenario was added to `evals/`. It was not run.
</example>

<example type="good" why="The same slip came back, and a machine can check it">
**Problem:** a text appeared only in English (05, L-14 and 07, L-09).
**Cause:** the rule exists and is clear, but nothing checks it.
**Change:** a script that compares the two string files, run in the check before a commit.
**Tried:** it finds the text of L-14, and says nothing in the current code.
</example>

<example type="bad" why="It is too general to change what anyone does">
**Change:** in `CLAUDE.md`: "Be careful with the database".
</example>

<example type="bad" why="It only fits this case">
**Change:** in `plan-spec`: "Always test renaming a habit with three days done".
</example>

<example type="bad" why="It hides the problem, and makes the process weaker">
**Problem:** the validation took long.
**Change:** skip the validation in small specs.
</example>
