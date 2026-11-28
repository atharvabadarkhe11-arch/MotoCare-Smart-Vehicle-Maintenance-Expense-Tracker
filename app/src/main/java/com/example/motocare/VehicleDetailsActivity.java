package com.example.motocare;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.motocare.adapters.FuelRecordAdapter;
import com.example.motocare.database.AppDatabase;
import com.example.motocare.entities.Vehicle;
import com.example.motocare.repositories.FuelRecordRepository;
import com.example.motocare.repositories.VehicleRepository;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class VehicleDetailsActivity extends AppCompatActivity {

    private int vehicleId;
    private VehicleRepository vehicleRepository;
    private FuelRecordRepository fuelRecordRepository;

    private TextView tvDetailName, tvDetailReg, tvDetailFuelType, tvDetailOdo;
    private Button btnFuelHistory, btnServiceHistory, btnMaintenanceSchedule, btnDocuments, btnComponents, btnVehicleHealth, btnExpenses, btnShareReport, btnEditVehicle, btnDeleteVehicle;
    private RecyclerView rvRecentFuel;
    private FuelRecordAdapter fuelRecordAdapter;

    private Vehicle currentVehicle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vehicle_details);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        vehicleId = getIntent().getIntExtra("VEHICLE_ID", -1);
        if (vehicleId == -1) {
            Toast.makeText(this, "Error loading vehicle", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        vehicleRepository = new VehicleRepository(getApplication());
        fuelRecordRepository = new FuelRecordRepository(getApplication());

        tvDetailName = findViewById(R.id.tvDetailName);
        tvDetailReg = findViewById(R.id.tvDetailReg);
        tvDetailFuelType = findViewById(R.id.tvDetailFuelType);
        tvDetailOdo = findViewById(R.id.tvDetailOdo);

        btnFuelHistory = findViewById(R.id.btnFuelHistory);
        btnServiceHistory = findViewById(R.id.btnServiceHistory);
        btnMaintenanceSchedule = findViewById(R.id.btnMaintenanceSchedule);
        btnDocuments = findViewById(R.id.btnDocuments);
        btnComponents = findViewById(R.id.btnComponents);
        btnVehicleHealth = findViewById(R.id.btnVehicleHealth);
        btnExpenses = findViewById(R.id.btnExpenses);
        btnShareReport = findViewById(R.id.btnShareReport);
        btnEditVehicle = findViewById(R.id.btnEditVehicle);
        btnDeleteVehicle = findViewById(R.id.btnDeleteVehicle);

        rvRecentFuel = findViewById(R.id.rvRecentFuel);
        rvRecentFuel.setLayoutManager(new LinearLayoutManager(this));
        fuelRecordAdapter = new FuelRecordAdapter();
        rvRecentFuel.setAdapter(fuelRecordAdapter);

        loadVehicleDetails();
        loadRecentFuelRecords();
        setupButtons();
    }

    private void loadVehicleDetails() {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            AppDatabase db = AppDatabase.getDatabase(getApplicationContext());
            currentVehicle = db.vehicleDao().getVehicleById(vehicleId);

            runOnUiThread(() -> {
                if (currentVehicle != null) {
                    tvDetailName.setText(currentVehicle.getName() + " (" + currentVehicle.getModel() + ")");
                    tvDetailReg.setText(currentVehicle.getRegistrationNumber());
                    tvDetailFuelType.setText(currentVehicle.getFuelType());
                    tvDetailOdo.setText(currentVehicle.getCurrentOdometer() + " km");
                }
            });
        });
    }

    private void loadRecentFuelRecords() {
        fuelRecordRepository.getFuelRecordsForVehicle(vehicleId).observe(this, records -> {
            if (records != null) {
                fuelRecordAdapter.setFuelRecords(records);
            }
        });
    }

    private void setupButtons() {
        btnDeleteVehicle.setOnClickListener(v -> {
            if (currentVehicle != null) {
                vehicleRepository.delete(currentVehicle);
                Toast.makeText(this, "Vehicle deleted", Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        btnFuelHistory.setOnClickListener(v -> {
            Intent intent = new Intent(this, FuelHistoryActivity.class);
            intent.putExtra("VEHICLE_ID", vehicleId);
            startActivity(intent);
        });

        btnServiceHistory.setOnClickListener(v -> {
            Intent intent = new Intent(this, ServiceHistoryActivity.class);
            intent.putExtra("VEHICLE_ID", vehicleId);
            startActivity(intent);
        });

        if (btnMaintenanceSchedule != null) {
            btnMaintenanceSchedule.setOnClickListener(v -> {
                Intent intent = new Intent(this, MaintenanceScheduleActivity.class);
                intent.putExtra("VEHICLE_ID", vehicleId);
                startActivity(intent);
            });
        }

        btnDocuments.setOnClickListener(v -> {
            Intent intent = new Intent(this, DocumentListActivity.class);
            intent.putExtra("VEHICLE_ID", vehicleId);
            startActivity(intent);
        });

        btnComponents.setOnClickListener(v -> {
            Intent intent = new Intent(this, ComponentManagerActivity.class);
            intent.putExtra("VEHICLE_ID", vehicleId);
            startActivity(intent);
        });

        btnVehicleHealth.setOnClickListener(v -> {
            Intent intent = new Intent(this, VehicleHealthActivity.class);
            intent.putExtra("VEHICLE_ID", vehicleId);
            startActivity(intent);
        });

        if (btnExpenses != null) {
            btnExpenses.setOnClickListener(v -> {
                Intent intent = new Intent(this, ExpenseManagerActivity.class);
                intent.putExtra("VEHICLE_ID", vehicleId);
                startActivity(intent);
            });
        }

        btnShareReport.setOnClickListener(v -> shareVehicleReport());

        btnEditVehicle.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddVehicleActivity.class);
            intent.putExtra("VEHICLE_ID", vehicleId);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadVehicleDetails(); // Reload in case odometer updated
    }

    private void shareVehicleReport() {
        if (currentVehicle == null) {
            Toast.makeText(this, "Vehicle details loading...", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, "Generating PDF Report...", Toast.LENGTH_SHORT).show();

        Executors.newSingleThreadExecutor().execute(() -> {
            AppDatabase db = AppDatabase.getDatabase(getApplicationContext());
            java.util.List<com.example.motocare.entities.FuelRecord> fuels = db.fuelRecordDao().getFuelRecordsForVehicleSync(vehicleId);
            java.util.List<com.example.motocare.entities.ServiceRecord> services = db.serviceRecordDao().getServiceRecordsForVehicleSync(vehicleId);
            java.util.List<com.example.motocare.entities.Document> docs = db.documentDao().getDocumentsForVehicleSync(vehicleId);

            try {
                java.io.File pdfFile = com.example.motocare.utils.PdfReportGenerator.generateVehicleReport(
                        this, currentVehicle, fuels, services, docs
                );

                android.net.Uri uri = androidx.core.content.FileProvider.getUriForFile(
                        this, getPackageName() + ".fileprovider", pdfFile
                );

                runOnUiThread(() -> {
                    Intent sendIntent = new Intent();
                    sendIntent.setAction(Intent.ACTION_SEND);
                    sendIntent.putExtra(Intent.EXTRA_STREAM, uri);
                    sendIntent.setType("application/pdf");
                    sendIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

                    Intent shareIntent = Intent.createChooser(sendIntent, "Share Vehicle PDF Report");
                    startActivity(shareIntent);
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "PDF Export failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        });
    }
}
