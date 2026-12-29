# Working in the Figma file

How the file is built, for who changes it. The link, the pages and the visual rules are in
[design.md](design.md).

## Names

- Everything is in English: texts, layers, pages, flows and descriptions.
- Frames have a number and a name, such as `1 · Home`. A letter is a variation of the same
  screen: `1b · Task done (light)`.
- "(light)" and "(animated)" are passing moments. Every other frame is a resting screen.
- Prototype flows start on the Screens page, with a number and what the person does, such
  as `1 Complete the day`.
- Fira Mono is only for names of events and parameters.

## Colors and themes

- Every solid color uses a variable of the collection `M3 scheme`, never a loose value. It
  has the modes `Light`, `Dark` and `Previous palette`. The last one is only for old frames
  in Archive.
- Do not use the collection `Todia`. It is older and has no dark values.
- A new color needs a value in each mode.
- `Action/On Primary` goes only on top of `Action/Primary`. White over the color of a habit,
  or over a wash, is `Fixed/White`.
- The only loose color allowed is in a transparency mask, such as `wave` in Day wave, where
  it never shows.
- Check the contrast mostly over washes and over the light that spreads on touch.

`Dark mode`, in the collection `App settings`, is the switch on Profile. A tap changes it and
the mode of `M3 scheme`, so the theme stays the same from screen to screen.

## What to update with a screen

| If you change | Update also |
|---|---|
| A resting screen | Its copy in Screens · Dark, and its collapsed version, if there is one |
| What a tap does | The prototype links and the journey |
| How a screen looks | Its picture in Journeys and events |
| What is measured | The journey, its pill and the table of the event plan. They must agree |
| Something in a draft | The draft on the Specs page |
| Something no longer used | Move it to Archive, with a line in its index |

To update a dark copy: clone the screen to the same place in Screens · Dark, delete the old
copy, and remove the interactions and the flow start that came with the clone.

## Events

- Names of events and parameters use `snake_case`.
- Never send the name of a habit, or anything that the person typed.
- Pills: blue is a tap, purple is progress toward the goal, and gray is something that
  happens without a tap. A star marks the main event of the journey.

## What breaks easily

- A clone brings its interactions and its flow start. Save `page.flowStartingPoints` before,
  and restore it after.
- Material navigation items have interactions of their own. To know if a tab is linked, look
  for a `NAVIGATE_TO` action.
- Changing `Selected` in a navigation item resets its color and its icon. Compare with
  another screen, and restore them.
- The action to go back in a prototype is `GO_BACK`.
- The drafts on the Specs page are native Figma specs. Change them with the skill
  `figma-spec`, and never as text layers.
