# Android CLI

The `android` command, made by Google for agents. How to use it with the app running is in
[emulator.md](emulator.md).

## Before starting

```bash
android --no-metrics --version
android COMMAND --help
```

- If it is not installed, ask the requester. It comes from Google's Homebrew source:
  `brew install --cask android/tap/android-cli`.
- Use `--no-metrics` right after `android` in every command. Without it, the tool sends
  usage data to Google.
- Do not run `android init`, `android skills add`, `android update` or `android sdk` on
  your own: they change the agent's skills, the tool or the SDK. Ask first.

## Look something up

```bash
android --no-metrics docs search "compose testTag resource id"
android --no-metrics docs fetch kb://android/develop/ui/compose/testing/interoperability
```

The official documentation, up to date. Prefer it to memory for an Android API, and say in
the plan which page supports a decision.

## See a component without the emulator

```bash
android --no-metrics preview list :app@debug
android --no-metrics preview render :app@debug --fqn PACKAGE.PrimaryButtonKt.PrimaryButtonPreview -o .evidence/NN-name/previews
chmod 644 gradlew
```

- It needs the same `JAVA_HOME` and `ANDROID_HOME` as Gradle.
- It makes one image for each example of the preview.
- It builds the app, so use it only where a build is expected: in a large task, or to
  understand a visual problem.
- `preview` makes `gradlew` executable, and Git shows it as a change. The last command
  undoes it. Check it before a commit.
- An image of a preview does not prove a criterion: the data is invented and nothing is
  running.
