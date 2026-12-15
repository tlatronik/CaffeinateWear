# Caffeinate (Wear OS)

A Wear OS tile that keeps the watch screen on for a time you choose, like the phone app
[Caffeinate](https://play.google.com/store/apps/details?id=xyz.omnicron.caffeinate). Tap a
preset on the tile and the screen stays awake for that long.

- **Presets** - No timeout, 1, 2, 3, 5, 10, 15 and 30 minutes.
- **Keeps the timer running** - leaving the keep-awake screen does not end the session.
- **Resume** - open Caffeinate from the app list to see the time left, or tap **Stop**.
- Runs entirely on the watch. No phone companion, no cloud account, no root, no Shizuku.

## Screenshots

| Launcher | Keep-awake | Session running |
| --- | --- | --- |
| ![Launcher](docs/screenshots/launcher.png) | ![Keep-awake screen](docs/screenshots/keep-awake.png) | ![Launcher with a session](docs/screenshots/launcher-active.png) |

## What it can and cannot do

Wear OS only keeps the display on while a window from the app is visible. So the screen stays
on while the keep-awake screen is open. When you leave it (swipe away, or press the crown), the
timer keeps counting but the screen can time out. Reopen Caffeinate to see the remaining time
or tap **Stop**.

The watch decides when the display turns off, so an app cannot override that. Covering the display
with your hand is handled by the system and is not tested by this app.

## Requirements

- Pixel Watch 1 or later, or any Wear OS 3+ watch (API 30+).
- Target SDK 37.

## Install

Build the APK locally (see **Build** below) and sideload it over ADB wireless debugging:

1. On the watch: **Settings > System > About** and tap **Build number** seven times.
2. **Settings > Developer options > Wireless debugging** > enable it.
3. Pair and connect from your PC:

   ```powershell
   adb pair <watch-ip>:<pair-port>
   adb connect <watch-ip>:<debug-port>
   adb install -r app\build\outputs\apk\debug\app-debug.apk
   ```

The APK is debug-signed, so it is fine for personal sideloading but not for Play Store
distribution.

## First-time setup

1. Open **Caffeinate** on the watch once so the app is registered.
2. Long-press the watch face, swipe to the end, tap **+**, and add **Caffeinate** to the tiles.
3. Swipe to the Caffeinate tile and tap a preset (for example **10 min**).

## How it behaves

- Tapping a preset starts a new session and opens the keep-awake screen with the countdown.
- **No timeout** stays awake until you tap **Stop**.
- Leaving the keep-awake screen does not stop the timer. The screen may still time out.
- Opening Caffeinate from the app list while a session runs shows **Awake m:ss** and **Stop**.
- Tapping **Stop** ends the session and clears the saved state.
- Tapping a preset while a session is running replaces it.
- The session is saved on the watch, so it survives leaving the screen. It is not restored after a reboot.

## Build

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"   # or another JDK 17+
.\gradlew.bat :app:assembleDebug
```

APK output: `app\build\outputs\apk\debug\app-debug.apk`.

## Project layout

```
app/src/main/java/com/tlatronik/caffeinate/
  data/
    Durations.kt             preset list (No timeout, 1-30 min)
    CaffeineSession.kt       saved session: start, current, stop
  tile/
    CaffeinateTileService.kt Wear OS tile with the presets
  ui/
    MainActivity.kt          launcher: status, Stop, preset list
    KeepAwakeActivity.kt     keep-awake screen with countdown and Stop
```

## Verified

Tested on a Pixel Watch 1 (Wear OS, 384x384 display, API 37 target):

- The tile shows the presets and launches the keep-awake screen when tapped.
- Leaving the keep-awake screen keeps the timer running; reopening shows the remaining time.
- Stop ends the session and clears the saved state.
- Still to test: covering the display with your hand, preset label centering, and the screen behavior after the timer ends.


