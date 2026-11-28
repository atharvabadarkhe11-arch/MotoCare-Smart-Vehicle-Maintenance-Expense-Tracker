package com.example.motocare;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.motocare.entities.Reminder;
import com.example.motocare.entities.Vehicle;
import com.example.motocare.repositories.ReminderRepository;
import com.example.motocare.repositories.VehicleRepository;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AddReminderActivity extends AppCompatActivity {

    private ReminderRepository reminderRepository;
    private VehicleRepository vehicleRepository;

    private AutoCompleteTextView actvReminderType, actvVehicle;
    private TextInputEditText etTitle, etReminderDate, etDescription;
    private Button btnSaveReminder;

    private List<Vehicle> vehicleList = new ArrayList<>();
    private int selectedVehicleId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_reminder);

        reminderRepository = new ReminderRepository(getApplication());
        vehicleRepository = new VehicleRepository(getApplication());

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        actvReminderType = findViewById(R.id.actvReminderType);
        actvVehicle = findViewById(R.id.actvVehicle);
        etTitle = findViewById(R.id.etTitle);
        etReminderDate = findViewById(R.id.etReminderDate);
        etDescription = findViewById(R.id.etDescription);
        btnSaveReminder = findViewById(R.id.btnSaveReminder);

        setupDropdowns();
        setupDatePicker();

        btnSaveReminder.setOnClickListener(v -> saveReminder());
    }

    private void setupDropdowns() {
        String[] types = new String[]{"Service", "Insurance", "PUC", "Other"};
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(
                this,
                R.layout.spinner_dropdown_item,
                types
        );
        actvReminderType.setAdapter(typeAdapter);

        vehicleRepository.getAllVehicles().observe(this, vehicles -> {
            if (vehicles != null) {
                vehicleList = vehicles;
                List<String> vehicleNames = new ArrayList<>();
                for (Vehicle v : vehicles) {
                    vehicleNames.add(v.getName() + " (" + v.getRegistrationNumber() + ")");
                }
                ArrayAdapter<String> vehicleAdapter = new ArrayAdapter<>(
                        this,
                        R.layout.spinner_dropdown_item,
                        vehicleNames
                );
                actvVehicle.setAdapter(vehicleAdapter);
            }
        });

        actvVehicle.setOnItemClickListener((parent, view, position, id) -> {
            if (vehicleList != null && position < vehicleList.size()) {
                selectedVehicleId = vehicleList.get(position).getId();
            }
        });
    }

    private void setupDatePicker() {
        Calendar calendar = Calendar.getInstance();

        etReminderDate.setOnClickListener(v -> {
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    this,
                    R.style.CustomDatePickerDialogTheme,
                    (view, year1, month1, dayOfMonth) -> {
                        String selectedDate = String.format(Locale.getDefault(), "%02d/%02d/%d", dayOfMonth, month1 + 1, year1);
                        etReminderDate.setText(selectedDate);
                    },
                    year, month, day
            );
            datePickerDialog.show();
        });
    }

    private void saveReminder() {
        String type = actvReminderType.getText().toString().trim();
        String title = etTitle.getText().toString().trim();
        String date = etReminderDate.getText().toString().trim();
        String desc = etDescription.getText().toString().trim();

        if (TextUtils.isEmpty(type) || TextUtils.isEmpty(title) || TextUtils.isEmpty(date) || selectedVehicleId == -1) {
            Toast.makeText(this, "Please select vehicle and fill required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        Reminder reminder = new Reminder();
        reminder.setVehicleId(selectedVehicleId);
        reminder.setReminderType(type);
        reminder.setTitle(title);
        reminder.setReminderDate(date);
        reminder.setDescription(desc);
        reminder.setCompleted(false);

        reminderRepository.insert(reminder);

        com.example.motocare.notifications.NotificationHelper.scheduleReminder(
            this, 
            (int) System.currentTimeMillis(), // use unique ID in real app
            title, 
            desc, 
            date
        );

        Toast.makeText(this, "Reminder saved successfully", Toast.LENGTH_SHORT).show();

        finish();
    }
}
