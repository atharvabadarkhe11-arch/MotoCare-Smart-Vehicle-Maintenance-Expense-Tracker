package com.example.motocare;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.motocare.entities.FuelRecord;
import com.example.motocare.entities.Vehicle;
import com.example.motocare.repositories.FuelRecordRepository;
import com.example.motocare.repositories.VehicleRepository;
import com.example.motocare.database.AppDatabase;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Calendar;
import java.util.Locale;

public class AddFuelActivity extends AppCompatActivity {

    private int vehicleId;
    private int currentOdo;

    private TextInputEditText etFuelDate, etFuelOdometer, etFuelTotalAmount, etFuelQuantity, etFuelPricePerLitre, etFuelStation;
    private CheckBox cbFullTank;
    private Button btnSaveFuel;
    private android.widget.TextView tvCalculatedMileage;

    private FuelRecordRepository fuelRecordRepository;

    private boolean isUpdatingFields = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_fuel);

        vehicleId = getIntent().getIntExtra("VEHICLE_ID", -1);
        currentOdo = getIntent().getIntExtra("CURRENT_ODO", 0);

        if (vehicleId == -1) {
            Toast.makeText(this, "Error adding fuel record", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        fuelRecordRepository = new FuelRecordRepository(getApplication());

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        etFuelDate = findViewById(R.id.etFuelDate);
        etFuelOdometer = findViewById(R.id.etFuelOdometer);
        etFuelTotalAmount = findViewById(R.id.etFuelTotalAmount);
        etFuelQuantity = findViewById(R.id.etFuelQuantity);
        etFuelPricePerLitre = findViewById(R.id.etFuelPricePerLitre);
        etFuelStation = findViewById(R.id.etFuelStation);
        cbFullTank = findViewById(R.id.cbFullTank);
        btnSaveFuel = findViewById(R.id.btnSaveFuel);
        tvCalculatedMileage = findViewById(R.id.tvCalculatedMileage);

        setupDatePicker();
        setupAutoCalculation();

        // Prefill current odometer
        if (currentOdo > 0) {
            etFuelOdometer.setText(currentOdo + "");
        }

        btnSaveFuel.setOnClickListener(v -> saveFuelRecord());
    }

    private void setupDatePicker() {
        // Set today's date by default
        Calendar calendar = Calendar.getInstance();
        String date = String.format(Locale.getDefault(), "%02d/%02d/%d",
                calendar.get(Calendar.DAY_OF_MONTH),
                calendar.get(Calendar.MONTH) + 1,
                calendar.get(Calendar.YEAR));
        etFuelDate.setText(date);

        etFuelDate.setOnClickListener(v -> {
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    AddFuelActivity.this,
                    R.style.CustomDatePickerDialogTheme,
                    (view, year1, month1, dayOfMonth) -> {
                        String selectedDate = String.format(Locale.getDefault(), "%02d/%02d/%d", dayOfMonth, month1 + 1, year1);
                        etFuelDate.setText(selectedDate);
                    },
                    year, month, day
            );
            datePickerDialog.show();
        });
    }

    private void setupAutoCalculation() {
        TextWatcher calcWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (isUpdatingFields) return;

                String qtyStr = etFuelQuantity.getText().toString();
                String priceStr = etFuelPricePerLitre.getText().toString();
                String odoStr = etFuelOdometer.getText().toString();

                if (!TextUtils.isEmpty(qtyStr) && !TextUtils.isEmpty(priceStr)) {
                    isUpdatingFields = true;
                    try {
                        double qty = Double.parseDouble(qtyStr);
                        double price = Double.parseDouble(priceStr);
                        double total = qty * price;
                        etFuelTotalAmount.setText(String.format(Locale.getDefault(), "%.2f", total));
                    } catch (NumberFormatException ignored) {}
                    isUpdatingFields = false;
                }

                if (!TextUtils.isEmpty(qtyStr) && !TextUtils.isEmpty(odoStr) && currentOdo > 0 && tvCalculatedMileage != null) {
                    try {
                        int odo = Integer.parseInt(odoStr);
                        double qty = Double.parseDouble(qtyStr);
                        if (odo > currentOdo && qty > 0) {
                            double mileage = (odo - currentOdo) / qty;
                            tvCalculatedMileage.setVisibility(android.view.View.VISIBLE);
                            tvCalculatedMileage.setText(String.format(Locale.getDefault(), "✔ Estimated Mileage: %.1f km/l", mileage));
                        }
                    } catch (NumberFormatException ignored) {}
                }
            }
        };

        etFuelQuantity.addTextChangedListener(calcWatcher);
        etFuelPricePerLitre.addTextChangedListener(calcWatcher);
        etFuelOdometer.addTextChangedListener(calcWatcher);
    }

    private void saveFuelRecord() {
        String date = etFuelDate.getText().toString().trim();
        String odoStr = etFuelOdometer.getText().toString().trim();
        String amountStr = etFuelTotalAmount.getText().toString().trim();
        String qtyStr = etFuelQuantity.getText().toString().trim();
        String priceStr = etFuelPricePerLitre.getText().toString().trim();
        String station = etFuelStation.getText().toString().trim();
        boolean isFullTank = cbFullTank.isChecked();

        if (TextUtils.isEmpty(date) || TextUtils.isEmpty(odoStr) ||
            TextUtils.isEmpty(amountStr) || TextUtils.isEmpty(qtyStr)) {
            Toast.makeText(this, "Please fill required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        int odometer;
        double amount, quantity, price;

        try {
            odometer = Integer.parseInt(odoStr);
            amount = Double.parseDouble(amountStr);
            quantity = Double.parseDouble(qtyStr);
            if (!TextUtils.isEmpty(priceStr)) {
                price = Double.parseDouble(priceStr);
            } else {
                price = amount / quantity;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid number format", Toast.LENGTH_SHORT).show();
            return;
        }

        if (odometer < currentOdo) {
            Toast.makeText(this, "Odometer cannot be less than previous record (" + currentOdo + ")", Toast.LENGTH_LONG).show();
            return;
        }

        FuelRecord record = new FuelRecord();
        record.setVehicleId(vehicleId);
        record.setDate(date);
        record.setOdometerReading(odometer);
        record.setTotalAmount(amount);
        record.setFuelQuantity(quantity);
        record.setPricePerLitre(price);
        record.setStationName(station);
        record.setFullTank(isFullTank);

        fuelRecordRepository.insert(record);

        // Update vehicle's current odometer
        AppDatabase.databaseWriteExecutor.execute(() -> {
            AppDatabase db = AppDatabase.getDatabase(getApplicationContext());
            Vehicle vehicle = db.vehicleDao().getVehicleById(vehicleId);
            if (vehicle != null && odometer > vehicle.getCurrentOdometer()) {
                vehicle.setCurrentOdometer(odometer);
                db.vehicleDao().update(vehicle);
            }
        });

        Toast.makeText(this, "Fuel Record Saved", Toast.LENGTH_SHORT).show();
        finish();
    }
}
