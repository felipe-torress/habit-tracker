# 03-0002 · The color tokens read the current theme

- **When:** 2026-12-29
- **Spec:** 03 Create a habit
- **Replaces:** none

## Situation

The app got a dark theme. Every screen already took its colors from `HabitTrackerTokens`, which had
fixed light values.

## Decision

The tokens keep their names, and each one reads the palette of the current theme, as
`MaterialTheme.colorScheme` does. The light and the dark palettes are in `HabitTrackerTokens.kt`, and
the theme chooses one from the setting of the phone.

## Other options

- Use only the color scheme of Material: it has no place for the colors of a habit or of the main
  button, and every screen would have to change.

## Consequences

- Easier: a screen works in both themes without knowing which one is on.
- Harder: a token can only be read inside a composable, so a view model cannot hold a color.
- A new color needs a light and a dark value, in Figma and in the app.
