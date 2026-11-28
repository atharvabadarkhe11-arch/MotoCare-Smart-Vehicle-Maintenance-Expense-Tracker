package com.example.motocare.entities;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "fuel_records",
        foreignKeys = @ForeignKey(entity = Vehicle.class,
                parentColumns = "id",
                childColumns = "vehicleId",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index("vehicleId")})
public class FuelRecord {

    @PrimaryKey(autoGenerate = true)
    private int id;
    private int vehicleId;
    private String date;
    private double fuelQuantity;
    private double pricePerLitre;
    private double totalAmount;
    private int odometerReading;
    private String stationName;
    private boolean isFullTank;

    // Constructors, Getters and Setters
    public FuelRecord() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getVehicleId() { return vehicleId; }
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public double getFuelQuantity() { return fuelQuantity; }
    public void setFuelQuantity(double fuelQuantity) { this.fuelQuantity = fuelQuantity; }

    public double getPricePerLitre() { return pricePerLitre; }
    public void setPricePerLitre(double pricePerLitre) { this.pricePerLitre = pricePerLitre; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public int getOdometerReading() { return odometerReading; }
    public void setOdometerReading(int odometerReading) { this.odometerReading = odometerReading; }

    public String getStationName() { return stationName; }
    public void setStationName(String stationName) { this.stationName = stationName; }

    public boolean isFullTank() { return isFullTank; }
    public void setFullTank(boolean fullTank) { isFullTank = fullTank; }
}
