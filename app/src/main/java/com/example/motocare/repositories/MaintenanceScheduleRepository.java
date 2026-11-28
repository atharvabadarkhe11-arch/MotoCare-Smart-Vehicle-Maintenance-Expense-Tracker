package com.example.motocare.repositories;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.motocare.dao.MaintenanceScheduleDao;
import com.example.motocare.database.AppDatabase;
import com.example.motocare.entities.MaintenanceSchedule;

import java.util.List;

public class MaintenanceScheduleRepository {

    private MaintenanceScheduleDao scheduleDao;
    private LiveData<List<MaintenanceSchedule>> pendingSchedules;

    public MaintenanceScheduleRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        scheduleDao = db.maintenanceScheduleDao();
        pendingSchedules = scheduleDao.getPendingSchedules();
    }

    public LiveData<List<MaintenanceSchedule>> getSchedulesForVehicle(int vehicleId) {
        return scheduleDao.getSchedulesForVehicle(vehicleId);
    }

    public LiveData<List<MaintenanceSchedule>> getPendingSchedules() {
        return pendingSchedules;
    }

    public void insert(MaintenanceSchedule schedule) {
        AppDatabase.databaseWriteExecutor.execute(() -> scheduleDao.insert(schedule));
    }

    public void update(MaintenanceSchedule schedule) {
        AppDatabase.databaseWriteExecutor.execute(() -> scheduleDao.update(schedule));
    }

    public void delete(MaintenanceSchedule schedule) {
        AppDatabase.databaseWriteExecutor.execute(() -> scheduleDao.delete(schedule));
    }
}
