package com.example.motocare.notifications;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class NotificationHelper {

    public static final String CHANNEL_ID = "motocare_reminders";

    public static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "MotoCare Reminders";
            String description = "Channel for Vehicle Reminders";
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);

            NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }

    public static void scheduleReminder(Context context, int reminderId, String title, String description, String dateStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            Date date = sdf.parse(dateStr);
            if (date == null) return;

            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);
            // Remind at 9:00 AM on the given date
            calendar.set(Calendar.HOUR_OF_DAY, 9);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);

            if (calendar.getTimeInMillis() < System.currentTimeMillis()) {
                return; // Already passed
            }

            Intent intent = new Intent(context, AlarmReceiver.class);
            intent.putExtra("REMINDER_TITLE", title);
            intent.putExtra("REMINDER_DESC", description);

            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    context,
                    reminderId,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (alarmManager != null) {
                // To allow scheduling exact alarms on Android 12+ we need SCHEDULE_EXACT_ALARM permission
                // Let's just use exact if possible
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
                } else {
                    alarmManager.setExact(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
                }
            }

        } catch (ParseException e) {
            Log.e("NotificationHelper", "Date parse error", e);
        } catch (SecurityException e) {
            Log.e("NotificationHelper", "SecurityException scheduling alarm", e);
            // Android 14+ throws SecurityException if SCHEDULE_EXACT_ALARM is missing
        }
    }
}
