package com.example.motocare;

import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.motocare.database.AppDatabase;
import com.example.motocare.entities.Document;
import com.example.motocare.entities.MaintenanceSchedule;
import com.example.motocare.entities.ServiceRecord;
import com.example.motocare.entities.Vehicle;
import com.example.motocare.entities.VehicleComponent;
import com.example.motocare.utils.VehicleHealthCalculator;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class VehicleHealthActivity extends AppCompatActivity {

    private int vehicleId;
    private TextView tvHealthScore, tvHealthStatus, tvVehicleNameHeader;
    private LinearLayout llRecommendations;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vehicle_health);

        vehicleId = getIntent().getIntExtra("VEHICLE_ID", -1);
        if (vehicleId == -1) {
            Toast.makeText(this, "Error loading vehicle health", Toast.LENGTH_SHORT).show();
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

        tvHealthScore = findViewById(R.id.tvHealthScore);
        tvHealthStatus = findViewById(R.id.tvHealthStatus);
        tvVehicleNameHeader = findViewById(R.id.tvVehicleNameHeader);
        llRecommendations = findViewById(R.id.llRecommendations);

        calculateAndDisplayHealth();
    }

    private void calculateAndDisplayHealth() {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            AppDatabase db = AppDatabase.getDatabase(getApplicationContext());
            Vehicle vehicle = db.vehicleDao().getVehicleById(vehicleId);
            List<Document> documents = db.documentDao().getDocumentsForVehicleSync(vehicleId);
            List<ServiceRecord> services = db.serviceRecordDao().getServiceRecordsForVehicleSync(vehicleId);
            List<MaintenanceSchedule> schedules = db.maintenanceScheduleDao().getPendingSchedulesSync(vehicleId);
            List<VehicleComponent> components = db.vehicleComponentDao().getComponentsForVehicleSync(vehicleId);

            VehicleHealthCalculator.HealthResult result = VehicleHealthCalculator.calculateHealth(
                    vehicle, documents, services, schedules, components
            );

            // Save health history to database
            try {
                com.example.motocare.entities.VehicleHealthHistory history = new com.example.motocare.entities.VehicleHealthHistory();
                history.setVehicleId(vehicleId);
                history.setScore(result.score);
                history.setStatusLabel(result.statusLabel);
                history.setDateCalculated(new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault()).format(new java.util.Date()));
                history.setSummaryRecommendations(String.join("; ", result.recommendations));
                db.vehicleHealthHistoryDao().insert(history);
            } catch (Exception ignored) {}

            runOnUiThread(() -> {
                if (vehicle != null) {
                    tvVehicleNameHeader.setText(vehicle.getName() + " (" + vehicle.getRegistrationNumber() + ")");
                }
                tvHealthScore.setText(String.valueOf(result.score));
                tvHealthStatus.setText(result.statusLabel);
                tvHealthStatus.setTextColor(result.statusColorHex);

                llRecommendations.removeAllViews();
                for (String rec : result.recommendations) {
                    TextView card = new TextView(this);
                    card.setText("• " + rec);
                    card.setTextSize(14f);
                    card.setPadding(32, 24, 32, 24);
                    card.setTextColor(getResources().getColor(R.color.textColorPrimary));
                    card.setBackgroundResource(R.drawable.badge_bg);

                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );
                    params.setMargins(0, 0, 0, 16);
                    card.setLayoutParams(params);
                    llRecommendations.addView(card);
                }
            });
        });
    }
}
