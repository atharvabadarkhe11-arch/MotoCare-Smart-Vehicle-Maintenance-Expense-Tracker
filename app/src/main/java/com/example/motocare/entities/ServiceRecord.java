package com.example.motocare.entities;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "service_records",
        foreignKeys = @ForeignKey(entity = Vehicle.class,
                parentColumns = "id",
                childColumns = "vehicleId",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index("vehicleId")})
public class ServiceRecord {

    @PrimaryKey(autoGenerate = true)
    private int id;
    private int vehicleId;
    private String serviceDate;
    private int odometerReading;
    private String serviceType;
    private String garageName;
    private double serviceCost;
    private String description;
    private String nextServiceDate;
    private int nextServiceOdometer;

    public ServiceRecord() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getVehicleId() { return vehicleId; }
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }

    public String getServiceDate() { return serviceDate; }
    public void setServiceDate(String serviceDate) { this.serviceDate = serviceDate; }

    public int getOdometerReading() { return odometerReading; }
    public void setOdometerReading(int odometerReading) { this.odometerReading = odometerReading; }

    public String getServiceType() { return serviceType; }
    public void setServiceType(String serviceType) { this.serviceType = serviceType; }

    public String getGarageName() { return garageName; }
    public void setGarageName(String garageName) { this.garageName = garageName; }

    public double getServiceCost() { return serviceCost; }
    public void setServiceCost(double serviceCost) { this.serviceCost = serviceCost; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getNextServiceDate() { return nextServiceDate; }
    public void setNextServiceDate(String nextServiceDate) { this.nextServiceDate = nextServiceDate; }

    public int getNextServiceOdometer() { return nextServiceOdometer; }
    public void setNextServiceOdometer(int nextServiceOdometer) { this.nextServiceOdometer = nextServiceOdometer; }
}
