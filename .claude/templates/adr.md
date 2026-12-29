# NN-0001 · The decision, in one sentence

- **When:** YYYY-MM-DD
- **Spec:** NN Name
- **Replaces:** the older decision, or none

## Situation

What made this decision necessary, for someone who does not know the spec.

## Decision

What was done, as it really is in the code.

## Other options

What else was possible, and why it was not chosen.

## Consequences

What becomes easier, what becomes harder, and when to think about it again.

<!-- Example. It is an illustration, not a fact about the app: delete it from the finished
file.

# 05-0001 · A day belongs to the date of the phone

- **When:** 2027-01-14
- **Spec:** 05 Home and completed day
- **Replaces:** none

## Situation

Home shows what is left today, so the app must know when a day ends. People travel and
change the time zone, and the app can stay open at midnight.

## Decision

`TodayProvider` is the only part that asks the phone for the date. A habit is saved with the
date where the person was, and that date never changes later.

## Other options

- Saving the exact time in a single time zone: a habit checked at night could move to
  another day during a trip.

## Consequences

- Easier: any test can choose the date.
- Harder: on a trip, the same day can have more or fewer than 24 hours.
- Think again if the app starts to sync more than one phone.
-->
