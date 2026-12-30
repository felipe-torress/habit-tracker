# Product

The core of Todia: why it exists and what guides its decisions. Use it to
judge an idea before asking how to build it.

## Vision

Todia, from the Portuguese "todo dia" (every day), helps people build small
daily habits with less friction. It uses what psychology knows about habits,
so that people depend less on willpower.

It is for someone who wants to build a routine and has given up on it before.

Success is a person who keeps the habit, not one who opens the app more often.

## Guidelines

Each one says what we believe, what it means for the app, and where it comes
from. A feature that goes against one needs a good reason, written in its spec.

### 1. Start small

Simple actions become automatic sooner than complex ones [1].

- Suggest the smallest useful version of a habit, and offer an even smaller one
  for hard days.
- Creating a habit is quick. Ask only for what is needed.

### 2. Tie the habit to a moment

Repeating an action in the same situation is what turns it into a habit [1].
Deciding when and where to act makes people more likely to do it [2].

- Help the person choose what comes right before: "after I brush my teeth".
- Prefer a concrete plan to a vague goal.

### 3. Remove the friction beforehand

A habit is easier to start when everything is ready [3].

- Help the person prepare in advance, when they have time and energy.
- The app itself adds no friction: what matters today comes first, one tap away.

### 4. Reward the moment

Enjoying the activity now predicts persistence better than a distant benefit
does [4].

- Doing a habit feels good right away, in the app too.
- Celebrate what was done, and keep the celebration special.

### 5. Expect bad days

Missing one day does not undo a habit [5]. Having some slack planned in advance
helps people continue after a miss [6]. Seeing a broken streak makes people
engage less, and being able to repair it softens that [7].

- Always offer a way back, and make it the most visible thing.
- A streak motivates, but it must never become a reason to quit.

### 6. Be kind

People who treat themselves with kindness after a failure try harder to improve
[8].

- State facts, without blame, guilt or alarm.
- Never use fear of loss to bring someone back to the app.

### 7. The person decides

The habit, the goal and the moment belong to the person.

- Suggest, never impose. Any suggestion can be replaced with their own words.
- Ask for a permission only when it is needed, saying why. If the answer is no,
  the rest of the app still works.

### 8. Protect what is personal

Habits can reveal health information.

- Nothing the person types is sent to us or to anyone else, not even in
  analytics or logs. The only exception is the phone's own backup, in the
  person's account.

### 9. Work for everyone

- Light and dark, large text, screen readers and reduced motion.
- English and Portuguese, with the same care.

## Business rules

Rules enter here with the spec that builds them, as described in
[README.md](README.md#business-rules).

- A habit needs only a name and a time. Everything else is optional (03, C-1 and C-2).
- A habit always has at least one day (03, C-4).
- The time of a habit is its own. The times of its tasks never change it (03, C-23).
- A task has no days: it happens on the days of its habit (03, C-13 and C-28).
- Editing a habit never deletes its tasks or changes what the person did not touch (03, C-12 and
  C-22).
- A suggestion can always be replaced with the person's own words, or cleared (03, C-6 and C-7).
- What was typed is never discarded without asking, and a failed save loses nothing (03, C-9 and
  C-19).

## Sources

1. Gardner, Lally and Wardle, 2012, [Making health habitual](https://pmc.ncbi.nlm.nih.gov/articles/PMC3505409/)
2. Gollwitzer and Sheeran, 2006, [Implementation intentions and goal achievement](https://www.socmot.uni-konstanz.de/publications/implementation-intentions-and-goal-achievement-meta-analysis-effects-and-processes), a review of 94 tests
3. James Clear, 2018, *Atomic Habits*. A popular book, not a study
4. Woolley and Fishbach, 2017, [Immediate rewards predict adherence to long-term goals](https://www.chicagobooth.edu/review/achieve-long-term-goals-focus-short-term)
5. Lally and others, 2010, [How are habits formed](https://openresearch.surrey.ac.uk/esploro/outputs/99783513802346). Being very inconsistent did prevent the habit
6. Sharif and Shu, 2021, [Emergency reserves](https://anderson-review.ucla.edu/emergency-reserves/)
7. Silverman and Barasch, 2023, [How broken streaks affect consumer decisions](https://www.insead.edu/faculty-research/publications/journal-articles/or-track-how-broken-streaks-affect-consumer)
8. Breines and Chen, 2012, [Self-compassion increases self-improvement motivation](https://pubmed.ncbi.nlm.nih.gov/22645164/)
