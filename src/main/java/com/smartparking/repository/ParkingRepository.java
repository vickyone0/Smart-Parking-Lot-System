package com.smartparking.repository;

import com.smartparking.model.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Repository for managing parking data with thread-safe operations
 * In a real system, this would interface with a database
 */
public class ParkingRepository {
    // Thread-safe maps for data storage
    private final Map<String, ParkingLot> parkingLots;
    private final Map<String, ParkingTransaction> transactions;
    private final Map<String, Vehicle> activeVehicles; // Vehicles currently parked
    private final Map<String, ParkingSpot> allSpots; // Quick lookup map
    
    public ParkingRepository() {
        this.parkingLots = new ConcurrentHashMap<>();
        this.transactions = new ConcurrentHashMap<>();
        this.activeVehicles = new ConcurrentHashMap<>();
        this.allSpots = new ConcurrentHashMap<>();
    }
    
    // Parking Lot operations
    public void saveParkingLot(ParkingLot parkingLot) {
        parkingLots.put(parkingLot.getLotId(), parkingLot);
        // Index all spots for quick lookup
        parkingLot.getFloors().forEach(floor -> 
            floor.getSpots().forEach(spot -> 
                allSpots.put(spot.getSpotId(), spot)
            )
        );
    }
    
    public ParkingLot getParkingLot(String lotId) {
        return parkingLots.get(lotId);
    }
    
    // Transaction operations
    public void saveTransaction(ParkingTransaction transaction) {
        transactions.put(transaction.getTransactionId(), transaction);
    }
    
    public ParkingTransaction getTransaction(String transactionId) {
        return transactions.get(transactionId);
    }
    
    public ParkingTransaction getTransactionByLicensePlate(String licensePlate) {
        return transactions.values().stream()
                .filter(t -> t.getLicensePlate().equals(licensePlate) 
                        && t.getStatus() == TransactionStatus.ACTIVE)
                .findFirst()
                .orElse(null);
    }
    
    public List<ParkingTransaction> getAllTransactions() {
        return new ArrayList<>(transactions.values());
    }
    
    // Vehicle operations
    public void saveActiveVehicle(Vehicle vehicle) {
        activeVehicles.put(vehicle.getLicensePlate(), vehicle);
    }
    
    public Vehicle getActiveVehicle(String licensePlate) {
        return activeVehicles.get(licensePlate);
    }
    
    public void removeActiveVehicle(String licensePlate) {
        activeVehicles.remove(licensePlate);
    }
    
    public List<Vehicle> getAllActiveVehicles() {
        return new ArrayList<>(activeVehicles.values());
    }
    
    // Spot operations
    public ParkingSpot getSpot(String spotId) {
        return allSpots.get(spotId);
    }
    
    public List<ParkingSpot> getAllSpots() {
        return new ArrayList<>(allSpots.values());
    }
}

