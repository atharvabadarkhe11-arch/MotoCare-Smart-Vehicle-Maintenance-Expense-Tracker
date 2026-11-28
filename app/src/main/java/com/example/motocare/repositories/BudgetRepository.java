package com.example.motocare.repositories;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.motocare.dao.BudgetDao;
import com.example.motocare.database.AppDatabase;
import com.example.motocare.entities.Budget;

import java.util.List;

public class BudgetRepository {

    private BudgetDao budgetDao;

    public BudgetRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        budgetDao = db.budgetDao();
    }

    public LiveData<Budget> getBudget(int vehicleId, int month, int year) {
        return budgetDao.getBudget(vehicleId, month, year);
    }

    public LiveData<List<Budget>> getAllBudgets() {
        return budgetDao.getAllBudgets();
    }

    public void insert(Budget budget) {
        AppDatabase.databaseWriteExecutor.execute(() -> budgetDao.insert(budget));
    }

    public void update(Budget budget) {
        AppDatabase.databaseWriteExecutor.execute(() -> budgetDao.update(budget));
    }

    public void delete(Budget budget) {
        AppDatabase.databaseWriteExecutor.execute(() -> budgetDao.delete(budget));
    }
}
