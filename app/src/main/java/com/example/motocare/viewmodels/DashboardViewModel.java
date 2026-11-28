package com.example.motocare.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.motocare.entities.Document;
import com.example.motocare.entities.Reminder;
import com.example.motocare.repositories.DocumentRepository;
import com.example.motocare.repositories.FuelRecordRepository;
import com.example.motocare.repositories.ReminderRepository;
import com.example.motocare.repositories.ServiceRecordRepository;
import com.example.motocare.repositories.VehicleRepository;

import java.util.List;

public class DashboardViewModel extends AndroidViewModel {
    private VehicleRepository vehicleRepository;
    private FuelRecordRepository fuelRecordRepository;
    private ServiceRecordRepository serviceRecordRepository;
    private ReminderRepository reminderRepository;
    private DocumentRepository documentRepository;

    public DashboardViewModel(@NonNull Application application) {
        super(application);
        vehicleRepository = new VehicleRepository(application);
        fuelRecordRepository = new FuelRecordRepository(application);
        serviceRecordRepository = new ServiceRecordRepository(application);
        reminderRepository = new ReminderRepository(application);
        documentRepository = new DocumentRepository(application);
    }

    public LiveData<Integer> getVehiclesCount() {
        return vehicleRepository.getVehiclesCount();
    }
    
    public LiveData<List<com.example.motocare.entities.Vehicle>> getAllVehicles() {
        return vehicleRepository.getAllVehicles();
    }
    
    public LiveData<List<com.example.motocare.entities.FuelRecord>> getAllFuelRecords() {
        return fuelRecordRepository.getAllFuelRecords();
    }

    public LiveData<Double> getTotalFuelExpense() {
        return fuelRecordRepository.getTotalFuelExpense();
    }

    public LiveData<Double> getTotalServiceExpense() {
        return serviceRecordRepository.getTotalServiceExpense();
    }

    public LiveData<List<Reminder>> getUpcomingReminders() {
        return reminderRepository.getUpcomingReminders();
    }

    public LiveData<List<Document>> getAllDocuments() {
        return documentRepository.getAllDocuments();
    }
}
