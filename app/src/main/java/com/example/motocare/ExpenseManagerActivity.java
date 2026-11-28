package com.example.motocare;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.motocare.adapters.ExpenseAdapter;
import com.example.motocare.repositories.ExpenseRecordRepository;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.Locale;

public class ExpenseManagerActivity extends AppCompatActivity {

    private int vehicleId;
    private ExpenseRecordRepository repository;
    private ExpenseAdapter adapter;

    private TextView tvBudgetText;
    private LinearProgressIndicator progressBudget;
    private RecyclerView rvOtherExpenses;
    private FloatingActionButton fabAddExpense;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expense_manager);

        vehicleId = getIntent().getIntExtra("VEHICLE_ID", -1);
        if (vehicleId == -1) {
            Toast.makeText(this, "Error loading expenses", Toast.LENGTH_SHORT).show();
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

        tvBudgetText = findViewById(R.id.tvBudgetText);
        progressBudget = findViewById(R.id.progressBudget);
        rvOtherExpenses = findViewById(R.id.rvOtherExpenses);
        fabAddExpense = findViewById(R.id.fabAddExpense);

        repository = new ExpenseRecordRepository(getApplication());

        rvOtherExpenses.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ExpenseAdapter();
        rvOtherExpenses.setAdapter(adapter);

        loadExpenses();

        fabAddExpense.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddExpenseActivity.class);
            intent.putExtra("VEHICLE_ID", vehicleId);
            startActivity(intent);
        });
    }

    private void loadExpenses() {
        repository.getExpensesForVehicle(vehicleId).observe(this, expenses -> {
            if (expenses != null) {
                adapter.setExpenses(expenses);

                double totalOther = 0.0;
                for (com.example.motocare.entities.ExpenseRecord e : expenses) {
                    totalOther += e.getAmount();
                }

                double budgetLimit = 5000.0;
                int percent = (int) ((totalOther / budgetLimit) * 100);
                if (percent > 100) percent = 100;

                progressBudget.setProgress(percent);
                tvBudgetText.setText(String.format(Locale.getDefault(), "Spent: ₹%.2f / ₹%.0f", totalOther, budgetLimit));
            }
        });
    }
}
