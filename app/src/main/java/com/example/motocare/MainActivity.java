package com.example.motocare;

import android.content.Intent; 
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.motocare.adapters.VehicleAdapter;
import com.example.motocare.entities.Vehicle;
import com.example.motocare.utils.PinSecurityManager;
import com.example.motocare.viewmodels.DashboardViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private DashboardViewModel dashboardViewModel;
    private VehicleAdapter vehicleAdapter;

    private TextView tvVehicleCount, tvFuelExpense, tvServiceExpense, tvAverageMileage;
    private RecyclerView rvVehicles;
    private Button btnAddVehicle, btnQuickEmergency, btnQuickComponents, btnQuickExpenses;
    private ChipGroup chipGroupFilter;
    private BottomNavigationView bottomNavigation;

    private List<Vehicle> allVehiclesList = new ArrayList<>();
    private static boolean isUnlockedThisSession = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Security PIN Check
        if (PinSecurityManager.isPinEnabled(this) && !isUnlockedThisSession) {
            isUnlockedThisSession = true;
            Intent lockIntent = new Intent(this, PinLockActivity.class);
            startActivity(lockIntent);
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        tvVehicleCount = findViewById(R.id.tvVehicleCount);
        tvFuelExpense = findViewById(R.id.tvFuelExpense);
        tvServiceExpense = findViewById(R.id.tvServiceExpense);
        tvAverageMileage = findViewById(R.id.tvAverageMileage);

        rvVehicles = findViewById(R.id.rvVehicles);
        int columns = getResources().getInteger(R.integer.vehicle_list_columns);
        rvVehicles.setLayoutManager(new androidx.recyclerview.widget.GridLayoutManager(this, columns));

        vehicleAdapter = new VehicleAdapter(this);
        rvVehicles.setAdapter(vehicleAdapter);

        btnAddVehicle = findViewById(R.id.btnAddVehicle);
        btnQuickEmergency = findViewById(R.id.btnQuickEmergency);
        btnQuickComponents = findViewById(R.id.btnQuickComponents);
        btnQuickExpenses = findViewById(R.id.btnQuickExpenses);
        chipGroupFilter = findViewById(R.id.chipGroupFilter);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        dashboardViewModel = new ViewModelProvider(this).get(DashboardViewModel.class);

        setupQuickActions();
        setupBottomNavigation();
        setupChipFilter();

        dashboardViewModel.getVehiclesCount().observe(this, count -> {
            if (count != null) {
                tvVehicleCount.setText(String.valueOf(count));
            }
        });

        dashboardViewModel.getTotalFuelExpense().observe(this, total -> {
            if (total != null) {
                tvFuelExpense.setText(String.format(java.util.Locale.getDefault(), "₹%.2f", total));
            } else {
                tvFuelExpense.setText("₹0.00");
            }
        });

        dashboardViewModel.getTotalServiceExpense().observe(this, total -> {
            if (total != null) {
                tvServiceExpense.setText(String.format(java.util.Locale.getDefault(), "₹%.2f", total));
            } else {
                tvServiceExpense.setText("₹0.00");
            }
        });

        dashboardViewModel.getAllVehicles().observe(this, vehicles -> {
            if (vehicles != null) {
                this.allVehiclesList = vehicles;
                filterVehicles();

                if (vehicles.isEmpty()) {
                    tvAverageMileage.setText("0 km/l");
                }
            }
        });

        dashboardViewModel.getAllFuelRecords().observe(this, records -> {
            if (records != null && !records.isEmpty()) {
                double avgMileage = com.example.motocare.utils.MileageCalculator.calculateAverageMileage(records);
                tvAverageMileage.setText(String.format(java.util.Locale.getDefault(), "%.1f km/l", avgMileage));
            } else {
                tvAverageMileage.setText("0 km/l");
            }
        });

        btnAddVehicle.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddVehicleActivity.class);
            startActivity(intent);
        });
    }

    private void setupQuickActions() {
        View cardVehicleHealth = findViewById(R.id.cardVehicleHealth);
        if (cardVehicleHealth != null) {
            cardVehicleHealth.setOnClickListener(v -> {
                if (!allVehiclesList.isEmpty()) {
                    Intent intent = new Intent(this, VehicleHealthActivity.class);
                    intent.putExtra("VEHICLE_ID", allVehiclesList.get(0).getId());
                    startActivity(intent);
                } else {
                    startActivity(new Intent(this, AddVehicleActivity.class));
                }
            });
        }

        btnQuickEmergency.setOnClickListener(v -> startActivity(new Intent(this, EmergencyAssistanceActivity.class)));

        btnQuickComponents.setOnClickListener(v -> {
            if (!allVehiclesList.isEmpty()) {
                Intent intent = new Intent(this, ComponentManagerActivity.class);
                intent.putExtra("VEHICLE_ID", allVehiclesList.get(0).getId());
                startActivity(intent);
            } else {
                startActivity(new Intent(this, AddVehicleActivity.class));
            }
        });

        Button btnQuickDocuments = findViewById(R.id.btnQuickDocuments);
        if (btnQuickDocuments != null) {
            btnQuickDocuments.setOnClickListener(v -> {
                if (!allVehiclesList.isEmpty()) {
                    Intent intent = new Intent(this, DocumentListActivity.class);
                    intent.putExtra("VEHICLE_ID", allVehiclesList.get(0).getId());
                    startActivity(intent);
                } else {
                    startActivity(new Intent(this, AddVehicleActivity.class));
                }
            });
        }

        btnQuickExpenses.setOnClickListener(v -> {
            if (!allVehiclesList.isEmpty()) {
                Intent intent = new Intent(this, ExpenseManagerActivity.class);
                intent.putExtra("VEHICLE_ID", allVehiclesList.get(0).getId());
                startActivity(intent);
            } else {
                startActivity(new Intent(this, AddVehicleActivity.class));
            }
        });
    }

    private void setupChipFilter() {
        chipGroupFilter.setOnCheckedStateChangeListener((group, checkedIds) -> filterVehicles());
    }

    private void filterVehicles() {
        int checkedId = chipGroupFilter.getCheckedChipId();
        if (checkedId == R.id.chipBike) {
            List<Vehicle> filtered = new ArrayList<>();
            for (Vehicle v : allVehiclesList) {
                if ("Bike".equalsIgnoreCase(v.getVehicleType())) filtered.add(v);
            }
            vehicleAdapter.setVehicles(filtered);
        } else if (checkedId == R.id.chipCar) {
            List<Vehicle> filtered = new ArrayList<>();
            for (Vehicle v : allVehiclesList) {
                if ("Car".equalsIgnoreCase(v.getVehicleType())) filtered.add(v);
            }
            vehicleAdapter.setVehicles(filtered);
        } else {
            vehicleAdapter.setVehicles(allVehiclesList);
        }
    }

    private void setupBottomNavigation() {
        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                return true;
            } else if (id == R.id.nav_maintenance) {
                if (!allVehiclesList.isEmpty()) {
                    Intent intent = new Intent(this, MaintenanceScheduleActivity.class);
                    intent.putExtra("VEHICLE_ID", allVehiclesList.get(0).getId());
                    startActivity(intent);
                } else {
                    startActivity(new Intent(this, AddVehicleActivity.class));
                }
                return true;
            } else if (id == R.id.nav_analytics) {
                startActivity(new Intent(this, AnalyticsActivity.class));
                return true;
            } else if (id == R.id.nav_reminders) {
                startActivity(new Intent(this, ReminderListActivity.class));
                return true;
            } else if (id == R.id.nav_settings) {
                startActivity(new Intent(this, SettingsActivity.class));
                return true;
            }
            return false;
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_analytics) {
            startActivity(new Intent(this, AnalyticsActivity.class));
            return true;
        } else if (id == R.id.action_reminders) {
            startActivity(new Intent(this, ReminderListActivity.class));
            return true;
        } else if (id == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
