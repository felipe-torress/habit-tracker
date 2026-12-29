# What to look for

Use only the groups that the change touches.

## Saved data

- Does saving, editing or deleting one thing erase another one linked to it?
- Do writes that belong together happen together, even if the app closes in the middle?
- If the structure changed, is there a migration, and a test with data from the version
  before?
- Is an ID of one thing used as the ID of another?

## State and events

- What happens with two quick taps?
- What happens if the person leaves in the middle, or Android closes the app?
- Can an event be lost, or happen twice, when the screen comes back?
- Is an error shown, or does it disappear in silence?

## Date and time

- Does the code ask for the time in the middle of a rule, where a test cannot control it?
- What happens at midnight, in another time zone, and when the clock changes?

## Work in the background

- Does it survive a restart of the phone? Does it run twice?
- What happens if the permission is denied, or removed later?

## Screens

- Do loading, empty and failure exist, as the spec asks?
- Does everything that can be touched have a description for TalkBack?
- Is there a fixed size that would cut the text with a large font?
- Do the colors and the text styles come from the theme?

## Texts

- Are they the ones approved in the spec, letter by letter, in every language?
- If a text changed in one language, did the other one change too?
- Is there a text inside the code?

## Tests

- Would the test fail if the criterion were broken? Try it in your head: which line would
  you break?
- Does it check the result, or only that a function was called?
- Was a test deleted, turned off or made to check less?
- Does it depend on the order, on the clock or on what another test left behind?

## Privacy

- Does something that the person typed reach a log, an event, a notification or another
  app?
- Is there a key, a password, a name or an e-mail in the change? The tests count too.

## What already existed

- Who else uses what changed? Does it still work for them?
- Was something left without use after the change?
