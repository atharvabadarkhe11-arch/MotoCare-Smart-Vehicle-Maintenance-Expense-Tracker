package com.example.motocare.repositories;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.motocare.dao.VehicleDao;
import com.example.motocare.database.AppDatabase;
import com.example.motocare.entities.Vehicle;

import java.util.List;

public class VehicleRepository {
    private VehicleDao vehicleDao;
    private LiveData<List<Vehicle>> allVehicles;
    private LiveData<Integer> vehiclesCount;

    public VehicleRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        vehicleDao = db.vehicleDao();
        allVehicles = vehicleDao.getAllVehicles();
        vehiclesCount = vehicleDao.getVehiclesCount();
    }

    public LiveData<List<Vehicle>> getAllVehicles() {
        return allVehicles;
    }

    public LiveData<Integer> getVehiclesCount() {
        return vehiclesCount;
    }

    public void insert(Vehicle vehicle) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            vehicleDao.insert(vehicle);
        });
    }

    public void update(Vehicle vehicle) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            vehicleDao.update(vehicle);
        });
    }

    public void delete(Vehicle vehicle) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            vehicleDao.delete(vehicle);
        });
    }
}
