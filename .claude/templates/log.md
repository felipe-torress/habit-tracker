# Log · NN Name

Newest entry at the end. Entries are never rewritten: a correction is a new
entry that names the old one.

## L-01 · Title

- **When:** YYYY-MM-DDTHH:MM:SS-03:00
- **Type:** approval | finding | problem | failed attempt | task done | review | validation | blocked
- **What happened:** …
- **Evidence:** the file, the command or the link
- **Assumptions:** only for a `task done`: the codes, such as S-1
- **Rating:** only for a `problem` found in a review or a validation: serious | medium
- **Could have been caught by:** only for a `problem`: the earlier step that could have found it

<!-- Examples. They are illustrations, not facts about the app: delete them from the
finished file.

## L-04 · Plan approved

- **When:** 2027-01-11T09:05:00-03:00
- **Type:** approval
- **What happened:** the requester approved the plan, with 5 tasks, after asking to leave the
  order of the list out.
- **Evidence:** in the chat

## L-05 · Waiting for midnight stops while the phone sleeps

- **When:** 2027-01-11T11:30:00-03:00
- **Type:** failed attempt
- **What happened:** T-1 waited until midnight to send the new date. After a long sleep, the
  date was still the old one. Now Home asks for it again when the person comes back.
- **Evidence:** `DayChangeTest` expected Jan 12 and got Jan 11

## L-07 · T-2 done

- **When:** 2027-01-12T11:50:00-03:00
- **Type:** task done
- **What happened:** Home shows the habits of today, and they can be checked and unchecked.
- **Evidence:** the build and the unit tests passed. The UI tests did not run yet
- **Assumptions:** S-1

## L-11 · Editing a habit erases its days

- **When:** 2027-01-13T15:20:00-03:00
- **Type:** problem
- **What happened:** saving a habit that already exists replaces the row, and the days
  already done are deleted with it. Breaks C-4.
- **Evidence:** `HabitDao.kt`, line 24, found in the review of `a1b2c3d`
- **Rating:** serious
- **Could have been caught by:** the plan. It had no test that edits a habit with days done
-->
