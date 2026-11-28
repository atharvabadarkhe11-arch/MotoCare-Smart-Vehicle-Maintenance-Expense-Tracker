package com.example.motocare.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.motocare.entities.FuelRecord;

import java.util.List;

@Dao
public interface FuelRecordDao {

    @Insert
    long insert(FuelRecord fuelRecord);

    @Update
    void update(FuelRecord fuelRecord);

    @Delete
    void delete(FuelRecord fuelRecord);

    @Query("SELECT * FROM fuel_records WHERE vehicleId = :vehicleId ORDER BY odometerReading DESC")
    LiveData<List<FuelRecord>> getFuelRecordsForVehicle(int vehicleId);

    @Query("SELECT * FROM fuel_records WHERE vehicleId = :vehicleId ORDER BY odometerReading DESC")
    List<FuelRecord> getFuelRecordsForVehicleSync(int vehicleId);

    @Query("SELECT * FROM fuel_records ORDER BY odometerReading DESC")
    LiveData<List<FuelRecord>> getAllFuelRecords();

    @Query("SELECT SUM(totalAmount) FROM fuel_records")
    LiveData<Double> getTotalFuelExpense();

    @Query("SELECT SUM(totalAmount) FROM fuel_records WHERE vehicleId = :vehicleId")
    LiveData<Double> getTotalFuelExpenseForVehicle(int vehicleId);
}
