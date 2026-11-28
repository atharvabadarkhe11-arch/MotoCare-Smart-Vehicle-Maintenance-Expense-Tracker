package com.example.motocare.repositories;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.motocare.dao.ServiceRecordDao;
import com.example.motocare.database.AppDatabase;
import com.example.motocare.entities.ServiceRecord;

import java.util.List;

public class ServiceRecordRepository {
    private ServiceRecordDao serviceRecordDao;
    private LiveData<Double> totalServiceExpense;

    public ServiceRecordRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        serviceRecordDao = db.serviceRecordDao();
        totalServiceExpense = serviceRecordDao.getTotalServiceExpense();
    }

    public LiveData<List<ServiceRecord>> getServiceRecordsForVehicle(int vehicleId) {
        return serviceRecordDao.getServiceRecordsForVehicle(vehicleId);
    }

    public LiveData<Double> getTotalServiceExpense() {
        return totalServiceExpense;
    }

    public LiveData<Double> getTotalServiceExpenseForVehicle(int vehicleId) {
        return serviceRecordDao.getTotalServiceExpenseForVehicle(vehicleId);
    }

    public void insert(ServiceRecord serviceRecord) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            serviceRecordDao.insert(serviceRecord);
        });
    }

    public void update(ServiceRecord serviceRecord) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            serviceRecordDao.update(serviceRecord);
        });
    }

    public void delete(ServiceRecord serviceRecord) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            serviceRecordDao.delete(serviceRecord);
        });
    }
}
