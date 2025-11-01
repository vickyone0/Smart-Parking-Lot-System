package com.smartparking;

import com.smartparking.model.*;
import com.smartparking.repository.ParkingRepository;
import com.smartparking.service.ParkingService;
import com.smartparking.service.ParkingAvailability;
import com.smartparking.util.ParkingLotBuilder;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Main application demonstrating the Smart Parking Lot System
 */
public class SmartParkingLotApp {
    
    public static void main(String[] args) {
        System.out.println("=== Smart Parking Lot System ===\n");
        
        // Initialize repository and service
        ParkingRepository repository = new ParkingRepository();
        ParkingService parkingService = new ParkingService(repository);
        
        // Create and register parking lot
        ParkingLot parkingLot = ParkingLotBuilder.createSampleParkingLot();
        repository.saveParkingLot(parkingLot);
        
        System.out.println("Parking Lot Created:");
        System.out.println("  Name: " + parkingLot.getName());
        System.out.println("  Total Floors: " + parkingLot.getFloors().size());
        System.out.println("  Total Spots: " + parkingLot.getTotalSpotsCount());
        System.out.println();
        
        // Display initial availability
        ParkingAvailability availability = parkingService.getAvailability(parkingLot.getLotId());
        System.out.println("Initial Availability: " + availability);
        System.out.println();
        
        // Demo: Sequential operations
        System.out.println("=== Demo: Sequential Operations ===");
        demonstrateSequentialOperations(parkingService, parkingLot.getLotId());
        
        // Demo: Concurrent operations
        System.out.println("\n=== Demo: Concurrent Operations ===");
        demonstrateConcurrentOperations(parkingService, parkingLot.getLotId());
        
        // Display final availability
        System.out.println("\n=== Final Status ===");
        availability = parkingService.getAvailability(parkingLot.getLotId());
        System.out.println("Final Availability: " + availability);
    }
    
    /**
     * Demonstrates sequential check-in and check-out operations
     */
    private static void demonstrateSequentialOperations(ParkingService service, String lotId) {
        System.out.println("\n--- Check-In Operations ---");
        
        // Check-in a motorcycle
        ParkingTransaction t1 = service.checkIn("MC-001", VehicleType.MOTORCYCLE, lotId);
        if (t1 != null) {
            System.out.println("✓ Motorcycle MC-001 parked at spot: " + t1.getParkingSpotId());
        }
        
        // Check-in a car
        ParkingTransaction t2 = service.checkIn("CAR-001", VehicleType.CAR, lotId);
        if (t2 != null) {
            System.out.println("✓ Car CAR-001 parked at spot: " + t2.getParkingSpotId());
        }
        
        // Check-in a bus
        ParkingTransaction t3 = service.checkIn("BUS-001", VehicleType.BUS, lotId);
        if (t3 != null) {
            System.out.println("✓ Bus BUS-001 parked at spot: " + t3.getParkingSpotId());
        }
        
        System.out.println("\n--- Availability Check ---");
        ParkingAvailability avail = service.getAvailability(lotId);
        System.out.println(avail);
        
        System.out.println("\n--- Check-Out Operations ---");
        
        // Simulate some time passing (in real scenario, this would be actual time)
        try {
            Thread.sleep(100); // 100ms = very short stay for demo
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Check-out car
        ParkingTransaction checkout1 = service.checkOut("CAR-001");
        if (checkout1 != null) {
            System.out.println("✓ Car CAR-001 exited");
            System.out.println("  Duration: " + checkout1.getDurationInMinutes() + " minutes");
            System.out.println("  Fee: $" + checkout1.getFee());
        }
        
        // Check-out motorcycle
        ParkingTransaction checkout2 = service.checkOut("MC-001");
        if (checkout2 != null) {
            System.out.println("✓ Motorcycle MC-001 exited");
            System.out.println("  Duration: " + checkout2.getDurationInMinutes() + " minutes");
            System.out.println("  Fee: $" + checkout2.getFee());
        }
    }
    
    /**
     * Demonstrates concurrent operations to test thread safety
     */
    private static void demonstrateConcurrentOperations(ParkingService service, String lotId) {
        ExecutorService executor = Executors.newFixedThreadPool(10);
        
        System.out.println("\n--- Concurrent Check-In (10 vehicles) ---");
        for (int i = 1; i <= 10; i++) {
            final int vehicleNum = i;
            executor.submit(() -> {
                VehicleType type = vehicleNum % 3 == 0 ? VehicleType.BUS : 
                                  vehicleNum % 2 == 0 ? VehicleType.CAR : VehicleType.MOTORCYCLE;
                String licensePlate = "CONC-" + String.format("%03d", vehicleNum);
                
                ParkingTransaction txn = service.checkIn(licensePlate, type, lotId);
                if (txn != null) {
                    System.out.println("✓ " + type.getDisplayName() + " " + licensePlate + 
                                     " parked at: " + txn.getParkingSpotId());
                } else {
                    System.out.println("✗ No spot available for " + licensePlate);
                }
            });
        }
        
        // Wait for all check-ins to complete
        executor.shutdown();
        try {
            executor.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Display availability after concurrent check-ins
        System.out.println("\n--- Availability After Concurrent Check-Ins ---");
        ParkingAvailability avail = service.getAvailability(lotId);
        System.out.println(avail);
        
        // Concurrent check-outs
        System.out.println("\n--- Concurrent Check-Out (5 vehicles) ---");
        ExecutorService checkoutExecutor = Executors.newFixedThreadPool(5);
        
        for (int i = 1; i <= 5; i++) {
            final String licensePlate = "CONC-" + String.format("%03d", i);
            checkoutExecutor.submit(() -> {
                try {
                    Thread.sleep(50); // Simulate parking duration
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                
                ParkingTransaction txn = service.checkOut(licensePlate);
                if (txn != null) {
                    System.out.println("✓ " + licensePlate + " exited - Fee: $" + txn.getFee());
                }
            });
        }
        
        checkoutExecutor.shutdown();
        try {
            checkoutExecutor.awaitTermination(3, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

