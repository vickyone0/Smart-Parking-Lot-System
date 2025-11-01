package com.smartparking.model;

import java.util.List;

/**
 * Represents a floor in the parking lot
 */
public class Floor {
    private String floorId;
    private String floorNumber;
    private List<ParkingSpot> spots;
    
    public Floor(String floorId, String floorNumber, List<ParkingSpot> spots) {
        this.floorId = floorId;
        this.floorNumber = floorNumber;
        this.spots = spots;
    }
    
    public String getFloorId() {
        return floorId;
    }
    
    public String getFloorNumber() {
        return floorNumber;
    }
    
    public List<ParkingSpot> getSpots() {
        return spots;
    }
    
    public int getAvailableSpotsCount() {
        return (int) spots.stream()
                .filter(spot -> !spot.isOccupied())
                .count();
    }
    
    public int getTotalSpotsCount() {
        return spots.size();
    }
}

