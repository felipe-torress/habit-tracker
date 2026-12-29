# Example of a description

This case is an illustration, not a fact about the app.

<example type="good">
**Title:** `harness: what spec 05 taught`

```markdown
Two improvements for you to accept or reject. Each one is a separate commit, so one can
enter without the other.

## 1. Ask about linked data in the plan

- **Why:** editing a habit erased its days. The review found it, and it cost one more task.
- **What changes:** one question in `plan-spec`, and a scenario in its `evals/`
- **Cost:** one more question in plans that change data
- **Tried:** the scenario was not run

## 2. Check that every text has both languages

- **Why:** a text appeared only in English, in 05 and in 07.
- **What changes:** a script, run before each commit
- **Cost:** less than a second in each commit
- **Tried:** it finds the old mistake, and says nothing in the current code

## Written down, with no change for now

- The emulator took long to start once. It did not happen again.

## What worked

- The list of files that each task touches avoided a conflict between T-2 and T-4.

## Found in the app

- The name of a tab breaks with the largest font. It needs its own request.
```
</example>
