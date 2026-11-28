# MotoCare – Smart Vehicle Maintenance & Expense Tracker

> **100% Offline Advanced Android Application for Vehicle Health Diagnostics, Mileage Analytics, Maintenance Scheduling, Component Tracking, Document Wallet, Emergency Assistance, App Security & Local PDF Report Generation.**

![MotoCare Logo](app/src/main/res/drawable/ic_motocare_logo.xml)

---

## 📌 Project Overview
**MotoCare** is an advanced, offline-first vehicle management & digital garage system built natively in **Java** for Android Studio. It enables motorcycle and car owners to monitor overall vehicle health (0–100 score), track fuel refills, compute real-world vehicle mileage, schedule date/odometer maintenance reminders, manage tyre & battery health, track custom expenses (Tolls, Parking, Washing), manage vehicle document expiration, access emergency roadside assistance, and export official vehicle health PDF reports locally without cloud dependencies.

---

## 🛠️ Technology Stack & System Requirements

- **Programming Language**: 100% Pure Java (JDK 17)
- **IDE**: Android Studio
- **Architecture**: MVVM (Model-View-ViewModel) + Repository Pattern
- **Database**: SQLite via Room Persistence Library (Threaded via `ExecutorService`)
- **UI Framework**: XML Layouts (Material Design 3, Dark `#10141D` & Light `#F1F5F9` Automotive Themes)
- **Responsive Layouts**: Multi-screen support (`values-sw600dp` & `layout-sw600dp` for Phones, Foldables & Tablets)
- **Charts & Data Viz**: MPAndroidChart (Donut Expense Breakdown & Monthly Spending/Mileage Bar Charts)
- **Notifications**: Android `AlarmManager`, `NotificationManagerCompat` & `BOOT_COMPLETED` Receiver
- **PDF Engine**: Native Android `android.graphics.pdf.PdfDocument` & `FileProvider` URI Sharing
- **Minimum Android SDK**: API Level 24 (Android 7.0+)
- **Security**: 4-Digit Security PIN Lock Manager
- **Privacy & Storage**: 100% Local Offline Storage | 0 Cloud/Firebase | 0 Network API Dependency

---

## ✨ Comprehensive Features & Modules

### 1. 🚘 Vehicle Health Score Engine
- **0–100 Diagnostic Score**: Rule-based diagnostic algorithm calculating health based on service history frequency, document validity (Insurance, PUC, RC), overdue maintenance schedules, and component conditions (Tyres & Battery).
- **Status Categories**: *Excellent* (85–100), *Good* (70–84), *Average* (50–69), *Needs Attention* (0–49).
- **Automated Recommendations**: Generates clear maintenance and safety recommendations.
- **Health History**: Stores timestamped diagnostic scores in SQLite.

### 2. ⛽ Advanced Mileage Analytics & Fuel Log
- Log date, odometer reading, fuel quantity (L), price/litre (₹), total amount, station name, and full tank flag.
- **Live Estimated Mileage Badge**: Displays real-time estimated mileage badge (`✔ Estimated Mileage: 22.5 km/l`) as fuel entries are typed.
- **Average Mileage Formula**:
  $$\text{Mileage} = \frac{\text{Odometer}_{\text{max}} - \text{Odometer}_{\text{min}}}{\text{Total Fuel Consumed} - \text{Latest Fill Fuel}}$$
- **MPAndroidChart Visualizations**: Interactive Donut chart for expense breakdown and Bar chart for monthly trends.

### 3. 🛠️ Smart Maintenance Scheduler
- Automates maintenance tracking for **Engine Oil Replacement**, **Air Filter**, **Brake Pads**, **Tyre Replacement**, **Battery Replacement**, **General Servicing**, and **Chain Lubrication**.
- Supports both **Date-based** and **Odometer-based** maintenance due targets.
- Local background notifications scheduled via `AlarmManager` for due dates.

### 4. ⚙️ Tyre & Battery Management (Component Tracker)
- **Tyre Management**: Tracks brand, installation date/odometer, condition (*Excellent*, *Good*, *Fair*, *Poor*, *Needs Replacement*), and tyre pressure PSI.
- **Battery Management**: Tracks brand, serial number, installation date, and warranty expiry date.

### 5. 💰 Advanced Expense & Budget Manager
- Track non-fuel expenses across categories: **Parking**, **Toll Charges**, **Vehicle Washing**, **Repairs**, **Accessories**, and **Other**.
- **Monthly Budget Limits**: Set monthly expenditure targets (e.g. ₹5,000) with visual progress bar indicators and budget exceeded alerts.

### 6. 📄 Offline PDF Report Generator
- Generates official PDF reports using native Android `PdfDocument`.
- PDF includes Vehicle Specifications, Mileage Statistics, Service Log Summary, Document Expiry Status, and Component Condition.
- Share PDF via Android system chooser using secure `FileProvider` URI stream (`application/pdf`).

### 7. 🆘 Emergency Assistance & RSA
- **1-Tap Emergency Dialer**: Instant dialer access to National Roadside Assistance (**1800-103-5577**), Highway Helpline (**1033**), and Police (**112**).
- **Custom Emergency Contacts**: Add and store personal emergency contacts.
- **Safety**: Uses `Intent.ACTION_DIAL` requiring explicit user call confirmation.

### 8. 📁 Digital Vehicle Document Wallet
- Store Insurance Policy, PUC Certificate, RC Book, and Driving Licence information.
- Dynamic color-coded expiry badges:
  - 🟢 **Valid (Green)**
  - 🟠 **Expiring within 30 Days (Amber)**
  - 🔴 **Expired (Red)**

### 9. 🔒 App Security & PIN Lock
- 4-Digit Security PIN lock.
- Automatic application lock on cold starts when enabled in Settings.

### 10. 💾 Offline Backup, Restore & 1-Tap Demo Data
- **Backup & Restore**: Export and import `motocare_database` using NIO `FileChannel` streams.
- **1-Tap Sample Demo Data**: Instantly populates sample vehicles (*Honda Shine*), fuel logs, service history, insurance documents, and servicing reminders for practical examination demonstrations.

---

## 📱 Responsive Multi-Device UI (Phones & Tablets)

MotoCare adapts seamlessly across all Android form factors:
- **Smartphones (`sw < 600dp`)**: 2-column summary metrics, 2-column quick access, single-column vehicle list cards.
- **Tablets & Foldables (`sw >= 600dp`)**: 4-column summary metrics row, 4-column quick action bar, 2-column grid vehicle cards list, spacious padding, and high-density cockpit layout.

---

## 📁 Project Folder Structure

```
com.example.motocare/
│
├── activities/                      # UI Activity Controllers (20 Registered Activities)
│   ├── SplashActivity.java          # Branded animated splash screen
│   ├── MainActivity.java            # Main Dashboard & Navigation Controller
│   ├── AddVehicleActivity.java      # Vehicle creation & editing
│   ├── VehicleDetailsActivity.java  # Vehicle cockpit & actions
│   ├── VehicleHealthActivity.java   # Health score scanner & recommendations
│   ├── AddFuelActivity.java         # Fuel log & live mileage estimator
│   ├── FuelHistoryActivity.java     # Fuel history logs
│   ├── AddServiceActivity.java      # Service record entry
│   ├── ServiceHistoryActivity.java  # Service history log
│   ├── MaintenanceScheduleActivity.java # Maintenance scheduler list
│   ├── AddMaintenanceActivity.java  # Add maintenance task
│   ├── ComponentManagerActivity.java # Tyre & Battery manager
│   ├── ExpenseManagerActivity.java  # Custom expense & budget tracker
│   ├── AddExpenseActivity.java      # Add custom expense
│   ├── DocumentListActivity.java    # Document wallet
│   ├── AddDocumentActivity.java     # Add vehicle document
│   ├── ReminderListActivity.java    # Upcoming reminders
│   ├── AddReminderActivity.java     # Add reminder alert
│   ├── EmergencyAssistanceActivity.java # Emergency contacts & RSA dialer
│   ├── AnalyticsActivity.java       # MPAndroidChart analytics dashboard
│   ├── PinLockActivity.java         # Security PIN lock screen
│   └── SettingsActivity.java        # Theme switcher, PIN settings, Backup & Demo Data
│
├── adapters/                        # RecyclerView Adapters
│   ├── VehicleAdapter.java
│   ├── FuelRecordAdapter.java
│   ├── ServiceRecordAdapter.java
│   ├── MaintenanceAdapter.java
│   ├── DocumentAdapter.java
│   ├── ExpenseAdapter.java
│   ├── EmergencyAdapter.java
│   └── ReminderAdapter.java
│
├── database/                        # Room Database Definition
│   └── AppDatabase.java
│
├── dao/                             # Room Data Access Objects (SQL Queries)
│   ├── VehicleDao.java
│   ├── FuelRecordDao.java
│   ├── ServiceRecordDao.java
│   ├── MaintenanceScheduleDao.java
│   ├── VehicleComponentDao.java
│   ├── ExpenseRecordDao.java
│   ├── DocumentDao.java
│   ├── EmergencyContactDao.java
│   ├── VehicleHealthHistoryDao.java
│   ├── BudgetDao.java
│   └── ReminderDao.java
│
├── entities/                        # Room SQLite Entity Models
│   ├── Vehicle.java
│   ├── FuelRecord.java
│   ├── ServiceRecord.java
│   ├── MaintenanceSchedule.java
│   ├── VehicleComponent.java
│   ├── ExpenseRecord.java
│   ├── Document.java
│   ├── EmergencyContact.java
│   ├── VehicleHealthHistory.java
│   ├── Budget.java
│   └── Reminder.java
│
├── repositories/                    # Threaded Data Repositories
│   ├── VehicleRepository.java
│   ├── FuelRecordRepository.java
│   ├── ServiceRecordRepository.java
│   ├── MaintenanceScheduleRepository.java
│   ├── VehicleComponentRepository.java
│   ├── ExpenseRecordRepository.java
│   ├── DocumentRepository.java
│   ├── EmergencyContactRepository.java
│   ├── BudgetRepository.java
│   └── ReminderRepository.java
│
├── utils/                           # Business Logic & Helpers
│   ├── MileageCalculator.java       # Core mileage formula
│   ├── MileageAnalyticsCalculator.java # Detailed statistics calculator
│   ├── VehicleHealthCalculator.java # 0-100 Health score engine
│   ├── PdfReportGenerator.java      # Native PDF export engine
│   └── PinSecurityManager.java      # Security preference manager
│
└── notifications/                   # Local Alarm & Boot Receivers
    ├── NotificationHelper.java
    ├── AlarmReceiver.java
    └── BootReceiver.java
```

---

## 🚀 How to Build & Run

### Prerequisites
- Android Studio (Ladybug, Koala, Hedgehog, or newer).
- Android SDK version 24+ installed.
- Java JDK 17 configured in Android Studio.

### Build Debug APK via Gradle
1. Open Terminal inside Android Studio (`Alt + F12`).
2. Run the assembly task:
   ```bash
   ./gradlew app:assembleDebug
   ```
3. Locate the compiled APK at:
   `app/build/outputs/apk/debug/app-debug.apk`

---

## 🧪 Examination Demo & Testing Steps

1. **Quick Demo Setup**:
   - Launch MotoCare -> Go to **Settings** -> Tap **"Load Sample Demo Data"**.
   - Return to **Dashboard**: View populated Vehicles, Fuel Expenses, Service Expenses, Average Mileage, and Health Score.
2. **Offline Airplane Mode Test**:
   - Turn on Airplane Mode. Open any screen, add records, calculate mileage, or export PDF reports. All operations execute 100% offline.
3. **PDF Report Export Test**:
   - Open a vehicle detail -> Tap **"Export PDF"** -> Generates and launches PDF share chooser instantly.

---

## 📄 License
Academic Project Developed for MCA External Practical Examination. Open Source & Educational.
"# MotoCare-Smart-Vehicle-Maintenance-Expense-Tracker" 
