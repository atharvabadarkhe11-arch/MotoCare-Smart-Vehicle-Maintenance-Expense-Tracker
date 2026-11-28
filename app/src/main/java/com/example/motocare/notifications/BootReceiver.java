package com.example.motocare.notifications;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.example.motocare.database.AppDatabase;
import com.example.motocare.entities.Reminder;

import java.util.List;

public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            AppDatabase.databaseWriteExecutor.execute(() -> {
                AppDatabase db = AppDatabase.getDatabase(context.getApplicationContext());
                List<Reminder> pendingReminders = db.reminderDao().getUpcomingReminders().getValue();

                if (pendingReminders != null) {
                    for (Reminder reminder : pendingReminders) {
                        NotificationHelper.scheduleReminder(
                                context,
                                reminder.getId(),
                                reminder.getTitle(),
                                reminder.getDescription(),
                                reminder.getReminderDate()
                        );
                    }
                }
            });
        }
    }
}
