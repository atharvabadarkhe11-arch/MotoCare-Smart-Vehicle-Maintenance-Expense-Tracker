package com.example.motocare.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.motocare.entities.Vehicle;

import java.util.List;

@Dao
public interface VehicleDao {

    @Insert
    long insert(Vehicle vehicle);

    @Update
    void update(Vehicle vehicle);

    @Delete
    void delete(Vehicle vehicle);

    @Query("SELECT * FROM vehicles ORDER BY id DESC")
    LiveData<List<Vehicle>> getAllVehicles();

    @Query("SELECT * FROM vehicles WHERE id = :id LIMIT 1")
    Vehicle getVehicleById(int id);

    @Query("SELECT COUNT(*) FROM vehicles")
    LiveData<Integer> getVehiclesCount();
}
