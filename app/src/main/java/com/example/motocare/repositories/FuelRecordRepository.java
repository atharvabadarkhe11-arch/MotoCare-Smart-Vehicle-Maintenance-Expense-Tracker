package com.example.motocare.repositories;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.motocare.dao.FuelRecordDao;
import com.example.motocare.database.AppDatabase;
import com.example.motocare.entities.FuelRecord;

import java.util.List;

public class FuelRecordRepository {
    private FuelRecordDao fuelRecordDao;
    private LiveData<Double> totalFuelExpense;

    public FuelRecordRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        fuelRecordDao = db.fuelRecordDao();
        totalFuelExpense = fuelRecordDao.getTotalFuelExpense();
    }

    public LiveData<List<FuelRecord>> getFuelRecordsForVehicle(int vehicleId) {
        return fuelRecordDao.getFuelRecordsForVehicle(vehicleId);
    }

    public LiveData<List<FuelRecord>> getAllFuelRecords() {
        return fuelRecordDao.getAllFuelRecords();
    }

    public LiveData<Double> getTotalFuelExpense() {
        return totalFuelExpense;
    }

    public LiveData<Double> getTotalFuelExpenseForVehicle(int vehicleId) {
        return fuelRecordDao.getTotalFuelExpenseForVehicle(vehicleId);
    }

    public void insert(FuelRecord fuelRecord) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            fuelRecordDao.insert(fuelRecord);
        });
    }

    public void update(FuelRecord fuelRecord) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            fuelRecordDao.update(fuelRecord);
        });
    }

    public void delete(FuelRecord fuelRecord) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            fuelRecordDao.delete(fuelRecord);
        });
    }
}
