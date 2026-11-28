package com.example.motocare;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.motocare.adapters.ServiceRecordAdapter;
import com.example.motocare.entities.ServiceRecord;
import com.example.motocare.repositories.ServiceRecordRepository;

import java.util.Locale;

public class ServiceHistoryActivity extends AppCompatActivity {

    private int vehicleId;
    private ServiceRecordRepository serviceRecordRepository;
    private ServiceRecordAdapter adapter;

    private TextView tvTotalServiceSpent;
    private RecyclerView rvServiceHistory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service_history);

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

        tvTotalServiceSpent = findViewById(R.id.tvTotalServiceSpent);
        rvServiceHistory = findViewById(R.id.rvServiceHistory);

        rvServiceHistory.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ServiceRecordAdapter();
        rvServiceHistory.setAdapter(adapter);

        serviceRecordRepository = new ServiceRecordRepository(getApplication());
        loadHistory();

        com.google.android.material.floatingactionbutton.FloatingActionButton fabAddService = findViewById(R.id.fabAddService);
        fabAddService.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(this, AddServiceActivity.class);
            intent.putExtra("VEHICLE_ID", vehicleId);
            startActivity(intent);
        });
    }

    private void loadHistory() {
        serviceRecordRepository.getServiceRecordsForVehicle(vehicleId).observe(this, records -> {
            if (records != null) {
                adapter.setServiceRecords(records);

                double totalSpent = 0;
                for (ServiceRecord r : records) {
                    totalSpent += r.getServiceCost();
                }
                tvTotalServiceSpent.setText(String.format(Locale.getDefault(), "₹%.2f", totalSpent));
            }
        });
    }
}
