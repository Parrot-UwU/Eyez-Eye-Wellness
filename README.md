# Eyez

An Android app for eye health and digital wellbeing. It tracks screen habits, guides eye exercises and nudges you to take breaks.

<!-- Add screenshots here -->

## Features
- **Dashboard** with today's tasks and progress.
- **Exercise builder** to create custom eye-exercise routines, plus history of completed sessions.
- **Wellness tools:** planner, games and timer, and a diagnostics screen.
- **Usage analytics** and a **weekly review** based on app usage stats.
- **Digital detox** mode.
- Reminders via exact alarms, restored after reboot.
- Optional daily email backup of your data (off unless configured).

## Tech
Kotlin, Jetpack Compose (Material 3), MVVM with ViewModels, Room database, WorkManager, Moshi. Min SDK 24.

## Install (no coding needed)
Download the latest APK from the **Releases** page of this repository, open it on your Android phone and allow "Install unknown apps" when asked. Only install APKs from sources you trust.

## Build it yourself (for developers)
1. Install [Android Studio](https://developer.android.com/studio) and open this folder.
2. Let Gradle sync, then press **Run** on a device or emulator.
3. Or from a terminal: `./gradlew assembleDebug` (APK ends up in `app/build/outputs/apk/debug/`).

### Optional: email backup
Copy `local.properties.example` to `local.properties` and fill in a sender Gmail **App Password** and a recipient. Leave blank to disable. These values are compiled into your own build, so do not share the APK.

## About
Built by **Ansh**, founder of [Ansh Infotech](https://anshinfotech.odoo.com), a laptop and PC repair shop in Ghaziabad. I design the product, test it on real devices and make the decisions; AI coding tools help me write the code.

<!-- CHECK: draft text, edit so it is true for you -->
## Why I built it
Long screen hours cause eye strain. I wanted one app that mixes exercises, reminders and honest usage numbers.

## Disclaimer
This project is provided "as is", without warranty of any kind. It is made by an individual for learning and personal use. If anything goes wrong, including bugs, data loss, device or account problems, or misuse, the author is not responsible. Use it at your own risk and keep backups of anything important.
