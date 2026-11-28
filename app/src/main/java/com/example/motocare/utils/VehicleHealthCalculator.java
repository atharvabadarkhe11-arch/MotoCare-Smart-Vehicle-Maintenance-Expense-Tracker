package com.example.motocare.utils;

import com.example.motocare.entities.Document;
import com.example.motocare.entities.MaintenanceSchedule;
import com.example.motocare.entities.ServiceRecord;
import com.example.motocare.entities.Vehicle;
import com.example.motocare.entities.VehicleComponent;
import com.example.motocare.entities.VehicleHealthHistory;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class VehicleHealthCalculator {

    public static class HealthResult {
        public int score;
        public String statusLabel; // Excellent, Good, Average, Needs Attention
        public List<String> recommendations;
        public int statusColorHex;

        public HealthResult(int score, String statusLabel, List<String> recommendations, int statusColorHex) {
            this.score = score;
            this.statusLabel = statusLabel;
            this.recommendations = recommendations;
            this.statusColorHex = statusColorHex;
        }
    }

    public static HealthResult calculateHealth(Vehicle vehicle,
                                               List<Document> documents,
                                               List<ServiceRecord> services,
                                               List<MaintenanceSchedule> schedules,
                                               List<VehicleComponent> components) {
        int score = 100;
        List<String> recommendations = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        Date today = new Date();

        // 1. Check Document Expiry (Deduct up to 30 pts)
        if (documents != null) {
            for (Document doc : documents) {
                try {
                    if (doc.getExpiryDate() != null) {
                        Date exp = sdf.parse(doc.getExpiryDate());
                        if (exp != null && exp.before(today)) {
                            score -= 15;
                            recommendations.add("Critical: " + doc.getDocumentType() + " has expired! Renew immediately.");
                        } else if (exp != null) {
                            long diffDays = (exp.getTime() - today.getTime()) / (1000 * 60 * 60 * 24);
                            if (diffDays <= 30) {
                                score -= 5;
                                recommendations.add("Warning: " + doc.getDocumentType() + " expires in " + diffDays + " days.");
                            }
                        }
                    }
                } catch (Exception ignored) {}
            }
        }

        // 2. Check Overdue Maintenance Schedules (Deduct up to 25 pts)
        if (schedules != null) {
            int overdueCount = 0;
            for (MaintenanceSchedule ms : schedules) {
                if (!ms.isCompleted()) {
                    if (ms.isOverdue() || (vehicle != null && ms.getDueOdometer() > 0 && vehicle.getCurrentOdometer() >= ms.getDueOdometer())) {
                        overdueCount++;
                        recommendations.add("Maintenance Overdue: " + ms.getTaskName());
                    }
                }
            }
            score -= (overdueCount * 8);
        }

        // 3. Check Service History Frequency (Deduct up to 20 pts)
        if (services == null || services.isEmpty()) {
            score -= 15;
            recommendations.add("Service Log: No service history recorded for this vehicle.");
        } else {
            ServiceRecord latestService = services.get(0);
            try {
                if (latestService.getServiceDate() != null) {
                    Date lastSvcDate = sdf.parse(latestService.getServiceDate());
                    if (lastSvcDate != null) {
                        long daysSinceSvc = (today.getTime() - lastSvcDate.getTime()) / (1000 * 60 * 60 * 24);
                        if (daysSinceSvc > 180) { // 6 months
                            score -= 10;
                            recommendations.add("Service Log: Last service was over " + (daysSinceSvc / 30) + " months ago.");
                        }
                    }
                }
            } catch (Exception ignored) {}
        }

        // 4. Check Component Condition (Tyres & Battery) (Deduct up to 25 pts)
        if (components != null) {
            for (VehicleComponent comp : components) {
                if ("Poor".equalsIgnoreCase(comp.getCondition()) || "Needs Replacement".equalsIgnoreCase(comp.getCondition())) {
                    score -= 10;
                    recommendations.add("Component Warning: " + comp.getComponentType() + " (" + comp.getBrand() + ") needs replacement.");
                }
            }
        }

        // Bound score between 0 and 100
        if (score > 100) score = 100;
        if (score < 0) score = 0;

        String label;
        int colorHex;
        if (score >= 85) {
            label = "Excellent";
            colorHex = 0xFF22C55E; // Green
        } else if (score >= 70) {
            label = "Good";
            colorHex = 0xFF3B82F6; // Blue
        } else if (score >= 50) {
            label = "Average";
            colorHex = 0xFFF59E0B; // Amber
        } else {
            label = "Needs Attention";
            colorHex = 0xFFEF4444; // Red
        }

        if (recommendations.isEmpty()) {
            recommendations.add("Your vehicle is in top condition! Keep up regular maintenance.");
        }

        return new HealthResult(score, label, recommendations, colorHex);
    }
}
