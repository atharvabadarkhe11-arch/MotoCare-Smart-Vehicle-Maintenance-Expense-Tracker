package com.example.motocare.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.motocare.entities.EmergencyContact;

import java.util.List;

@Dao
public interface EmergencyContactDao {

    @Insert
    long insert(EmergencyContact contact);

    @Update
    void update(EmergencyContact contact);

    @Delete
    void delete(EmergencyContact contact);

    @Query("SELECT * FROM emergency_contacts ORDER BY name ASC")
    LiveData<List<EmergencyContact>> getAllContacts();
}
