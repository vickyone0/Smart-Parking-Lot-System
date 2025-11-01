package com.smartparking.model;

/**
 * Represents a parking transaction (entry and exit)
 */
public class ParkingTransaction {
    private String transactionId;
    private String licensePlate;
    private VehicleType vehicleType;
    private String parkingSpotId;
    private long entryTime;
    private Long exitTime;
    private double fee;
    private TransactionStatus status;
    
    public ParkingTransaction(String transactionId, String licensePlate, 
                             VehicleType vehicleType, String parkingSpotId, long entryTime) {
        this.transactionId = transactionId;
        this.licensePlate = licensePlate;
        this.vehicleType = vehicleType;
        this.parkingSpotId = parkingSpotId;
        this.entryTime = entryTime;
        this.status = TransactionStatus.ACTIVE;
    }
    
    public String getTransactionId() {
        return transactionId;
    }
    
    public String getLicensePlate() {
        return licensePlate;
    }
    
    public VehicleType getVehicleType() {
        return vehicleType;
    }
    
    public String getParkingSpotId() {
        return parkingSpotId;
    }
    
    public long getEntryTime() {
        return entryTime;
    }
    
    public Long getExitTime() {
        return exitTime;
    }
    
    public void setExitTime(Long exitTime) {
        this.exitTime = exitTime;
    }
    
    public double getFee() {
        return fee;
    }
    
    public void setFee(double fee) {
        this.fee = fee;
    }
    
    public TransactionStatus getStatus() {
        return status;
    }
    
    public void setStatus(TransactionStatus status) {
        this.status = status;
    }
    
    public long getDurationInHours() {
        if (exitTime == null) {
            return (System.currentTimeMillis() - entryTime) / (1000 * 60 * 60);
        }
        return (exitTime - entryTime) / (1000 * 60 * 60);
    }
    
    public long getDurationInMinutes() {
        if (exitTime == null) {
            return (System.currentTimeMillis() - entryTime) / (1000 * 60);
        }
        return (exitTime - entryTime) / (1000 * 60);
    }
    
    @Override
    public String toString() {
        return "ParkingTransaction{" +
                "transactionId='" + transactionId + '\'' +
                ", licensePlate='" + licensePlate + '\'' +
                ", vehicleType=" + vehicleType +
                ", parkingSpotId='" + parkingSpotId + '\'' +
                ", entryTime=" + entryTime +
                ", exitTime=" + exitTime +
                ", fee=" + fee +
                ", status=" + status +
                '}';
    }
}

