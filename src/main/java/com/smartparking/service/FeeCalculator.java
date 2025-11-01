package com.smartparking.service;

import com.smartparking.model.VehicleType;
import com.smartparking.model.ParkingTransaction;

/**
 * Service for calculating parking fees based on duration and vehicle type
 */
public class FeeCalculator {
    
    // Base rates per hour for different vehicle types
    private static final double MOTORCYCLE_RATE_PER_HOUR = 5.0;
    private static final double CAR_RATE_PER_HOUR = 10.0;
    private static final double BUS_RATE_PER_HOUR = 25.0;
    
    // Minimum charge (for parking less than an hour)
    private static final double MINIMUM_CHARGE = 2.0;
    
    // Discount for long-term parking (over 24 hours)
    private static final double LONG_TERM_DISCOUNT = 0.15; // 15% discount
    
    /**
     * Calculates parking fee based on transaction details
     * 
     * @param transaction Parking transaction with entry and exit times
     * @return Calculated fee
     */
    public double calculateFee(ParkingTransaction transaction) {
        long durationMinutes = transaction.getDurationInMinutes();
        
        // Minimum charge for first hour or fraction thereof
        if (durationMinutes <= 60) {
            return MINIMUM_CHARGE;
        }
        
        // Calculate base rate per hour based on vehicle type
        double ratePerHour = getRatePerHour(transaction.getVehicleType());
        
        // Calculate hours (round up)
        double hours = Math.ceil(durationMinutes / 60.0);
        
        // Base fee
        double fee = ratePerHour * hours;
        
        // Apply long-term discount if parking exceeds 24 hours
        if (hours > 24) {
            fee = fee * (1 - LONG_TERM_DISCOUNT);
        }
        
        return Math.round(fee * 100.0) / 100.0; // Round to 2 decimal places
    }
    
    /**
     * Gets the hourly rate for a vehicle type
     */
    private double getRatePerHour(VehicleType vehicleType) {
        switch (vehicleType) {
            case MOTORCYCLE:
                return MOTORCYCLE_RATE_PER_HOUR;
            case CAR:
                return CAR_RATE_PER_HOUR;
            case BUS:
                return BUS_RATE_PER_HOUR;
            default:
                return CAR_RATE_PER_HOUR;
        }
    }
    
    /**
     * Calculates fee with custom duration (for testing or manual calculation)
     */
    public double calculateFee(VehicleType vehicleType, long durationMinutes) {
        if (durationMinutes <= 60) {
            return MINIMUM_CHARGE;
        }
        
        double ratePerHour = getRatePerHour(vehicleType);
        double hours = Math.ceil(durationMinutes / 60.0);
        double fee = ratePerHour * hours;
        
        if (hours > 24) {
            fee = fee * (1 - LONG_TERM_DISCOUNT);
        }
        
        return Math.round(fee * 100.0) / 100.0;
    }
}

