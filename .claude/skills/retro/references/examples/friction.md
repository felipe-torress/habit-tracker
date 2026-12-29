# Examples of a friction

These cases are illustrations, not facts about the app.

| What happened | Friction? |
|---|---|
| The review found that editing a habit erased its days, and a new task fixed it | Yes. The plan had no test for it |
| The requester corrected an assumption about the order of the list | Yes. The refinement could have asked |
| The build failed because the terminal used the wrong Java | Yes, if the note about Java was missing or hard to find |
| The requester changed their mind about a color after seeing it | No. Seeing it is what the design phase is for |
| A test failed while the task was being written, and the agent fixed the code | No. This is how it should work |

<example type="good">
## Editing data erased what was linked to it

- **What happened:** the review found that saving an edit replaced the row, and the days
  already done went with it. It cost one more task, a second review and a second
  validation.
- **Where:** 05 (L-11)
- **Cause:** the questions of `plan-spec` about data ask about deleting and converting, but
  not about editing something that has linked data.
- **Improvement:** a question about it in `plan-spec`
- **Answer:** accepted
</example>

<example type="bad" why="It has no source or cause, and it blames the agent">
## The developer made a mistake with the database

- **What happened:** the code was wrong and had to be done again.
- **Improvement:** pay more attention
</example>
