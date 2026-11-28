package com.example.motocare.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.motocare.entities.VehicleComponent;

import java.util.List;

@Dao
public interface VehicleComponentDao {

    @Insert
    long insert(VehicleComponent component);

    @Update
    void update(VehicleComponent component);

    @Delete
    void delete(VehicleComponent component);

    @Query("SELECT * FROM vehicle_components WHERE vehicleId = :vehicleId ORDER BY id DESC")
    LiveData<List<VehicleComponent>> getComponentsForVehicle(int vehicleId);

    @Query("SELECT * FROM vehicle_components WHERE vehicleId = :vehicleId")
    List<VehicleComponent> getComponentsForVehicleSync(int vehicleId);
}
