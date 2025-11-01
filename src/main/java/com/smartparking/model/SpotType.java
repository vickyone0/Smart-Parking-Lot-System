package com.smartparking.model;

/**
 * Enumeration of parking spot types
 */
public enum SpotType {
    MOTORCYCLE(1, "Motorcycle Spot"),
    COMPACT(1, "Compact Car Spot"),
    STANDARD(1, "Standard Car Spot"),
    LARGE(2, "Large Vehicle Spot");
    
    private final int capacity; // Number of standard car spaces this spot occupies
    private final String displayName;
    
    SpotType(int capacity, String displayName) {
        this.capacity = capacity;
        this.displayName = displayName;
    }
    
    public int getCapacity() {
        return capacity;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    /**
     * Checks if a spot type can accommodate a vehicle type
     */
    public boolean canAccommodate(VehicleType vehicleType) {
        int vehicleSize = vehicleType.getSizeRequirement();
        switch (this) {
            case MOTORCYCLE:
                return vehicleType == VehicleType.MOTORCYCLE;
            case COMPACT:
                return vehicleType == VehicleType.MOTORCYCLE || vehicleType == VehicleType.CAR;
            case STANDARD:
                return vehicleType == VehicleType.MOTORCYCLE || vehicleType == VehicleType.CAR;
            case LARGE:
                return vehicleSize <= this.capacity;
            default:
                return false;
        }
    }
}

