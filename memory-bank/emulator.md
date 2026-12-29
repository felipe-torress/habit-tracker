# Emulator

How to run the app on the emulator, change its conditions and record what happens.

Two tools do the work. Android CLI (`android`) installs, uses and reads the app.
`adb` and `emulator` do what it cannot: start a protected emulator, change its conditions
and record videos. If `android` is not installed, see [android-cli.md](android-cli.md).

Below, `emulator-5580` is an example, and `adb` and `emulator` are in
`$ANDROID_HOME/platform-tools` and `$ANDROID_HOME/emulator`.

## Start one

```bash
emulator -list-avds
adb devices
emulator @Pixel_7a -port 5580 -read-only -no-snapshot -no-boot-anim
adb -s emulator-5580 shell getprop sys.boot_completed
```

- Start your own, in an even port that `adb devices` does not show. Another session may be
  using the ones that are open.
- `-read-only` saves nothing in the device, so what someone keeps there is never touched.
- It is ready when the last command answers `1`.
- When you finish, close only yours: `adb -s emulator-5580 emu kill`.
- Do not use `android emulator start`: it has no `-read-only` and does not let you choose
  the port.
- Always use `-s` in `adb` and `--device` in `android`, so that no command reaches another
  device.

## Install and open

The version comes from the commit being tested, built with `sh gradlew assembleDebug`.

```bash
android --no-metrics run --device=emulator-5580 --apks=app/build/outputs/apk/debug/app-debug.apk
adb -s emulator-5580 shell pm clear com.example.habittracker
adb -s emulator-5580 shell am start -W -n com.example.habittracker/.MainActivity
adb -s emulator-5580 shell am force-stop com.example.habittracker
```

`run` installs and opens. `pm clear` erases the data of the app. Use it only in an
emulator that you started.

## Use the app and read the screen

```bash
android --no-metrics layout --device=emulator-5580 --flat -p
android --no-metrics input tap 'id=HabitsListScreenAddTaskButton' --device=emulator-5580
android --no-metrics input tap 'text=/^Habits$/' --device=emulator-5580 --match=first
android --no-metrics input text 'Read 10 pages' 'class=EditText' --device=emulator-5580 --match=first
android --no-metrics input key back --device=emulator-5580
```

- `layout` lists the texts, the IDs and what can be touched. Prefer it to an image when you
  only need to know what is on the screen. `--full` also shows what cannot be touched.
- A `testTag` appears as `resource-id`. Prefer `id=`, which does not change with the
  language of the app.
- The value matches any part of the name. If the command answers `multiple_matches`, use
  the whole name: `'id=/^HabitsListScreenHabitNameTextField$/'`.
- `no_matches` ends with an error: the element is not there. It is not a reason to tap by
  coordinates.
- Something that can be touched and has no text, ID or description cannot be found this
  way. A person who uses a screen reader cannot find it either: report it. To go on, use
  the numbered image:

```bash
android --no-metrics screen capture --device=emulator-5580 --annotate -o screen.png
android --no-metrics screen resolve --screenshot=screen.png --string='input tap #2'
```

The second command answers with the coordinates, such as `input tap 974 201`. Run it with
`adb -s emulator-5580 shell`. The numbers change in each image.

## Change the conditions

| Condition | Command | Back to normal |
|---|---|---|
| Dark theme | `adb -s emulator-5580 shell cmd uimode night yes` | `… night no` |
| Large font | `adb -s emulator-5580 shell settings put system font_scale 2.0` | `… font_scale 1.0` |
| Portuguese | `adb -s emulator-5580 shell cmd locale set-app-locales com.example.habittracker --user current --locales pt-BR` | the same, with `en-US` |
| Less motion | `adb -s emulator-5580 shell settings put global animator_duration_scale 0` | `… animator_duration_scale 1` |

- The language needs Android 13 or newer.
- The date can only be changed by command in an image without the Play Store, after
  `adb root`. A rule that depends on the date is proven by a unit test.

## Record

```bash
android --no-metrics screen capture --device=emulator-5580 -o home-light.png
adb -s emulator-5580 shell screenrecord --time-limit 15 /sdcard/c-1.mp4 && adb -s emulator-5580 pull /sdcard/c-1.mp4 .
adb -s emulator-5580 logcat -b crash -d
```

- `adb -s emulator-5580 logcat -b crash -d` shows if the app crashed. Look at it after each path.
- `adb -s emulator-5580 shell dumpsys gfxinfo com.example.habittracker` counts slow frames. In an emulator
  the numbers are much worse than in a phone: use them only to compare two versions in the
  same emulator.

## Maestro

To install it: `brew tap mobile-dev-inc/tap`, `brew trust --formula mobile-dev-inc/tap/maestro`
and `brew install mobile-dev-inc/tap/maestro`.

The flows live in `.maestro/`. They are YAML files, and find things by `testTag`.

```bash
export MAESTRO_CLI_NO_ANALYTICS=true MAESTRO_CLI_ANALYSIS_NOTIFICATION_DISABLED=true
maestro --device=emulator-5580 test --format junit --output .evidence/NN-name/maestro.xml --test-output-dir=.evidence/NN-name .maestro/
```

- A flow starts with `clearState` and creates the data it needs.
- `startRecording`, `stopRecording` and `takeScreenshot` record inside a flow.
- Start with `assertVisible` of something in the first screen. A tap by position
  (`point`) does not wait for the app to be ready, and is lost without an error. Prefer
  `id`, which waits.
- The images and the videos go to a folder with the date and the name of the flow:
  `takeScreenshot/` and `startRecording/`. Copy the ones that prove a criterion to
  `.evidence/NN-name/`, with the names described below.
- When a flow fails, the same folder has the image and the elements of the screen where it
  stopped. Look at them before changing the flow or the app.
- Do not use `maestro record`, `maestro cloud` or `--analyze`. They are for the services of
  Maestro, and may send the recording there. Inside a flow, `startRecording` is enough.

## Where the evidence goes

In `.evidence/NN-name/`, which Git ignores. The name starts with the criterion, such as
`C-1-check-habit.mp4`. A video has one criterion and up to 10 MB, the limit to attach it to
the pull request.
