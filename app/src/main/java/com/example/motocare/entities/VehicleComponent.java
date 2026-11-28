package com.example.motocare.entities;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "vehicle_components",
        foreignKeys = @ForeignKey(entity = Vehicle.class,
                parentColumns = "id",
                childColumns = "vehicleId",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index("vehicleId")})
public class VehicleComponent {

    @PrimaryKey(autoGenerate = true)
    private int id;
    private int vehicleId;
    private String componentType; // TYRE or BATTERY
    private String brand;
    private String serialNumber;
    private String installDate;
    private int installOdometer;
    private String condition; // Excellent, Good, Fair, Poor, Needs Replacement
    private String warrantyExpiryDate;
    private double pressurePsi;

    public VehicleComponent() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getVehicleId() { return vehicleId; }
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }

    public String getComponentType() { return componentType; }
    public void setComponentType(String componentType) { this.componentType = componentType; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getSerialNumber() { return serialNumber; }
    public void setSerialNumber(String serialNumber) { this.serialNumber = serialNumber; }

    public String getInstallDate() { return installDate; }
    public void setInstallDate(String installDate) { this.installDate = installDate; }

    public int getInstallOdometer() { return installOdometer; }
    public void setInstallOdometer(int installOdometer) { this.installOdometer = installOdometer; }

    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }

    public String getWarrantyExpiryDate() { return warrantyExpiryDate; }
    public void setWarrantyExpiryDate(String warrantyExpiryDate) { this.warrantyExpiryDate = warrantyExpiryDate; }

    public double getPressurePsi() { return pressurePsi; }
    public void setPressurePsi(double pressurePsi) { this.pressurePsi = pressurePsi; }
}
