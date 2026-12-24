# MatchStats Android

Android project for comparing football match statistics from two screenshots. It uses on-device Google ML Kit text recognition and only extracts named match-stat categories (goals, possession, shots, shots on target, corners, fouls, cards, saves and offsides). It is not an odds or betting tool.

## Build APK

1. Upload this project to a GitHub repository.
2. Open **Actions** → **Build MatchStats APK** → **Run workflow**.
3. Download the `MatchStats-debug-apk` artifact from the completed run. The APK is at `app/build/outputs/apk/debug/app-debug.apk`.

The current ChatGPT build environment does not contain the Android SDK or Gradle, so it cannot compile/sign the APK directly here. The included workflow builds a debug APK on GitHub Actions.
