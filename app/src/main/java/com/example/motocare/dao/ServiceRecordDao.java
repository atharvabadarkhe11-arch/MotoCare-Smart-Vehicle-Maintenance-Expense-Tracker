package com.example.motocare.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.motocare.entities.ServiceRecord;

import java.util.List;

@Dao
public interface ServiceRecordDao {

    @Insert
    long insert(ServiceRecord serviceRecord);

    @Update
    void update(ServiceRecord serviceRecord);

    @Delete
    void delete(ServiceRecord serviceRecord);

    @Query("SELECT * FROM service_records WHERE vehicleId = :vehicleId ORDER BY serviceDate DESC")
    LiveData<List<ServiceRecord>> getServiceRecordsForVehicle(int vehicleId);

    @Query("SELECT * FROM service_records WHERE vehicleId = :vehicleId ORDER BY serviceDate DESC")
    List<ServiceRecord> getServiceRecordsForVehicleSync(int vehicleId);

    @Query("SELECT SUM(serviceCost) FROM service_records")
    LiveData<Double> getTotalServiceExpense();

    @Query("SELECT SUM(serviceCost) FROM service_records WHERE vehicleId = :vehicleId")
    LiveData<Double> getTotalServiceExpenseForVehicle(int vehicleId);
}
