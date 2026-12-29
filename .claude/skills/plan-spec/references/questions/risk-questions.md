# Risk questions

Go through the groups that the change touches. An answer that brings a danger goes
in "Risks", with what we do about it.

## Saved data

- Does the structure change? What happens to someone who updates the app with data
  already saved?
- Does saving, renaming or deleting one thing erase another one linked to it?
- If the app closes in the middle, is anything half saved?
- Can old data arrive in a shape that the new code does not expect?

## Screens and state

- What does the person see while it loads, when it is empty and when it fails?
- What survives when Android closes the app in the background?
- What happens with two quick taps, or when going back in the middle?
- Does it work with a large font, in both themes and with TalkBack?

## Date and time

- What happens at midnight, with the app open or closed?
- What happens when the time zone or the clock changes?
- Can a test control the date?

## Reminders and work in the background

- Does it still work after the phone restarts, or while it sleeps?
- What happens if the person denies the permission, or removes it later?

## Texts

- Do the longest text and the plural fit, in every language?

## Other parts

- Who else uses what is going to change?
- Is another spec touching the same part?
- Does it need a new library? Is it maintained, and does it work with the versions
  that the project uses?
- Does anything private reach a log, an event or another app?
