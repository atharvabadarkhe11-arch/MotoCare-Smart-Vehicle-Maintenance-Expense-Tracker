package com.example.motocare.entities;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "maintenance_schedules",
        foreignKeys = @ForeignKey(entity = Vehicle.class,
                parentColumns = "id",
                childColumns = "vehicleId",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index("vehicleId")})
public class MaintenanceSchedule {

    @PrimaryKey(autoGenerate = true)
    private int id;
    private int vehicleId;
    private String taskName; // Engine Oil, Air Filter, Brake Pads, Tyres, Battery, General Service, Chain Lube
    private int dueOdometer;
    private String dueDate;
    private boolean isOverdue;
    private boolean isCompleted;

    public MaintenanceSchedule() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getVehicleId() { return vehicleId; }
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }

    public String getTaskName() { return taskName; }
    public void setTaskName(String taskName) { this.taskName = taskName; }

    public int getDueOdometer() { return dueOdometer; }
    public void setDueOdometer(int dueOdometer) { this.dueOdometer = dueOdometer; }

    public String getDueDate() { return dueDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }

    public boolean isOverdue() { return isOverdue; }
    public void setOverdue(boolean overdue) { isOverdue = overdue; }

    public boolean isCompleted() { return isCompleted; }
    public void setCompleted(boolean completed) { isCompleted = completed; }
}
