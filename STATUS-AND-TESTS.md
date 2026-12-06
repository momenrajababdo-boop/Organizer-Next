# Organizer — build/test status

This is a source project package for a user trial, not a certified defect-free release.

## Verified in this workspace
- HTML/JavaScript source extracted and inspected.
- JavaScript syntax check passed with `node --check`.
- GitHub Actions workflow is included to build a debug APK using Gradle 8.9 / JDK 17 / Android SDK 35.

## Not verified here
- Android Gradle build and APK install/run (Gradle/Android SDK are not installed in this execution environment).
- Runtime behavior on physical devices and Android versions.
- Reliable alarm delivery under Doze/OEM battery restrictions and reboot rescheduling.
- Full interactive behavior of all three Android home-screen widgets.
- Automatic location-based prayer calculations/adhan scheduling.

## Known scope gaps vs requested specification
- Prayer times are currently manual tracking, not automatic Alexandria calculation and adhan scheduling.
- Widgets are launch/section widgets, not the fully interactive task-completion, finance-entry, and assistant widgets requested.
- The offline assistant is rule-based, not a full AI model.
- Theme options are distinct palettes/styles, but not complete alternate app layouts/theme builder.
- Exercise, financial work ledger, and reports are basic implementations; they require device-level acceptance testing.

## Build
Push the project root to a GitHub repository on branch `main`, then run Actions → Build Organizer APK. The artifact is named `Organizer-debug-apk`.
