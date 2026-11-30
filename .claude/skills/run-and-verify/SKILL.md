---
name: run-and-verify
description: Build, test, lint, install and smoke-test Phonoplayer on an Android emulator or device, including loading test audio and driving the system file picker with adb. Use before reporting any change as done, when asked to run or try the app, take a screenshot, check logs, or confirm that playback works.
---

# Run and verify

A change is done only after it builds, its tests pass, lint is clean, and
anything user-visible was seen working on an emulator. Report exactly what was
verified and what wasn't.

## 1. Build, test, lint

```bash
./gradlew assembleDebug test lintDevelopmentDebug lintDebug detekt
```

- `:app` has two flavors, `development` and `production`. Its lint task is
  `lintDevelopmentDebug`; `lintDebug` covers only the library modules.
- Count the tests that ran in `**/build/test-results/**/*.xml`.
- Read new lint findings in `app/build/reports/lint-results-developmentDebug.sarif`
  and each module's `build/reports/lint-results-debug.sarif`. Fix the
  ones the change introduced. Template leftovers (unused colors, newer versions
  available) can be noted, not fixed.
- Detekt must pass. Findings are in `<module>/build/reports/detekt/detekt.sarif`.
  Fix them, or tune `config/detekt/detekt.yml` when a rule doesn't fit a
  Compose idiom. Don't add new code to a `detekt-baseline.xml`.

## 2. Device

```bash
export PATH="$HOME/Library/Android/sdk/platform-tools:$HOME/Library/Android/sdk/emulator:$PATH"
adb devices                 # is an emulator already running?
emulator -list-avds         # if not, start one: android emulator start <name>
```

Use the running emulator if there is one (`-s emulator-5554` when several are
attached). Don't wipe or reconfigure emulators.

## 3. Install and launch

```bash
./gradlew installDevelopmentDebug
adb shell am start -W -n com.zc.phonoplayer.dev/com.zc.phonoplayer.MainActivity
```

The development flavor installs as `com.zc.phonoplayer.dev` ("Phonoplayer
Dev"), beside any production build. Use that package name with `pidof`,
`force-stop` and `run-as`. To check an optimized build, install
`installDevelopmentRelease` (signed with the repo's `debug.keystore`).

## 4. Test audio

Generate audio instead of using the user's music:

```bash
say -o speech.aiff "Ladies and gentlemen, a recording for your gramophone."
afconvert -f WAVE -d LEI16@44100 -c 2 speech.aiff speech.wav
adb shell mkdir -p /sdcard/Music/Phonoplayer
adb push speech.wav /sdcard/Music/Phonoplayer/
```

For music-like content, write a short stereo WAV with a script (bass, chords,
hi-hats panned wide). Keep generated files in the scratchpad, not the repo.

## 5. Drive the UI

- Inspect the screen with `android layout --pretty` (JSON tree), or
  `adb exec-out uiautomator dump /dev/tty` and parse `text`, `content-desc` and
  `bounds`. Tap the center of a node's bounds with `adb shell input tap X Y`.
- Screenshots: `adb exec-out screencap -p > <scratchpad>/shot.png`, then view
  the PNG. The device is 1080×2400; viewers may scale it down, so map
  coordinates back before tapping.
- Long press: `adb shell input swipe X Y X Y 900`. Scroll:
  `adb shell input swipe 540 1900 540 900 300`.

**The system file picker** (Add tracks → `OpenMultipleDocuments`):
1. Tap "Show roots" (top left), then the device storage entry
   (`sdk_gphone64_arm64` on the emulator).
2. Open `Music` → `Phonoplayer`.
3. Long-press the first file, tap the others, then tap "Select".
4. Never open Drive or any account entry in the picker's side panel. They
   belong to the user.

## 6. Check behavior and logs

```bash
adb logcat -c                       # before the action
adb logcat -d | grep -iE "FATAL|AndroidRuntime|ExoPlayer.*rror|AudioSink"
adb shell pidof com.zc.phonoplayer.dev  # still alive?
```

For playback, confirm the position advances in two screenshots a few seconds
apart, toggles respond, and the log shows `requestAudioFocus` from the app and
no errors. **An agent can't hear the output.** Say that sound quality wasn't
verified. For audio effects, render test files offline with
`./gradlew :dsp:run --args="<in.wav> <out.wav> key=value…"` and compare levels
or spectra numerically.

When done, stop the app: `adb shell am force-stop com.zc.phonoplayer.dev`.

## 7. Report

Say what passed (build, N tests, lint), what you saw on the device
(screenshots, behavior), and what's unverified (sound quality, real-device
specifics, OEM battery behavior).
