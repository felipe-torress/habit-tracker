# Memory bank

What the project knows. Each fact lives in one file, and the others link to it.

| File | What it holds |
|---|---|
| [product.md](product.md) | Vision, guidelines from psychology, and the business rules already built |
| [architecture.md](architecture.md) | Modules, data, navigation, known problems |
| [code-patterns.md](code-patterns.md) | How to write a screen, a component, a text and a test here |
| [design.md](design.md) | Figma file, visual rules, colors, motion |
| [figma.md](figma.md) | How the Figma file is built, for who changes it: names, themes, what to update together, what breaks easily |
| [emulator.md](emulator.md) | How to run the app on the emulator, change its conditions and record evidence |
| [android-cli.md](android-cli.md) | How to search Android's documentation and see a component without the emulator |
| [github.md](github.md) | How to open a pull request, attach the evidence and read what comes back |
| [glossary.md](glossary.md) | The agreed word for each idea, in English and Portuguese |

Each skill has the list of what to read in `.claude/read-first.json`. Without a
skill, open only what the task needs.

These folders and files appear when first needed:

| Path | What it holds |
|---|---|
| `specs/NN-name/` | The six files of a spec: `spec.md`, `plan.md`, `criteria.json`, `state.json`, `log.md`, `assumptions.md` |
| `decisions/NN-0001-name.md` | One big technical decision (ADR). `NN` is the spec's number |
| `friction.md` | What slowed the work down, its cause, and the answer to each improvement. Written by `retro` |

## Number of a spec

`NN` has two digits. If a draft on the Specs page in Figma covers the request,
keep its number. If not, use the next one that no draft in Figma and no `specs/`
folder, in any branch, has. Look at both each time.

## Keeping it true

- If a file here disagrees with the code, the code is right about what exists.
  Fix the file in the same pull request.
- Update these files at the end of a spec, with what was really built.
- An old ADR is not rewritten. A new one replaces it, and each links to the
  other.
- Do not write down what a quick look at the code already shows.
- No general file keeps status, plans, dates or lists of specs. Those belong to
  the spec folders. `friction.md` is the exception: it names the specs, to show what came
  back, and keeps the answers, so that a rejected idea is not proposed again.

## Business rules

`product.md` only has rules that the app follows today.

- **Entering:** a rule is added in the pull request that builds it, after its
  tests pass.
- **What counts:** something that must stay true whatever the screen looks like,
  such as "one pause per week". Screens, texts, sizes and animation times stay in
  the spec.
- **Format:** one line, with the spec and the criterion that prove it, such as
  "The day is celebrated at most once (05, C-3)".
- **Changing:** a spec that contradicts a rule says so in "What changes", so that
  the requester approves the change. The rule and its test change in the
  same pull request.
- **Checking:** the review compares the change with the rules here. A rule with
  no test behind it is reported.
