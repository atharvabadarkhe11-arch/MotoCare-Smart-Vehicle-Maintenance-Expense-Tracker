package com.example.motocare;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.motocare.entities.ExpenseRecord;
import com.example.motocare.repositories.ExpenseRecordRepository;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Calendar;
import java.util.Locale;

public class AddExpenseActivity extends AppCompatActivity {

    private int vehicleId;
    private ExpenseRecordRepository repository;

    private AutoCompleteTextView actvCategory;
    private TextInputEditText etExpenseAmount, etExpenseDate, etExpenseNotes;
    private Button btnSaveExpense;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense);

        vehicleId = getIntent().getIntExtra("VEHICLE_ID", -1);
        if (vehicleId == -1) {
            Toast.makeText(this, "Error loading vehicle", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        repository = new ExpenseRecordRepository(getApplication());

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        actvCategory = findViewById(R.id.actvCategory);
        etExpenseAmount = findViewById(R.id.etExpenseAmount);
        etExpenseDate = findViewById(R.id.etExpenseDate);
        etExpenseNotes = findViewById(R.id.etExpenseNotes);
        btnSaveExpense = findViewById(R.id.btnSaveExpense);

        setupCategoryDropdown();
        setupDatePicker();

        btnSaveExpense.setOnClickListener(v -> saveExpense());
    }

    private void setupCategoryDropdown() {
        String[] categories = new String[]{"Parking", "Toll", "Washing", "Repairs", "Accessories", "Other"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                R.layout.spinner_dropdown_item,
                categories
        );
        actvCategory.setAdapter(adapter);
    }

    private void setupDatePicker() {
        Calendar calendar = Calendar.getInstance();

        etExpenseDate.setOnClickListener(v -> {
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    this,
                    R.style.CustomDatePickerDialogTheme,
                    (view, year1, month1, dayOfMonth) -> {
                        String selectedDate = String.format(Locale.getDefault(), "%02d/%02d/%d", dayOfMonth, month1 + 1, year1);
                        etExpenseDate.setText(selectedDate);
                    },
                    year, month, day
            );
            datePickerDialog.show();
        });
    }

    private void saveExpense() {
        String category = actvCategory.getText().toString().trim();
        String amountStr = etExpenseAmount.getText().toString().trim();
        String date = etExpenseDate.getText().toString().trim();
        String notes = etExpenseNotes.getText().toString().trim();

        if (TextUtils.isEmpty(category) || TextUtils.isEmpty(amountStr)) {
            Toast.makeText(this, "Category and Amount are required", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount = 0.0;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show();
            return;
        }

        ExpenseRecord expense = new ExpenseRecord();
        expense.setVehicleId(vehicleId);
        expense.setCategory(category);
        expense.setAmount(amount);
        expense.setDate(date);
        expense.setNotes(notes);

        repository.insert(expense);

        Toast.makeText(this, "Expense Saved", Toast.LENGTH_SHORT).show();
        finish();
    }
}
