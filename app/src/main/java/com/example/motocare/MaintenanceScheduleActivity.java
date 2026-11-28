package com.example.motocare;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.motocare.adapters.MaintenanceAdapter;
import com.example.motocare.repositories.MaintenanceScheduleRepository;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class MaintenanceScheduleActivity extends AppCompatActivity {

    private int vehicleId;
    private MaintenanceScheduleRepository repository;
    private MaintenanceAdapter adapter;

    private RecyclerView rvSchedules;
    private FloatingActionButton fabAddMaintenance;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maintenance_schedule);

        vehicleId = getIntent().getIntExtra("VEHICLE_ID", -1);
        if (vehicleId == -1) {
            Toast.makeText(this, "Error loading maintenance schedule", Toast.LENGTH_SHORT).show();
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

        rvSchedules = findViewById(R.id.rvSchedules);
        fabAddMaintenance = findViewById(R.id.fabAddMaintenance);

        repository = new MaintenanceScheduleRepository(getApplication());

        rvSchedules.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MaintenanceAdapter(repository);
        rvSchedules.setAdapter(adapter);

        loadSchedules();

        fabAddMaintenance.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddMaintenanceActivity.class);
            intent.putExtra("VEHICLE_ID", vehicleId);
            startActivity(intent);
        });
    }

    private void loadSchedules() {
        repository.getSchedulesForVehicle(vehicleId).observe(this, schedules -> {
            if (schedules != null) {
                adapter.setSchedules(schedules);
            }
        });
    }
}
