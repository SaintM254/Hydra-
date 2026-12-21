# Hydra+ 2.1 reminder and update checks

Hydra+ uses Java, the Android framework and locally stored preferences (minimum API 23, target API 35). Reminders are opt-in and repeat at the selected interval, with quiet hours respected. The default notification sound is used; there is no bundled sound.

## What changed

- `app/build.gradle` increments the app to version 2.1 (code 12); existing release signing remains unchanged.
- `AndroidManifest.xml` adds vibration access and registers update and exact-alarm-permission broadcasts alongside boot recovery.
- `ReminderReceiver.java` migrates the old `hydration_reminders` channel to `reminders_urgent_v2`, with high importance, the default notification sound and vibration. Android manages the new channel after creation; users can change or block it. Achievements now use a separate `hydration_achievements` channel. The old channel is retired, so its individual sound/importance settings do not carry over; app-wide notification blocks still apply.
- `BootReceiver.java` restores future reminders after reboot, package replacement and exact-alarm access being granted. `ReminderTiming.java` preserves a future saved deadline, or starts a new interval when a deadline has passed rather than replaying old alerts. The matching unit test covers deadline restoration.
- `MainActivity.java` adds a reminder status page with notification, channel, exact-alarm and battery-settings links; a debug-only immediate test; and a one-time update-notes dialog for existing users. About shows 2.1.
- `.github/workflows/build-apk.yml` publishes the signed 2.1 release and refreshes the website after the release is attached.

Exact reminders use `setExactAndAllowWhileIdle` where available and permitted; otherwise they fall back to an idle-aware inexact alarm. Android can still delay delivery due to power management, Do Not Disturb, device settings or manufacturer restrictions. Heads-up and lock-screen details are ultimately controlled by Android and the user. The app does not override silent mode or Do Not Disturb.

## Five physical-device checks

1. **Locked screen and alert:** On a device running the debug build, open Settings → Reminder status → Send test reminder now. Check sound and vibration and check the notification on a locked screen. Unlock the device and send it again to check for a heads-up banner. Enable pop-on-screen and lock-screen visibility in Android if needed. The test button is intentionally absent from release builds; debug and release APKs use different signatures, so use a separate test device if the signed release is already installed.
2. **Idle / timing:** Turn on Smart Reminders, allow exact alarms in Reminder status, and choose an interval. Let the device idle with the screen off until the reminder is due. Compare delivery to the scheduled interval. Test again with exact-alarm access disabled: the app should continue working, report restricted timing, and delivery may be late. Observe quiet hours and allow for Android/OEM restrictions.
3. **Reboot:** With reminders enabled and a future reminder scheduled, reboot and unlock the device. Confirm the next reminder arrives (or, if its deadline passed while off, after a new interval). On an aggressive OEM, check its battery/autostart settings if delivery is delayed.
4. **Muted channel recovery:** In Reminder status, open app notification and reminder channel settings. Block notifications or silence the reminder channel, return to the app and check the status warning. Restore sound, vibration, high importance/pop-on-screen and app permission; confirm the warning clears and the debug test works.
5. **Post-update:** Update an existing signed Hydra+ install to 2.1 without uninstalling. Open the app and confirm the v2.1 changelog appears once, saved history/settings remain, reminders stay enabled and the new channel is visible. Restart the app and confirm the same notes do not reappear.
