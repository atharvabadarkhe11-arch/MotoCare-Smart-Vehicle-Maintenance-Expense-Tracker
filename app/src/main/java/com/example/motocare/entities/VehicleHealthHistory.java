package com.example.motocare.entities;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "vehicle_health_history",
        foreignKeys = @ForeignKey(entity = Vehicle.class,
                parentColumns = "id",
                childColumns = "vehicleId",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index("vehicleId")})
public class VehicleHealthHistory {

    @PrimaryKey(autoGenerate = true)
    private int id;
    private int vehicleId;
    private int score; // 0 to 100
    private String statusLabel; // Excellent, Good, Average, Needs Attention
    private String dateCalculated;
    private String summaryRecommendations;

    public VehicleHealthHistory() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getVehicleId() { return vehicleId; }
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public String getStatusLabel() { return statusLabel; }
    public void setStatusLabel(String statusLabel) { this.statusLabel = statusLabel; }

    public String getDateCalculated() { return dateCalculated; }
    public void setDateCalculated(String dateCalculated) { this.dateCalculated = dateCalculated; }

    public String getSummaryRecommendations() { return summaryRecommendations; }
    public void setSummaryRecommendations(String summaryRecommendations) { this.summaryRecommendations = summaryRecommendations; }
}
