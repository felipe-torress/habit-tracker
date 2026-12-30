# 03 · Create a habit

**Design required:** yes. The screens and the texts are in "Screens" and "App texts".

## Why

Creating a habit today takes a name, a color and at least one task, each with its own name,
days and time. That is a lot of planning before doing anything. A habit should be one action,
such as "Walk", created in seconds, with optional help to make it easier to keep.

## What changes

- A habit is one action, with its own days and time. Every habit has a time, and it is the one
  that counts. The times of its tasks never change it.
- Tasks become optional. A task has a name and its own time, and always happens on the days of
  its habit. It no longer has days of its own. Tasks are added in "Make it easier", or later
  from the details.
- The preparation step is the only thing that happens on another day: the day before each day
  of the habit.
- Creating a habit takes two steps: "New habit" (what and when) and "Make it easier"
  (optional).
- Only the name and the time are required. The days start with all seven selected.
- The person can add a daily goal, a preparation step, a trigger and a 2-minute version.
- The same form, already filled in, edits a habit. It opens from the pencil on the details
  screen, and replaces the dialog that only changed the name.
- Habits already saved keep their name, color and tasks. Their days are the days of their
  tasks, as the cards show today, or every day when there are no tasks. Their time is
  the earliest one of their tasks. The version before never saved a time for the habit itself,
  so one with no tasks gets 08:00, only in this conversion. The person can change it. Tasks
  that had different days now happen on all the days of the habit.
- The Habits screen gets new cards. The add button moves to the bottom right corner.
- The details screen shows the days and time, and the tasks, which can be added, edited and
  deleted there as today. Deleting the habit stays there too.
- The details screen also shows the preparation step, the trigger and the 2-minute version, only
  the ones filled in.
- The app's font becomes Plus Jakarta Sans on every screen.
- The name under the app's icon becomes "Todia". Names in the code do not change.
- The whole app is in English and Portuguese. It follows the phone: Portuguese on a phone in
  Portuguese, and English on any other. With more than one language on the phone, Android uses the
  first one of them that the app has.
- The whole app gets a dark theme. It follows the phone's setting. Until Profile is built, there
  is no switch in the app.

## Acceptance criteria

### C-1 · A habit needs only a name and a time

```gherkin
Given I am on "New habit"
When I type "Walk", choose 07:00, tap "Continue" and tap "Save habit"
Then Habits shows "Walk", for every day at 07:00
```

### C-2 · "Continue" waits for a name and a time

```gherkin
Given I am on "New habit"
When the name is <name> and the time is <time>
Then "Continue" is <state>

Examples:
  | name        | time  | state    |
  | empty       | 07:00 | disabled |
  | only spaces | 07:00 | disabled |
  | "Walk"      | empty | disabled |
  | "Walk"      | 07:00 | enabled  |
```

### C-3 · Everything I filled in is saved

```gherkin
Given I filled in every field of both steps
When I save the habit
And I close the app and open it again
And I edit that habit
Then both steps show what I filled in
```

### C-4 · At least one day stays selected

```gherkin
Given only Monday is selected
When I tap Monday
Then Monday is still selected
```

### C-5 · Suggestions follow the name

```gherkin
Given I named the habit <name>
When I open "Make it easier"
Then I see the suggestions for <group>

Examples:
  | name              | group         |
  | "Go for a walk"   | walking       |
  | "DRINK WATER"     | water         |
  | "Play the guitar" | anything else |
```

### C-6 · I can write my own answer

```gherkin
Given I am on "Make it easier"
When I write "Feed the cat" as my own trigger
Then "Feed the cat" is the selected trigger
And "Your plan" shows it
```

### C-7 · An answer can be cleared

```gherkin
Given I selected a trigger and nothing else on "Make it easier"
When I tap the selected trigger
Then no trigger is selected
And "Your plan" is hidden
```

### C-8 · Going back between steps keeps the answers

```gherkin
Given I selected answers and added a task on "Make it easier"
When I go back to the first step and tap "Continue"
Then the same answers are selected
And the task is still there
```

### C-9 · Leaving with something filled in asks first

```gherkin
Given I changed something in the form
When I leave the first step without saving
Then I am asked whether to discard it
```

### C-10 · What I typed survives the system closing the app

```gherkin
Given I filled in part of the form and added a task
When the system closes the app in the background and I return to it
Then the form shows what I had filled in, and the task
```

### C-11 · Two quick taps save one habit

```gherkin
Given I am on "Make it easier"
When I tap "Save habit" twice in quick succession
Then Habits shows the new habit once
```

### C-12 · Editing keeps the habit and changes only what I changed

```gherkin
Given "Walk" is saved for every day at 07:00, with a trigger
When I edit it to be only on weekdays and save
Then "Walk" appears once, on weekdays at 07:00, with the same trigger
```

### C-13 · Habits from the version before keep their tasks and get days and a time

```gherkin
Given the version before has a blue habit "Health" with <tasks>
When I open the new version
Then Habits shows "Health" in blue, <when>
And its details show the same tasks, each with the same time

Examples:
  | tasks                                                  | when                            |
  | "Walk" on Mondays at 07:00                             | on Mondays at 07:00             |
  | "Read" on Fridays at 21:00, "Walk" on Mondays at 07:00 | on Mondays and Fridays at 07:00 |
```

### C-14 · Cards show the preparation step, or the trigger

```gherkin
Given a habit has <answers>
When I open Habits
Then below its days and time the card shows <detail>

Examples:
  | answers                           | detail               |
  | a preparation step and a trigger  | the preparation step |
  | only a trigger                    | the trigger          |
  | neither                           | nothing              |
```

### C-15 · Deleting a habit still asks first

```gherkin
Given I am on the details of "Walk"
When I tap delete and confirm
Then "Walk" is no longer in Habits
```

### C-16 · Long texts and large fonts fit

Human review: from the images in the pull request.

```gherkin
Given the phone's font is at 200% and a habit's name has 40 characters
When I open Habits and both steps of the form
Then every text can be read, without overlapping
And the keyboard never covers the field in use
```

### C-17 · TalkBack describes the choices

```gherkin
Given TalkBack is on
When I focus a color, a day or a suggestion
Then it is announced with its full name and whether it is selected
```

### C-18 · The whole app uses the new font

Human review: from the images in the pull request.

```gherkin
Given the new version is installed
When I open each screen and dialog
Then the texts are in Plus Jakarta Sans, and none is cut off
```

### C-19 · A failed save loses nothing

```gherkin
Given I filled in the form and saving will fail
When I tap "Save habit"
Then I see a message
And the form still has everything I filled in
```

### C-20 · A habit can be created with tasks

```gherkin
Given I am on "Make it easier" for the new habit "Health"
When I add the task "Walk" at 07:00 and save the habit
Then the details of "Health" show "Walk", at 07:00
```

### C-21 · Two tasks added to a saved habit are both kept

```gherkin
Given "Health" is saved with no tasks
When I add "Walk" and then "Read" from its details
Then its details show "Walk" and "Read"
```

### C-22 · Editing a habit keeps its tasks

```gherkin
Given "Health" has the tasks "Walk" and "Read"
When I change the habit's name to "Wellness" and save
Then the details of "Wellness" show "Walk" and "Read"
```

### C-23 · The habit's time does not follow its tasks

```gherkin
Given "Health" is saved at 07:00, with the task "Walk" at 07:00
When I change the time of "Walk" to 18:00
Then Habits still shows "Health" at 07:00
```

### C-24 · A habit without tasks keeps the time it was set for

```gherkin
Given I set the habit "Health" for every day at 08:00, with no tasks
When I close the app and open it again
Then Habits shows "Health", for every day at 08:00
```

### C-25 · The app follows the phone's theme

```gherkin
Given the phone is in <theme>
When I open the app
Then the opening screen and the app are in <theme>

Examples:
  | theme |
  | light |
  | dark  |
```

### C-26 · Changing the phone's theme loses nothing

```gherkin
Given I filled in part of the form
When I change the phone's theme and return to the app
Then the form is in the new theme
And it shows what I had filled in
```

### C-27 · Everything can be read in dark

Human review: from the images in the pull request.

```gherkin
Given the phone is in dark
When I open each screen and dialog, with habits of the three colors
Then every text and icon can be read, the phone's status bar included
And no part stays in the light theme
```

### C-28 · A task asks only for a name and a time

```gherkin
Given "Health" is saved for Mondays and Fridays
When I add a task from its details
Then I am asked for a name and a time, and not for days
```

### C-29 · The app follows the phone's language

```gherkin
Given the phone is in <phone language>
When I open the app
Then the app is in <app language>

Examples:
  | phone language | app language |
  | English        | English      |
  | Portuguese     | Portuguese   |
  | Spanish        | English      |
```

### C-30 · No screen mixes the two languages

```gherkin
Given the phone is in English
When I open each screen and dialog
Then every text of the app is in English, the days of the week and TalkBack included
```

### C-31 · The details show only the answers filled in

```gherkin
Given "Walk" has a preparation step and a trigger, and no 2-minute version
When I open its details
Then I see the preparation step and the trigger
And nothing about a 2-minute version
```

## Screens

All of them are on one page of the Figma file, [03 · Create a habit](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=105-1895), in the order of the flow.

| Screen | Light | Dark |
| --- | --- | --- |
| 1a · Habits, no habits yet | [111:2038](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=111-2038) | [112:3266](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=112-3266) |
| 1b · Habits: preparation step, only trigger, neither, with tasks | [111:2162](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=111-2162) | [112:3279](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=112-3279) |
| 2a · New habit, nothing filled in | [111:2331](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=111-2331) | [112:3294](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=112-3294) |
| 2b · New habit, typing the name | [111:2432](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=111-2432) | [112:3330](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=112-3330) |
| 2c · New habit, choosing the time | [111:2535](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=111-2535) | [112:3366](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=112-3366) |
| 2d · New habit, filled in | [111:2681](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=111-2681) | [112:3448](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=112-3448) |
| 2e · New habit, choosing the days | [111:2779](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=111-2779) | [112:3483](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=112-3483) |
| 3a · Make it easier, nothing selected | [111:2876](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=111-2876) | [112:3521](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=112-3521) |
| 3b · "Write your own", the open field | [111:2985](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=111-2985) | [112:3557](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=112-3557) |
| 3c · Make it easier, one answer and "Your plan" | [111:3110](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=111-3110) | [112:3596](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=112-3596) |
| 3d · Make it easier, all filled in, with tasks | [111:3225](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=111-3225) | [112:3637](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=112-3637) |
| 3e · Make it easier, could not save | [111:3360](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=111-3360) | [112:3684](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=112-3684) |
| 4a · Add task, nothing filled in | [111:3479](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=111-3479) | [112:3732](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=112-3732) |
| 4b · Add task, filled in | [111:3581](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=111-3581) | [112:3749](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=112-3749) |
| 4c · Edit task | [111:3680](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=111-3680) | [112:3765](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=112-3765) |
| 4d · Delete task, asking first | [111:3784](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=111-3784) | [112:3782](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=112-3782) |
| 5a · Discard warning, for a new habit and for an edit | [111:3896](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=111-3896) | [112:3804](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=112-3804) |
| 6a · Habit details, with answers and tasks. Spec 04 replaces it later | [118:4702](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=118-4702) | [118:5203](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=118-5203) |
| 6b · Habit details, no answers and no tasks | [118:4840](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=118-4840) | [118:5248](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=118-5248) |
| 6c · Delete habit, asking first | [118:4936](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=118-4936) | [118:5284](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=118-5284) |
| 6d · Habit details, answers and no tasks | [118:5083](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=118-5083) | [118:5338](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=118-5338) |
| 6e · Habit details, green | [123:5006](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=123-5006) | [123:5125](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=123-5125) |
| 6f · Habit details, purple | [123:5171](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=123-5171) | [123:5290](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=123-5290) |
| 7a · Edit habit, first step | [111:4322](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=111-4322) | [112:3901](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=112-3901) |
| 7b · Edit habit, saved name too long | [111:4419](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=111-4419) | [112:3936](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=112-3936) |
| 7c · Edit habit, second step | [111:4520](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=111-4520) | [112:3971](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=112-3971) |
| 8a · Habits, 200% font | [111:4654](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=111-4654) | [112:4021](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=112-4021) |
| 8b · New habit, 200% font | [111:4800](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=111-4800) | [112:4031](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=112-4031) |
| 8c · Make it easier, 200% font | [111:4897](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=111-4897) | [112:4066](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=112-4066) |
| 8d · Habit details, long name and 200% font | [119:7319](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=119-7319) | [119:7399](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=119-7399) |

Frames taller than a phone show the whole content of a screen that scrolls. The main button stays
fixed at the bottom of the phone. Home, Progress and Profile are still empty screens: they only
take the dark colors.

Where Figma differs from this spec, the spec wins.

### Flow

```mermaid
flowchart TD
  empty["Habits, with no habits yet"]
  habits["Habits"]
  new["New habit<br/>name, goal, color, days, time"]
  easier["Make it easier<br/>preparation, trigger, 2-minute version, tasks"]
  discard["Discard warning"]
  task["Task<br/>name and time"]
  details["Habit details<br/>days, time and tasks"]
  edit["The same two steps,<br/>already filled in"]
  confirm["Delete confirmation<br/>as today"]

  empty -->|"add"| new
  habits -->|"add"| new
  new -->|"Continue"| easier
  easier -->|"back"| new
  easier -->|"Save habit"| habits
  new -->|"leave with changes"| discard
  discard -->|"discard"| habits
  discard -->|"keep editing"| new
  easier <-->|"add or edit a task"| task

  habits -->|"tap a card"| details
  details <-->|"add or edit a task"| task
  details -->|"pencil"| edit
  edit -->|"save"| details
  details -->|"delete"| confirm
  confirm -->|"confirm"| habits
```

Leaving the edit form with changes shows the same discard warning, and goes back to the details.

## States and details

### The form

| Field | Required | Starts with | Limit |
| --- | --- | --- | --- |
| Name | Yes | Empty | 40 characters |
| Daily goal | No | Empty | 60 characters |
| Color: blue, green or purple | Yes | Blue | |
| Days | At least one | All seven | |
| Time | Yes | Empty. The person always chooses it, and the form never fills one in | |
| Preparation step, trigger, 2-minute version | No | Nothing selected | One answer each. 60 characters when written by the person |

- Spaces at the start and end of a text are removed.
- The days label says "Every day", "Weekdays", "Weekends", or lists the days.
- A saved name longer than 40 characters is kept whole. It must be shortened only if the
  person edits the name.
- If the name changes, the suggestions change, but an answer already selected stays.
- A task added or changed in the form is saved together with the habit. Discarding the form
  discards it too. In the details, each task is saved on its own, as today.
- A task needs a name and a time. If the days of the habit change, its tasks follow.
- The preparation step belongs to the day before. For a habit on Mondays, it is on Sunday. For a
  habit of every day, it is every day, for the next one.
- Times are shown as 07:00 and 18:00 in both languages, as today.
- An answer already saved, even one chosen from the suggestions, stays in the language it was
  saved in.
- Nothing the person types reaches a log.
- The trigger is only a text that reminds the person. It does nothing else, and never replaces
  the time.
- "Save habit" is always enabled. After saving a new habit, the app returns to Habits. After an
  edit, it returns to the details.

### Your plan

It updates with each choice, one line for each thing filled in, and never as a sentence. The
name and the goal are typed by the person, so a sentence could come out wrong.

> Walk, 20 min in the park
> After: brush my teeth
> At: 07:00

It is hidden while nothing is selected on this step.

### Suggestions

They are inside the app and need no internet. The group comes from words in the name, ignoring
accents and capital letters. The final words, in both languages, are in "App texts".

| Group | Words in the name | Night before | 2-minute version |
| --- | --- | --- | --- |
| Walking | walk | Shoes and clothes by the door · Charge headphones | Walk to the corner · Just put on shoes |
| Meditating | meditate | Leave the cushion out · Choose the audio | Take three deep breaths · Sit for one minute |
| Water | water | Fill the bottle · Leave a glass on the table | Drink one glass · Take one sip |
| Reading | read, book | Book on the pillow · Charge the e-reader | Read one page · Open the book |
| Anything else | | Leave what you need in sight · Choose the place | Do it for two minutes · Do only the first step |

The triggers are the same for every group: Brush my teeth · Have coffee · Wake up. Only whole
words count, so "read" does not match "bread". A name that matches two groups uses the first one in
the table. The words in Portuguese are in "App texts", and
both languages always work.

### States

| State | What the person sees |
| --- | --- |
| No habits yet | An invitation to create the first one. The add button also shows its text, "Add habit", in the same corner. With one habit or more, it is only the icon (1a, 1b) |
| Loading | As today: the same indicator, over `surface` |
| "Continue" not available | The button is disabled, and a line above it says what is missing (2a) |
| Typing | The field gets an outline and a counter. The counter hides when the person leaves the field (2b) |
| Name over the limit | Typing stops at 40. A saved longer name shows a message only when edited, and "Continue" waits until it fits (7b) |
| Could not save | The form stays open with everything filled in. A solid red message appears above the button, with an error icon and "Try again" in an outline. It has one line, and grows with a large font. It stays until the person tries again or changes something (3e) |
| Could not save or delete, outside the form | When adding, changing or deleting a task from the details fails, or deleting a habit fails, the dialog `dialog_generic_title` appears, with `dialog_generic_description` and "OK". The person stays on the screen, with what was typed, and nothing saved is lost |
| Could not load a habit | As today, with the texts of "App texts" |

### Details of each screen

**Cards**

- The header has the name, and one line with the days, the time and the number of tasks, such as
  "Mon, Wed, Fri · 18:00 · 2 tasks". With no tasks, the line ends in the time.
- Below it, "Night before" and the preparation step, or "After" and the trigger. With neither, the
  card is only the header.
- Names and answers wrap to as many lines as they need. Nothing is cut with "…".

**New habit**

- The time field opens the time picker of today, in 24 hours. It opens at the time already chosen,
  or at the current time. Nothing is filled in until the person taps "OK".
- While the keyboard is open, the main button hides and the field in use scrolls into view.

**Make it easier**

- "Write your own" opens a field below the options of that question, with the keyboard. The round
  button and the key of the keyboard both confirm. The answer becomes a selected option.
- Tapping "Write your own" again opens the field with that text, to change it. Confirming an empty
  field changes nothing.
- Text typed there and not confirmed becomes the answer when the person taps "Save habit" or goes back a
  step.
- The person has one answer of their own for each question. If they clear it, it stays as an option
  until they leave the form.
- "Your plan" has the name and the goal, and then "Night before", "After", "At" and "On hard days",
  only the ones filled in. Tasks alone do not show it, as they are listed right above.
- Days, options, "Your plan" and "Add task" take the color chosen for the habit. Figma shows them in
  blue.
- "Add task" is a button in a light tone of the habit's color, with a plus icon, here and in the
  details. Gray is only for a disabled button. The main button of the task form does not change.

**Task**

- The same screen adds and edits. Editing also has "Delete task", which asks first, as today.
- The name has up to 40 characters, as the name of a habit. A longer one already saved is kept.
- Tapping a task opens it. The whole row is the touch area.
- Two quick taps on "Add task" or "Save task" save one task.
- Tasks appear in the order they were added. Editing one does not move it.
- Leaving with something typed or changed shows the same discard warning as the form (5a). With no
  change, it leaves at once.

**Details**

- The gradient behind the header has the color of the habit (6a, 6e, 6f). Blue is the one of today's
  design (10:869, and 66:2399 in dark), with no change. Green and purple are the same gradient with
  the colors of the "Gradient guide" page. It is 412 x 430 from the top of the screen, scrolls with
  the content, and never grows with the text.
- It is radial, with the center above the screen, in the middle (206, -65), and a radius of 474 across and
  495 down. The stops are in the same places for the three colors, and all of them are opaque:

  | Stop | Blue | Green | Purple |
  | --- | --- | --- | --- |
  | 0% | `#1457C8` | `#007F78` | `#6C0A8C` |
  | 30% | `#2E8BFF` | `#00A991` | `#A100A9` |
  | 55% | `#6F96FF` | `#35C6C4` | `#D63FB4` |
  | 78% | `#B3A7FF` | `#7FDBFF` | `#FF8CC8` |
  | 100%, light | `#FAFCFF` | `#FAFCFF` | `#FAFCFF` |
  | 100%, dark | `#111315` | `#111315` | `#111315` |

  The last stop is `surface`, and is the only one that changes with the theme.
- The icons and labels of the rows, and "Add task", also take the color of the habit: the pairs are in
  "Colors".
- The text and icons over the gradient are white, for the three colors and in both themes. Centered:
  the name (44), the time as the large number (52), and the days below it (18, bold). There is no
  week, count or progress bar, because the app does not record that yet.
- A name that does not fit in one line goes to 32, in two lines. At 200%, the time stops at 57 and
  the days at 24, so that the header does not reach the part where the gradient fades out (8d).
- "Make it easier" has a row for each answer: "Night before", "After" and "2-minute version", with
  the moon, the link and the bolt. Only the answers filled in show. With none, the section hides, and
  "Tasks" takes its place (6b).
- "Tasks" has the same rows, with a clock, and the time as the label. "Add task" is below them. With
  no tasks, a line says so (6b, 6d).
- The rows only show the answers. The pencil at the top edits them, with the rest of the habit. The
  pencil of a task opens that task, and so does a tap anywhere on its row.
- "Delete habit" is the last item of the content, and scrolls with it.

**Touch, font and TalkBack**

- Every touch area has at least 48, even when the drawing is smaller, such as days and options.
- At 200%, everything grows and wraps, except the labels of the tabs, which stop at 16.
- A selected day or option also changes in shape: it has a fill, and options have a check.
- A color, a day or an option is announced with its full name and whether it is selected. Icons with
  no text use the names in "App texts".

**Colors**

| Figma | App | Light | Dark | Use |
| --- | --- | --- | --- | --- |
| `Schemes/Error` | `error` | `#DA0021` | `#F88A9A` | Message in a field, and the action that deletes or discards |
| `Schemes/Error Container` | `errorContainer` | `#FEE6E9` | `#43121A` | Delete buttons |
| `Schemes/On Error Container` | new | `#840014` | `#FAB0BB` | Text and icon of delete buttons |
| `Action/Disabled Container` | `disabledContainer` | `#E9E9E9` | `#25292D` | Disabled button |
| `Action/On Disabled Container` | `onDisabledContainer` | `#686868` | `#8C929A` | Its text |
| `Fixed/Error` | new | `#DA0021` | `#DA0021` | Background of the message of a failed save. The text, the icon and the outline on it are white (`Fixed/White`) |
| `Schemes/Scrim` | new | `#000000` | `#000000` | Behind dialogs, at 40% |

Two contrasts below the target are accepted: the white text and icons over the gradient of the details,
and the white check over the selected blue color in dark, with 2.8:1.

`error` changes in light, from `#F00024`, which does not reach a contrast of 4.5:1 for text.

"Add task", and the icons and labels of the rows in the details, use colors that already exist, one
pair for each habit:

| Figma | Light | Dark | Use |
| --- | --- | --- | --- |
| `Habit/blue container`, `Habit/on blue` | `#B3DDFF`, `#0B4F8A` | `#0B4F8A`, `#B3DDFF` | Button or circle of the icon, and what is over it. The label of a row uses the second one |
| `Habit/green container`, `Habit/on green` | `#A3EEDF`, `#00574B` | `#00574B`, `#8FE8D5` | The same |
| `Habit/purple container`, `Habit/on purple` | `#F4BDF8`, `#720078` | `#6A0070`, `#F4BDF8` | The same |

**Motion**

| What | How long |
| --- | --- |
| Selecting a color, a day or an option | 150 ms, fading |
| Opening the "Write your own" field | 200 ms, opening down |
| "Your plan" showing, hiding or getting a line | 250 ms, opening and fading |
| Between the two steps | 300 ms, sliding |
| Dialogs and the message of a failed save | 200 ms, fading |

With animations turned off on the phone, all of them change at once, with no animation.

## App texts

The app shows both languages. The numbers are the ones of the frames in "Screens". The texts marked
"Today" already exist: they get an English version, and the Portuguese here replaces the current one.

### Habits

| Key | English | Portuguese | Screen |
| --- | --- | --- | --- |
| `habits_add` | Add habit | Adicionar hábito | 1a, and TalkBack in 1b |
| `habits_empty_title` | Start with one small habit | Comece com um hábito pequeno | 1a |
| `habits_empty_description` | One simple action, such as a short walk. You can make it easier along the way. | Uma ação simples, como uma caminhada curta. Você pode deixar mais fácil ao longo do caminho. | 1a |
| `habit_card_prep_label` | Night before | Na véspera | 1b, 6a |
| `habit_card_trigger_label` | After | Depois de | 1b, 6a |
| `habit_card_tasks (one)` | %d task | %d tarefa | 1b |
| `habit_card_tasks (other)` | %d tasks | %d tarefas | 1b |
| `days_every_day` | Every day | Todos os dias | 1b, 2d |
| `days_weekdays` | Weekdays | Dias de semana | 1b, 7a |
| `days_weekends` | Weekends | Fins de semana | 2e |

### New habit and edit habit

| Key | English | Portuguese | Screen |
| --- | --- | --- | --- |
| `habit_form_title_new` | New habit | Novo hábito | 2a |
| `habit_form_title_edit` | Edit habit | Editar hábito | 7a, and TalkBack on the pencil in 6a |
| `habit_form_name_label` | Name | Nome | 2a, 4a |
| `habit_form_name_placeholder` | What do you want to do? | O que você quer fazer? | 2a, 4a |
| `habit_form_name_too_long` | Use up to %d characters. | Use até %d caracteres. | 7b |
| `habit_form_goal_label` | Daily goal | Meta do dia | 2a |
| `habit_form_goal_placeholder` | Optional, like 20 min in the park | Opcional, como 20 min no parque | 2a |
| `habit_form_color_title` | Color | Cor | 2a |
| `habit_form_days_title` | Days | Dias | 2a |
| `habit_form_time_title` | Time | Horário | 2a, 4a |
| `habit_form_time_placeholder` | Choose a time | Escolha um horário | 2a, 4a |
| `habit_form_missing` | Fill in the name and the time to continue. | Preencha o nome e o horário para continuar. | 2a |
| `habit_form_continue` | Continue | Continuar | 2a |
| `habit_form_discard_title` | Discard changes? | Descartar alterações? | 5a |
| `habit_form_discard_description` | What you changed here will not be saved. | O que você mudou aqui não será salvo. | 5a |
| `habit_form_discard_confirm` | Discard | Descartar | 5a |
| `habit_form_discard_dismiss` | Keep editing | Continuar editando | 5a |

### Make it easier

| Key | English | Portuguese | Screen |
| --- | --- | --- | --- |
| `habit_easier_title` | Make it easier | Deixe mais fácil | 3a, 6a |
| `habit_easier_prep_question` | What can you set up the night before? | O que deixar pronto na véspera? | 3a |
| `habit_easier_trigger_question` | After which moment? | Depois de qual momento? | 3a |
| `habit_easier_hard_days_question` | What about hard days? | E nos dias difíceis? | 3a |
| `habit_easier_hard_days_hint` | A 2-minute version keeps the habit alive. | Uma versão de 2 minutos mantém o hábito vivo. | 3a |
| `habit_easier_write_own` | Write your own | Escrever outro | 3a, 3b |
| `habit_easier_tasks_title` | Tasks | Tarefas | 3a, 6a |
| `habit_easier_tasks_hint` | Optional. Small steps, each with its own time. | Opcional. Pequenos passos, cada um com seu horário. | 3a |
| `habit_easier_plan_title` | Your plan | Seu plano | 3c |
| `habit_easier_plan_prep` | Night before: %s | Na véspera: %s | 3d |
| `habit_easier_plan_trigger` | After: %s | Depois de: %s | 3c |
| `habit_easier_plan_time` | At: %s | Horário: %s | 3c |
| `habit_easier_plan_hard_days` | On hard days: %s | Nos dias difíceis: %s | 3d |
| `habit_easier_save` | Save habit | Salvar hábito | 3a, 7c |
| `habit_form_save_failed` | The habit was not saved. | O hábito não foi salvo. | 3e |

### Task and habit details

The ones that start with `task_entry_`, `habit_details_screen_` or `dialog_` are "Today".

| Key | English | Portuguese | Screen |
| --- | --- | --- | --- |
| `habit_details_two_minute` | 2-minute version | Versão de 2 minutos | 6a |
| `task_entry_screen_toolbar_title_add` | Add task | Adicionar tarefa | 4a |
| `task_entry_screen_toolbar_title_edit` | Edit task | Editar tarefa | 4c |
| `task_form_same_days` | It happens on the same days as the habit. | Acontece nos mesmos dias do hábito. | 4a |
| `task_form_missing` | Fill in the name and the time to add it. | Preencha o nome e o horário para adicionar. | 4a |
| `task_entry_screen_confirm_add_task_button_title_add` | Add task | Adicionar tarefa | 3a, 4a, 6a |
| `task_entry_screen_confirm_add_task_button_title_edit` | Save task | Salvar tarefa | 4c |
| `task_entry_screen_delete_task_button_title` | Delete task | Excluir tarefa | 4c |
| `task_delete_title` | Delete task? | Excluir tarefa? | 4d |
| `task_entry_screen_delete_task_dialog_description` | This cannot be undone. | Esta ação não pode ser desfeita. | 4d |
| `habit_details_tasks_empty` | No tasks yet. If small steps help, add the first one. | Nenhuma tarefa ainda. Se pequenos passos ajudarem, adicione a primeira. | 6b, 6d |
| `habit_details_screen_delete_button_title` | Delete habit | Excluir hábito | 6a |
| `habit_details_screen_delete_habit_dialog_title` | Delete habit? | Excluir hábito? | 6c |
| `habit_details_screen_delete_habit_dialog_description` | Its tasks are deleted too. This cannot be undone. | As tarefas dele também serão excluídas. Esta ação não pode ser desfeita. | 6c |
| `habit_details_screen_load_habit_failed_dialog_title` | This habit could not be opened | Não foi possível abrir o hábito | As today |
| `habit_details_screen_load_habit_failed_dialog_description` | Try again in a moment. | Tente de novo daqui a pouco. | As today |

### Tabs, dialogs and other texts of today

| Key | English | Portuguese | Screen |
| --- | --- | --- | --- |
| `app_name` | Todia | Todia | Under the app's icon. Today it is "Habit Tracker" |
| `home_tab_title` | Home | Início | 1a |
| `habits_tab_title` | Habits | Hábitos | 1a, title and tab |
| `progress_tab_title` | Progress | Progresso | 1a |
| `profile_tab_title` | Profile | Perfil | 1a |
| `home_screen_toolbar_title` | Hello, %s | Olá, %s | Home |
| `progress_screen_toolbar_title` | Your progress | Seu progresso | Progress |
| `progress_indicator_text` | %1$s/%2$s | %1$s/%2$s | As today |
| `time_picker_dialog_title` | Choose a time | Escolha um horário | 2c |
| `dialog_generic_title` | Something went wrong | Algo deu errado | As today |
| `dialog_generic_description` | It was not possible to do this now. | Não foi possível fazer isso agora. | As today |
| `dialog_generic_try_again_description` | It was not possible to do this now. Try again in a moment. | Não foi possível fazer isso agora. Tente de novo daqui a pouco. | As today |
| `dialog_delete_generic_title` | Delete? | Excluir? | As today |
| `dialog_delete_generic_description` | This cannot be undone. | Esta ação não pode ser desfeita. | As today |
| `dialog_text_cancel` | Cancel | Cancelar | 2c, 4d, 6c |
| `dialog_text_ok` | OK | OK | 2c |
| `dialog_text_save` | Save | Salvar | As today |
| `dialog_text_try_again` | Try again | Tentar de novo | 3e |
| `dialog_text_delete` | Delete | Excluir | 4d, 6c |

### Only for TalkBack

| Key | English | Portuguese | Screen |
| --- | --- | --- | --- |
| `a11y_back` | Back | Voltar | 2a, 3a, 4a |
| `a11y_close` | Close | Fechar | 6a |
| `a11y_color_blue` | Blue | Azul | 2a |
| `a11y_color_green` | Green | Verde | 2a |
| `a11y_color_purple` | Purple | Roxo | 2a |
| `a11y_use_answer` | Use this answer | Usar esta resposta | 3b |
| `a11y_edit_item` | Edit %s | Editar %s | 3d, 6a |
| `a11y_counter` | %1$d of %2$d characters | %1$d de %2$d caracteres | 2b |
| `a11y_time_typing` | Type the time | Digitar o horário | 2c |
| `a11y_time_clock` | Choose on the clock | Escolher no relógio | 2c |

### Days of the week

They come from the system, in the language of the app and never of the phone, starting on Monday.

| Use | English | Portuguese |
| --- | --- | --- |
| Circles in the form | M T W T F S S | S T Q Q S S D |
| List, in the form and the cards | Mon, Tue, Wed, Thu, Fri, Sat, Sun | Seg, Ter, Qua, Qui, Sex, Sáb, Dom |
| TalkBack | Monday, Tuesday, … | Segunda-feira, terça-feira, … |

### Suggestions

| Group | Question | English | Portuguese |
| --- | --- | --- | --- |
| Walking | Night before | Shoes and clothes by the door | Tênis e roupa perto da porta |
| Walking | Night before | Charge headphones | Carregar o fone |
| Walking | 2-minute version | Walk to the corner | Caminhar até a esquina |
| Walking | 2-minute version | Just put on shoes | Só calçar o tênis |
| Meditating | Night before | Leave the cushion out | Deixar a almofada à vista |
| Meditating | Night before | Choose the audio | Escolher o áudio |
| Meditating | 2-minute version | Take three deep breaths | Respirar fundo três vezes |
| Meditating | 2-minute version | Sit for one minute | Sentar por um minuto |
| Water | Night before | Fill the bottle | Encher a garrafa |
| Water | Night before | Leave a glass on the table | Deixar um copo na mesa |
| Water | 2-minute version | Drink one glass | Beber um copo |
| Water | 2-minute version | Take one sip | Tomar um gole |
| Reading | Night before | Book on the pillow | Livro no travesseiro |
| Reading | Night before | Charge the e-reader | Carregar o leitor digital |
| Reading | 2-minute version | Read one page | Ler uma página |
| Reading | 2-minute version | Open the book | Abrir o livro |
| Anything else | Night before | Leave what you need in sight | Deixar à vista o que vai usar |
| Anything else | Night before | Choose the place | Escolher o lugar |
| Anything else | 2-minute version | Do it for two minutes | Fazer por dois minutos |
| Anything else | 2-minute version | Do only the first step | Fazer só o primeiro passo |
| All | Trigger | Brush my teeth | Escovar os dentes |
| All | Trigger | Have coffee | Tomar café |
| All | Trigger | Wake up | Acordar |

| Words that choose the group | English | Portuguese |
| --- | --- | --- |
| Walking | walk | caminhar, caminhada, andar |
| Meditating | meditate | meditar, meditação |
| Water | water | água |
| Reading | read, book | ler, leitura, livro |

### No longer used

These leave with the screens they belonged to: every `add_habit_screen_*`, every `rename_habit_*`,
`habit_card_tasks_header_title`, `habit_list_screen_no_habits_placeholder_title`,
`habit_list_screen_no_tasks_for_habit_warning_message`, `habit_details_screen_toolbar_title`,
`habit_details_screen_tasks_section_title`, `habit_details_screen_tasks_section_description`,
`habit_details_screen_task_card_weekly_goal`, `task_entry_screen_task_name_text_field_label`,
`task_entry_screen_task_name_text_field_placeholder`, `task_entry_screen_days_of_week_section_title`,
`task_entry_screen_time_picker_label` and `task_entry_screen_time_picker_placeholder`.

## Out of scope

- Recording what was done each day, and with it the count and bar on the cards. It has to
  exist before Home (05) can check habits off, and it follows Q-12.
- The switch to choose the theme. It comes with Profile, which is built last.
- Choosing the language inside the app. It has no spec yet.
- A deadline, such as "by 18:00". Every time means "at".
- The light that spreads when a card is tapped: spec 05, which builds that effect.
- The new details screen, with week and history: spec 04.
- Analytics events: spec 08.
- Checking the preparation step on the day before, and tracking whether it was done: spec 07,
  following Q-16. This spec only saves the step.
- Reminders: spec 07.
- Notifications based on the trigger, and help from AI to plan around it. Ideas for the future,
  with no spec yet. AI would have to respect guideline 8 of `product.md`: nothing the person
  types leaves the phone.

## Refinement questions

### Q-1 · The form needs places to save its new fields. Do they come in this spec?

- **Answer:** Yes, with the fixes for saving a habit.
- **Answered by:** requester, accepting the agent's suggestion

### Q-2 · What happens to tasks, and to habits already saved?

- **Answer:** The idea of tasks that exists today is kept, now optional and without days of
  their own (Q-8). So saved habits keep their tasks. An earlier answer, that each task became its own habit, no longer applies.
- **Answered by:** requester for keeping tasks. For saved habits, the requester left the choice
  to the agent, because the app was never released

### Q-3 · Where does the dark theme go?

- **Answer:** In this spec, with the new font. An earlier answer had sent it to spec 04.
- **Answered by:** requester

### Q-4 · How does a person edit a habit until the new details screen exists?

- **Answer:** With the same two-step form, already filled in, from the pencil.
- **Answered by:** requester, accepting the agent's suggestion

### Q-5 · Do the cards show the weekly count and bar?

- **Answer:** Not yet. They would always show zero.
- **Answered by:** requester, accepting the agent's suggestion

### Q-6 · Can a time be a deadline, such as "by 18:00"?

- **Answer:** No. The form has no way to choose it.
- **Answered by:** requester, accepting the agent's suggestion

### Q-7 · Which days does a saved habit get?

- **Answer:** The days of its tasks. With no tasks, every day.
- **Answered by:** agent, from the cards of today and the draft of this spec in Figma

### Q-8 · Do tasks have their own days and time?

- **Answer:** Only their own time. The habit defines the days, and its tasks happen on the same
  days. An earlier answer, that tasks also had their own days, no longer applies.
- **Answered by:** requester

### Q-9 · Is the time required?

- **Answer:** Yes. The draft in Figma left it optional.
- **Answered by:** requester

### Q-10 · What does the trigger do?

- **Answer:** For now, it is only a text, and optional. What else it can do is decided later.
- **Answered by:** requester

### Q-11 · Which time does a saved habit get?

- **Answer:** The earliest time of its tasks. With no tasks, 08:00, so that every habit has a
  time. Only habits from before this version need this.
- **Answered by:** requester for every habit having a time. The agent chose the values, as the
  requester left the conversion to it

### Q-12 · When is a habit with tasks done?

- **Answer:** When all its tasks are done that day. A habit with no tasks is checked by the
  person directly. Nothing in this spec shows it: it is here for whoever builds it.
- **Answered by:** requester, accepting the agent's suggestion

### Q-13 · Which time counts, the one of the habit or the ones of its tasks?

- **Answer:** The one of the habit. Tasks build on the habit and can have their own times.
- **Answered by:** requester

### Q-14 · Where are tasks added in the form?

- **Answer:** In the second step, "Make it easier".
- **Answered by:** requester, accepting the agent's suggestion

### Q-15 · How is the theme chosen, while Profile has no switch?

- **Answer:** The app follows the phone.
- **Answered by:** requester, accepting the agent's suggestion

### Q-16 · When does the preparation happen, and is it tracked?

- **Answer:** On the day before the habit. It is the only thing that is not on the same day. The
  app keeps track, for each day, of whether it was done.
- **Answered by:** requester

### Q-17 · Which languages does the app have?

- **Answer:** English and Portuguese, both in this spec.
- **Answered by:** requester

### Q-18 · Which language shows on a phone in neither of them?

- **Answer:** English.
- **Answered by:** agent, from `code-patterns.md`, where English is the default

### Q-19 · What does the person see when a task or a deletion fails, outside the form?

- **Answer:** The dialog "Something went wrong" that already exists, staying on the screen.
- **Answered by:** requester, accepting the agent's suggestion

### Q-20 · What happens to the motion when the phone asks for less of it?

- **Answer:** Everything changes at once. Android turns off every animation with that setting, so an
  earlier answer, a fade of 150 ms, no longer applies.
- **Answered by:** requester, accepting the agent's suggestion

### Q-21 · What happens to an answer typed in "Write your own" and not confirmed?

- **Answer:** It becomes the answer when the person saves or goes back a step.
- **Answered by:** requester, accepting the agent's suggestion

### Q-22 · Does the task screen ask before discarding what was typed?

- **Answer:** Yes, with the same warning as the form.
- **Answered by:** requester

### Q-23 · Is the contrast of the check on the selected blue color accepted in dark?

- **Answer:** Yes, 2.8:1, as it comes from the current design.
- **Answered by:** requester, accepting the agent's suggestion

### Q-24 · Which language shows on a phone with more than one?

- **Answer:** The first one on the phone that the app has. A phone in Spanish, with Portuguese second,
  shows Portuguese. With neither, English, as in Q-18.
- **Answered by:** requester, accepting the agent's suggestion
