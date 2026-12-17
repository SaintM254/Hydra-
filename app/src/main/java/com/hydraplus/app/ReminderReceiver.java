package com.hydraplus.app;

import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.Build;
import org.json.*;

public class ReminderReceiver extends BroadcastReceiver {
    static final String PREFS = "hydra";
    static final String CHANNEL = "hydration_reminders";
    static PendingIntent intent(Context c) {
        return PendingIntent.getBroadcast(c, 10, new Intent(c, ReminderReceiver.class), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
    static void schedule(Context c) {
        android.content.SharedPreferences p = c.getSharedPreferences(PREFS, 0);
        AlarmManager manager = (AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
        manager.cancel(intent(c));
        if (!p.getBoolean("reminders", false)) { p.edit().remove("next").apply(); return; }
        long next = nextAllowed(p, System.currentTimeMillis() + p.getInt("frequency", 2) * 3600000L);
        p.edit().putLong("next", next).apply();
        // Inexact, idle-aware alarms avoid exact-alarm special access and are rescheduled after delivery.
        manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next, intent(c));
    }
    static long nextAllowed(android.content.SharedPreferences p,long time) { return QuietHours.nextAllowed(time,p.getBoolean("quiet_enabled",false),p.getInt("quiet_start",1320),p.getInt("quiet_end",420)); }
    static void channel(Context c) {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(CHANNEL, "Hydration reminders", NotificationManager.IMPORTANCE_DEFAULT);
            ch.setDescription("Reminders to log water throughout the day");
            c.getSystemService(NotificationManager.class).createNotificationChannel(ch);
        }
    }
    @Override public void onReceive(Context c, Intent i) {
        android.content.SharedPreferences p = c.getSharedPreferences(PREFS, 0);
        if (!p.getBoolean("reminders", false)) return;
        long now=System.currentTimeMillis(), allowed=nextAllowed(p,now);
        if(allowed>now){p.edit().putLong("next",allowed).apply();((AlarmManager)c.getSystemService(Context.ALARM_SERVICE)).setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,allowed,intent(c));return;}
        channel(c);
        if (Build.VERSION.SDK_INT < 33 || c.checkSelfPermission("android.permission.POST_NOTIFICATIONS") == PackageManager.PERMISSION_GRANTED) {
            Intent open = new Intent(c, MainActivity.class);
            PendingIntent tap = PendingIntent.getActivity(c, 0, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(c, CHANNEL) : new Notification.Builder(c);
            String message = "Log " + p.getInt("bottle", 350) + "ml to stay on track";
            b.setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("Time to Hydrate").setContentText(message).setContentIntent(tap).setAutoCancel(true);
            ((NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE)).notify(100, b.build());
            try {
                JSONArray list = new JSONArray(p.getString("notifications", "[]"));
                JSONObject entry = new JSONObject(); entry.put("time", System.currentTimeMillis()); entry.put("message", message);
                list.put(entry); p.edit().putString("notifications", list.toString()).apply();
            } catch (JSONException ignored) { }
        }
        schedule(c);
    }
}
