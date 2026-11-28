package com.example.motocare.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.motocare.entities.Document;

import java.util.List;

@Dao
public interface DocumentDao {

    @Insert
    long insert(Document document);

    @Update
    void update(Document document);

    @Delete
    void delete(Document document);

    @Query("SELECT * FROM documents WHERE vehicleId = :vehicleId ORDER BY expiryDate ASC")
    LiveData<List<Document>> getDocumentsForVehicle(int vehicleId);

    @Query("SELECT * FROM documents WHERE vehicleId = :vehicleId ORDER BY expiryDate ASC")
    List<Document> getDocumentsForVehicleSync(int vehicleId);

    @Query("SELECT * FROM documents ORDER BY expiryDate ASC")
    LiveData<List<Document>> getAllDocuments();
}
