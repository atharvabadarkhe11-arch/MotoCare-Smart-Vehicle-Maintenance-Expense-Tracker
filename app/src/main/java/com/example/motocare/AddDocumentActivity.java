package com.example.motocare;

import android.app.DatePickerDialog;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.motocare.entities.Document;
import com.example.motocare.entities.Reminder;
import com.example.motocare.notifications.NotificationHelper;
import com.example.motocare.repositories.DocumentRepository;
import com.example.motocare.repositories.ReminderRepository;
import com.google.android.material.textfield.TextInputEditText;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AddDocumentActivity extends AppCompatActivity {

    private int vehicleId;
    private DocumentRepository documentRepository;
    private ReminderRepository reminderRepository;

    private AutoCompleteTextView actvDocType;
    private TextInputEditText etDocNumber, etIssueDate, etExpiryDate, etDocNotes;
    private TextView tvAttachedFileName;

    private String selectedFilePath = null;
    private ActivityResultLauncher<String> filePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_document);

        vehicleId = getIntent().getIntExtra("VEHICLE_ID", -1);
        if (vehicleId == -1) {
            Toast.makeText(this, "Error loading vehicle", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        documentRepository = new DocumentRepository(getApplication());
        reminderRepository = new ReminderRepository(getApplication());

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        actvDocType = findViewById(R.id.actvDocType);
        etDocNumber = findViewById(R.id.etDocNumber);
        etIssueDate = findViewById(R.id.etIssueDate);
        etExpiryDate = findViewById(R.id.etExpiryDate);
        etDocNotes = findViewById(R.id.etDocNotes);
        tvAttachedFileName = findViewById(R.id.tvAttachedFileName);

        Button btnAttachFile = findViewById(R.id.btnAttachFile);
        Button btnSaveDoc = findViewById(R.id.btnSaveDoc);

        filePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        saveFileLocally(uri);
                    }
                }
        );

        btnAttachFile.setOnClickListener(v -> filePickerLauncher.launch("*/*"));

        setupDocTypeDropdown();
        setupDatePickers();

        btnSaveDoc.setOnClickListener(v -> saveDocument());
    }

    private void saveFileLocally(Uri uri) {
        try {
            File docsDir = new File(getFilesDir(), "documents");
            if (!docsDir.exists()) {
                docsDir.mkdirs();
            }

            String fileName = "doc_" + System.currentTimeMillis();
            File destFile = new File(docsDir, fileName);

            try (InputStream is = getContentResolver().openInputStream(uri);
                 OutputStream os = new FileOutputStream(destFile)) {
                byte[] buffer = new byte[1024];
                int length;
                while ((length = is.read(buffer)) > 0) {
                    os.write(buffer, 0, length);
                }
            }

            selectedFilePath = destFile.getAbsolutePath();
            tvAttachedFileName.setText("Attached File: " + destFile.getName());
            Toast.makeText(this, "File Attached Successfully", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Failed to attach file: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void setupDocTypeDropdown() {
        String[] docTypes = new String[]{"Insurance", "PUC Certificate", "RC Book", "Driving License", "Other"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                R.layout.spinner_dropdown_item,
                docTypes
        );
        actvDocType.setAdapter(adapter);
    }

    private void setupDatePickers() {
        Calendar calendar = Calendar.getInstance();

        etIssueDate.setOnClickListener(v -> showDatePicker(etIssueDate, calendar));
        etExpiryDate.setOnClickListener(v -> showDatePicker(etExpiryDate, calendar));
    }

    private void showDatePicker(TextInputEditText editText, Calendar calendar) {
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                R.style.CustomDatePickerDialogTheme,
                (view, year1, month1, dayOfMonth) -> {
                    String selectedDate = String.format(Locale.getDefault(), "%02d/%02d/%d", dayOfMonth, month1 + 1, year1);
                    editText.setText(selectedDate);
                },
                year, month, day
        );
        datePickerDialog.show();
    }

    private void saveDocument() {
        String type = actvDocType.getText().toString().trim();
        String number = etDocNumber.getText().toString().trim();
        String issueDate = etIssueDate.getText().toString().trim();
        String expiryDate = etExpiryDate.getText().toString().trim();
        String notes = etDocNotes.getText().toString().trim();

        if (TextUtils.isEmpty(type) || TextUtils.isEmpty(expiryDate)) {
            Toast.makeText(this, "Type and Expiry Date are required", Toast.LENGTH_SHORT).show();
            return;
        }

        Document doc = new Document();
        doc.setVehicleId(vehicleId);
        doc.setDocumentType(type);
        doc.setDocumentNumber(number);
        doc.setIssueDate(issueDate);
        doc.setExpiryDate(expiryDate);
        doc.setNotes(notes);
        doc.setFilePath(selectedFilePath);

        documentRepository.insert(doc);

        // Auto-Schedule Renewal Reminder & Push Notification
        scheduleDocumentExpiryNotification(type, number, expiryDate);

        Toast.makeText(this, "Document saved & Renewal Reminder scheduled!", Toast.LENGTH_LONG).show();
        finish();
    }

    private void scheduleDocumentExpiryNotification(String type, String number, String expiryDate) {
        int notificationId = (int) System.currentTimeMillis();
        String title = "Renew " + type;
        String desc = "Your " + type + " (No: " + (TextUtils.isEmpty(number) ? "N/A" : number) + ") expires on " + expiryDate + ". Please renew it!";

        // 1. Schedule local Alarm Notification
        NotificationHelper.scheduleReminder(
                this,
                notificationId,
                title,
                desc,
                expiryDate
        );

        // Check if date is in the past/today, trigger alarm for today
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            Date expDate = sdf.parse(expiryDate);
            if (expDate != null && expDate.before(new Date())) {
                String todayStr = sdf.format(new Date());
                NotificationHelper.scheduleReminder(this, notificationId + 1, "EXPIRED: " + type, desc, todayStr);
            }
        } catch (Exception ignored) {}

        // 2. Insert auto-generated Reminder record into Room DB
        Reminder autoReminder = new Reminder();
        autoReminder.setVehicleId(vehicleId);
        autoReminder.setTitle(title);
        autoReminder.setDescription(desc);
        autoReminder.setReminderDate(expiryDate);
        autoReminder.setReminderType(type.contains("PUC") ? "PUC" : (type.contains("Insurance") ? "Insurance" : "Document"));
        autoReminder.setCompleted(false);

        reminderRepository.insert(autoReminder);
    }
}
