package com.example.motocare.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.motocare.entities.ExpenseRecord;

import java.util.List;

@Dao
public interface ExpenseRecordDao {

    @Insert
    long insert(ExpenseRecord expense);

    @Update
    void update(ExpenseRecord expense);

    @Delete
    void delete(ExpenseRecord expense);

    @Query("SELECT * FROM expense_records WHERE vehicleId = :vehicleId ORDER BY date DESC")
    LiveData<List<ExpenseRecord>> getExpensesForVehicle(int vehicleId);

    @Query("SELECT * FROM expense_records ORDER BY date DESC")
    LiveData<List<ExpenseRecord>> getAllExpenses();

    @Query("SELECT SUM(amount) FROM expense_records")
    LiveData<Double> getTotalOtherExpenses();

    @Query("SELECT SUM(amount) FROM expense_records WHERE vehicleId = :vehicleId")
    LiveData<Double> getTotalOtherExpensesForVehicle(int vehicleId);
}
