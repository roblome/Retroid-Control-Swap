# Retroid Control Swap

A lightweight, standalone controller remapper for the Retroid Pocket Nova. Use the D-pad as a virtual left analog stick without root, Shizuku or ADB during normal operation.

**Status:** v0.8.1 beta candidate. Tested on one Retroid Pocket Nova running Android 13 with its analog sticks physically removed. Other firmware versions, stock-stick configurations and other Retroid devices are not validated. Not affiliated with Retroid.

## Features

- D-pad to left analog conversion, with live switching to digital D-pad mode.
- Adjustable analog output strength (20–100%).
- M1 or M2 modifier, with hold or press-to-toggle activation and optional button suppression. Defaults: M2, hold, 75% output.
- Quick Settings tile and foreground notification with stop action.
- No fixed session timeout; no external service dependency.

## Installation and use

1. Download the APK from the repository's Releases page once published. Allow installation from that source if Android asks.
2. Stop any other remapper before starting this one. Open Retroid Swap Standalone and allow notifications for convenient access to Stop.
3. Select your modifier preferences while stopped, then tap **Start — D-pad as analog**.
4. To switch modes during a game, add **D-pad swap (standalone)** in the Quick Settings edit panel. Tap to start or switch modes.
5. To restore the original controller, use **Stop and restore physical controller** or the notification's Stop action. If necessary, force-stop the app through Android Settings.

## Limitations

The app exclusively grabs Retroid's controller output and creates a replacement virtual gamepad via Linux uinput. It relies on device-specific firmware permissions; it may fail on firmware that restricts ordinary applications' hardware access. The Nova profile centers physical analog axes in both modes (intended for a stickless Nova). Vibration is not forwarded. Games may detect a controller disconnect/reconnect. Do not use two remappers simultaneously. Full bidirectional swapping and Duo support are not available in this release.

## Build

Open this directory in Android Studio with JDK 17, Android SDK 35 and a Gradle version compatible with Android Gradle Plugin 8.7.3 (Gradle 8.9). Build an APK using the Build menu. The project includes an ARM64 prebuilt JNI library at `app/src/main/jniLibs/arm64-v8a/libengine.so` and its C source at `native/engine.c`. The Gradle build packages the prebuilt library; it does not recompile the C source. A native rebuild workflow and Gradle wrapper are not yet included.

For distribution, generate a signed release APK using Android Studio. Never commit signing keys or credentials.

## Feedback

Report device model, Android version, firmware version, controller mode, expected behavior and actual behavior. Avoid including personal information or unrelated logs. If input is interrupted, stop or force-stop the app before troubleshooting.
