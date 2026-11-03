package com.example.monthlybills;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import org.json.*;
import java.util.*;

public class ReminderReceiver extends BroadcastReceiver {
    static final String CHANNEL = "billmate_daily_sound_v2";
    static final int REQUEST = 9001;

    static void schedule(Context context) {
        Context c = context.getApplicationContext();
        android.content.SharedPreferences prefs = c.getSharedPreferences("data", Context.MODE_PRIVATE);
        int hour = prefs.getInt("reminder_hour", 9);
        int minute = prefs.getInt("reminder_minute", 0);
        AlarmManager alarm = (AlarmManager)c.getSystemService(Context.ALARM_SERVICE);
        if (alarm == null) return;
        PendingIntent pending = PendingIntent.getBroadcast(c, REQUEST,
            new Intent(c, ReminderReceiver.class), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Calendar next = Calendar.getInstance();
        next.set(Calendar.HOUR_OF_DAY, hour);
        next.set(Calendar.MINUTE, minute);
        next.set(Calendar.SECOND, 0);
        next.set(Calendar.MILLISECOND, 0);
        if (next.getTimeInMillis() <= System.currentTimeMillis()) next.add(Calendar.DAY_OF_YEAR, 1);
        // Exact alarms are used only if Android has granted exact-alarm access.
        if (Build.VERSION.SDK_INT >= 31 && alarm.canScheduleExactAlarms()) {
            alarm.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.getTimeInMillis(), pending);
        } else if (Build.VERSION.SDK_INT < 31) {
            alarm.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.getTimeInMillis(), pending);
        } else {
            alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.getTimeInMillis(), pending);
        }
    }

    static void createChannel(Context c) {
        if (Build.VERSION.SDK_INT < 26) return;
        NotificationManager nm = (NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        NotificationChannel channel = new NotificationChannel(CHANNEL, "BillSwipe bill reminders", NotificationManager.IMPORTANCE_HIGH);
        channel.setDescription("Daily reminders for unpaid monthly bills");
        channel.enableVibration(true);
        Uri sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        if (sound != null) channel.setSound(sound, new AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build());
        nm.createNotificationChannel(channel);
    }

    @Override public void onReceive(Context c, Intent intent) {
        // Reschedule first: the next reminder must survive the current delivery.
        schedule(c);
        android.content.SharedPreferences prefs = c.getSharedPreferences("data", Context.MODE_PRIVATE);
        if (!prefs.getBoolean("enabled", true)) return;
        if (Build.VERSION.SDK_INT >= 33 && c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return;
        try {
            JSONArray bills = new JSONArray(prefs.getString("bills", "[]"));
            JSONObject paid = new JSONObject(prefs.getString("paid", "{}"));
            Calendar today = Calendar.getInstance();
            String month = String.format(Locale.US, "%04d-%02d", today.get(Calendar.YEAR), today.get(Calendar.MONTH) + 1);
            JSONArray done = paid.optJSONArray(month);
            ArrayList<String> names = new ArrayList<>();
            for (int i = 0; i < bills.length(); i++) {
                JSONObject bill = bills.optJSONObject(i);
                if (bill == null) continue;
                String id = bill.optString("id");
                boolean alreadyPaid = false;
                if (done != null) for (int j = 0; j < done.length(); j++) {
                    if (id.equals(done.optString(j))) { alreadyPaid = true; break; }
                }
                if (!alreadyPaid) names.add(bill.optString("name", "Bill"));
            }
            if (names.isEmpty()) return;
            createChannel(c);
            NotificationManager nm = (NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null || !nm.areNotificationsEnabled()) return;
            Intent open = new Intent(c, MainActivity.class);
            open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            PendingIntent tap = PendingIntent.getActivity(c, 0, open, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            String body = android.text.TextUtils.join(", ", names);
            Notification.Builder notification = new Notification.Builder(c, CHANNEL)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("BillSwipe: " + names.size() + " unpaid bill" + (names.size() == 1 ? "" : "s"))
                .setContentText(body)
                .setStyle(new Notification.BigTextStyle().bigText(body))
                .setCategory(Notification.CATEGORY_REMINDER)
                .setContentIntent(tap)
                .setAutoCancel(true);
            nm.notify(100, notification.build());
        } catch (Exception e) {
            android.util.Log.e("BillSwipe", "Could not show bill reminder", e);
        }
    }
}
