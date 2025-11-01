package com.smartparking.model;

import java.util.List;

/**
 * Represents the entire parking lot with multiple floors
 */
public class ParkingLot {
    private String lotId;
    private String name;
    private List<Floor> floors;
    
    public ParkingLot(String lotId, String name, List<Floor> floors) {
        this.lotId = lotId;
        this.name = name;
        this.floors = floors;
    }
    
    public String getLotId() {
        return lotId;
    }
    
    public String getName() {
        return name;
    }
    
    public List<Floor> getFloors() {
        return floors;
    }
    
    public int getTotalSpotsCount() {
        return floors.stream()
                .mapToInt(Floor::getTotalSpotsCount)
                .sum();
    }
    
    public int getAvailableSpotsCount() {
        return floors.stream()
                .mapToInt(Floor::getAvailableSpotsCount)
                .sum();
    }
}

