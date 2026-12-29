# 03 · Create a habit

**Design required:** yes. The empty Habits screen, the "Write your own" field, clearing a
time, the discard warning, the edit version of the form, a card with nothing below its title,
subtasks, and the details screen with them are not in Figma. "Your plan" and the cards also change.

## Why

Creating a habit today takes a name, a color and at least one task, each with its own name,
days and time. That is a lot of planning before doing anything. A habit should be one action,
such as "Walk", created in seconds, with optional help to make it easier to keep.

## What changes

- A habit is one action, with its own days and time.
- Tasks are no longer required to create a habit. Optional subtasks take their place. Each
  subtask is independent and can have its own time. The rest is still being refined.
- Creating a habit takes two steps: "New habit" (what and when) and "Make it easier"
  (optional).
- Only the name is required.
- The person can add a daily goal, a preparation step, a trigger and a 2-minute version.
- The same form, already filled in, edits a habit. It opens from the pencil on the details
  screen, and replaces the dialog that only changed the name.
- Habits already saved are converted (to be confirmed again, now that subtasks exist): each
  task becomes a habit with the task's name, days and time, and the group's color. The group's name is lost, unless the group had no tasks.
- The Habits screen gets new cards. The add button moves to the bottom right corner.
- The details screen shows the days and time, and the subtasks when there are any. Delete stays.
- The app's font becomes Plus Jakarta Sans on every screen.

## Acceptance criteria

### C-1 · A habit needs only a name

```gherkin
Given I am on "New habit"
When I type "Walk", tap "Continue" and tap "Save habit"
Then Habits shows "Walk", for every day and with no time
```

### C-2 · "Continue" waits for a name

```gherkin
Given I am on "New habit"
When the name is <name>
Then "Continue" is <state>

Examples:
  | name        | state    |
  | empty       | disabled |
  | only spaces | disabled |
  | "Walk"      | enabled  |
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
  | "Caminhar"        | walking       |
  | "Beber agua"      | water         |
  | "Tocar violão"    | anything else |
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
Given I selected answers on "Make it easier"
When I go back to the first step and tap "Continue"
Then the same answers are selected
```

### C-9 · Leaving with something filled in asks first

```gherkin
Given I changed something in the form
When I leave the first step without saving
Then I am asked whether to discard it
```

### C-10 · What I typed survives the system closing the app

```gherkin
Given I filled in part of the form
When the system closes the app in the background and I return to it
Then the form shows what I had filled in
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

### C-13 · Saved habits are converted

```gherkin
Given the version before has a blue habit "Health" with <tasks>
When I open the new version
Then Habits shows <habits>, in blue

Examples:
  | tasks                                                    | habits                                                   |
  | no tasks                                                 | "Health", every day, with no time                        |
  | "Walk" on Mondays at 07:00                               | "Walk", on Mondays at 07:00                              |
  | "Walk", "Read" and "Stretch", each with its days and time | "Walk", "Read" and "Stretch", each with its days and time |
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

## Screens

| Screen | Figma |
| --- | --- |
| Habits | [9:987](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=9-987) |
| New habit | [48:1496](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=48-1496) |
| Make it easier | [33:957](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG?node-id=33-957) |
| Habits with no habits yet | To be designed |
| A card with neither preparation step nor trigger | To be designed |
| New habit: nothing filled in, no time, and clearing a time | To be designed |
| "Write your own": the open field | To be designed |
| "Your plan" as lines | To be designed. It replaces the sentence in 33:957 |
| Subtasks | To be designed |
| Discard warning | To be designed |
| The form when editing | To be designed |
| The form when saving fails | To be designed |
| Habit details, with and without subtasks | To be designed. Spec 04 replaces it later |

The app shows only the light theme until spec 04. The dark copies in Figma are updated with
the design, as `figma.md` asks.

Where Figma differs from this spec, the spec wins: the cards have no count or bar, no "by
18:00", and always "Night before" as the label of the preparation step.

## States and details

### The form

| Field | Required | Starts with | Limit |
| --- | --- | --- | --- |
| Name | Yes | Empty | 40 characters |
| Daily goal | No | Empty | 60 characters |
| Color: blue, green or purple | Yes | Blue | |
| Days | At least one | All seven | |
| Time | No | Empty | |
| Preparation step, trigger, 2-minute version | No | Nothing selected | One answer each. 60 characters when written by the person |

- Spaces at the start and end of a text are removed.
- The days label says "Every day", "Weekdays", "Weekends", or lists the days.
- A converted name longer than 40 characters is kept whole. It must be shortened only if the
  person edits the name.
- If the name changes, the suggestions change, but an answer already selected stays.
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
| Walking | caminhar, caminhada, andar, walk | Shoes and clothes by the door · Charge headphones | Walk to the corner · Just put on shoes |
| Meditating | meditar, meditação, meditate | Leave the cushion out · Choose the audio | Take three deep breaths · Sit for one minute |
| Water | água, water | Fill the bottle · Leave a glass on the table | Drink one glass · Take one sip |
| Reading | ler, leitura, livro, read | Book on the pillow · Charge the e-reader | Read one page · Open the book |
| Anything else | | Leave what you need in sight · Choose the place | Do it for two minutes · Do only the first step |

The triggers are the same for every group: Brush my teeth · Have coffee · Wake up. Only whole
words count, so "ler" does not match "acelerar".

### States

| State | What the person sees |
| --- | --- |
| No habits yet | An invitation to create the first one |
| Loading | As today |
| Could not save | The form stays open with everything filled in, and a message |
| Could not load a habit | As today |

## App texts

The app shows Portuguese. English is recorded here for the spec that adds it. The texts of the
screens to be designed enter with the design approval.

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

## Out of scope

- Recording what was done each day, and with it the count and bar on the cards. It has to
  exist before Home (05) can check habits off.
- Dark theme: spec 04. The switch to choose it comes with Profile, which is built last.
- The app in English: a spec of its own.
- A deadline, such as "by 18:00". Every time means "at".
- The light that spreads when a card is tapped: spec 05, which builds that effect.
- The new details screen, with week and history: spec 04.
- Analytics events: spec 08.
- Reminders: spec 07.

## Refinement questions

### Q-1 · The form needs places to save its new fields. Do they come in this spec?

- **Answer:** Yes, with the fixes for saving a habit.
- **Answered by:** requester, accepting the agent's suggestion

### Q-2 · Does each habit become a single action, with each saved task turned into a habit?

- **Answer:** Yes. The group's name is lost.
- **Answered by:** requester, accepting the agent's suggestion

### Q-3 · Where does the dark theme go?

- **Answer:** To spec 04. The new font stays in this one.
- **Answered by:** requester, accepting the agent's suggestion

### Q-4 · How does a person edit a habit until the new details screen exists?

- **Answer:** With the same two-step form, already filled in, from the pencil.
- **Answered by:** requester, accepting the agent's suggestion

### Q-5 · Do the cards show the weekly count and bar?

- **Answer:** Not yet. They would always show zero.
- **Answered by:** requester, accepting the agent's suggestion

### Q-6 · Can a time be a deadline, such as "by 18:00"?

- **Answer:** No. The form has no way to choose it.
- **Answered by:** requester, accepting the agent's suggestion

### Q-7 · What happens to a group with no tasks?

- **Answer:** It becomes a habit for every day, with no time.
- **Answered by:** agent, from the draft of this spec in Figma

### Q-8 · Can a habit have subtasks?

- **Answer:** Yes, in this spec, and they are optional.
- **Answered by:** requester

### Q-9 · Is a subtask only a short text, with no time of its own?

- **Answer:** No. Subtasks are independent and can have their own time.
- **Answered by:** requester
