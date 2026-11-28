package com.example.motocare.repositories;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.motocare.dao.DocumentDao;
import com.example.motocare.database.AppDatabase;
import com.example.motocare.entities.Document;

import java.util.List;

public class DocumentRepository {
    private DocumentDao documentDao;
    private LiveData<List<Document>> allDocuments;

    public DocumentRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        documentDao = db.documentDao();
        allDocuments = documentDao.getAllDocuments();
    }

    public LiveData<List<Document>> getAllDocuments() {
        return allDocuments;
    }

    public LiveData<List<Document>> getDocumentsForVehicle(int vehicleId) {
        return documentDao.getDocumentsForVehicle(vehicleId);
    }

    public void insert(Document document) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            documentDao.insert(document);
        });
    }

    public void update(Document document) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            documentDao.update(document);
        });
    }

    public void delete(Document document) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            documentDao.delete(document);
        });
    }
}
