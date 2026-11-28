package com.example.motocare;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;

import com.example.motocare.database.AppDatabase;
import com.example.motocare.entities.Document;
import com.example.motocare.entities.FuelRecord;
import com.example.motocare.entities.Reminder;
import com.example.motocare.entities.ServiceRecord;
import com.example.motocare.entities.Vehicle;
import com.google.android.material.switchmaterial.SwitchMaterial;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.channels.FileChannel;

public class SettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        SwitchMaterial switchDarkTheme = findViewById(R.id.switchDarkTheme);
        SwitchMaterial switchNotifications = findViewById(R.id.switchNotifications);
        Button btnBackup = findViewById(R.id.btnBackup);
        Button btnRestore = findViewById(R.id.btnRestore);
        Button btnLoadDemoData = findViewById(R.id.btnLoadDemoData);

        switchDarkTheme.setChecked(AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES);

        switchDarkTheme.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });

        switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) ->
            Toast.makeText(this, isChecked ? "Notifications Enabled" : "Notifications Disabled", Toast.LENGTH_SHORT).show()
        );

        btnBackup.setOnClickListener(v -> backupDatabase());
        btnRestore.setOnClickListener(v -> restoreDatabase());
        btnLoadDemoData.setOnClickListener(v -> loadDemoData());
    }

    private void backupDatabase() {
        try {
            File dbFile = getDatabasePath("motocare_database");
            File backupFile = new File(getExternalFilesDir(null), "motocare_database_backup.db");

            if (!dbFile.exists()) {
                Toast.makeText(this, "No database found to backup", Toast.LENGTH_SHORT).show();
                return;
            }

            try (FileInputStream fis = new FileInputStream(dbFile);
                 FileOutputStream fos = new FileOutputStream(backupFile);
                 FileChannel src = fis.getChannel();
                 FileChannel dst = fos.getChannel()) {
                dst.transferFrom(src, 0, src.size());
            }

            Toast.makeText(this, "Database backed up successfully", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Backup failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void restoreDatabase() {
        try {
            File dbFile = getDatabasePath("motocare_database");
            File backupFile = new File(getExternalFilesDir(null), "motocare_database_backup.db");

            if (!backupFile.exists()) {
                Toast.makeText(this, "No backup file found to restore", Toast.LENGTH_SHORT).show();
                return;
            }

            try (FileInputStream fis = new FileInputStream(backupFile);
                 FileOutputStream fos = new FileOutputStream(dbFile);
                 FileChannel src = fis.getChannel();
                 FileChannel dst = fos.getChannel()) {
                dst.transferFrom(src, 0, src.size());
            }

            Toast.makeText(this, "Database restored successfully! Restart app to view restored data.", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Restore failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void loadDemoData() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            AppDatabase db = AppDatabase.getDatabase(getApplicationContext());

            // Insert Sample Vehicle: Honda Shine
            Vehicle bike = new Vehicle();
            bike.setName("Honda Shine");
            bike.setCompany("Honda");
            bike.setModel("Shine 125");
            bike.setRegistrationNumber("MH 12 AB 1234");
            bike.setVehicleType("Bike");
            bike.setFuelType("Petrol");
            bike.setPurchaseDate("15/01/2022");
            bike.setCurrentOdometer(12500);
            long bikeId = db.vehicleDao().insert(bike);

            // Fuel Records for Bike
            FuelRecord fr1 = new FuelRecord();
            fr1.setVehicleId((int) bikeId);
            fr1.setDate("01/10/2023");
            fr1.setOdometerReading(12000);
            fr1.setFuelQuantity(10.0);
            fr1.setPricePerLitre(102.50);
            fr1.setTotalAmount(1025.0);
            fr1.setStationName("Indian Oil");
            fr1.setFullTank(true);
            db.fuelRecordDao().insert(fr1);

            FuelRecord fr2 = new FuelRecord();
            fr2.setVehicleId((int) bikeId);
            fr2.setDate("20/10/2023");
            fr2.setOdometerReading(12450);
            fr2.setFuelQuantity(10.0);
            fr2.setPricePerLitre(103.00);
            fr2.setTotalAmount(1030.0);
            fr2.setStationName("Bharat Petroleum");
            fr2.setFullTank(true);
            db.fuelRecordDao().insert(fr2);

            // Service Record for Bike
            ServiceRecord sr1 = new ServiceRecord();
            sr1.setVehicleId((int) bikeId);
            sr1.setServiceDate("05/09/2023");
            sr1.setOdometerReading(11500);
            sr1.setServiceType("Regular Maintenance");
            sr1.setGarageName("Authorized Honda Care");
            sr1.setServiceCost(850.0);
            sr1.setDescription("Engine oil change & brake tuning");
            sr1.setNextServiceDate("05/12/2023");
            sr1.setNextServiceOdometer(14500);
            db.serviceRecordDao().insert(sr1);

            // Document for Bike (Insurance)
            Document doc1 = new Document();
            doc1.setVehicleId((int) bikeId);
            doc1.setDocumentType("Insurance");
            doc1.setDocumentNumber("INS-99887766");
            doc1.setIssueDate("10/10/2022");
            doc1.setExpiryDate("10/10/2024");
            doc1.setNotes("Comprehensive Policy");
            db.documentDao().insert(doc1);

            // Reminder for Bike
            Reminder rem1 = new Reminder();
            rem1.setVehicleId((int) bikeId);
            rem1.setTitle("General Servicing Due");
            rem1.setDescription("Take Shine for regular service at Honda Center");
            rem1.setReminderDate("05/12/2023");
            rem1.setReminderType("Service");
            rem1.setCompleted(false);
            db.reminderDao().insert(rem1);

            runOnUiThread(() -> Toast.makeText(this, "Sample Demo Data Loaded Successfully!", Toast.LENGTH_LONG).show());
        });
    }
}
