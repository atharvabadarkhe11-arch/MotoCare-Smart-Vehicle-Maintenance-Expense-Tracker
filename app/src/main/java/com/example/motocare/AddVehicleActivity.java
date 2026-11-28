package com.example.motocare;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.RadioButton;

import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.motocare.database.AppDatabase;
import com.example.motocare.entities.Vehicle;
import com.example.motocare.repositories.VehicleRepository;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Calendar;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddVehicleActivity extends AppCompatActivity {

    private TextInputEditText etVehicleName, etCompany, etModel, etRegNumber, etPurchaseDate, etOdometer;
    private RadioButton rbBike, rbCar;
    private AutoCompleteTextView actvFuelType;
    private VehicleRepository vehicleRepository;

    private boolean isEditMode = false;
    private int vehicleId = -1;
    private Vehicle existingVehicle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_vehicle);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        vehicleRepository = new VehicleRepository(getApplication());

        etVehicleName = findViewById(R.id.etVehicleName);
        etCompany = findViewById(R.id.etCompany);
        etModel = findViewById(R.id.etModel);
        etRegNumber = findViewById(R.id.etRegNumber);
        etPurchaseDate = findViewById(R.id.etPurchaseDate);
        etOdometer = findViewById(R.id.etOdometer);
        rbBike = findViewById(R.id.rbBike);
        rbCar = findViewById(R.id.rbCar);
        actvFuelType = findViewById(R.id.actvFuelType);
        Button btnSaveVehicle = findViewById(R.id.btnSaveVehicle);

        setupFuelTypeDropdown();
        setupDatePicker();

        if (getIntent().hasExtra("VEHICLE_ID")) {
            vehicleId = getIntent().getIntExtra("VEHICLE_ID", -1);
            if (vehicleId != -1) {
                isEditMode = true;
                if (getSupportActionBar() != null) {
                    getSupportActionBar().setTitle("Edit Vehicle");
                }
                btnSaveVehicle.setText("Update Vehicle");
                loadExistingVehicleData();
            }
        }

        btnSaveVehicle.setOnClickListener(v -> saveVehicle());
    }

    private void loadExistingVehicleData() {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            AppDatabase db = AppDatabase.getDatabase(getApplicationContext());
            existingVehicle = db.vehicleDao().getVehicleById(vehicleId);
            runOnUiThread(() -> {
                if (existingVehicle != null) {
                    etVehicleName.setText(existingVehicle.getName());
                    etCompany.setText(existingVehicle.getCompany());
                    etModel.setText(existingVehicle.getModel());
                    etRegNumber.setText(existingVehicle.getRegistrationNumber());
                    etPurchaseDate.setText(existingVehicle.getPurchaseDate());
                    etOdometer.setText(String.valueOf(existingVehicle.getCurrentOdometer()));
                    actvFuelType.setText(existingVehicle.getFuelType(), false);

                    if ("Car".equalsIgnoreCase(existingVehicle.getVehicleType())) {
                        rbCar.setChecked(true);
                    } else {
                        rbBike.setChecked(true);
                    }
                }
            });
        });
    }

    private void setupFuelTypeDropdown() {
        String[] fuelTypes = new String[]{"Petrol", "Diesel", "CNG", "Electric"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                R.layout.spinner_dropdown_item,
                fuelTypes
        );
        actvFuelType.setAdapter(adapter);
    }

    private void setupDatePicker() {
        etPurchaseDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    AddVehicleActivity.this,
                    R.style.CustomDatePickerDialogTheme,
                    (view, year1, month1, dayOfMonth) -> {
                        String date = String.format(Locale.getDefault(), "%02d/%02d/%d", dayOfMonth, month1 + 1, year1);
                        etPurchaseDate.setText(date);
                    },
                    year, month, day
            );
            datePickerDialog.show();
        });
    }

    private void saveVehicle() {
        String name = etVehicleName.getText().toString().trim();
        String company = etCompany.getText().toString().trim();
        String model = etModel.getText().toString().trim();
        String regNumber = etRegNumber.getText().toString().trim();
        String purchaseDate = etPurchaseDate.getText().toString().trim();
        String odometerStr = etOdometer.getText().toString().trim();
        String fuelType = actvFuelType.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(company) || TextUtils.isEmpty(model) ||
                TextUtils.isEmpty(regNumber) || TextUtils.isEmpty(odometerStr) || TextUtils.isEmpty(fuelType)) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        int odometer;
        try {
            odometer = Integer.parseInt(odometerStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid odometer reading", Toast.LENGTH_SHORT).show();
            return;
        }

        String vehicleType = rbBike.isChecked() ? "Bike" : "Car";

        if (isEditMode && existingVehicle != null) {
            existingVehicle.setName(name);
            existingVehicle.setCompany(company);
            existingVehicle.setModel(model);
            existingVehicle.setRegistrationNumber(regNumber);
            existingVehicle.setVehicleType(vehicleType);
            existingVehicle.setFuelType(fuelType);
            existingVehicle.setPurchaseDate(purchaseDate);
            existingVehicle.setCurrentOdometer(odometer);

            vehicleRepository.update(existingVehicle);
            Toast.makeText(this, "Vehicle Updated Successfully", Toast.LENGTH_SHORT).show();
        } else {
            Vehicle vehicle = new Vehicle();
            vehicle.setName(name);
            vehicle.setCompany(company);
            vehicle.setModel(model);
            vehicle.setRegistrationNumber(regNumber);
            vehicle.setVehicleType(vehicleType);
            vehicle.setFuelType(fuelType);
            vehicle.setPurchaseDate(purchaseDate);
            vehicle.setCurrentOdometer(odometer);

            vehicleRepository.insert(vehicle);
            Toast.makeText(this, "Vehicle Added Successfully", Toast.LENGTH_SHORT).show();
        }

        finish();
    }
}
