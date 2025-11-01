package com.smartparking.service;

/**
 * Represents real-time parking availability information
 */
public class ParkingAvailability {
    private String lotId;
    private int totalSpots;
    private int availableSpots;
    private int occupiedSpots;
    private double occupancyRate;
    
    public ParkingAvailability(String lotId, int totalSpots, int availableSpots, int occupiedSpots) {
        this.lotId = lotId;
        this.totalSpots = totalSpots;
        this.availableSpots = availableSpots;
        this.occupiedSpots = occupiedSpots;
        this.occupancyRate = totalSpots > 0 ? (occupiedSpots * 100.0 / totalSpots) : 0;
    }
    
    public String getLotId() {
        return lotId;
    }
    
    public int getTotalSpots() {
        return totalSpots;
    }
    
    public int getAvailableSpots() {
        return availableSpots;
    }
    
    public int getOccupiedSpots() {
        return occupiedSpots;
    }
    
    public double getOccupancyRate() {
        return occupancyRate;
    }
    
    @Override
    public String toString() {
        return String.format("ParkingAvailability{lotId='%s', totalSpots=%d, availableSpots=%d, " +
                "occupiedSpots=%d, occupancyRate=%.2f%%}", 
                lotId, totalSpots, availableSpots, occupiedSpots, occupancyRate);
    }
}

