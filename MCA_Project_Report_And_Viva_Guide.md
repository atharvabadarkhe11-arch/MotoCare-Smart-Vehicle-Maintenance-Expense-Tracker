# MotoCare – Smart Vehicle Maintenance & Expense Tracker
## Complete MCA Project Report & Viva Preparation Guide

---

## 1. Project Abstract
**MotoCare** is an offline Android application developed using Java, XML, and Room SQLite Database to help users manage vehicle records, track fuel and service expenses, calculate real vehicle mileage, maintain document expiry dates (Insurance, PUC), and set local notifications for upcoming maintenance schedules. The system runs 100% locally on an Android device without requiring internet connectivity, cloud servers, or external runtime APIs, making it a privacy-focused and reliable utility.

---

## 2. Problem Statement
Vehicle owners often struggle to maintain accurate logs of fuel consumption, service history, and document expiration dates. Existing solutions frequently require mandatory internet access, cloud accounts, or paid subscriptions. Without centralized tracking:
- Users fail to calculate accurate real-world mileage.
- Insurance and PUC certificates expire without notice, leading to legal penalties.
- Historical maintenance costs remain unmonitored.

---

## 3. Objectives
1. **Offline First Architecture**: Provide 100% offline data persistence using Room Database.
2. **Vehicle Management**: Maintain multi-vehicle logs (Bikes and Cars) with odometer tracking.
3. **Automated Mileage Calculation**: Mathematically compute distance-over-fuel consumption.
4. **Service & Expense Analytics**: Visualize fuel versus service expenditures using interactive charts.
5. **Local Reminders**: Schedule local push notifications using `AlarmManager` without internet dependency.

---

## 4. Existing System vs. Proposed System

| Feature | Existing Systems | Proposed System (MotoCare) |
|---|---|---|
| **Connectivity** | Requires Cloud/Internet API | 100% Offline (Local SQLite / Room) |
| **Data Privacy** | Stored on external servers | Stored locally on the mobile device |
| **Cost** | Subscription / Ad-supported | Free & Academic MCA Open Architecture |
| **Notifications** | Push notifications via FCM | Local exact alarms via `AlarmManager` |
| **Dependency** | High runtime internet dependency | Zero external internet permissions |

---

## 5. Hardware & Software Requirements

### Hardware Requirements
* **Development Machine**: Intel Core i5/i7, 8GB+ RAM, 256GB SSD.
* **Target Device**: Android Phone running Android 6.0 (API 23) or higher.

### Software Requirements
* **Operating System**: Windows 10/11 or macOS.
* **IDE**: Android Studio Ladybug / Koala / Hedgehog or newer.
* **Language**: Java Development Kit (JDK 17).
* **Database**: SQLite with Room Database ORM.
* **Build System**: Gradle 8.x / 9.x.

---

## 6. System Architecture

```
+-------------------------------------------------------------------+
|                           UI Layer                                |
| (Activities, XML Layouts, Adapters, RecyclerViews, MPAndroidChart)|
+---------------------------------+---------------------------------+
                                  |
                                  v
+-------------------------------------------------------------------+
|                        ViewModel Layer                            |
|                     (DashboardViewModel)                          |
+---------------------------------+---------------------------------+
                                  |
                                  v
+-------------------------------------------------------------------+
|                       Repository Layer                            |
|  (VehicleRepository, FuelRecordRepository, ServiceRecordRepository)|
+---------------------------------+---------------------------------+
                                  | (Async Executor Thread Pool)
                                  v
+-------------------------------------------------------------------+
|                        Data Access Layer                          |
|       (Room DAOs: VehicleDao, FuelRecordDao, ServiceRecordDao)    |
+---------------------------------+---------------------------------+
                                  |
                                  v
+-------------------------------------------------------------------+
|                        SQLite Database                            |
|             (motocare_database stored on internal storage)        |
+-------------------------------------------------------------------+
```

---

## 7. Diagrams Representation

### 7.1 Use Case Diagram (Textual Representation)
* **Actor**: Vehicle Owner / User
* **Use Cases**:
  - Add / Edit / Delete / View Vehicle
  - Add / View Fuel Record & Calculate Mileage
  - Add / View Service History & Expenses
  - Add / View Documents & Expiry Badges
  - Set / Receive Local Reminders
  - View Expense Analytics Charts
  - Backup & Restore Database

### 7.2 Entity-Relationship (ER) Diagram
* **Vehicle** (1) ------- (N) **FuelRecord** (`onDelete = CASCADE`)
* **Vehicle** (1) ------- (N) **ServiceRecord** (`onDelete = CASCADE`)
* **Vehicle** (1) ------- (N) **Document** (`onDelete = CASCADE`)
* **Vehicle** (1) ------- (N) **Reminder** (`onDelete = CASCADE`)

---

## 8. Database Schema

### Table: `vehicles`
| Column Name | Data Type | Constraint |
|---|---|---|
| `id` | INTEGER | PRIMARY KEY AUTOINCREMENT |
| `name` | TEXT | NOT NULL |
| `company` | TEXT | NOT NULL |
| `model` | TEXT | NOT NULL |
| `registrationNumber` | TEXT | NOT NULL |
| `vehicleType` | TEXT | Bike / Car |
| `fuelType` | TEXT | Petrol / Diesel / CNG / Electric |
| `purchaseDate` | TEXT | DD/MM/YYYY |
| `currentOdometer` | INTEGER | NOT NULL |

### Table: `fuel_records`
| Column Name | Data Type | Constraint |
|---|---|---|
| `id` | INTEGER | PRIMARY KEY AUTOINCREMENT |
| `vehicleId` | INTEGER | FOREIGN KEY -> vehicles(id) ON DELETE CASCADE |
| `date` | TEXT | DD/MM/YYYY |
| `fuelQuantity` | REAL | NOT NULL |
| `pricePerLitre` | REAL | NOT NULL |
| `totalAmount` | REAL | NOT NULL |
| `odometerReading` | INTEGER | NOT NULL |
| `stationName` | TEXT | Optional |
| `isFullTank` | INTEGER | Boolean (0/1) |

### Table: `service_records`
| Column Name | Data Type | Constraint |
|---|---|---|
| `id` | INTEGER | PRIMARY KEY AUTOINCREMENT |
| `vehicleId` | INTEGER | FOREIGN KEY -> vehicles(id) ON DELETE CASCADE |
| `serviceDate` | TEXT | DD/MM/YYYY |
| `odometerReading` | INTEGER | NOT NULL |
| `serviceType` | TEXT | NOT NULL |
| `garageName` | TEXT | Optional |
| `serviceCost` | REAL | NOT NULL |
| `description` | TEXT | Optional |
| `nextServiceDate` | TEXT | Optional |
| `nextServiceOdometer` | INTEGER | Optional |

### Table: `documents`
| Column Name | Data Type | Constraint |
|---|---|---|
| `id` | INTEGER | PRIMARY KEY AUTOINCREMENT |
| `vehicleId` | INTEGER | FOREIGN KEY -> vehicles(id) ON DELETE CASCADE |
| `documentType` | TEXT | Insurance / PUC / RC |
| `documentNumber` | TEXT | Optional |
| `issueDate` | TEXT | DD/MM/YYYY |
| `expiryDate` | TEXT | DD/MM/YYYY |
| `notes` | TEXT | Optional |

### Table: `reminders`
| Column Name | Data Type | Constraint |
|---|---|---|
| `id` | INTEGER | PRIMARY KEY AUTOINCREMENT |
| `vehicleId` | INTEGER | FOREIGN KEY -> vehicles(id) ON DELETE CASCADE |
| `title` | TEXT | NOT NULL |
| `description` | TEXT | Optional |
| `reminderDate` | TEXT | DD/MM/YYYY |
| `reminderType` | TEXT | Service / Insurance / PUC |
| `isCompleted` | INTEGER | Boolean (0/1) |

---

## 9. Module Descriptions
1. **Splash & Dashboard**: Renders aggregate stats (Vehicle Count, Total Fuel Expense, Total Service Expense, Avg Mileage) dynamically calculated from the Room DB.
2. **Vehicle Module**: Full CRUD for vehicles with odometer validations.
3. **Fuel & Mileage Module**: Records fuel purchases and uses `MileageCalculator.java` to compute distance-over-fuel metrics.
4. **Service Module**: Logs garage visits and maintenance expenditures.
5. **Document Module**: Stores document expiry dates and displays dynamic color-coded badges (**Green** = Valid, **Orange** = Expiring < 30 days, **Red** = Expired).
6. **Reminder Module**: Schedules exact alarms via `AlarmManager` and `AlarmReceiver`.
7. **Analytics Module**: Uses MPAndroidChart to display interactive expense distribution charts.
8. **Settings Module**: Provides dark theme customization and local database file-stream backup/restore features.

---

## 10. 50 External Viva Questions & Answers

1. **Q: What is Room Database in Android?**  
   **A:** Room is an Object Mapping library that provides an abstraction layer over SQLite to allow fluent database access while harnessing the full power of SQLite.

2. **Q: What are the primary components of Room?**  
   **A:** Entity (Data model table), DAO (Data Access Object query interface), and Database (Main database configuration class).

3. **Q: Why do we use `@Dao` interfaces?**  
   **A:** `@Dao` defines methods for accessing the database. Room generates compile-time implementation for these interfaces.

4. **Q: How does `onDelete = ForeignKey.CASCADE` work in Room?**  
   **A:** When a parent row (e.g. a Vehicle) is deleted, Room automatically deletes all child records linked by foreign key (e.g., its fuel records).

5. **Q: Why shouldn't database queries run on the Main UI Thread?**  
   **A:** Executing long-running DB queries on the UI thread causes Application Not Responding (ANR) errors.

6. **Q: How are background database operations executed in MotoCare?**  
   **A:** Using a fixed thread pool `ExecutorService` defined inside `AppDatabase.java`.

7. **Q: What is `LiveData` in Android Architecture Components?**  
   **A:** `LiveData` is an observable data holder class that respects the lifecycle of Activity/Fragment.

8. **Q: What is the ViewModel's role in MVVM?**  
   **A:** ViewModel holds and manages UI-related data in a lifecycle-conscious way, surviving configuration changes like screen rotations.

9. **Q: How does MotoCare calculate average mileage?**  
   **A:** Mileage = `(Maximum Odometer - Minimum Odometer) / Total Fuel Consumed`.

10. **Q: How does MotoCare trigger reminders without internet?**  
    **A:** It uses Android's native `AlarmManager` and `BroadcastReceiver` (`AlarmReceiver`) to schedule local exact alarms.

11. **Q: What is the purpose of `PendingIntent`?**  
    **A:** A token that gives another application/service (like system AlarmManager) permission to execute a predefined Intent on behalf of your app.

12. **Q: What is the purpose of `NotificationChannel`?**  
    **A:** Starting from Android 8.0 (API 26), all notifications must be assigned to a channel to allow users to control notification settings per channel.

13. **Q: What permission is required for posting notifications on Android 13+?**  
    **A:** `android.permission.POST_NOTIFICATIONS`.

14. **Q: How is the MPAndroidChart library used in MotoCare?**  
    **A:** It renders an interactive PieChart displaying the proportion of Fuel Expense versus Service Expense.

15. **Q: What is `SharedPreferences`?**  
    **A:** A key-value store used for saving primitive data (e.g., user preferences like Dark Theme).

16. **Q: How does MotoCare implement local Database Backup?**  
    **A:** Using Java `FileChannel` streams to copy the `motocare_database` SQLite file to the app's external files directory.

17. **Q: How does MotoCare implement Database Restore?**  
    **A:** Overwriting the active `motocare_database` file using `FileChannel` from the saved backup copy.

18. **Q: What is `RecyclerView` and why is it preferred over `ListView`?**  
    **A:** `RecyclerView` reuses view holders that are no longer visible to save memory and improve scrolling performance.

19. **Q: What is the role of `RecyclerView.Adapter`?**  
    **A:** It binds dataset items to individual ViewHolders displayed in the RecyclerView.

20. **Q: What is `ViewBinding` or `findViewById`?**  
    **A:** Mechanism to obtain references to views defined inside XML layout files.

21. **Q: What is the purpose of `AndroidManifest.xml`?**  
    **A:** Root configuration file defining application components (Activities, Services, Receivers), permissions, and themes.

22. **Q: What is `Intent` in Android?**  
    **A:** A messaging object used to request an action from another app component (e.g. launching an Activity).

23. **Q: What is the difference between Explicit and Implicit Intent?**  
    **A:** Explicit Intent names the specific class to run; Implicit Intent declares a general action to perform.

24. **Q: What is `CoordinatorLayout`?**  
    **A:** A super-powered `FrameLayout` that coordinates complex animations and behaviors between child views (like AppBarLayout).

25. **Q: What is `AppBarLayout` and `Toolbar`?**  
    **A:** Components from Material Design used to display app bar titles, navigation icons, and action menus.

26. **Q: How does `DatePickerDialog` work in MotoCare?**  
    **A:** Renders a calendar picker themed with `CustomDatePickerDialogTheme` and returns year, month, day values to a `TextInputEditText`.

27. **Q: How are invalid odometer inputs prevented?**  
    **A:** Form validation checks that the newly entered odometer reading is strictly greater than the vehicle's last recorded reading.

28. **Q: How are document status badges styled?**  
    **A:** Programmatically checking expiry dates using `SimpleDateFormat` and assigning XML drawable background shapes (`badge_bg`, `badge_bg_warning`, `badge_bg_expired`).

29. **Q: What is `windowSoftInputMode="adjustResize"`?**  
    **A:** Adjusts Activity layout bounds when the soft keyboard appears so input fields stay visible.

30. **Q: What is `fillViewport="true"` in ScrollView?**  
    **A:** Ensures the ScrollView content stretches to fill the viewport height even when content is smaller than screen bounds.

31. **Q: What is `RadioButton` and `RadioGroup`?**  
    **A:** UI controls allowing users to select exactly one option from a mutually exclusive set (e.g., Bike vs. Car).

32. **Q: What is `AutoCompleteTextView` with `ExposedDropdownMenu`?**  
    **A:** A Material dropdown control allowing users to select an option from a list.

33. **Q: What is `layoutAnimation` in RecyclerView?**  
    **A:** Applies entrance animations (`slide_up.xml`) sequentially to list items when the RecyclerView loads.

34. **Q: How does MotoCare manage Activity window transitions?**  
    **A:** Using custom window animation styles (`slide_in_right`, `slide_out_left`, etc.) configured in `themes.xml`.

35. **Q: What is `getApplicationContext()` vs `Activity Context`?**  
    **A:** Application context lives for the app's entire lifespan; Activity context lives for the Activity lifecycle.

36. **Q: What is `Toast` in Android?**  
    **A:** A small popup feedback message displayed briefly on screen.

37. **Q: What is the purpose of `textCapCharacters` inputType?**  
    **A:** Automatically capitalizes all typed letters (useful for Vehicle Registration Numbers).

38. **Q: How does `fallbackToDestructiveMigration()` work in Room?**  
    **A:** Clears and recreates database tables if the schema version changes without a defined migration strategy.

39. **Q: What is `Singleton Pattern` in Room?**  
    **A:** `AppDatabase` uses a singleton instance to prevent opening multiple expensive database connections simultaneously.

40. **Q: What is `volatile` keyword in `INSTANCE` definition?**  
    **A:** Guarantees atomic writes and visibility across multiple threads.

41. **Q: How does `notifyDataSetChanged()` work in Adapters?**  
    **A:** Instructs the RecyclerView to redraw all visible items when dataset updates.

42. **Q: What is `MaterialCardView`?**  
    **A:** A Material Design card container supporting rounded corners, elevation shadows, and custom background colors.

43. **Q: What is `NestedScrollView`?**  
    **A:** A scroll view supporting nested scrolling parent/child interactions with AppBarLayout.

44. **Q: How does `Intent.putExtra()` pass data between Activities?**  
    **A:** Serializes primitive key-value pairs into the Intent bundle for consumption in `getIntent().getExtra()`.

45. **Q: What is `finish()` in an Activity?**  
    **A:** Destroys the current Activity and returns focus to the previous Activity in the back stack.

46. **Q: What is `getSupportActionBar().setDisplayHomeAsUpEnabled(true)`?**  
    **A:** Displays the back navigation arrow inside the Toolbar.

47. **Q: Why is MotoCare completely offline?**  
    **A:** To ensure total data privacy, zero server costs, and instant responsiveness regardless of network availability.

48. **Q: How is `Double.parseDouble()` safely executed?**  
    **A:** Wrapped inside `try-catch (NumberFormatException)` blocks to handle empty or malformed numeric strings gracefully.

49. **Q: What is `VectorDrawable` in Android?**  
    **A:** XML-defined vector graphic that scales crisp and clear without pixelation across any screen density.

50. **Q: What is the future scope of MotoCare?**  
    **A:** GPS route tracking, automated PDF report generation, OBD-II Bluetooth scanner integration, and CSV data export.

---

## 11. Conclusion
**MotoCare** achieves all defined objectives, providing a feature-rich, 100% offline vehicle management tracker built with clean Java architecture, Room Database persistence, and modern Material Design UI.
