package com.smartparking;

import com.smartparking.model.*;
import com.smartparking.repository.ParkingRepository;
import com.smartparking.service.ParkingService;
import com.smartparking.service.FeeCalculator;
import com.smartparking.service.ParkingAvailability;
import com.smartparking.util.ParkingLotBuilder;

/**
 * Test runner for testing various scenarios of the parking system
 */
public class TestRunner {
    
    public static void main(String[] args) {
        System.out.println("=== Smart Parking Lot System - Test Suite ===\n");
        
        // Setup
        ParkingRepository repository = new ParkingRepository();
        ParkingService service = new ParkingService(repository);
        ParkingLot parkingLot = ParkingLotBuilder.createSampleParkingLot();
        repository.saveParkingLot(parkingLot);
        String lotId = parkingLot.getLotId();
        
        // Run tests
        testBasicCheckInCheckOut(service, lotId);
        testFeeCalculation();
        testSpotAllocation(parkingLot);
        testConcurrentOperations(service, lotId);
        testEdgeCases(service, lotId);
    }
    
    /**
     * Test 1: Basic check-in and check-out functionality
     */
    private static void testBasicCheckInCheckOut(ParkingService service, String lotId) {
        System.out.println("=== Test 1: Basic Check-In/Check-Out ===");
        
        // Check-in a car
        ParkingTransaction txn1 = service.checkIn("TEST-CAR-001", VehicleType.CAR, lotId);
        if (txn1 != null) {
            System.out.println("✓ Check-in successful: " + txn1.getParkingSpotId());
        } else {
            System.out.println("✗ Check-in failed");
            return;
        }
        
        // Get availability
        ParkingAvailability avail = service.getAvailability(lotId);
        System.out.println("  Availability after check-in: " + avail.getAvailableSpots() + " spots available");
        
        // Simulate parking duration (1 hour)
        try {
            Thread.sleep(100); // In real scenario, this would be actual time
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Check-out
        ParkingTransaction checkout = service.checkOut("TEST-CAR-001");
        if (checkout != null) {
            System.out.println("✓ Check-out successful");
            System.out.println("  Duration: " + checkout.getDurationInMinutes() + " minutes");
            System.out.println("  Fee: $" + checkout.getFee());
        } else {
            System.out.println("✗ Check-out failed");
        }
        
        System.out.println();
    }
    
    /**
     * Test 2: Fee calculation for different scenarios
     */
    private static void testFeeCalculation() {
        System.out.println("=== Test 2: Fee Calculation ===");
        
        FeeCalculator calculator = new FeeCalculator();
        
        // Test 1: Less than 1 hour (should be minimum charge)
        double fee1 = calculator.calculateFee(VehicleType.CAR, 30);
        System.out.println("30 minutes parking: $" + fee1 + " (expected: $2.00 minimum)");
        
        // Test 2: Exactly 2 hours
        double fee2 = calculator.calculateFee(VehicleType.CAR, 120);
        System.out.println("2 hours parking: $" + fee2 + " (expected: $20.00)");
        
        // Test 3: Motorcycle fee
        double fee3 = calculator.calculateFee(VehicleType.MOTORCYCLE, 120);
        System.out.println("2 hours motorcycle: $" + fee3 + " (expected: $10.00)");
        
        // Test 4: Bus fee
        double fee4 = calculator.calculateFee(VehicleType.BUS, 120);
        System.out.println("2 hours bus: $" + fee4 + " (expected: $50.00)");
        
        // Test 5: Long-term parking (25 hours - should get discount)
        double fee5 = calculator.calculateFee(VehicleType.CAR, 25 * 60);
        System.out.println("25 hours parking: $" + fee5 + " (expected: ~$212.50 with 15% discount)");
        
        System.out.println();
    }
    
    /**
     * Test 3: Spot allocation for different vehicle types
     */
    private static void testSpotAllocation(ParkingLot parkingLot) {
        System.out.println("=== Test 3: Spot Allocation ===");
        
        com.smartparking.algorithm.SpotAllocator allocator = new com.smartparking.algorithm.SpotAllocator();
        
        // Test motorcycle allocation
        ParkingSpot spot1 = allocator.allocateSpot(parkingLot.getFloors(), VehicleType.MOTORCYCLE);
        System.out.println("Motorcycle allocated: " + (spot1 != null ? spot1.getSpotId() + " (" + spot1.getSpotType() + ")" : "Failed"));
        
        // Test car allocation
        ParkingSpot spot2 = allocator.allocateSpot(parkingLot.getFloors(), VehicleType.CAR);
        System.out.println("Car allocated: " + (spot2 != null ? spot2.getSpotId() + " (" + spot2.getSpotType() + ")" : "Failed"));
        
        // Test bus allocation
        ParkingSpot spot3 = allocator.allocateSpot(parkingLot.getFloors(), VehicleType.BUS);
        System.out.println("Bus allocated: " + (spot3 != null ? spot3.getSpotId() + " (" + spot3.getSpotType() + ")" : "Failed"));
        
        System.out.println();
    }
    
    /**
     * Test 4: Concurrent operations stress test
     */
    private static void testConcurrentOperations(ParkingService service, String lotId) {
        System.out.println("=== Test 4: Concurrent Operations (20 vehicles) ===");
        
        java.util.concurrent.ExecutorService executor = java.util.concurrent.Executors.newFixedThreadPool(20);
        final int[] successCount = {0};
        final int[] failCount = {0};
        
        for (int i = 1; i <= 20; i++) {
            final int vehicleNum = i;
            executor.submit(() -> {
                VehicleType type = vehicleNum % 4 == 0 ? VehicleType.BUS : 
                                  vehicleNum % 2 == 0 ? VehicleType.CAR : VehicleType.MOTORCYCLE;
                String licensePlate = "CONC-TEST-" + String.format("%03d", vehicleNum);
                
                ParkingTransaction txn = service.checkIn(licensePlate, type, lotId);
                if (txn != null) {
                    synchronized (TestRunner.class) {
                        successCount[0]++;
                    }
                } else {
                    synchronized (TestRunner.class) {
                        failCount[0]++;
                    }
                }
            });
        }
        
        executor.shutdown();
        try {
            executor.awaitTermination(5, java.util.concurrent.TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        System.out.println("✓ Successful check-ins: " + successCount[0]);
        System.out.println("✗ Failed check-ins: " + failCount[0]);
        
        ParkingAvailability avail = service.getAvailability(lotId);
        System.out.println("Final availability: " + avail.getAvailableSpots() + "/" + avail.getTotalSpots() + " spots available");
        
        System.out.println();
    }
    
    /**
     * Test 5: Edge cases
     */
    private static void testEdgeCases(ParkingService service, String lotId) {
        System.out.println("=== Test 5: Edge Cases ===");
        
        // Test: Check-in same vehicle twice (should fail)
        service.checkIn("DUPLICATE-001", VehicleType.CAR, lotId);
        try {
            ParkingTransaction txn = service.checkIn("DUPLICATE-001", VehicleType.CAR, lotId);
            if (txn == null) {
                System.out.println("✓ Correctly rejected duplicate check-in");
            } else {
                System.out.println("✗ Failed to reject duplicate check-in");
            }
        } catch (IllegalStateException e) {
            System.out.println("✓ Correctly threw exception for duplicate check-in: " + e.getMessage());
        }
        
        // Test: Check-out vehicle that's not parked (should fail)
        try {
            service.checkOut("NOT-PARKED-001");
            System.out.println("✗ Should have failed for check-out of non-existent vehicle");
        } catch (IllegalArgumentException e) {
            System.out.println("✓ Correctly threw exception for non-existent vehicle: " + e.getMessage());
        }
        
        // Clean up
        service.checkOut("DUPLICATE-001");
        
        System.out.println();
    }
}

