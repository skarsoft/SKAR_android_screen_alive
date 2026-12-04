# SKAR_android_screen_alive

An Android app that keeps the screen from timing out, toggled from a
Quick Settings tile (pull down from the top of the screen).

## Download

Get `SKAR_android_screen_alive.apk` from the [Releases](../../releases) page and open it on your
phone. You may need to allow installing apps from your browser or file
manager.

## Requirements to build

- Android Studio (Koala or newer), **or** command-line: JDK 17 and the
  Android SDK (compileSdk 34, build-tools 34.0.0) with `ANDROID_HOME`
  set / `local.properties` pointing at it.
- This repository does not include `local.properties` (it's
  machine-specific and gitignored). Opening the project in Android Studio
  generates it automatically. For command-line builds, create it
  yourself:

  ```bash
  echo "sdk.dir=/path/to/Android/Sdk" > local.properties
  ```

## Build & install

```bash
./gradlew assembleDebug
./gradlew installDebug   # with a device/emulator connected
```

To build the release APK (`app/build/outputs/apk/release/SKAR_android_screen_alive.apk`):

```bash
./gradlew assembleRelease
```

The release APK is signed with the Android debug key, so it installs without
any extra setup. A copy built on a different computer is signed with that
computer's debug key and won't install as an update over this one.

## Run unit tests

```bash
./gradlew testDebugUnitTest
```

Covers `ScreenAliveController.computeRestoreTimeoutMs` — the logic for
what screen timeout to restore when turning the toggle off.

## Using the app

1. Launch **SKAR_android_screen_alive** once and tap **Grant permission**
   — this opens Android's "Modify system settings" screen; enable the
   toggle for this app there and go back.
2. Pull down the notification shade twice, tap the pencil/edit icon, and
   drag the **Screen Alive** tile into your active tiles.
3. Tap the tile to keep the screen on; tap again to turn it off and
   restore your normal screen timeout.

Pressing the power button still locks the device instantly — this app
only prevents the screen from timing out on its own, matching how
[Screen Alive – keep screen on](https://play.google.com/store/apps/details?id=in.snapcore.screen_alive)
behaves, and how Android's own "Stay awake" developer option behaves.

## License

Licensed under the [GNU General Public License v3.0](LICENSE).
