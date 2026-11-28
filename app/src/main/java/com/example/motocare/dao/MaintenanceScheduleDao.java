package com.example.motocare.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.motocare.entities.MaintenanceSchedule;

import java.util.List;

@Dao
public interface MaintenanceScheduleDao {

    @Insert
    long insert(MaintenanceSchedule schedule);

    @Update
    void update(MaintenanceSchedule schedule);

    @Delete
    void delete(MaintenanceSchedule schedule);

    @Query("SELECT * FROM maintenance_schedules WHERE vehicleId = :vehicleId ORDER BY isCompleted ASC, dueOdometer ASC")
    LiveData<List<MaintenanceSchedule>> getSchedulesForVehicle(int vehicleId);

    @Query("SELECT * FROM maintenance_schedules WHERE isCompleted = 0 ORDER BY dueOdometer ASC")
    LiveData<List<MaintenanceSchedule>> getPendingSchedules();

    @Query("SELECT * FROM maintenance_schedules WHERE vehicleId = :vehicleId AND isCompleted = 0")
    List<MaintenanceSchedule> getPendingSchedulesSync(int vehicleId);
}
