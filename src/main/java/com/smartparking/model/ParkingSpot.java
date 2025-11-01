package com.smartparking.model;

/**
 * Represents a single parking spot in the parking lot
 */
public class ParkingSpot {
    private String spotId;
    private String floorId;
    private SpotType spotType;
    private boolean isOccupied;
    private String occupiedBy; // License plate of vehicle occupying this spot
    private long occupiedAt;
    
    public ParkingSpot(String spotId, String floorId, SpotType spotType) {
        this.spotId = spotId;
        this.floorId = floorId;
        this.spotType = spotType;
        this.isOccupied = false;
    }
    
    public String getSpotId() {
        return spotId;
    }
    
    public String getFloorId() {
        return floorId;
    }
    
    public SpotType getSpotType() {
        return spotType;
    }
    
    public boolean isOccupied() {
        return isOccupied;
    }
    
    public void setOccupied(boolean occupied) {
        isOccupied = occupied;
    }
    
    public String getOccupiedBy() {
        return occupiedBy;
    }
    
    public void setOccupiedBy(String occupiedBy) {
        this.occupiedBy = occupiedBy;
    }
    
    public long getOccupiedAt() {
        return occupiedAt;
    }
    
    public void setOccupiedAt(long occupiedAt) {
        this.occupiedAt = occupiedAt;
    }
    
    /**
     * Occupies the spot with a vehicle
     */
    public void occupy(String licensePlate, long timestamp) {
        this.isOccupied = true;
        this.occupiedBy = licensePlate;
        this.occupiedAt = timestamp;
    }
    
    /**
     * Frees the spot
     */
    public void free() {
        this.isOccupied = false;
        this.occupiedBy = null;
        this.occupiedAt = 0;
    }
    
    @Override
    public String toString() {
        return "ParkingSpot{" +
                "spotId='" + spotId + '\'' +
                ", floorId='" + floorId + '\'' +
                ", spotType=" + spotType +
                ", isOccupied=" + isOccupied +
                ", occupiedBy='" + occupiedBy + '\'' +
                '}';
    }
}

