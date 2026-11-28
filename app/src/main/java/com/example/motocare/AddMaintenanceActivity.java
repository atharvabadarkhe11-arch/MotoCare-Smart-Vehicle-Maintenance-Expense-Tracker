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

import com.example.motocare.entities.MaintenanceSchedule;
import com.example.motocare.notifications.NotificationHelper;
import com.example.motocare.repositories.MaintenanceScheduleRepository;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Calendar;
import java.util.Locale;

public class AddMaintenanceActivity extends AppCompatActivity {

    private int vehicleId;
    private MaintenanceScheduleRepository repository;

    private AutoCompleteTextView actvTaskName;
    private TextInputEditText etDueOdometer, etDueDate;
    private Button btnSaveMaintenance;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_maintenance);

        vehicleId = getIntent().getIntExtra("VEHICLE_ID", -1);
        if (vehicleId == -1) {
            Toast.makeText(this, "Error loading vehicle", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        repository = new MaintenanceScheduleRepository(getApplication());

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        actvTaskName = findViewById(R.id.actvTaskName);
        etDueOdometer = findViewById(R.id.etDueOdometer);
        etDueDate = findViewById(R.id.etDueDate);
        btnSaveMaintenance = findViewById(R.id.btnSaveMaintenance);

        setupTaskDropdown();
        setupDatePicker();

        btnSaveMaintenance.setOnClickListener(v -> saveMaintenance());
    }

    private void setupTaskDropdown() {
        String[] tasks = new String[]{"Engine Oil Replacement", "Air Filter Replacement", "Brake Pad Replacement", "Tyre Replacement", "Battery Replacement", "General Servicing", "Chain Lubrication"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                R.layout.spinner_dropdown_item,
                tasks
        );
        actvTaskName.setAdapter(adapter);
    }

    private void setupDatePicker() {
        Calendar calendar = Calendar.getInstance();

        etDueDate.setOnClickListener(v -> {
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    this,
                    R.style.CustomDatePickerDialogTheme,
                    (view, year1, month1, dayOfMonth) -> {
                        String selectedDate = String.format(Locale.getDefault(), "%02d/%02d/%d", dayOfMonth, month1 + 1, year1);
                        etDueDate.setText(selectedDate);
                    },
                    year, month, day
            );
            datePickerDialog.show();
        });
    }

    private void saveMaintenance() {
        String taskName = actvTaskName.getText().toString().trim();
        String dueOdoStr = etDueOdometer.getText().toString().trim();
        String dueDate = etDueDate.getText().toString().trim();

        if (TextUtils.isEmpty(taskName)) {
            Toast.makeText(this, "Please select a task name", Toast.LENGTH_SHORT).show();
            return;
        }

        int dueOdometer = 0;
        if (!TextUtils.isEmpty(dueOdoStr)) {
            try {
                dueOdometer = Integer.parseInt(dueOdoStr);
            } catch (NumberFormatException ignored) {}
        }

        MaintenanceSchedule schedule = new MaintenanceSchedule();
        schedule.setVehicleId(vehicleId);
        schedule.setTaskName(taskName);
        schedule.setDueOdometer(dueOdometer);
        schedule.setDueDate(dueDate);
        schedule.setCompleted(false);

        repository.insert(schedule);

        if (!TextUtils.isEmpty(dueDate)) {
            NotificationHelper.scheduleReminder(
                    this,
                    (int) System.currentTimeMillis(),
                    "Maintenance Due: " + taskName,
                    "Your scheduled " + taskName + " is due on " + dueDate + ".",
                    dueDate
            );
        }

        Toast.makeText(this, "Maintenance Task Scheduled", Toast.LENGTH_SHORT).show();
        finish();
    }
}
