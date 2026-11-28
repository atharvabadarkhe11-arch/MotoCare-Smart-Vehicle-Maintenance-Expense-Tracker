package com.example.motocare.repositories;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.motocare.dao.VehicleComponentDao;
import com.example.motocare.database.AppDatabase;
import com.example.motocare.entities.VehicleComponent;

import java.util.List;

public class VehicleComponentRepository {

    private VehicleComponentDao componentDao;

    public VehicleComponentRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        componentDao = db.vehicleComponentDao();
    }

    public LiveData<List<VehicleComponent>> getComponentsForVehicle(int vehicleId) {
        return componentDao.getComponentsForVehicle(vehicleId);
    }

    public void insert(VehicleComponent component) {
        AppDatabase.databaseWriteExecutor.execute(() -> componentDao.insert(component));
    }

    public void update(VehicleComponent component) {
        AppDatabase.databaseWriteExecutor.execute(() -> componentDao.update(component));
    }

    public void delete(VehicleComponent component) {
        AppDatabase.databaseWriteExecutor.execute(() -> componentDao.delete(component));
    }
}
