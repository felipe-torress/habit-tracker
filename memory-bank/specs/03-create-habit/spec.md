# 03 · Create a habit

**Design required:** yes. Figma is missing the empty Habits screen, the "Write your own" field,
the discard warning, the edit version of the form, a card with nothing below its title, and
tasks in the new form, cards and details. "Your plan" and the cards also change.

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
- The app's font becomes Plus Jakarta Sans on every screen.
- The whole app is in English and Portuguese. It follows the phone: Portuguese on a phone in
  Portuguese, and English on any other.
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

## Screens

| Screen | Figma |
| --- | --- |
| Habits, in dark | [66:2112](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=66-2112) |
| New habit, in dark | [66:2681](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=66-2681) |
| Make it easier, in dark | [66:2587](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=66-2587) |
| Habits | [9:987](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=9-987) |
| New habit | [48:1496](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=48-1496) |
| Make it easier | [33:957](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=33-957) |
| Habits with no habits yet | To be designed |
| A card with neither preparation step nor trigger | To be designed |
| New habit: nothing filled in | To be designed |
| "Write your own": the open field | To be designed |
| "Your plan" as lines | To be designed. It replaces the sentence in 33:957 |
| Tasks in "Make it easier" and on the cards | To be designed |
| Adding and editing a task, without days | To be designed |
| Discard warning | To be designed |
| The form when editing | To be designed |
| The form when saving fails | To be designed |
| Habit details, with and without tasks | To be designed. Spec 04 replaces it later |

Every screen to be designed is made in light and dark. The colors for errors and for disabled
parts have no dark value in Figma yet, and get one in the design. Home, Progress and Profile are
still empty screens: they only take the dark colors.

Where Figma differs from this spec, the spec wins: the cards have no count or bar, no "by
18:00", and always "Night before" as the label of the preparation step.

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
accents and capital letters. The final words are approved with the design.

| Group | Words in the name | Night before | 2-minute version |
| --- | --- | --- | --- |
| Walking | walk | Shoes and clothes by the door · Charge headphones | Walk to the corner · Just put on shoes |
| Meditating | meditate | Leave the cushion out · Choose the audio | Take three deep breaths · Sit for one minute |
| Water | water | Fill the bottle · Leave a glass on the table | Drink one glass · Take one sip |
| Reading | read, book | Book on the pillow · Charge the e-reader | Read one page · Open the book |
| Anything else | | Leave what you need in sight · Choose the place | Do it for two minutes · Do only the first step |

The triggers are the same for every group: Brush my teeth · Have coffee · Wake up. Only whole
words count, so "read" does not match "bread". The words in Portuguese are in "App texts", and
both languages always work.

### States

| State | What the person sees |
| --- | --- |
| No habits yet | An invitation to create the first one |
| Loading | As today |
| Could not save | The form stays open with everything filled in, and a message |
| Could not load a habit | As today |

## App texts

The app shows both languages. Two groups of texts enter here with the design approval: the ones
of the screens to be designed, and the English of the texts that stay from today, such as the
tabs and the dialogs. The Portuguese ones that stay are corrected to follow the glossary.

| Key | English | Portuguese | Screen |
| --- | --- | --- | --- |
| `habit_form_title_new` | New habit | Novo hábito | 48:1496 |
| `habit_form_name_label` | Name | Nome | 48:1496 |
| `habit_form_goal_label` | Daily goal | Meta do dia | 48:1496 |
| `habit_form_color_title` | Color | Cor | 48:1496 |
| `habit_form_days_title` | Days | Dias | 48:1496 |
| `habit_form_time_title` | Time | Horário | 48:1496 |
| `habit_form_continue` | Continue | Continuar | 48:1496 |
| `days_every_day` | Every day | Todos os dias | 48:1496 |
| `days_weekdays` | Weekdays | Dias de semana | 48:1496 |
| `days_weekends` | Weekends | Fins de semana | 48:1496 |
| `habit_easier_title` | Make it easier | Deixe mais fácil | 33:957 |
| `habit_easier_prep_question` | What can you set up the night before? | O que deixar pronto na véspera? | 33:957 |
| `habit_easier_trigger_question` | After which moment? | Depois de qual momento? | 33:957 |
| `habit_easier_hard_days_question` | What about hard days? | E nos dias difíceis? | 33:957 |
| `habit_easier_hard_days_hint` | A 2-minute version keeps the habit alive. | Uma versão de 2 minutos mantém o hábito vivo. | 33:957 |
| `habit_easier_write_own` | Write your own | Escrever outro | 33:957 |
| `habit_easier_plan_title` | Your plan | Seu plano | 33:957 |
| `habit_easier_save` | Save habit | Salvar hábito | 33:957 |
| `habit_card_prep_label` | Night before | Na véspera | 9:987 |
| Words for walking | walk | caminhar, caminhada, andar | 33:957 |
| Words for meditating | meditate | meditar, meditação | 33:957 |
| Words for water | water | água | 33:957 |
| Words for reading | read, book | ler, leitura, livro | 33:957 |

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
