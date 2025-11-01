package com.smartparking.algorithm;

import com.smartparking.model.*;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Algorithm for efficiently allocating parking spots to vehicles
 * Uses best-fit strategy: finds the smallest suitable spot for the vehicle
 */
public class SpotAllocator {
    
    /**
     * Allocates a parking spot for a vehicle using best-fit algorithm
     * Strategy: Find the smallest spot that can accommodate the vehicle
     * 
     * @param floors List of floors in the parking lot
     * @param vehicleType Type of vehicle
     * @return ParkingSpot if available, null otherwise
     */
    public ParkingSpot allocateSpot(List<Floor> floors, VehicleType vehicleType) {
        // Search through all floors
        for (Floor floor : floors) {
            List<ParkingSpot> availableSpots = floor.getSpots().stream()
                    .filter(spot -> !spot.isOccupied())
                    .filter(spot -> spot.getSpotType().canAccommodate(vehicleType))
                    .collect(Collectors.toList());
            
            if (!availableSpots.isEmpty()) {
                // Best-fit: Find the smallest spot that can accommodate the vehicle
                ParkingSpot bestSpot = findBestFit(availableSpots, vehicleType);
                return bestSpot;
            }
        }
        
        return null; // No available spot
    }
    
    /**
     * Finds the best fit spot using best-fit algorithm
     * Prefers smaller spots to leave larger ones for bigger vehicles
     */
    private ParkingSpot findBestFit(List<ParkingSpot> availableSpots, VehicleType vehicleType) {
        int vehicleSize = vehicleType.getSizeRequirement();
        
        // Sort spots by capacity (smallest first) to use best-fit strategy
        availableSpots.sort((s1, s2) -> {
            int capacity1 = s1.getSpotType().getCapacity();
            int capacity2 = s2.getSpotType().getCapacity();
            
            if (capacity1 != capacity2) {
                return Integer.compare(capacity1, capacity2);
            }
            // If same capacity, prefer spots earlier in the list (lower IDs)
            return s1.getSpotId().compareTo(s2.getSpotId());
        });
        
        // Find the first spot that can accommodate the vehicle
        for (ParkingSpot spot : availableSpots) {
            if (spot.getSpotType().getCapacity() >= vehicleSize) {
                return spot;
            }
        }
        
        // This should not happen as we already filtered by canAccommodate
        return availableSpots.get(0);
    }
    
    /**
     * Finds a specific spot by ID
     */
    public ParkingSpot findSpotById(List<Floor> floors, String spotId) {
        return floors.stream()
                .flatMap(floor -> floor.getSpots().stream())
                .filter(spot -> spot.getSpotId().equals(spotId))
                .findFirst()
                .orElse(null);
    }
}

