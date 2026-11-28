package com.example.motocare;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.motocare.adapters.FuelRecordAdapter;
import com.example.motocare.repositories.FuelRecordRepository;
import com.example.motocare.utils.MileageCalculator;

import java.util.Locale;

public class FuelHistoryActivity extends AppCompatActivity {

    private int vehicleId;
    private FuelRecordRepository fuelRecordRepository;
    private FuelRecordAdapter adapter;

    private TextView tvAvgMileage, tvTotalSpent;
    private RecyclerView rvFuelHistory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fuel_history);

        vehicleId = getIntent().getIntExtra("VEHICLE_ID", -1);

        if (vehicleId == -1) {
            Toast.makeText(this, "Error loading history", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        tvAvgMileage = findViewById(R.id.tvAvgMileage);
        tvTotalSpent = findViewById(R.id.tvTotalSpent);
        rvFuelHistory = findViewById(R.id.rvFuelHistory);

        rvFuelHistory.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FuelRecordAdapter();
        rvFuelHistory.setAdapter(adapter);

        fuelRecordRepository = new FuelRecordRepository(getApplication());
        loadHistory();

        com.google.android.material.floatingactionbutton.FloatingActionButton fabAddFuel = findViewById(R.id.fabAddFuel);
        fabAddFuel.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(this, AddFuelActivity.class);
            intent.putExtra("VEHICLE_ID", vehicleId);
            startActivity(intent);
        });
    }

    private void loadHistory() {
        fuelRecordRepository.getFuelRecordsForVehicle(vehicleId).observe(this, records -> {
            if (records != null) {
                adapter.setFuelRecords(records);

                double avgMileage = MileageCalculator.calculateAverageMileage(records);
                tvAvgMileage.setText(String.format(Locale.getDefault(), "%.1f km/l", avgMileage));

                double totalSpent = 0;
                for (com.example.motocare.entities.FuelRecord r : records) {
                    totalSpent += r.getTotalAmount();
                }
                tvTotalSpent.setText(String.format(Locale.getDefault(), "₹%.2f", totalSpent));
            }
        });
    }
}
