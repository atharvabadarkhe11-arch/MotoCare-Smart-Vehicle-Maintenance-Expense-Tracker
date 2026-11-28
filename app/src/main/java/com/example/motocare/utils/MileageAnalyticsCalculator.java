package com.example.motocare.utils;

import com.example.motocare.entities.FuelRecord;

import java.util.List;

public class MileageAnalyticsCalculator {

    public static class MileageStats {
        public double averageMileage;
        public double bestMileage;
        public double worstMileage;
        public double totalDistance;
        public double totalFuel;
        public double totalCost;
        public double costPerKm;

        public MileageStats() {
            this.averageMileage = 0.0;
            this.bestMileage = 0.0;
            this.worstMileage = 0.0;
            this.totalDistance = 0.0;
            this.totalFuel = 0.0;
            this.totalCost = 0.0;
            this.costPerKm = 0.0;
        }
    }

    public static MileageStats calculateDetailedStats(List<FuelRecord> records) {
        MileageStats stats = new MileageStats();
        if (records == null || records.isEmpty()) {
            return stats;
        }

        int minOdo = Integer.MAX_VALUE;
        int maxOdo = Integer.MIN_VALUE;

        double best = 0.0;
        double worst = Double.MAX_VALUE;

        for (int i = 0; i < records.size(); i++) {
            FuelRecord r = records.get(i);
            stats.totalFuel += r.getFuelQuantity();
            stats.totalCost += r.getTotalAmount();

            if (r.getOdometerReading() < minOdo) minOdo = r.getOdometerReading();
            if (r.getOdometerReading() > maxOdo) maxOdo = r.getOdometerReading();

            // Pairwise mileage calculation if consecutive records exist
            if (i < records.size() - 1) {
                FuelRecord prev = records.get(i + 1); // assuming ordered DESC
                int distance = r.getOdometerReading() - prev.getOdometerReading();
                if (distance > 0 && r.getFuelQuantity() > 0) {
                    double instanceMileage = distance / r.getFuelQuantity();
                    if (instanceMileage > best) best = instanceMileage;
                    if (instanceMileage < worst) worst = instanceMileage;
                }
            }
        }

        if (maxOdo > minOdo) {
            stats.totalDistance = maxOdo - minOdo;
        }

        stats.averageMileage = MileageCalculator.calculateAverageMileage(records);
        stats.bestMileage = (best > 0) ? best : stats.averageMileage;
        stats.worstMileage = (worst < Double.MAX_VALUE) ? worst : stats.averageMileage;

        if (stats.totalDistance > 0 && stats.totalCost > 0) {
            stats.costPerKm = stats.totalCost / stats.totalDistance;
        }

        return stats;
    }
}
