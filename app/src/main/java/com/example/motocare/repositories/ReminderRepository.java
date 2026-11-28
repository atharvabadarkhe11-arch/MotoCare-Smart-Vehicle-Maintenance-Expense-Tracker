package com.example.motocare.repositories;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.motocare.dao.ReminderDao;
import com.example.motocare.database.AppDatabase;
import com.example.motocare.entities.Reminder;

import java.util.List;

public class ReminderRepository {
    private ReminderDao reminderDao;
    private LiveData<List<Reminder>> allReminders;
    private LiveData<List<Reminder>> upcomingReminders;

    public ReminderRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        reminderDao = db.reminderDao();
        allReminders = reminderDao.getAllReminders();
        upcomingReminders = reminderDao.getUpcomingReminders();
    }

    public LiveData<List<Reminder>> getAllReminders() {
        return allReminders;
    }

    public LiveData<List<Reminder>> getUpcomingReminders() {
        return upcomingReminders;
    }

    public LiveData<List<Reminder>> getRemindersForVehicle(int vehicleId) {
        return reminderDao.getRemindersForVehicle(vehicleId);
    }

    public void insert(Reminder reminder) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            reminderDao.insert(reminder);
        });
    }

    public void update(Reminder reminder) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            reminderDao.update(reminder);
        });
    }

    public void delete(Reminder reminder) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            reminderDao.delete(reminder);
        });
    }
}
