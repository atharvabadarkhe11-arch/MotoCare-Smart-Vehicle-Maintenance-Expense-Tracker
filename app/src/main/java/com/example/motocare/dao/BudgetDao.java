package com.example.motocare.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.motocare.entities.Budget;

import java.util.List;

@Dao
public interface BudgetDao {

    @Insert
    long insert(Budget budget);

    @Update
    void update(Budget budget);

    @Delete
    void delete(Budget budget);

    @Query("SELECT * FROM budgets WHERE vehicleId = :vehicleId AND month = :month AND year = :year LIMIT 1")
    LiveData<Budget> getBudget(int vehicleId, int month, int year);

    @Query("SELECT * FROM budgets ORDER BY year DESC, month DESC")
    LiveData<List<Budget>> getAllBudgets();
}
