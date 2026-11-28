package com.example.motocare.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.motocare.entities.VehicleHealthHistory;

import java.util.List;

@Dao
public interface VehicleHealthHistoryDao {

    @Insert
    long insert(VehicleHealthHistory history);

    @Update
    void update(VehicleHealthHistory history);

    @Delete
    void delete(VehicleHealthHistory history);

    @Query("SELECT * FROM vehicle_health_history WHERE vehicleId = :vehicleId ORDER BY id DESC LIMIT 1")
    LiveData<VehicleHealthHistory> getLatestHealthHistory(int vehicleId);

    @Query("SELECT * FROM vehicle_health_history WHERE vehicleId = :vehicleId ORDER BY id DESC")
    LiveData<List<VehicleHealthHistory>> getAllHealthHistoryForVehicle(int vehicleId);
}
