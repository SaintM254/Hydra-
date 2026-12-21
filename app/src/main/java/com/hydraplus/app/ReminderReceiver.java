package com.hydraplus.app;

import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import org.json.*;

public class ReminderReceiver extends BroadcastReceiver {
    static final String PREFS = "hydra";
    static final String CHANNEL = "reminders_urgent_v2";
    static final String LEGACY_CHANNEL = "hydration_reminders";
    static final String ACHIEVEMENTS_CHANNEL = "hydration_achievements";
    private static final long[] VIBRATION = {0, 250, 150, 250};

    static PendingIntent intent(Context c) {
        return PendingIntent.getBroadcast(c, 10, new Intent(c, ReminderReceiver.class), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
    static boolean exactAllowed(Context c) {
        AlarmManager manager = (AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
        return Build.VERSION.SDK_INT < 31 || manager.canScheduleExactAlarms();
    }
    static void schedule(Context c) {
        SharedPreferences p = c.getSharedPreferences(PREFS, 0);
        if (!p.getBoolean("reminders", false)) {
            ((AlarmManager)c.getSystemService(Context.ALARM_SERVICE)).cancel(intent(c));
            p.edit().remove("next").apply();
            return;
        }
        scheduleAt(c, nextAllowed(p, System.currentTimeMillis() + p.getInt("frequency", 2) * 3600000L));
    }
    static void restore(Context c) {
        SharedPreferences p = c.getSharedPreferences(PREFS, 0);
        if (!p.getBoolean("reminders", false)) { schedule(c); return; }
        long now = System.currentTimeMillis();
        long next = ReminderTiming.restoredDeadline(p.getLong("next", 0), now, p.getInt("frequency", 2) * 3600000L);
        scheduleAt(c, nextAllowed(p, next));
    }
    private static void scheduleAt(Context c, long next) {
        AlarmManager manager = (AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
        PendingIntent alarm = intent(c);
        manager.cancel(alarm);
        c.getSharedPreferences(PREFS, 0).edit().putLong("next", next).apply();
        try {
            if (exactAllowed(c)) { manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, alarm); return; }
        } catch (SecurityException ignored) { /* Access can be revoked between check and scheduling. */ }
        manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, alarm);
    }
    static long nextAllowed(SharedPreferences p,long time) { return QuietHours.nextAllowed(time,p.getBoolean("quiet_enabled",false),p.getInt("quiet_start",1320),p.getInt("quiet_end",420)); }
    static void channel(Context c) {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationManager manager = c.getSystemService(NotificationManager.class);
            NotificationChannel ch = new NotificationChannel(CHANNEL, "Hydration reminders", NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription("Sound and vibration for hydration reminders");
            ch.enableVibration(true);
            ch.setVibrationPattern(VIBRATION);
            Uri sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            ch.setSound(sound, new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build());
            ch.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
            manager.createNotificationChannel(ch);
            NotificationChannel achievements = new NotificationChannel(ACHIEVEMENTS_CHANNEL, "Achievements", NotificationManager.IMPORTANCE_DEFAULT);
            manager.createNotificationChannel(achievements);
            manager.deleteNotificationChannel(LEGACY_CHANNEL);
        }
    }
    static boolean notifyReminder(Context c, boolean test) {
        channel(c);
        NotificationManager manager = (NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
        if ((Build.VERSION.SDK_INT >= 33 && c.checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) || (Build.VERSION.SDK_INT >= 24 && !manager.areNotificationsEnabled())) return false;
        SharedPreferences p = c.getSharedPreferences(PREFS, 0);
        PendingIntent tap = PendingIntent.getActivity(c, 0, new Intent(c, MainActivity.class), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(c, CHANNEL) : new Notification.Builder(c);
        String message = test ? "This is a test reminder." : "Log " + p.getInt("bottle", 350) + "ml to stay on track";
        b.setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle(test ? "Hydra+ test reminder" : "Time to Hydrate")
            .setContentText(message).setContentIntent(tap).setAutoCancel(true).setCategory(Notification.CATEGORY_REMINDER)
            .setPriority(Notification.PRIORITY_HIGH).setVisibility(Notification.VISIBILITY_PUBLIC);
        if (Build.VERSION.SDK_INT < 26) b.setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)).setVibrate(VIBRATION);
        try { manager.notify(test ? 102 : 100, b.build()); } catch (SecurityException ignored) { return false; }
        if (!test) try {
            JSONArray list = new JSONArray(p.getString("notifications", "[]"));
            JSONObject entry = new JSONObject(); entry.put("time", System.currentTimeMillis()); entry.put("message", message);
            list.put(entry); p.edit().putString("notifications", list.toString()).apply();
        } catch (JSONException ignored) { }
        return true;
    }
    @Override public void onReceive(Context c, Intent i) {
        SharedPreferences p = c.getSharedPreferences(PREFS, 0);
        if (!p.getBoolean("reminders", false)) return;
        long now=System.currentTimeMillis(), allowed=nextAllowed(p,now);
        if (allowed>now) { scheduleAt(c,allowed); return; }
        notifyReminder(c, false);
        schedule(c);
    }
}
