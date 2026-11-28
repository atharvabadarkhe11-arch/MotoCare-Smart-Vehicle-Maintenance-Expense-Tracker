package com.example.motocare;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.motocare.entities.VehicleComponent;
import com.example.motocare.repositories.VehicleComponentRepository;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ComponentManagerActivity extends AppCompatActivity {

    private int vehicleId;
    private VehicleComponentRepository repository;

    private TextInputEditText etTyreBrand, etTyrePressure, etBatteryBrand, etBatteryWarranty;
    private AutoCompleteTextView actvTyreCondition;
    private Button btnSaveComponents;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_component_manager);

        vehicleId = getIntent().getIntExtra("VEHICLE_ID", -1);
        if (vehicleId == -1) {
            Toast.makeText(this, "Error loading vehicle components", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        repository = new VehicleComponentRepository(getApplication());

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        etTyreBrand = findViewById(R.id.etTyreBrand);
        etTyrePressure = findViewById(R.id.etTyrePressure);
        etBatteryBrand = findViewById(R.id.etBatteryBrand);
        etBatteryWarranty = findViewById(R.id.etBatteryWarranty);
        actvTyreCondition = findViewById(R.id.actvTyreCondition);
        btnSaveComponents = findViewById(R.id.btnSaveComponents);

        setupConditionDropdown();
        setupDatePicker();
        loadExistingComponents();

        btnSaveComponents.setOnClickListener(v -> saveComponents());
    }

    private void setupConditionDropdown() {
        String[] conditions = new String[]{"Excellent", "Good", "Fair", "Poor", "Needs Replacement"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                R.layout.spinner_dropdown_item,
                conditions
        );
        actvTyreCondition.setAdapter(adapter);
    }

    private void setupDatePicker() {
        Calendar calendar = Calendar.getInstance();
        etBatteryWarranty.setOnClickListener(v -> {
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    this,
                    R.style.CustomDatePickerDialogTheme,
                    (view, year1, month1, dayOfMonth) -> {
                        String selectedDate = String.format(Locale.getDefault(), "%02d/%02d/%d", dayOfMonth, month1 + 1, year1);
                        etBatteryWarranty.setText(selectedDate);
                    },
                    year, month, day
            );
            datePickerDialog.show();
        });
    }

    private void loadExistingComponents() {
        repository.getComponentsForVehicle(vehicleId).observe(this, components -> {
            if (components != null) {
                for (VehicleComponent comp : components) {
                    if ("TYRE".equalsIgnoreCase(comp.getComponentType())) {
                        etTyreBrand.setText(comp.getBrand());
                        etTyrePressure.setText(String.valueOf(comp.getPressurePsi()));
                        actvTyreCondition.setText(comp.getCondition(), false);
                    } else if ("BATTERY".equalsIgnoreCase(comp.getComponentType())) {
                        etBatteryBrand.setText(comp.getBrand());
                        etBatteryWarranty.setText(comp.getWarrantyExpiryDate());
                    }
                }
            }
        });
    }

    private void saveComponents() {
        String tyreBrand = etTyreBrand.getText().toString().trim();
        String tyrePressStr = etTyrePressure.getText().toString().trim();
        String tyreCondition = actvTyreCondition.getText().toString().trim();

        String batteryBrand = etBatteryBrand.getText().toString().trim();
        String batteryWarranty = etBatteryWarranty.getText().toString().trim();

        double pressure = 0.0;
        try {
            if (!tyrePressStr.isEmpty()) pressure = Double.parseDouble(tyrePressStr);
        } catch (Exception ignored) {}

        // Save Tyre Component
        VehicleComponent tyre = new VehicleComponent();
        tyre.setVehicleId(vehicleId);
        tyre.setComponentType("TYRE");
        tyre.setBrand(tyreBrand);
        tyre.setPressurePsi(pressure);
        tyre.setCondition(tyreCondition.isEmpty() ? "Good" : tyreCondition);
        repository.insert(tyre);

        // Save Battery Component
        VehicleComponent battery = new VehicleComponent();
        battery.setVehicleId(vehicleId);
        battery.setComponentType("BATTERY");
        battery.setBrand(batteryBrand);
        battery.setWarrantyExpiryDate(batteryWarranty);
        battery.setCondition("Good");
        repository.insert(battery);

        Toast.makeText(this, "Component Details Saved", Toast.LENGTH_SHORT).show();
        finish();
    }
}
