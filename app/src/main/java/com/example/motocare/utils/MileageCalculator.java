package com.example.motocare.utils;

import com.example.motocare.entities.FuelRecord;

import java.util.List;

public class MileageCalculator {

    public static double calculateAverageMileage(List<FuelRecord> records) {
        if (records == null || records.size() < 2) {
            return 0.0;
        }

        // Assuming records are ordered by Odometer DESC or ASC, let's just find max and min
        int minOdo = Integer.MAX_VALUE;
        int maxOdo = Integer.MIN_VALUE;
        double totalFuel = 0.0;

        // Find the record with min odometer to exclude its fuel from total consumption
        // because the fuel added initially is what got consumed up to the second fill.
        // Actually, the simplest formula:
        // total distance = maxOdo - minOdo
        // total fuel consumed = sum(all fuel) - fuel of the very last fill (maxOdo),
        // OR sum(all fuel) - fuel of the first fill (minOdo) depending on how you think about it.
        // If I fill today at 1000km (10L) and tomorrow at 1200km (10L). Distance = 200km.
        // Fuel consumed for that 200km is the 10L I filled at 1000km (or the 10L I filled at 1200km to top it up).
        // Let's use (maxOdo - minOdo) / (totalFuel - firstFillFuel) assuming they are full tanks.

        FuelRecord firstRecord = null;
        FuelRecord lastRecord = null;

        for (FuelRecord record : records) {
            if (record.getOdometerReading() < minOdo) {
                minOdo = record.getOdometerReading();
                firstRecord = record;
            }
            if (record.getOdometerReading() > maxOdo) {
                maxOdo = record.getOdometerReading();
                lastRecord = record;
            }
            totalFuel += record.getFuelQuantity();
        }

        if (firstRecord == null || maxOdo <= minOdo) {
            return 0.0;
        }

        double fuelConsumed = totalFuel - lastRecord.getFuelQuantity();
        // We exclude the fuel filled at maxOdo because it hasn't been consumed yet to travel any distance.

        if (fuelConsumed <= 0) {
            // fallback
            fuelConsumed = totalFuel;
        }

        return (maxOdo - minOdo) / fuelConsumed;
    }
}
