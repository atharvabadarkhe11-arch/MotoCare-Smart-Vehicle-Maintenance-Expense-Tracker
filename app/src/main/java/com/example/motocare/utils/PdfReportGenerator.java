package com.example.motocare.utils;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;

import com.example.motocare.entities.Document;
import com.example.motocare.entities.FuelRecord;
import com.example.motocare.entities.ServiceRecord;
import com.example.motocare.entities.Vehicle;

import java.io.File;
import java.io.FileOutputStream;
import java.util.List;
import java.util.Locale;

public class PdfReportGenerator {

    public static File generateVehicleReport(Context context,
                                               Vehicle vehicle,
                                               List<FuelRecord> fuelRecords,
                                               List<ServiceRecord> serviceRecords,
                                               List<Document> documents) throws Exception {

        PdfDocument pdfDocument = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create(); // A4 size
        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        Paint headerPaint = new Paint();
        headerPaint.setColor(Color.parseColor("#1E293B"));
        headerPaint.setTextSize(20f);
        headerPaint.setFakeBoldText(true);

        Paint subHeaderPaint = new Paint();
        subHeaderPaint.setColor(Color.parseColor("#2563EB"));
        subHeaderPaint.setTextSize(14f);
        subHeaderPaint.setFakeBoldText(true);

        Paint textPaint = new Paint();
        textPaint.setColor(Color.parseColor("#0F172A"));
        textPaint.setTextSize(11f);

        Paint linePaint = new Paint();
        linePaint.setColor(Color.parseColor("#CBD5E1"));
        linePaint.setStrokeWidth(1f);

        int y = 40;

        // Title Header
        canvas.drawText("MOTOCARE VEHICLE HEALTH & EXPENSE REPORT", 40, y, headerPaint);
        y += 25;
        canvas.drawLine(40, y, 555, y, linePaint);
        y += 25;

        // Vehicle Summary
        if (vehicle != null) {
            canvas.drawText("1. VEHICLE DETAILS", 40, y, subHeaderPaint);
            y += 18;
            canvas.drawText("Vehicle Name: " + vehicle.getName() + " (" + vehicle.getModel() + ")", 50, y, textPaint);
            y += 15;
            canvas.drawText("Registration Number: " + vehicle.getRegistrationNumber(), 50, y, textPaint);
            y += 15;
            canvas.drawText("Type: " + vehicle.getVehicleType() + " | Fuel: " + vehicle.getFuelType(), 50, y, textPaint);
            y += 15;
            canvas.drawText("Current Odometer: " + vehicle.getCurrentOdometer() + " km", 50, y, textPaint);
            y += 25;
        }

        // Fuel Summary
        canvas.drawText("2. FUEL & MILEAGE SUMMARY", 40, y, subHeaderPaint);
        y += 18;
        if (fuelRecords != null && !fuelRecords.isEmpty()) {
            MileageAnalyticsCalculator.MileageStats stats = MileageAnalyticsCalculator.calculateDetailedStats(fuelRecords);
            canvas.drawText(String.format(Locale.getDefault(), "Total Fuel Expenses: ₹%.2f", stats.totalCost), 50, y, textPaint);
            y += 15;
            canvas.drawText(String.format(Locale.getDefault(), "Calculated Average Mileage: %.1f km/l", stats.averageMileage), 50, y, textPaint);
            y += 15;
            canvas.drawText(String.format(Locale.getDefault(), "Estimated Cost Per KM: ₹%.2f / km", stats.costPerKm), 50, y, textPaint);
            y += 25;
        } else {
            canvas.drawText("No fuel records found.", 50, y, textPaint);
            y += 25;
        }

        // Service Summary
        canvas.drawText("3. SERVICE & MAINTENANCE SUMMARY", 40, y, subHeaderPaint);
        y += 18;
        if (serviceRecords != null && !serviceRecords.isEmpty()) {
            double totalService = 0.0;
            for (ServiceRecord s : serviceRecords) totalService += s.getServiceCost();
            canvas.drawText(String.format(Locale.getDefault(), "Total Service Expenses: ₹%.2f", totalService), 50, y, textPaint);
            y += 15;
            canvas.drawText("Total Service Visits: " + serviceRecords.size(), 50, y, textPaint);
            y += 25;
        } else {
            canvas.drawText("No service records found.", 50, y, textPaint);
            y += 25;
        }

        // Documents
        canvas.drawText("4. DOCUMENTS & EXPIRY STATUS", 40, y, subHeaderPaint);
        y += 18;
        if (documents != null && !documents.isEmpty()) {
            for (Document doc : documents) {
                canvas.drawText("• " + doc.getDocumentType() + " - Expiry: " + doc.getExpiryDate() + " (No: " + (doc.getDocumentNumber() != null ? doc.getDocumentNumber() : "N/A") + ")", 50, y, textPaint);
                y += 15;
            }
        } else {
            canvas.drawText("No document records found.", 50, y, textPaint);
        }

        pdfDocument.finishPage(page);

        File reportsDir = new File(context.getExternalFilesDir(null), "pdf_reports");
        if (!reportsDir.exists()) {
            reportsDir.mkdirs();
        }

        String fileName = "MotoCare_Report_" + (vehicle != null ? vehicle.getName().replaceAll("\\s+", "_") : "Summary") + "_" + System.currentTimeMillis() + ".pdf";
        File pdfFile = new File(reportsDir, fileName);

        FileOutputStream fos = new FileOutputStream(pdfFile);
        pdfDocument.writeTo(fos);
        pdfDocument.close();
        fos.close();

        return pdfFile;
    }
}
