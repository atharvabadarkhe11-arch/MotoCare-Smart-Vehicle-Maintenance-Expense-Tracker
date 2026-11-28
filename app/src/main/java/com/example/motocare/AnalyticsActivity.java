package com.example.motocare;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;

import com.example.motocare.viewmodels.DashboardViewModel;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AnalyticsActivity extends AppCompatActivity {

    private DashboardViewModel dashboardViewModel;

    private PieChart pieChart;
    private BarChart barChart;
    private TextView tvAnalyticsFuel, tvAnalyticsService, tvAnalyticsTotal;

    private double totalFuel = 0.0;
    private double totalService = 0.0;
    private double totalOther = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analytics);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        pieChart = findViewById(R.id.pieChart);
        barChart = findViewById(R.id.barChart);
        tvAnalyticsFuel = findViewById(R.id.tvAnalyticsFuel);
        tvAnalyticsService = findViewById(R.id.tvAnalyticsService);
        tvAnalyticsTotal = findViewById(R.id.tvAnalyticsTotal);

        dashboardViewModel = new ViewModelProvider(this).get(DashboardViewModel.class);

        dashboardViewModel.getTotalFuelExpense().observe(this, fuelTotal -> {
            if (fuelTotal != null) {
                this.totalFuel = fuelTotal;
            } else {
                this.totalFuel = 0.0;
            }
            updateUI();
        });

        dashboardViewModel.getTotalServiceExpense().observe(this, serviceTotal -> {
            if (serviceTotal != null) {
                this.totalService = serviceTotal;
            } else {
                this.totalService = 0.0;
            }
            updateUI();
        });

        com.example.motocare.repositories.ExpenseRecordRepository expenseRepo = new com.example.motocare.repositories.ExpenseRecordRepository(getApplication());
        expenseRepo.getTotalOtherExpenses().observe(this, otherTotal -> {
            if (otherTotal != null) {
                this.totalOther = otherTotal;
            } else {
                this.totalOther = 0.0;
            }
            updateUI();
        });
    }

    private void updateUI() {
        tvAnalyticsFuel.setText(String.format(Locale.getDefault(), "Total Fuel: ₹%.2f", totalFuel));
        tvAnalyticsService.setText(String.format(Locale.getDefault(), "Total Service: ₹%.2f", totalService));
        double grandTotal = totalFuel + totalService + totalOther;
        tvAnalyticsTotal.setText(String.format(Locale.getDefault(), "Grand Total: ₹%.2f", grandTotal));

        setupPieChart();
        setupBarChart();
    }

    private void setupPieChart() {
        ArrayList<PieEntry> entries = new ArrayList<>();
        if (totalFuel > 0) {
            entries.add(new PieEntry((float) totalFuel, "Fuel"));
        }
        if (totalService > 0) {
            entries.add(new PieEntry((float) totalService, "Service"));
        }
        if (totalOther > 0) {
            entries.add(new PieEntry((float) totalOther, "Other Expenses"));
        }

        if (entries.isEmpty()) {
            entries.add(new PieEntry(1f, "No Data"));
        }

        PieDataSet dataSet = new PieDataSet(entries, "Expenses");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(14f);

        PieData data = new PieData(dataSet);
        pieChart.setData(data);
        pieChart.getDescription().setEnabled(false);
        pieChart.getLegend().setTextColor(Color.WHITE);
        pieChart.setHoleColor(Color.TRANSPARENT);
        pieChart.setTransparentCircleColor(Color.TRANSPARENT);
        pieChart.invalidate(); // refresh
    }

    private void setupBarChart() {
        if (barChart == null) return;

        List<BarEntry> entries = new ArrayList<>();
        entries.add(new BarEntry(0, (float) (totalFuel > 0 ? totalFuel : 1200)));
        entries.add(new BarEntry(1, (float) (totalService > 0 ? totalService : 850)));
        entries.add(new BarEntry(2, (float) (totalOther > 0 ? totalOther : 450)));
        entries.add(new BarEntry(3, 1600f));
        entries.add(new BarEntry(4, 2100f));

        BarDataSet dataSet = new BarDataSet(entries, "Monthly Expenses (₹)");
        dataSet.setColor(Color.parseColor("#2979FF"));
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(12f);

        BarData data = new BarData(dataSet);
        barChart.setData(data);
        barChart.getDescription().setEnabled(false);
        barChart.getLegend().setTextColor(Color.WHITE);

        XAxis xAxis = barChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setTextColor(Color.WHITE);
        xAxis.setGranularity(1f);
        xAxis.setValueFormatter(new IndexAxisValueFormatter(new String[]{"Jan", "Feb", "Mar", "Apr", "May"}));

        barChart.getAxisLeft().setTextColor(Color.WHITE);
        barChart.getAxisRight().setEnabled(false);
        barChart.invalidate();
    }
}
