# Design

The Figma file is the source for screens:
[Todia – Energy Gradients](https://www.figma.com/design/dTvdufSuMw81QUEqDT0JpG)
(key `dTvdufSuMw81QUEqDT0JpG`). It is in English only. Portuguese lives in the
spec and in the code, and screens are not duplicated for it.

## Pages

| Page | What it holds |
|---|---|
| Screens | The source. 412 × 915 frames, numbered, such as `1 · Home`. "(light)" in a name means the light that spreads on touch, not the light theme |
| Screens · Dark | Copies of the resting screens, in dark |
| Journeys and events | What the person does in each journey, and the event plan |
| Specs | Drafts of specs, numbered. Not approved. The approved version of each lives in `specs/` |
| Components | Icons, Button, Day wave, Section header, Switch |
| Gradient guide | How the energy gradients work |
| Archive | Old explorations. Never the source of anything |

How the file is built, for who changes it, is in [figma.md](figma.md).

## Visual rules

1. Material 3 components, flat at rest.
2. Gradients are a response: finishing a habit, completing the day, saving a
   streak, tapping. They spread from the touch point, like a ripple, and stay
   inside the component. No hollow ring gradients and no rainbow.
3. Two gradients may stay at rest: the progress bar on Home, and the color wash
   on the header of habit details and history.
4. The Home bar is a Material 3 wavy bar with no glow. It mixes the colors of
   the completed habits, never turns gray, and keeps flowing slowly once the
   day is complete.
5. Main buttons and the selected tab are almost black in light, and almost
   white in dark.
6. The streak on Progress is a large number in a neutral color.
7. Done habits go below the pending ones, in a "Completed" section that can be
   collapsed, with the title struck through.
8. The "Day complete" screen is approved. Do not redesign it unless asked.
9. Example content is realistic and follows *Atomic Habits*, such as "Walk",
   with "Leave shoes and clothes by the door".

## Colors

The names in Figma (`M3 scheme` variables) and in the app
(`HabitTrackerTokens`) mean the same thing:

| Figma | App | Use |
|---|---|---|
| `Schemes/*` | `primary`, `surface`, `onSurface`, … | Material roles |
| `Habit/*` | `habitGreen`, `habitBlue`, `habitPurple` | Colors that depend on the habit |
| `Action/*` | `action`, `onAction` | Main buttons and the selected tab |
| `Energy/*` | | Gradients |
| `Fixed/*` | | Colors equal in both themes |

- A new color is created in both places, with light and dark values.
- An empty cell above means no agreed name in the app. The first plan that needs
  one chooses it and fills the cell.
- Text needs a contrast of 4.5:1 in both themes, or 3:1 when large. Icons need
  3:1. White on `primary` gives about 3:1, so it is for icons, not text.

## Motion

When the phone asks for less motion, loops and large animations become a fade.

## Font

Plus Jakarta Sans, in Figma and in the app. Sizes and weights come from Figma.
In the app, screens never name the font: they use `HabitTrackerTypography`.
