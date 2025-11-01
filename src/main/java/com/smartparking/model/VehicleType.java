package com.smartparking.model;

/**
 * Enumeration of vehicle types with their size requirements
 */
public enum VehicleType {
    MOTORCYCLE(1, "Motorcycle"),
    CAR(2, "Car"),
    BUS(3, "Bus");
    
    private final int sizeRequirement; // Number of standard car spaces needed
    private final String displayName;
    
    VehicleType(int sizeRequirement, String displayName) {
        this.sizeRequirement = sizeRequirement;
        this.displayName = displayName;
    }
    
    public int getSizeRequirement() {
        return sizeRequirement;
    }
    
    public String getDisplayName() {
        return displayName;
    }
}

