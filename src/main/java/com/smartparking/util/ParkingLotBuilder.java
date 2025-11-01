package com.smartparking.util;

import com.smartparking.model.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class to build parking lot configurations
 */
public class ParkingLotBuilder {
    
    /**
     * Creates a sample parking lot with multiple floors and spots
     */
    public static ParkingLot createSampleParkingLot() {
        String lotId = "LOT-001";
        String name = "Smart Parking Plaza";
        
        List<Floor> floors = new ArrayList<>();
        
        // Floor 1: Ground Floor - 50 spots
        floors.add(createFloor("FL-001", "Ground Floor", 10, 20, 15, 5));
        
        // Floor 2: First Floor - 60 spots
        floors.add(createFloor("FL-002", "First Floor", 12, 25, 18, 5));
        
        // Floor 3: Second Floor - 55 spots
        floors.add(createFloor("FL-003", "Second Floor", 10, 22, 18, 5));
        
        return new ParkingLot(lotId, name, floors);
    }
    
    /**
     * Creates a floor with specified number of each spot type
     */
    private static Floor createFloor(String floorId, String floorNumber, 
                                     int motorcycleSpots, int compactSpots, 
                                     int standardSpots, int largeSpots) {
        List<ParkingSpot> spots = new ArrayList<>();
        int spotCounter = 1;
        
        // Add motorcycle spots
        for (int i = 0; i < motorcycleSpots; i++) {
            String spotId = floorId + "-SPOT-" + String.format("%03d", spotCounter++);
            spots.add(new ParkingSpot(spotId, floorId, SpotType.MOTORCYCLE));
        }
        
        // Add compact car spots
        for (int i = 0; i < compactSpots; i++) {
            String spotId = floorId + "-SPOT-" + String.format("%03d", spotCounter++);
            spots.add(new ParkingSpot(spotId, floorId, SpotType.COMPACT));
        }
        
        // Add standard car spots
        for (int i = 0; i < standardSpots; i++) {
            String spotId = floorId + "-SPOT-" + String.format("%03d", spotCounter++);
            spots.add(new ParkingSpot(spotId, floorId, SpotType.STANDARD));
        }
        
        // Add large vehicle spots
        for (int i = 0; i < largeSpots; i++) {
            String spotId = floorId + "-SPOT-" + String.format("%03d", spotCounter++);
            spots.add(new ParkingSpot(spotId, floorId, SpotType.LARGE));
        }
        
        return new Floor(floorId, floorNumber, spots);
    }
}

