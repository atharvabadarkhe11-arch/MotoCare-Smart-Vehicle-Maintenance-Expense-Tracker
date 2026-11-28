package com.example.motocare.repositories;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.motocare.dao.ExpenseRecordDao;
import com.example.motocare.database.AppDatabase;
import com.example.motocare.entities.ExpenseRecord;

import java.util.List;

public class ExpenseRecordRepository {

    private ExpenseRecordDao expenseDao;

    public ExpenseRecordRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        expenseDao = db.expenseRecordDao();
    }

    public LiveData<List<ExpenseRecord>> getExpensesForVehicle(int vehicleId) {
        return expenseDao.getExpensesForVehicle(vehicleId);
    }

    public LiveData<List<ExpenseRecord>> getAllExpenses() {
        return expenseDao.getAllExpenses();
    }

    public LiveData<Double> getTotalOtherExpenses() {
        return expenseDao.getTotalOtherExpenses();
    }

    public void insert(ExpenseRecord expense) {
        AppDatabase.databaseWriteExecutor.execute(() -> expenseDao.insert(expense));
    }

    public void update(ExpenseRecord expense) {
        AppDatabase.databaseWriteExecutor.execute(() -> expenseDao.update(expense));
    }

    public void delete(ExpenseRecord expense) {
        AppDatabase.databaseWriteExecutor.execute(() -> expenseDao.delete(expense));
    }
}
