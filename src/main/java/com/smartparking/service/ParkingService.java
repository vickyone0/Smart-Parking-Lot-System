package com.smartparking.service;

import com.smartparking.algorithm.SpotAllocator;
import com.smartparking.model.*;
import com.smartparking.repository.ParkingRepository;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Main service for managing parking operations
 * Handles concurrency using locks to ensure thread-safe operations
 */
public class ParkingService {
    private final ParkingRepository repository;
    private final SpotAllocator spotAllocator;
    private final FeeCalculator feeCalculator;
    private final Lock checkInLock; // Lock for check-in operations
    private final Lock checkOutLock; // Lock for check-out operations
    private final Map<String, Lock> spotLocks; // Per-spot locks for fine-grained locking
    
    public ParkingService(ParkingRepository repository) {
        this.repository = repository;
        this.spotAllocator = new SpotAllocator();
        this.feeCalculator = new FeeCalculator();
        this.checkInLock = new ReentrantLock();
        this.checkOutLock = new ReentrantLock();
        this.spotLocks = new java.util.concurrent.ConcurrentHashMap<>();
    }
    
    /**
     * Checks in a vehicle to the parking lot
     * Thread-safe operation using locks
     * 
     * @param licensePlate License plate of the vehicle
     * @param vehicleType Type of vehicle
     * @param lotId Parking lot ID
     * @return ParkingTransaction if successful, null if no spots available
     */
    public ParkingTransaction checkIn(String licensePlate, VehicleType vehicleType, String lotId) {
        checkInLock.lock();
        try {
            // Check if vehicle is already parked
            if (repository.getActiveVehicle(licensePlate) != null) {
                throw new IllegalStateException("Vehicle " + licensePlate + " is already parked");
            }
            
            ParkingLot parkingLot = repository.getParkingLot(lotId);
            if (parkingLot == null) {
                throw new IllegalArgumentException("Parking lot not found: " + lotId);
            }
            
            // Allocate a spot
            ParkingSpot allocatedSpot = spotAllocator.allocateSpot(parkingLot.getFloors(), vehicleType);
            
            if (allocatedSpot == null) {
                return null; // No available spots
            }
            
            // Get lock for this specific spot to prevent double allocation
            Lock spotLock = spotLocks.computeIfAbsent(allocatedSpot.getSpotId(), k -> new ReentrantLock());
            spotLock.lock();
            try {
                // Double-check spot is still available
                if (allocatedSpot.isOccupied()) {
                    // Retry with another spot
                    allocatedSpot = spotAllocator.allocateSpot(parkingLot.getFloors(), vehicleType);
                    if (allocatedSpot == null || allocatedSpot.isOccupied()) {
                        return null;
                    }
                }
                
                long currentTime = System.currentTimeMillis();
                
                // Create transaction
                String transactionId = UUID.randomUUID().toString();
                ParkingTransaction transaction = new ParkingTransaction(
                    transactionId, licensePlate, vehicleType, 
                    allocatedSpot.getSpotId(), currentTime
                );
                
                // Create vehicle record
                Vehicle vehicle = new Vehicle(licensePlate, vehicleType);
                vehicle.setEntryTime(currentTime);
                vehicle.setParkingSpotId(allocatedSpot.getSpotId());
                
                // Occupy the spot
                allocatedSpot.occupy(licensePlate, currentTime);
                
                // Save to repository
                repository.saveTransaction(transaction);
                repository.saveActiveVehicle(vehicle);
                
                return transaction;
            } finally {
                spotLock.unlock();
            }
        } finally {
            checkInLock.unlock();
        }
    }
    
    /**
     * Checks out a vehicle from the parking lot
     * Thread-safe operation using locks
     * 
     * @param licensePlate License plate of the vehicle
     * @return ParkingTransaction with calculated fee
     */
    public ParkingTransaction checkOut(String licensePlate) {
        checkOutLock.lock();
        try {
            Vehicle vehicle = repository.getActiveVehicle(licensePlate);
            if (vehicle == null) {
                throw new IllegalArgumentException("Vehicle " + licensePlate + " is not currently parked");
            }
            
            ParkingTransaction transaction = repository.getTransactionByLicensePlate(licensePlate);
            if (transaction == null) {
                throw new IllegalStateException("No active transaction found for vehicle " + licensePlate);
            }
            
            // Get the spot lock
            Lock spotLock = spotLocks.computeIfAbsent(transaction.getParkingSpotId(), k -> new ReentrantLock());
            spotLock.lock();
            try {
                long exitTime = System.currentTimeMillis();
                transaction.setExitTime(exitTime);
                
                // Calculate fee
                double fee = feeCalculator.calculateFee(transaction);
                transaction.setFee(fee);
                transaction.setStatus(TransactionStatus.COMPLETED);
                
                // Free the parking spot
                ParkingSpot spot = repository.getSpot(transaction.getParkingSpotId());
                if (spot != null) {
                    spot.free();
                }
                
                // Remove from active vehicles
                repository.removeActiveVehicle(licensePlate);
                
                // Update transaction
                repository.saveTransaction(transaction);
                
                return transaction;
            } finally {
                spotLock.unlock();
            }
        } finally {
            checkOutLock.unlock();
        }
    }
    
    /**
     * Gets real-time availability information
     */
    public ParkingAvailability getAvailability(String lotId) {
        ParkingLot parkingLot = repository.getParkingLot(lotId);
        if (parkingLot == null) {
            return null;
        }
        
        int totalSpots = parkingLot.getTotalSpotsCount();
        int availableSpots = parkingLot.getAvailableSpotsCount();
        int occupiedSpots = totalSpots - availableSpots;
        
        return new ParkingAvailability(lotId, totalSpots, availableSpots, occupiedSpots);
    }
    
    /**
     * Gets the current parking status for a vehicle
     */
    public ParkingTransaction getVehicleStatus(String licensePlate) {
        return repository.getTransactionByLicensePlate(licensePlate);
    }
}

