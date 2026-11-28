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

import com.example.motocare.database.AppDatabase;
import com.example.motocare.entities.ServiceRecord;
import com.example.motocare.entities.Vehicle;
import com.example.motocare.repositories.ServiceRecordRepository;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Calendar;
import java.util.Locale;

public class AddServiceActivity extends AppCompatActivity {

    private int vehicleId;
    private int currentOdo;

    private TextInputEditText etServiceDate, etServiceOdometer, etServiceCost, etGarageName,
            etDescription, etNextServiceDate, etNextServiceOdometer;
    private AutoCompleteTextView actvServiceType;
    private Button btnSaveService;

    private ServiceRecordRepository serviceRecordRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_service);

        vehicleId = getIntent().getIntExtra("VEHICLE_ID", -1);
        currentOdo = getIntent().getIntExtra("CURRENT_ODO", 0);

        if (vehicleId == -1) {
            Toast.makeText(this, "Error adding service record", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        serviceRecordRepository = new ServiceRecordRepository(getApplication());

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        etServiceDate = findViewById(R.id.etServiceDate);
        etServiceOdometer = findViewById(R.id.etServiceOdometer);
        etServiceCost = findViewById(R.id.etServiceCost);
        etGarageName = findViewById(R.id.etGarageName);
        etDescription = findViewById(R.id.etDescription);
        etNextServiceDate = findViewById(R.id.etNextServiceDate);
        etNextServiceOdometer = findViewById(R.id.etNextServiceOdometer);
        actvServiceType = findViewById(R.id.actvServiceType);
        btnSaveService = findViewById(R.id.btnSaveService);

        setupServiceTypeDropdown();
        setupDatePickers();

        if (currentOdo > 0) {
            etServiceOdometer.setText(String.valueOf(currentOdo));
        }

        btnSaveService.setOnClickListener(v -> saveServiceRecord());
    }

    private void setupServiceTypeDropdown() {
        String[] serviceTypes = new String[]{"Regular Maintenance", "Repair", "Oil Change", "Tyre Replacement", "Battery Replacement", "Washing & Cleaning", "Other"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                R.layout.spinner_dropdown_item,
                serviceTypes
        );
        actvServiceType.setAdapter(adapter);
    }

    private void setupDatePickers() {
        Calendar calendar = Calendar.getInstance();
        String date = String.format(Locale.getDefault(), "%02d/%02d/%d",
                calendar.get(Calendar.DAY_OF_MONTH),
                calendar.get(Calendar.MONTH) + 1,
                calendar.get(Calendar.YEAR));
        etServiceDate.setText(date);

        etServiceDate.setOnClickListener(v -> showDatePicker(etServiceDate, calendar));
        etNextServiceDate.setOnClickListener(v -> showDatePicker(etNextServiceDate, calendar));
    }

    private void showDatePicker(TextInputEditText editText, Calendar calendar) {
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                R.style.CustomDatePickerDialogTheme,
                (view, year1, month1, dayOfMonth) -> {
                    String selectedDate = String.format(Locale.getDefault(), "%02d/%02d/%d", dayOfMonth, month1 + 1, year1);
                    editText.setText(selectedDate);
                },
                year, month, day
        );
        datePickerDialog.show();
    }

    private void saveServiceRecord() {
        String date = etServiceDate.getText().toString().trim();
        String odoStr = etServiceOdometer.getText().toString().trim();
        String type = actvServiceType.getText().toString().trim();
        String costStr = etServiceCost.getText().toString().trim();
        String garage = etGarageName.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String nextDate = etNextServiceDate.getText().toString().trim();
        String nextOdoStr = etNextServiceOdometer.getText().toString().trim();

        if (TextUtils.isEmpty(date) || TextUtils.isEmpty(odoStr) || TextUtils.isEmpty(type) || TextUtils.isEmpty(costStr)) {
            Toast.makeText(this, "Please fill required fields (Date, Odometer, Type, Cost)", Toast.LENGTH_SHORT).show();
            return;
        }

        int odometer, nextOdometer = 0;
        double cost;

        try {
            odometer = Integer.parseInt(odoStr);
            cost = Double.parseDouble(costStr);
            if (!TextUtils.isEmpty(nextOdoStr)) {
                nextOdometer = Integer.parseInt(nextOdoStr);
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid number format", Toast.LENGTH_SHORT).show();
            return;
        }

        if (odometer < currentOdo) {
            Toast.makeText(this, "Odometer cannot be less than previous record (" + currentOdo + ")", Toast.LENGTH_LONG).show();
            return;
        }

        ServiceRecord record = new ServiceRecord();
        record.setVehicleId(vehicleId);
        record.setServiceDate(date);
        record.setOdometerReading(odometer);
        record.setServiceType(type);
        record.setServiceCost(cost);
        record.setGarageName(garage);
        record.setDescription(description);
        record.setNextServiceDate(nextDate);
        record.setNextServiceOdometer(nextOdometer);

        serviceRecordRepository.insert(record);

        // Update vehicle's current odometer
        AppDatabase.databaseWriteExecutor.execute(() -> {
            AppDatabase db = AppDatabase.getDatabase(getApplicationContext());
            Vehicle vehicle = db.vehicleDao().getVehicleById(vehicleId);
            if (vehicle != null && odometer > vehicle.getCurrentOdometer()) {
                vehicle.setCurrentOdometer(odometer);
                db.vehicleDao().update(vehicle);
            }
        });

        Toast.makeText(this, "Service Record Saved", Toast.LENGTH_SHORT).show();
        finish();
    }
}
