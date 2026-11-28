const fs = require('fs');
const path = require('path');

function getBase64(file) {
    const p = path.join(process.cwd(), 'screenshots', file);
    if (!fs.existsSync(p)) return '';
    return 'data:image/png;base64,' + fs.readFileSync(p).toString('base64');
}

const imgDashboard = getBase64('screen_dashboard.png');
const imgAddVehicle = getBase64('screen_add_vehicle.png');
const imgAddFuel = getBase64('screen_add_fuel.png');
const imgFuelHistory = getBase64('screen_fuel_history.png');
const imgAddService = getBase64('screen_add_service.png');
const imgServiceHistory = getBase64('screen_service_history.png');
const imgAddMaintenance = getBase64('screen_add_maintenance.png');
const imgHealthDoc = getBase64('screen_health_document.png');

const mainJava = fs.readFileSync(path.join('app', 'src', 'main', 'java', 'com', 'example', 'motocare', 'MainActivity.java'), 'utf8');
const mainXml = fs.readFileSync(path.join('app', 'src', 'main', 'res', 'layout', 'activity_main.xml'), 'utf8');

// Split Java and XML cleanly into chunks matching the PDF pages
const javaLines = mainJava.split('\n');
// Page 6 has MainActivity.java lines 1 to 65
const javaPage6 = javaLines.slice(0, 65).join('\n');
// Page 7 has MainActivity.java lines 66 to 145
const javaPage7 = javaLines.slice(65, 145).join('\n');

const xmlLines = mainXml.split('\n');
// Page 7 has activity_main.xml lines 1 to 50
const xmlPage7 = xmlLines.slice(0, 50).join('\n');
// Page 8 has activity_main.xml lines 51 to 140
const xmlPage8 = xmlLines.slice(50, 140).join('\n');
// Page 9 has activity_main.xml lines 141 to 230
const xmlPage9 = xmlLines.slice(140, 230).join('\n');
// Page 10 has activity_main.xml lines 231 to 320
const xmlPage10 = xmlLines.slice(230, 320).join('\n');
// Page 11 has activity_main.xml lines 321 to end
const xmlPage11 = xmlLines.slice(320, 410).join('\n');

function escapeHtml(str) {
    return str.replace(/&/g, '&amp;')
              .replace(/</g, '&lt;')
              .replace(/>/g, '&gt;')
              .replace(/"/g, '&quot;')
              .replace(/'/g, '&#039;');
}

const htmlContent = `<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<title>CA3 Report - MotoCare - Atharva Badarkhe</title>
<style>
  @page {
    size: A4 portrait;
    margin: 15mm 18mm 15mm 18mm;
  }
  * {
    box-sizing: border-box;
    -webkit-print-color-adjust: exact !important;
    print-color-adjust: exact !important;
  }
  body {
    font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif;
    color: #111827;
    background: #ffffff;
    margin: 0;
    padding: 0;
    font-size: 10.5pt;
    line-height: 1.45;
  }
  .page {
    width: 100%;
    min-height: 267mm;
    position: relative;
    page-break-after: always;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
    padding-bottom: 8mm;
  }
  .page:last-child {
    page-break-after: avoid;
  }
  .content {
    flex: 1;
  }
  .page-number {
    text-align: center;
    font-size: 11pt;
    color: #374151;
    font-weight: 500;
    margin-top: 5mm;
  }
  h1.report-title {
    font-size: 13.5pt;
    font-weight: 700;
    margin: 0 0 2px 0;
    color: #000;
  }
  h2.subject-title {
    font-size: 12.5pt;
    font-weight: 700;
    margin: 0 0 2px 0;
    color: #000;
  }
  .meta-item {
    font-size: 11.5pt;
    font-weight: 700;
    margin: 0 0 2px 0;
    color: #000;
  }
  h3.section-heading {
    font-size: 11.5pt;
    font-weight: 700;
    margin: 12px 0 4px 0;
    color: #000;
  }
  p {
    margin: 0 0 7px 0;
    text-align: justify;
    font-size: 10.2pt;
    line-height: 1.42;
  }
  ul {
    margin: 3px 0 7px 0;
    padding-left: 18px;
    list-style-type: disc;
  }
  li {
    margin-bottom: 3px;
    font-size: 10.2pt;
    line-height: 1.4;
  }
  .ol-list {
    margin: 3px 0 7px 0;
    padding-left: 18px;
  }
  .ol-list li {
    margin-bottom: 4px;
    font-size: 10.2pt;
    line-height: 1.4;
  }
  .phone-frame {
    display: flex;
    justify-content: center;
    align-items: center;
    margin: 6px auto;
  }
  .phone-img {
    height: 215mm;
    max-width: 95%;
    border-radius: 28px;
    box-shadow: 0 8px 24px rgba(0,0,0,0.18), 0 0 0 3px #1e293b;
    object-fit: contain;
    background: #0f172a;
  }
  .phone-img-half {
    height: 110mm;
    max-width: 90%;
    border-radius: 22px;
    box-shadow: 0 6px 18px rgba(0,0,0,0.15), 0 0 0 2.5px #1e293b;
    object-fit: contain;
    background: #0f172a;
    margin-bottom: 5px;
  }
  .code-block {
    font-family: "Consolas", "Courier New", monospace;
    font-size: 8.8pt;
    line-height: 1.32;
    background: #ffffff;
    color: #000000;
    white-space: pre-wrap;
    word-break: break-word;
    margin: 4px 0;
  }
  .code-title {
    font-size: 11.5pt;
    font-weight: 700;
    margin: 10px 0 4px 0;
  }
  .bold-label {
    font-weight: 700;
  }
</style>
</head>
<body>

<!-- ================= PAGE 1 ================= -->
<div class="page">
  <div class="content">
    <div style="margin-bottom: 12px;">
      <div class="report-title" style="font-size: 14pt; font-weight: 700;">CA3 Report</div>
      <div class="subject-title" style="font-size: 12.5pt; font-weight: 700;">Mobile Application Development (MAD)</div>
      <div class="meta-item">Student Name: Atharva Ravindra Badarkhe</div>
      <div class="meta-item">Roll No: MC25A18</div>
      <div class="meta-item">PRN No: 1A202500130</div>
      <div class="meta-item" style="margin-bottom: 12px;">Project Title: MotoCare – Smart Vehicle Maintenance &amp; Expense Tracker</div>
    </div>

    <div class="section-heading">1. Project Overview</div>
    <p>
      MotoCare is a research-driven offline vehicle maintenance and diagnostic Android application designed to serve as a comprehensive personal digital garage and vehicle health workstation. It empowers automobile and motorcycle owners to convert unstructured fuel receipts, irregular servicing logs, and physical document certificates into systematic, evidence-led maintenance intelligence. By leveraging a localized SQLite database managed through the Android Jetpack Room Persistence Library and an asynchronous multi-threaded Repository pattern, MotoCare provides automated 0–100 vehicle health diagnostic scores, authentic fuel mileage analytics, proactive maintenance reminders, and on-device PDF report exports without relying on internet connectivity or third-party cloud infrastructure.
    </p>

    <div class="section-heading">2. Problem Statement and Objectives</div>
    <p>
      <span class="bold-label">Problem Statement:</span> Vehicle owners frequently encounter difficulty in tracking fuel expenditures, calculating authentic real-world mileage, monitoring periodic component wear (such as engine oil degradation, brake pad thinning, tyre tread depth, and battery life), and remembering statutory document renewal deadlines (Insurance, PUC, and Registration Certificates). Commercial automotive maintenance solutions invariably mandate cloud accounts, third-party server synchronization, active internet connectivity, and background telemetry tracking, compromising user data privacy and rendering the application inoperative during roadside emergencies or in low-network regions. Without a centralized, offline diagnostic workspace, owners suffer from sudden vehicle breakdowns, punitive traffic fines, and inflated long-term maintenance overheads.
    </p>
    <p style="margin-bottom: 4px;"><span class="bold-label">Objectives:</span></p>
    <ul>
      <li>To develop a functional, multi-screen Android application demonstrating modern UI design (Material Design 3, Edge-to-Edge window insets, custom dark automotive theme) and seamless multi-screen navigation.</li>
      <li>To implement local storage persistence using SQLite via the Android Jetpack Room Persistence Library with relational cascading operations (<code>onDelete = CASCADE</code>).</li>
      <li>To implement mathematical computation algorithms for dynamic volumetric fuel mileage estimation and a multi-factor 0–100 Vehicle Health Score engine.</li>
      <li>To implement exact local background notifications using Android's native <code>AlarmManager</code>, <code>NotificationManagerCompat</code>, and <code>BroadcastReceiver</code> without cloud messaging or internet access.</li>
      <li>To generate native, multi-page vehicle diagnostic and expense PDF reports on-device using <code>android.graphics.pdf.PdfDocument</code> and share them securely via Android's <code>FileProvider</code> URI streaming.</li>
    </ul>

    <div class="section-heading">3. Technology Stack and Requirements</div>
    <ul>
      <li><span class="bold-label">Language:</span> Java (Android SDK, JDK 17)</li>
      <li><span class="bold-label">Markup:</span> XML (Android Layouts, Constraints, CoordinatorLayout, Material Components)</li>
      <li><span class="bold-label">Minimum SDK:</span> API 24 (Android 7.0 Nougat)</li>
      <li><span class="bold-label">Target SDK:</span> API 37</li>
      <li><span class="bold-label">Local Database:</span> SQLite (via Android Jetpack Room Persistence Library ORM &amp; RoomOpenHelper)</li>
      <li><span class="bold-label">Architecture Pattern:</span> MVVM (Model-View-ViewModel) + Repository Pattern + ExecutorService Multi-Threading</li>
      <li><span class="bold-label">Charts &amp; Visualizations:</span> MPAndroidChart (Interactive Donut Expense Breakdown and Bar Charts)</li>
      <li><span class="bold-label">Background Scheduling:</span> Android native <code>AlarmManager</code>, <code>PendingIntent</code>, and <code>BroadcastReceiver</code></li>
      <li><span class="bold-label">Report Generation Engine:</span> Native Android <code>android.graphics.pdf.PdfDocument</code> &amp; <code>FileProvider</code> Content URI</li>
      <li><span class="bold-label">Security &amp; Preferences:</span> 4-Digit Security PIN Manager backed by Android <code>SharedPreferences</code></li>
      <li><span class="bold-label">Operating Environment:</span> 100% Offline Local Device Storage (0 Cloud, 0 Firebase, 0 Runtime Internet Permissions)</li>
    </ul>

    <div class="section-heading">4. Dataset Information and Research Methodology</div>
    <p><span class="bold-label">Research Topic:</span> Algorithmic Modeling of Real-World Automotive Fuel Efficiency, Component Degradation, and Vehicle Diagnostics.</p>
    <p>MotoCare operates on a structured relational data model and deterministic algorithmic evaluation engines:</p>
    <ol class="ol-list">
      <li><span class="bold-label">Multi-Entity Relational Data Model:</span> Structured SQLite schema managing 11 interconnected entities (<code>Vehicle</code>, <code>FuelRecord</code>, <code>ServiceRecord</code>, <code>MaintenanceSchedule</code>, <code>VehicleComponent</code>, <code>Document</code>, <code>ExpenseRecord</code>, <code>Budget</code>, <code>Reminder</code>, <code>EmergencyContact</code>, <code>VehicleHealthHistory</code>).</li>
      <li><span class="bold-label">Mathematical Mileage Calculation Algorithm:</span> Evaluates true distance-over-fuel volumetric efficiency: <code>Mileage = (Odometer_max - Odometer_min) / (Total Fuel Consumed - Latest Fill Fuel)</code>. Also provides real-time estimation during data entry via <code>MileageCalculator.java</code>.</li>
      <li><span class="bold-label">Diagnostic Health Score Engine (0–100 Scale):</span> <code>VehicleHealthCalculator.java</code> executes a multi-factor weighted heuristic algorithm penalizing overdue service intervals, expired Insurance (-15 pts), expired PUC (-10 pts), degraded tyre PSI, and aging batteries across 4 status bands (Excellent, Good, Average, Needs Attention).</li>
      <li><span class="bold-label">Local Document Validity &amp; Alert Horizon:</span> Automated statutory expiry classification: Green (Valid, &gt;30 days remaining), Amber (Expiring Soon, &le;30 days remaining), Red (Expired, &lt;0 days remaining).</li>
      <li><span class="bold-label">1-Tap Deterministic Demo Dataset Generator:</span> Generates a realistic baseline dataset (Honda City ZX / Honda Shine, 5+ fuel refills, maintenance milestones, and insurance policies) to facilitate end-to-end testing and viva demonstrations without manual input overhead.</li>
    </ol>

    <div class="section-heading">5. Application Architecture and Workflow</div>
    <p>
      MotoCare utilizes a standard Android monolithic architecture built on Android Views (Activities and XML Layouts) without relying on Jetpack Compose, fulfilling specific assignment requirements. It strictly adheres to the Model-View-ViewModel (MVVM) and Repository patterns, decoupling UI presentation from SQLite data persistence. All database queries, report compilations, and mathematical calculations are executed asynchronously off the main UI thread via a dedicated <code>ExecutorService</code> thread pool to ensure zero frame drops and prevent Application Not Responding (ANR) exceptions.
    </p>
  </div>
</div>

<!-- ================= PAGE 2 ================= -->
<div class="page">
  <div class="content">
    <p><span class="bold-label">Workflow:</span></p>
    <ol class="ol-list">
      <li>The user launches <code>MainActivity</code> (guarded by cold-start 4-digit PIN verification), presenting the primary Dashboard (Digital Garage &amp; Health Cockpit).</li>
      <li>The user selects from core modules via MaterialCardView click listeners, quick action buttons, and BottomNavigationView.</li>
      <li>Modules interact with the local Room SQLite database via Repository interfaces, trigger background notifications via AlarmManager, or export official vehicle reports to PDF.</li>
    </ol>

    <div class="section-heading">6. Explanation of the Four Application Modules</div>
    <ol class="ol-list">
      <li><span class="bold-label">Vehicle Cockpit &amp; Health Diagnostics Engine:</span> Serves as the central command dashboard. It displays real-time aggregated metrics across the garage (Vehicle Count, Total Fuel Expense, Total Service Expense, Average Fleet Mileage) and executes the rule-based 0–100 Vehicle Health diagnostic scan with actionable maintenance recommendations.</li>
      <li><span class="bold-label">Mileage Analytics &amp; Fuel Log:</span> Enables owners to log odometer readings, fuel quantities (L), unit fuel prices, and fuel station names. It features a live estimated mileage calculation badge upon text input and renders interactive expense breakdown charts via MPAndroidChart.</li>
      <li><span class="bold-label">Smart Maintenance Scheduler &amp; Reminder Hub:</span> Tracks scheduled preventative maintenance routines (Engine Oil, Brake Pads, Air Filter, Tyre Replacement, General Servicing) based on date deadlines and odometer targets. It schedules exact local push notifications using <code>AlarmManager</code> without internet access.</li>
      <li><span class="bold-label">Digital Document Wallet &amp; Local PDF Generator:</span> Stores statutory compliance records (Insurance, PUC, Registration Certificate, Driving Licence) with real-time color-coded expiration badges. It compiles vehicle specifications, odometer logs, service histories, and diagnostic statuses into a shareable A4 PDF report using Android's native <code>PdfDocument</code> engine.</li>
    </ol>

    <div class="section-heading">7. SQLite and Database Connectivity</div>
    <p><span class="bold-label">A. SQLite (Local Storage via Room ORM)</span></p>
    <p>
      <span class="bold-label">Purpose:</span> Powers the core persistent storage layer across the application, allowing users to safely store vehicle profiles, fuel logs, service history, component states, and reminders completely offline. <span class="bold-label">Implementation:</span> Implemented via the <code>AppDatabase</code> class extending <code>RoomDatabase</code>, abstracting low-level SQLiteOpenHelper operations. Backed by a fixed thread pool <code>ExecutorService</code> for thread-safe asynchronous I/O. <span class="bold-label">Schema:</span> Primary tables include <code>vehicles</code>, <code>fuel_records</code>, <code>service_records</code>, <code>documents</code>, <code>maintenance_schedules</code>, <code>vehicle_components</code>, and <code>reminders</code>. <span class="bold-label">Fields (<code>vehicles</code> table):</span> <code>id</code> (INTEGER PK AUTOINCREMENT), <code>name</code> (TEXT NOT NULL), <code>company</code> (TEXT NOT NULL), <code>model</code> (TEXT NOT NULL), <code>registrationNumber</code> (TEXT NOT NULL), <code>vehicleType</code> (TEXT), <code>fuelType</code> (TEXT), <code>purchaseDate</code> (TEXT), <code>currentOdometer</code> (INTEGER NOT NULL). <span class="bold-label">Operations:</span> Supports full ACID CRUD transactions (Insert, Query, Update, Delete) with compile-time verified SQL queries via <code>@Dao</code> interfaces (<code>VehicleDao.java</code>, <code>FuelRecordDao.java</code>) and cascading deletions (<code>onDelete = ForeignKey.CASCADE</code>).
    </p>

    <p><span class="bold-label">B. Background Notification &amp; PDF Document Engine</span></p>
    <p>
      <span class="bold-label">Purpose:</span> Provides dependable local reminder alerts and exports printable vehicle health records without third-party cloud infrastructure or network APIs. <span class="bold-label">Implementation:</span> Managed by <code>AlarmReceiver.java</code>, <code>NotificationHelper.java</code>, and <code>PdfReportGenerator.java</code>. <span class="bold-label">Architecture:</span> Interfaces with Android system <code>AlarmManager</code> using <code>PendingIntent</code> and <code>NotificationCompat.Builder</code> targeting system notification channels (<code>CHANNEL_ID = "motocare_reminders"</code>). <span class="bold-label">Operations:</span> Converts vehicle records and health evaluations into a multi-page A4 canvas via <code>PdfDocument</code>, writing the binary stream to scoped app storage and dispatching via Android's <code>FileProvider</code> (<code>content://</code> URI) with <code>Intent.ACTION_SEND</code>.
    </p>

    <div class="section-heading">8. Application Screenshots</div>
    <p>&bull; Open the application to view the custom dark-themed Dashboard.</p>

    <div class="phone-frame">
      <img src="${imgDashboard}" class="phone-img" alt="MotoCare Dashboard Screen">
    </div>
  </div>
  <div class="page-number">2</div>
</div>

<!-- ================= PAGE 3 ================= -->
<div class="page">
  <div class="content">
    <p>&bull; Navigate to "Add Vehicle" to register a new automobile or motorcycle with odometer validation.</p>
    <div class="phone-frame">
      <img src="${imgAddVehicle}" class="phone-img-half" alt="Add Vehicle Screen">
    </div>

    <p style="margin-top: 10px;">&bull; Open "Vehicle Health Diagnostics" to inspect the 0–100 diagnostic score, component status, and automated maintenance recommendations.</p>
    <div class="phone-frame">
      <img src="${imgHealthDoc}" class="phone-img-half" alt="Vehicle Health Diagnostics Screen">
    </div>
  </div>
  <div class="page-number">3</div>
</div>

<!-- ================= PAGE 4 ================= -->
<div class="page">
  <div class="content">
    <p>&bull; Open "Add Fuel Refill" to record fuel consumption and view the live mileage estimator badge.</p>
    <div class="phone-frame">
      <img src="${imgAddFuel}" class="phone-img-half" alt="Add Fuel Refill Screen">
    </div>

    <p style="margin-top: 10px;">&bull; Click on "Fuel History &amp; Mileage Analytics" to inspect chronological refill logs and MPAndroidChart expenditure distribution.</p>
    <div class="phone-frame">
      <img src="${imgFuelHistory}" class="phone-img-half" alt="Fuel History Screen">
    </div>
  </div>
  <div class="page-number">4</div>
</div>

<!-- ================= PAGE 5 ================= -->
<div class="page">
  <div class="content">
    <p>&bull; Navigate to "Add Service Record" to record maintenance costs, garage details, and replacement parts.</p>
    <div class="phone-frame">
      <img src="${imgAddService}" class="phone-img-half" alt="Add Service Screen">
    </div>

    <p style="margin-top: 10px;">&bull; Open "Vehicle Service History" to review chronological maintenance timelines and warranty logs.</p>
    <div class="phone-frame">
      <img src="${imgServiceHistory}" class="phone-img-half" alt="Service History Screen">
    </div>
  </div>
  <div class="page-number">5</div>
</div>

<!-- ================= PAGE 6 ================= -->
<div class="page">
  <div class="content">
    <div class="section-heading">9. Testing and Results</div>
    <ul>
      <li><span class="bold-label">UI Testing:</span> Validated XML layouts across different screen sizes (smartphones, foldables, and tablets). NestedScrollView and RecyclerView operate cleanly without clipping, element overlap, or layout stutter.</li>
      <li><span class="bold-label">Database Testing:</span> Successfully committed local records to SQLite via Room DAOs. Verified that foreign key cascading deletions (<code>onDelete = CASCADE</code>) clean child records properly upon vehicle deletion, and verified data persistence across application restarts and cold reboots.</li>
      <li><span class="bold-label">Calculation &amp; Engine Testing:</span> Verified mathematical accuracy of <code>MileageCalculator</code> formula across edge cases (single fill, non-consecutive fills, zero volume) and verified the multi-factor scoring logic of <code>VehicleHealthCalculator</code>.</li>
      <li><span class="bold-label">PDF Export &amp; Alarm Testing:</span> Verified successful byte generation of vehicle PDF reports via native <code>PdfDocument</code> and verified prompt firing of local notifications on target AlarmManager schedules.</li>
    </ul>

    <div class="section-heading">10. Conclusion and Limitations</div>
    <p>
      <span class="bold-label">Conclusion:</span> MotoCare successfully fulfills the CA3 Mobile Application Development requirements by delivering a functional, multi-screen application featuring robust local SQLite (Room) persistence, mathematical calculation engines, local alarm notifications, and native PDF generation alongside a custom-designed Material Design 3 user interface.
    </p>
    <p>
      <span class="bold-label">Limitations:</span> The current implementation operates strictly offline on a single device without multi-device cloud synchronization (e.g., Firebase or REST backend). Future iterations could implement an encrypted cloud backup sync and Bluetooth OBD-II scanner integration for real-time live ECU telemetry.
    </p>

    <div class="code-title">&bull; MainActivity.java</div>
    <div class="code-block">${escapeHtml(javaPage6)}</div>
  </div>
  <div class="page-number">6</div>
</div>

<!-- ================= PAGE 7 ================= -->
<div class="page">
  <div class="content">
    <div class="code-block">${escapeHtml(javaPage7)}</div>

    <div class="code-title">&bull; activity_main.xml</div>
    <div class="code-block">${escapeHtml(xmlPage7)}</div>
  </div>
  <div class="page-number">7</div>
</div>

<!-- ================= PAGE 8 ================= -->
<div class="page">
  <div class="content">
    <div class="code-block">${escapeHtml(xmlPage8)}</div>
  </div>
  <div class="page-number">8</div>
</div>

<!-- ================= PAGE 9 ================= -->
<div class="page">
  <div class="content">
    <div class="code-block">${escapeHtml(xmlPage9)}</div>
  </div>
  <div class="page-number">9</div>
</div>

<!-- ================= PAGE 10 ================= -->
<div class="page">
  <div class="content">
    <div class="code-block">${escapeHtml(xmlPage10)}</div>
  </div>
  <div class="page-number">10</div>
</div>

<!-- ================= PAGE 11 ================= -->
<div class="page">
  <div class="content">
    <div class="code-block">${escapeHtml(xmlPage11)}</div>
  </div>
  <div class="page-number">11</div>
</div>

</body>
</html>
`;

fs.writeFileSync('CA3_Report_MotoCare.html', htmlContent, 'utf8');
console.log('Successfully generated CA3_Report_MotoCare.html (Size:', htmlContent.length, 'bytes)');
