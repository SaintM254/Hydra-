# Hydra+

Hydra+ is a native Android hydration tracker. The visual references and launcher icon are in [`docs`](docs). Add water on Home to populate your diary; settings and reminders are stored locally.

## Build and test

Open the project in Android Studio with Android SDK 35, JDK 17, and Gradle 8.9, or run `gradle assembleDebug`. Install `app/build/outputs/apk/debug/app-debug.apk` on a device or emulator. Enable reminders and grant notification permission on Android 13+. Inexact alarms can be delayed by Android's battery management; the app reschedules after delivery or reboot.

## Release signing and GitHub Releases

Android allows an update only when the existing app and the new APK have the same signing certificate. **The v1.0.1 and v1.1 APKs were signed using temporary debug keys from separate GitHub runners. Those keys were not preserved.** A new signing key cannot update those installations; uninstalling the old app removes its locally stored data. Do not uninstall if you need that data. Back up and safely retain the release keystore to support upgrades between all future versions.

To configure a persistent release key, create a PKCS12 keystore on a trusted machine (or use your existing release keystore):

```sh
keytool -genkeypair -v -keystore hydra-release.p12 -storetype PKCS12 \
  -alias hydraplus -keyalg RSA -keysize 3072 -validity 10000
base64 < hydra-release.p12 | tr -d '\n' > hydra-release.base64
```

In GitHub **Settings → Secrets and variables → Actions**, add repository secrets `HYDRA_KEYSTORE_BASE64` (the base64 file contents), `HYDRA_STORE_PASSWORD`, `HYDRA_KEY_ALIAS`, and `HYDRA_KEY_PASSWORD`. Never commit the keystore, base64 file, or passwords. Keep an offline backup of the keystore and passwords in a secure location. For PKCS12, use the same password for the store and key. GitHub Actions compiles a test APK first, then requires those secrets to produce a signed `Hydra+ v<version>.apk` and attach it to the appropriate release. Without them it deliberately fails before publishing rather than silently shipping an APK with a disposable signature. After setting secrets, rerun the tagged workflow in Actions. Manual runs and pushes to `main` publish a rolling prerelease; version tags publish tagged releases. Download the APK from **Releases**.

For a local release build, set `HYDRA_STORE_FILE` to the absolute path of the keystore and set `HYDRA_STORE_PASSWORD`, `HYDRA_KEY_ALIAS`, and `HYDRA_KEY_PASSWORD` in your environment, then run `gradle assembleRelease`.

## Profile photo and storage

Tap the member card in Settings to change the display name or choose a profile photo. Hydra+ uses Android's document picker to access only the photo you select, then stores a resized copy in its private app storage. It does not need broad storage permissions; settings, logs, and profile data remain on the device and are removed if you uninstall the app.

## Climate and physiological goal estimates

Settings → Preferences includes optional **Climate Presets** and **Physiological Profile** choices. Each picker previews the recommended daily goal before you tap a choice to apply it. The recommendation is the selected base plus the climate adjustment; cool weather has a 2,000 ml minimum. Your existing daily goal is preserved until you select a template, and manually editing it marks it as Custom. All volume values are shown in millilitres (and daily totals in litres). These are general wellness estimates, not medical advice; individual fluid needs differ. If you have a medical condition, fluid restrictions, pregnancy, or other specific needs, follow your clinician's guidance.

## Drinks, containers and reminders

The Drinks tab holds drink types and favorite containers; tap a container to make it the default, or use its edit icon to change or delete it. Home shows the active drink; drink factors are approximate wellness estimates, not medical advice. Logs keep actual and effective amounts (older logs count as water). The daily target recorded with the first intake of a day is used for streaks, so changing your goal later does not rewrite past achievements. History shows current/longest streaks and completion badges. Milestone alerts require notification permission. Settings → Reminders → Quiet Hours accepts 24-hour start/end times; reminders due during the interval are deferred until wake time, including across midnight. Android may still delay alarms for battery management.

Weather Sync is opt-in. It can use your device location or a city you choose from search results. The search text is sent to Open-Meteo geocoding and, if needed, OpenStreetMap Nominatim; coordinates are sent to Open-Meteo for the forecast. Weather Sync is enabled only after selecting a location and successfully fetching its weather. It refreshes when the app resumes after 30 minutes or when requested, and caches its last result. The resulting climate is applied automatically; recommended goals update accordingly, while manually customized goals are preserved. Offline or unavailable location falls back to the saved manual climate. Selecting a manual preset turns Weather Sync off. Disable Weather Sync to stop requests. No API key is required.

The Home bell opens notifications without leaving the current tab. Enable Smart Reminders in that sheet or open Reminders in Settings to change frequency and quiet hours. Climate templates and Weather Sync have separate rows under Settings → Preferences.

Device location uses Android’s permitted location providers and requests a fresh foreground fix when no recent fix is available. If device Location is off or permission is denied, the app shows options to open settings or select a city. No location is saved for Weather Sync until you confirm it and the weather fetch succeeds.

## Website

The landing page lives in `index.html` and `website.css`; its phone image is `docs/app mockup.png`. GitHub Pages publishes the site at https://saintm254.github.io/Hydra-/. The Pages workflow copies the APK from the latest stable GitHub Release into the site with a versioned filename such as `HydraPlus-v1.9.apk`, so visitors download a same-origin file rather than being sent to a releases page or redirected to a GitHub asset. The build injects the displayed version and records metadata in `release.json`. A versioned filename prevents browsers from reusing an old APK after an update. The workflow fails rather than publishing if the latest release has no APK or more than one APK.

The Pages workflow deploys on changes to the site on `main`, on manual dispatch, and after releases. The Android release workflow explicitly dispatches the Pages workflow on `main` after publishing a tagged APK (releases made with `GITHUB_TOKEN` do not trigger ordinary release events). The `github-pages` environment must permit deployments from `main`, and Actions must permit the declared Pages and Actions permissions. Site updates can take a few minutes to deploy.

## Interactive demo and product animation

Open [`docs/hydra-demo.html`](docs/hydra-demo.html) directly in a browser for an offline, interactive preview with a fictional month of history. The demo stores changes only in the browser and never accesses Android app data; use **Reset sample data** to start over or **Export history CSV** to download the sample log. Add `?clean=1` to the URL for a simpler screen-recording view.

[`docs/video`](docs/video) contains an editable Remotion project using JavaScript and JSX. Its fictional data, composition, screen designs and animation timing can be changed independently of the HTML demo. See its README for preview and MP4 rendering instructions. No video is generated or included by default.
