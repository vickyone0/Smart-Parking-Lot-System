package com.smartparking.model;

/**
 * Represents a vehicle entering or exiting the parking lot
 */
public class Vehicle {
    private String licensePlate;
    private VehicleType vehicleType;
    private long entryTime;
    private long exitTime;
    private String parkingSpotId;
    
    public Vehicle(String licensePlate, VehicleType vehicleType) {
        this.licensePlate = licensePlate;
        this.vehicleType = vehicleType;
    }
    
    public String getLicensePlate() {
        return licensePlate;
    }
    
    public VehicleType getVehicleType() {
        return vehicleType;
    }
    
    public long getEntryTime() {
        return entryTime;
    }
    
    public void setEntryTime(long entryTime) {
        this.entryTime = entryTime;
    }
    
    public long getExitTime() {
        return exitTime;
    }
    
    public void setExitTime(long exitTime) {
        this.exitTime = exitTime;
    }
    
    public String getParkingSpotId() {
        return parkingSpotId;
    }
    
    public void setParkingSpotId(String parkingSpotId) {
        this.parkingSpotId = parkingSpotId;
    }
    
    @Override
    public String toString() {
        return "Vehicle{" +
                "licensePlate='" + licensePlate + '\'' +
                ", vehicleType=" + vehicleType +
                ", parkingSpotId='" + parkingSpotId + '\'' +
                '}';
    }
}

