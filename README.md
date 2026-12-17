# Hydra+

Hydra+ is a native Android hydration tracker inspired by the four visual references in [`docs/screens`](docs/screens). Open the JPEGs there to compare Home, History, Notifications and Settings; the home bottle artwork is extracted from the Home reference. The app uses a royal-blue canvas, coral accents and a rounded off-white sheet.

## Build and run

Requirements: Android Studio with Android SDK 35, JDK 17 and Gradle 8.9. Open the repository in Android Studio and run the `app` configuration, or run `gradle assembleDebug`. The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. Install with `adb install -r app/build/outputs/apk/debug/app-debug.apk`.

The app starts with an empty diary rather than invented intake or notification history. Choose an amount on Home and tap **Add**; totals and history are calculated from your actual logs. Tap a history entry's edit icon to change or delete it. Preferences, diary and delivered reminders are stored locally. The Week/Month/Year summary uses the corresponding trailing calendar-day window; the chart shows the most recent seven days. The unit control changes display units; configuration dialogs accept ml.

## Test reminders

On a device or Google APIs emulator, open Notifications or enable Smart Reminders and grant notification permission on Android 13+. Choose a frequency by tapping the frequency panel. Leave the app or restart the device and wait for a reminder; Android may delay inexact, idle-aware alarms due to battery optimization or Doze. The app reschedules after delivery and boot. If permission was denied, enable it in Android's app notification settings before turning reminders on. Disable Smart Reminders to cancel the pending alarm. Notifications use a dedicated Android channel, which can also be controlled in system settings.

## GitHub Actions and Releases

`.github/workflows/build-apk.yml` builds a **debug-signed** APK on pushes to `main`, version tags (`v*`), or manual **Actions → Build and publish Android APK → Run workflow**. Each run uploads a workflow artifact and attaches the APK to a GitHub Release: `latest-build` (a rolling prerelease) for branch/manual runs, or the version tag for tag runs. Download `HydraPlus-debug.apk` from the repository's **Releases** page or the run's Artifacts section. The workflow needs repository Actions permissions allowing `contents: write` (check Settings → Actions → General). No signing secrets are needed for the debug APK; it is for testing, not Play Store distribution. Use a protected release keystore and a signed release build for production. Only install APKs from sources you trust.
