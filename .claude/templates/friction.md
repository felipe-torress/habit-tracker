# Friction

What slowed the work down, and what was done about it. One entry for each cause: if it
comes back, add the spec to the entry that exists.

## Title with what happened

- **What happened:** …
- **Where:** the spec and the log entry, such as 05 (L-11). Add each new one
- **Cause:** the step that let it pass, and what was missing in it
- **Improvement:** the change that was proposed, or "none for now", and why
- **Answer:** waiting | accepted | rejected, with the reason | none, if nothing was proposed

<!-- Examples. They are illustrations, not facts about the app: delete them from the
finished file.

It came back, and a machine can check it:

## A text appeared in only one language

- **What happened:** the validation found a button in English with the app in Portuguese.
  Each time, it cost one more task and a second validation.
- **Where:** 04 (L-14), 07 (L-09)
- **Cause:** the rule is in `code-patterns.md` and is clear, but nothing checks it before
  the validation.
- **Improvement:** a script that compares the two string files before each commit
- **Answer:** accepted

It happened once and cost little, so nothing was proposed:

## The emulator took ten minutes to start

- **What happened:** the validation waited for the emulator. The second try was normal.
- **Where:** 06 (L-12)
- **Cause:** not known. The computer was also building another spec.
- **Improvement:** none for now. It happened once, and the cause is not clear
- **Answer:** none

It was rejected, and the reason avoids proposing it again:

## An error in a small task appeared only at the end

- **What happened:** T-2 broke the build, and only the checks after the last task showed
  it. Finding which task did it took one more fix.
- **Where:** 08 (L-10)
- **Cause:** small tasks run only the linter, as `CLAUDE.md` says.
- **Improvement:** run the build after every small task
- **Answer:** rejected. Building after each small task costs more time than fixing this
  once in a while. Look at it again if it happens in two more specs
-->
