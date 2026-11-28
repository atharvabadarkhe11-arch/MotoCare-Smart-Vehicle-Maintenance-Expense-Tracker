# CA3 Report
## Mobile Application Development (MAD)

**Student Name:** Atharva Ravindra Badarkhe  
**Roll No:** MC25A18  
**PRN No:** 1A202500130  
**Project Title:** MotoCare – Smart Vehicle Maintenance & Expense Tracker  

---

### 1. Project Overview
MotoCare is a research-driven offline vehicle maintenance and diagnostic Android application designed to serve as a comprehensive personal digital garage and vehicle health workstation. It empowers automobile and motorcycle owners to convert unstructured fuel receipts, irregular servicing logs, and physical document certificates into systematic, evidence-led maintenance intelligence. By leveraging a localized SQLite database managed through the Android Jetpack Room Persistence Library and an asynchronous multi-threaded Repository pattern, MotoCare provides automated 0–100 vehicle health diagnostic scores, authentic fuel mileage analytics, proactive maintenance reminders, and on-device PDF report exports without relying on internet connectivity or third-party cloud infrastructure.

---

### 2. Problem Statement and Objectives
**Problem Statement:** Vehicle owners frequently encounter difficulty in tracking fuel expenditures, calculating authentic real-world mileage, monitoring periodic component wear (such as engine oil degradation, brake pad thinning, tyre tread depth, and battery life), and remembering statutory document renewal deadlines (Insurance, PUC, and Registration Certificates). Commercial automotive maintenance solutions invariably mandate cloud accounts, third-party server synchronization, active internet connectivity, and background telemetry tracking, compromising user data privacy and rendering the application inoperative during roadside emergencies or in low-network regions. Without a centralized, offline diagnostic workspace, owners suffer from sudden vehicle breakdowns, punitive traffic fines, and inflated long-term maintenance overheads.

**Objectives:**
* To develop a functional, multi-screen Android application demonstrating modern UI design (Material Design 3, Edge-to-Edge window insets, custom dark automotive theme) and seamless multi-screen navigation.
* To implement local storage persistence using SQLite via the Android Jetpack Room Persistence Library with relational cascading operations (`onDelete = CASCADE`).
* To implement mathematical computation algorithms for dynamic volumetric fuel mileage estimation and a multi-factor 0–100 Vehicle Health Score engine.
* To implement exact local background notifications using Android's native `AlarmManager`, `NotificationManagerCompat`, and `BroadcastReceiver` (`AlarmReceiver`, `BootReceiver`) without cloud messaging or internet access.
* To generate native, multi-page vehicle diagnostic and expense PDF reports on-device using `android.graphics.pdf.PdfDocument` and share them securely via Android's `FileProvider` URI streaming.

---

### 3. Technology Stack and Requirements
* **Language:** Java (Android SDK, JDK 17)
* **Markup:** XML (Android Layouts, Constraints, CoordinatorLayout, Material Components)
* **Minimum SDK:** API 24 (Android 7.0 Nougat)
* **Target SDK:** API 37
* **Local Database:** SQLite (via Android Jetpack Room Persistence Library ORM & RoomOpenHelper)
* **Architecture Pattern:** MVVM (Model-View-ViewModel) + Repository Pattern + ExecutorService Multi-Threading
* **Charts & Visualizations:** MPAndroidChart (Interactive Donut Expense Breakdown and Bar Charts)
* **Background Scheduling:** Android native `AlarmManager`, `PendingIntent`, and `BroadcastReceiver`
* **Report Generation Engine:** Native Android `android.graphics.pdf.PdfDocument` & `FileProvider` Content URI
* **Security & Preferences:** 4-Digit Security PIN Manager backed by Android `SharedPreferences`
* **Operating Environment:** 100% Offline Local Device Storage (0 Cloud, 0 Firebase, 0 Runtime Internet Permissions)

---

### 4. Dataset Information and Research Methodology
**Research Topic: Algorithmic Modeling of Real-World Automotive Fuel Efficiency, Component Degradation, and Vehicle Diagnostics.**

MotoCare operates on a structured relational data model and deterministic algorithmic evaluation engines:
1. **Multi-Entity Relational Data Model:** Structured SQLite schema managing 11 interconnected entities (`Vehicle`, `FuelRecord`, `ServiceRecord`, `MaintenanceSchedule`, `VehicleComponent`, `Document`, `ExpenseRecord`, `Budget`, `Reminder`, `EmergencyContact`, `VehicleHealthHistory`).
2. **Mathematical Mileage Calculation Algorithm:** Evaluates true distance-over-fuel volumetric efficiency:
   $$\text{Mileage (km/L)} = \frac{\text{Odometer}_{\text{max}} - \text{Odometer}_{\text{min}}}{\text{Total Fuel Consumed} - \text{Latest Fill Fuel}}$$
   The application also provides real-time estimation during data entry via `MileageCalculator.java`.
3. **Diagnostic Health Score Engine (0–100 Scale):** `VehicleHealthCalculator.java` executes a multi-factor weighted heuristic algorithm:
   * *Service History Frequency & Timeliness:* Evaluates recent workshop visits against manufacturer service intervals.
   * *Statutory Document Validity:* Deducts health score penalties for expired Insurance (-15 pts) or expired PUC (-10 pts).
   * *Component Condition State:* Penalizes degraded tyre pressure/tread depth and aging battery warranty.
   * *Categorization:* Excellent (85–100), Good (70–84), Average (50–69), Needs Attention (0–49).
4. **Local Document Validity & Alert Horizon:** Automated statutory expiry classification: Green (Valid, >30 days remaining), Amber (Expiring Soon, $\le$30 days remaining), Red (Expired, <0 days remaining).
5. **1-Tap Deterministic Demo Dataset Generator:** Generates a realistic baseline dataset (Honda City ZX / Honda Shine, 5+ fuel refills, maintenance milestones, and insurance policies) to facilitate end-to-end testing and viva demonstrations without manual input overhead.

---

### 5. Application Architecture and Workflow
MotoCare utilizes a standard Android monolithic architecture built on Android Views (Activities and XML Layouts) without relying on Jetpack Compose, fulfilling specific assignment requirements. It strictly adheres to the Model-View-ViewModel (MVVM) and Repository patterns, decoupling UI presentation from SQLite data persistence. All database queries, report compilations, and mathematical calculations are executed asynchronously off the main UI thread via a dedicated `ExecutorService` thread pool to ensure zero frame drops and prevent Application Not Responding (ANR) exceptions.

**Workflow:**
1. The user launches `MainActivity` (guarded by cold-start 4-digit PIN verification), presenting the primary Dashboard (Digital Garage & Health Cockpit).
2. The user selects from core modules via MaterialCardView click listeners, quick action buttons, and BottomNavigationView.
3. Modules interact with the local Room SQLite database via Repository interfaces, trigger background notifications via AlarmManager, or export official vehicle reports to PDF.

---

### 6. Explanation of the Four Application Modules
1. **Vehicle Cockpit & Health Diagnostics Engine:** Serves as the central command dashboard. It displays real-time aggregated metrics across the garage (Vehicle Count, Total Fuel Expense, Total Service Expense, Average Fleet Mileage) and executes the rule-based 0–100 Vehicle Health diagnostic scan with actionable maintenance recommendations.
2. **Mileage Analytics & Fuel Log:** Enables owners to log odometer readings, fuel quantities (L), unit fuel prices, and fuel station names. It features a live estimated mileage calculation badge upon text input and renders interactive expense breakdown charts via MPAndroidChart.
3. **Smart Maintenance Scheduler & Reminder Hub:** Tracks scheduled preventative maintenance routines (Engine Oil, Brake Pads, Air Filter, Tyre Replacement, General Servicing) based on date deadlines and odometer targets. It schedules exact local push notifications using `AlarmManager` without internet access.
4. **Digital Document Wallet & Local PDF Generator:** Stores statutory compliance records (Insurance, PUC, Registration Certificate, Driving Licence) with real-time color-coded expiration badges. It compiles vehicle specifications, odometer logs, service histories, and diagnostic statuses into a shareable A4 PDF report using Android's native `PdfDocument` engine.

---

### 7. SQLite and Database Connectivity
#### A. SQLite (Local Storage via Room ORM)
* **Purpose:** Powers the core persistent storage layer across the application, allowing users to safely store vehicle profiles, fuel logs, service history, component states, and reminders completely offline.
* **Implementation:** Implemented via the `AppDatabase` class extending `RoomDatabase`, abstracting low-level `SQLiteOpenHelper` operations. Backed by a fixed thread pool `ExecutorService` for thread-safe asynchronous I/O.
* **Schema:** Primary tables include `vehicles`, `fuel_records`, `service_records`, `documents`, `maintenance_schedules`, `vehicle_components`, and `reminders`.
* **Fields (`vehicles` table):** `id` (INTEGER PK AUTOINCREMENT), `name` (TEXT NOT NULL), `company` (TEXT NOT NULL), `model` (TEXT NOT NULL), `registrationNumber` (TEXT NOT NULL), `vehicleType` (TEXT), `fuelType` (TEXT), `purchaseDate` (TEXT), `currentOdometer` (INTEGER NOT NULL).
* **Operations:** Supports full ACID CRUD transactions (Insert, Query, Update, Delete) with compile-time verified SQL queries via `@Dao` interfaces (`VehicleDao.java`, `FuelRecordDao.java`) and cascading deletions (`onDelete = ForeignKey.CASCADE`).

#### B. Background Notification & PDF Document Engine
* **Purpose:** Provides dependable local reminder alerts and exports printable vehicle health records without third-party cloud infrastructure or network APIs.
* **Implementation:** Managed by `AlarmReceiver.java`, `NotificationHelper.java`, and `PdfReportGenerator.java`.
* **Architecture:** Interfaces with Android system `AlarmManager` using `PendingIntent` and `NotificationCompat.Builder` targeting system notification channels (`CHANNEL_ID = "motocare_reminders"`).
* **Operations:** Converts vehicle records and health evaluations into a multi-page A4 canvas via `PdfDocument`, writing the binary stream to scoped app storage and dispatching via Android's `FileProvider` (`content://` URI) with `Intent.ACTION_SEND`.

---

### 8. Application Screenshots
* **Open the application to view the custom dark-themed Dashboard.**  
  *(Displays primary vehicle fleet statistics, aggregate fuel and service spending, and quick module actions)*
* **Navigate to "Add Vehicle" to register a new automobile or motorcycle with odometer validation.**  
  *(Enforces registration number regex validation, fuel type selection, and non-negative initial odometers)*
* **Open "Vehicle Health Diagnostics" to inspect the 0–100 diagnostic score and system recommendations.**  
  *(Scans service recency, document validity, and component degradation to compute an actionable health grade)*
* **Open "Add Fuel Refill" to record fuel consumption and view the live mileage estimator badge.**  
  *(Instantly computes and displays the estimated mileage badge as odometer and fuel litres are typed)*
* **Click on "Fuel History & Mileage Analytics" to inspect chronological refill logs and MPAndroidChart analytics.**  
  *(Renders interactive expense breakdown charts, per-litre fuel price tracking, and historical efficiency curves)*
* **Navigate to "Add Service Record" to record maintenance costs, garage details, and replacement parts.**  
  *(Enables logging of regular maintenance, accidental repairs, and component warranty details)*
* **Open "Vehicle Service History" to review chronological maintenance timelines and warranty logs.**  
  *(Provides searchable repair logs with garage contact tags and itemized expenditure breakdown)*
* **Open "Maintenance Scheduler & Reminder Hub" to inspect upcoming date and odometer service reminders.**  
  *(Shows impending maintenance targets and triggers Android AlarmManager background notifications)*

---

### 9. Testing and Results
* **UI Testing:** Validated XML layouts across different screen sizes (smartphones, foldables, and tablets). `NestedScrollView` and `RecyclerView` operate cleanly without clipping, element overlap, or layout stutter.
* **Database Testing:** Successfully committed local records to SQLite via Room DAOs. Verified that foreign key cascading deletions (`onDelete = CASCADE`) clean child records properly upon vehicle deletion, and verified data persistence across application restarts and cold reboots.
* **Calculation & Engine Testing:** Verified mathematical accuracy of `MileageCalculator` formula across edge cases (single fill, non-consecutive fills, zero volume) and verified the multi-factor scoring logic of `VehicleHealthCalculator`.
* **PDF Export & Alarm Testing:** Verified successful byte generation of vehicle PDF reports via native `PdfDocument` and verified prompt firing of local notifications on target AlarmManager schedules.

---

### 10. Conclusion and Limitations
**Conclusion:** MotoCare successfully fulfills the CA3 Mobile Application Development requirements by delivering a functional, multi-screen application featuring robust local SQLite (Room) persistence, mathematical calculation engines, local alarm notifications, and native PDF generation alongside a custom-designed Material Design 3 user interface.

**Limitations:** The current implementation operates strictly offline on a single device without multi-device cloud synchronization (e.g., Firebase or REST backend). Future iterations could implement an encrypted cloud backup sync and Bluetooth OBD-II scanner integration for real-time live ECU telemetry.

---

### Source Code

#### `MainActivity.java`
```java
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
}
```

#### `activity_main.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.coordinatorlayout.widget.CoordinatorLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/backgroundColor">

    <com.google.android.material.appbar.AppBarLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:theme="@style/Theme.MotoCare"
        app:elevation="0dp">

        <androidx.appcompat.widget.Toolbar
            android:id="@+id/toolbar"
            android:layout_width="match_parent"
            android:layout_height="?attr/actionBarSize"
            android:background="@color/backgroundColor"
            app:contentInsetStart="16dp">

            <LinearLayout
                android:layout_width="wrap_content"
                android:layout_height="match_parent"
                android:gravity="center_vertical"
                android:orientation="horizontal">

                <ImageView
                    android:layout_width="34dp"
                    android:layout_height="34dp"
                    android:src="@drawable/ic_motocare_logo"
                    android:layout_marginEnd="8dp"/>

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="MotoCare"
                    android:textColor="@color/textColorPrimary"
                    android:textSize="22sp"
                    android:textStyle="bold"
                    android:letterSpacing="0.02" />
            </LinearLayout>

            <LinearLayout
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_gravity="end"
                android:layout_marginEnd="16dp"
                android:background="@drawable/badge_bg"
                android:paddingHorizontal="10dp"
                android:paddingVertical="4dp">

                <TextView
                    android:layout_width="wrap_content"
                    android:layout_height="wrap_content"
                    android:text="100% Offline"
                    android:textColor="@color/green_success"
                    android:textSize="11sp"
                    android:textStyle="bold" />
            </LinearLayout>
        </androidx.appcompat.widget.Toolbar>
    </com.google.android.material.appbar.AppBarLayout>

    <androidx.core.widget.NestedScrollView
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:animateLayoutChanges="true"
        android:clipToPadding="false"
        android:paddingBottom="80dp"
        app:layout_behavior="@string/appbar_scrolling_view_behavior">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:animateLayoutChanges="true"
            android:orientation="vertical"
            android:padding="16dp">

            <!-- Welcome Header -->
            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:text="Good day, Rider! 🚘"
                android:textColor="@color/textColorPrimary"
                android:textSize="24sp"
                android:textStyle="bold" />

            <TextView
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_marginTop="2dp"
                android:layout_marginBottom="16dp"
                android:text="Your personal smart garage &amp; maintenance hub"
                android:textColor="@color/textColorSecondary"
                android:textSize="14sp" />

            <!-- Summary Cards Grid -->
            <GridLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:columnCount="2"
                android:rowCount="2">

                <!-- Vehicle Count Card -->
                <com.google.android.material.card.MaterialCardView
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_columnWeight="1"
                    android:layout_margin="4dp"
                    app:cardCornerRadius="16dp"
                    app:cardElevation="2dp">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:orientation="vertical"
                        android:padding="16dp">

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="VEHICLES"
                            android:textColor="@color/textColorSecondary"
                            android:textSize="11sp"
                            android:textStyle="bold" />

                        <TextView
                            android:id="@+id/tvVehicleCount"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="6dp"
                            android:text="0"
                            android:textColor="@color/textColorPrimary"
                            android:textSize="22sp"
                            android:textStyle="bold" />
                    </LinearLayout>
                </com.google.android.material.card.MaterialCardView>

                <!-- Average Mileage Card -->
                <com.google.android.material.card.MaterialCardView
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_columnWeight="1"
                    android:layout_margin="4dp"
                    app:cardCornerRadius="16dp"
                    app:cardElevation="2dp">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:orientation="vertical"
                        android:padding="16dp">

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="AVG MILEAGE"
                            android:textColor="@color/textColorSecondary"
                            android:textSize="11sp"
                            android:textStyle="bold" />

                        <TextView
                            android:id="@+id/tvAverageMileage"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="6dp"
                            android:text="0.0 km/l"
                            android:textColor="@color/blue_primary"
                            android:textSize="22sp"
                            android:textStyle="bold" />
                    </LinearLayout>
                </com.google.android.material.card.MaterialCardView>

                <!-- Fuel Expense Card -->
                <com.google.android.material.card.MaterialCardView
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_columnWeight="1"
                    android:layout_margin="4dp"
                    app:cardCornerRadius="16dp"
                    app:cardElevation="2dp">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:orientation="vertical"
                        android:padding="16dp">

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="FUEL EXPENSES"
                            android:textColor="@color/textColorSecondary"
                            android:textSize="11sp"
                            android:textStyle="bold" />

                        <TextView
                            android:id="@+id/tvFuelExpense"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="6dp"
                            android:text="₹0.00"
                            android:textColor="@color/green_success"
                            android:textSize="20sp"
                            android:textStyle="bold" />
                    </LinearLayout>
                </com.google.android.material.card.MaterialCardView>

                <!-- Service Expense Card -->
                <com.google.android.material.card.MaterialCardView
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_columnWeight="1"
                    android:layout_margin="4dp"
                    app:cardCornerRadius="16dp"
                    app:cardElevation="2dp">

                    <LinearLayout
                        android:layout_width="match_parent"
                        android:layout_height="wrap_content"
                        android:orientation="vertical"
                        android:padding="16dp">

                        <TextView
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:text="SERVICE EXPENSES"
                            android:textColor="@color/textColorSecondary"
                            android:textSize="11sp"
                            android:textStyle="bold" />

                        <TextView
                            android:id="@+id/tvServiceExpense"
                            android:layout_width="wrap_content"
                            android:layout_height="wrap_content"
                            android:layout_marginTop="6dp"
                            android:text="₹0.00"
                            android:textColor="@color/accent_orange"
                            android:textSize="20sp"
                            android:textStyle="bold" />
                    </LinearLayout>
                </com.google.android.material.card.MaterialCardView>
            </GridLayout>

            <!-- Quick Action Buttons -->
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="16dp"
                android:orientation="horizontal">

                <com.google.android.material.button.MaterialButton
                    android:id="@+id/btnAddVehicle"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:layout_marginEnd="6dp"
                    android:text="+ Add Vehicle"
                    app:cornerRadius="12dp" />

                <com.google.android.material.button.MaterialButton
                    android:id="@+id/btnQuickEmergency"
                    style="@style/Widget.Material3.Button.TonalButton"
                    android:layout_width="0dp"
                    android:layout_height="wrap_content"
                    android:layout_weight="1"
                    android:layout_marginStart="6dp"
                    android:text="🆘 Emergency"
                    app:cornerRadius="12dp" />
            </LinearLayout>

            <!-- Vehicles RecyclerView Section -->
            <TextView
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="24dp"
                android:layout_marginBottom="8dp"
                android:text="Registered Vehicles"
                android:textColor="@color/textColorPrimary"
                android:textSize="18sp"
                android:textStyle="bold" />

            <androidx.recyclerview.widget.RecyclerView
                android:id="@+id/rvVehicles"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:nestedScrollingEnabled="false" />
        </LinearLayout>
    </androidx.core.widget.NestedScrollView>

    <com.google.android.material.bottomnavigation.BottomNavigationView
        android:id="@+id/bottomNavigation"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_gravity="bottom"
        android:background="@color/surfaceColor"
        app:menu="@menu/bottom_nav_menu" />

</androidx.coordinatorlayout.widget.CoordinatorLayout>
```
