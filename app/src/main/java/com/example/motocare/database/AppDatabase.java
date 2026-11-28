package com.example.motocare.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.motocare.dao.BudgetDao;
import com.example.motocare.dao.DocumentDao;
import com.example.motocare.dao.EmergencyContactDao;
import com.example.motocare.dao.ExpenseRecordDao;
import com.example.motocare.dao.FuelRecordDao;
import com.example.motocare.dao.MaintenanceScheduleDao;
import com.example.motocare.dao.ReminderDao;
import com.example.motocare.dao.ServiceRecordDao;
import com.example.motocare.dao.VehicleComponentDao;
import com.example.motocare.dao.VehicleDao;
import com.example.motocare.dao.VehicleHealthHistoryDao;
import com.example.motocare.entities.Budget;
import com.example.motocare.entities.Document;
import com.example.motocare.entities.EmergencyContact;
import com.example.motocare.entities.ExpenseRecord;
import com.example.motocare.entities.FuelRecord;
import com.example.motocare.entities.MaintenanceSchedule;
import com.example.motocare.entities.Reminder;
import com.example.motocare.entities.ServiceRecord;
import com.example.motocare.entities.Vehicle;
import com.example.motocare.entities.VehicleComponent;
import com.example.motocare.entities.VehicleHealthHistory;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {
        Vehicle.class,
        FuelRecord.class,
        ServiceRecord.class,
        Document.class,
        Reminder.class,
        MaintenanceSchedule.class,
        VehicleComponent.class,
        ExpenseRecord.class,
        Budget.class,
        EmergencyContact.class,
        VehicleHealthHistory.class
}, version = 3, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;
    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public abstract VehicleDao vehicleDao();
    public abstract FuelRecordDao fuelRecordDao();
    public abstract ServiceRecordDao serviceRecordDao();
    public abstract DocumentDao documentDao();
    public abstract ReminderDao reminderDao();
    public abstract MaintenanceScheduleDao maintenanceScheduleDao();
    public abstract VehicleComponentDao vehicleComponentDao();
    public abstract ExpenseRecordDao expenseRecordDao();
    public abstract BudgetDao budgetDao();
    public abstract EmergencyContactDao emergencyContactDao();
    public abstract VehicleHealthHistoryDao vehicleHealthHistoryDao();

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "motocare_database")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
