package com.example.motocare.repositories;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.motocare.dao.EmergencyContactDao;
import com.example.motocare.database.AppDatabase;
import com.example.motocare.entities.EmergencyContact;

import java.util.List;

public class EmergencyContactRepository {

    private EmergencyContactDao contactDao;
    private LiveData<List<EmergencyContact>> allContacts;

    public EmergencyContactRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        contactDao = db.emergencyContactDao();
        allContacts = contactDao.getAllContacts();
    }

    public LiveData<List<EmergencyContact>> getAllContacts() {
        return allContacts;
    }

    public void insert(EmergencyContact contact) {
        AppDatabase.databaseWriteExecutor.execute(() -> contactDao.insert(contact));
    }

    public void update(EmergencyContact contact) {
        AppDatabase.databaseWriteExecutor.execute(() -> contactDao.update(contact));
    }

    public void delete(EmergencyContact contact) {
        AppDatabase.databaseWriteExecutor.execute(() -> contactDao.delete(contact));
    }
}
