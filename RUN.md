# How to Run and Test the Smart Parking Lot System

## Prerequisites

- Java JDK 8 or higher installed
- Bash shell (for build script) or use manual compilation

## Quick Start

### Option 1: Using the Build Script (Recommended)

```bash
# Make the build script executable (if not already)
chmod +x build.sh

# Build the project
./build.sh

# Run the application
java -cp target/classes com.smartparking.SmartParkingLotApp
```

### Option 2: Manual Compilation

```bash
# Create output directory
mkdir -p target/classes

# Compile all Java files
javac -d target/classes -sourcepath src/main/java src/main/java/com/smartparking/**/*.java

# Run the application
java -cp target/classes com.smartparking.SmartParkingLotApp
```

## Understanding the Test Output

The application runs a comprehensive demo that includes:

1. **Initialization**
   - Creates a parking lot with 3 floors and 165 total spots
   - Shows initial availability (all spots empty)

2. **Sequential Operations Demo**
   - Checks in a motorcycle, car, and bus
   - Displays availability after check-ins
   - Checks out vehicles and shows calculated fees

3. **Concurrent Operations Demo**
   - Simulates 10 vehicles trying to park simultaneously (thread-safe test)
   - Shows real-time spot allocation
   - Tests concurrent check-outs

4. **Final Status**
   - Shows final availability and occupancy rate

## Testing Different Scenarios

### Test 1: Basic Check-In/Check-Out

You can modify `SmartParkingLotApp.java` to test specific scenarios. For example:

```java
// Check-in a vehicle
ParkingTransaction txn = service.checkIn("TEST-001", VehicleType.CAR, "LOT-001");
System.out.println("Parked at: " + txn.getParkingSpotId());

// Simulate parking for 2 hours (in real scenario, time passes naturally)
Thread.sleep(7200000); // 2 hours = 7200000 milliseconds

// Check-out
ParkingTransaction checkout = service.checkOut("TEST-001");
System.out.println("Fee: $" + checkout.getFee());
```

### Test 2: Test Fee Calculation

```java
// Create a transaction with specific duration
ParkingTransaction txn = new ParkingTransaction(
    "TXN-001", "CAR-001", VehicleType.CAR, "SPOT-001", 
    System.currentTimeMillis() - (2 * 60 * 60 * 1000) // 2 hours ago
);
txn.setExitTime(System.currentTimeMillis());

FeeCalculator calculator = new FeeCalculator();
double fee = calculator.calculateFee(txn);
System.out.println("2-hour parking fee: $" + fee); // Should be $20.00
```

### Test 3: Test Spot Allocation

```java
SpotAllocator allocator = new SpotAllocator();
ParkingSpot spot = allocator.allocateSpot(parkingLot.getFloors(), VehicleType.BUS);
if (spot != null) {
    System.out.println("Allocated spot: " + spot.getSpotId());
    System.out.println("Spot type: " + spot.getSpotType());
} else {
    System.out.println("No spots available");
}
```

### Test 4: Test Availability

```java
ParkingAvailability availability = service.getAvailability("LOT-001");
System.out.println("Total spots: " + availability.getTotalSpots());
System.out.println("Available: " + availability.getAvailableSpots());
System.out.println("Occupied: " + availability.getOccupiedSpots());
System.out.println("Occupancy rate: " + availability.getOccupancyRate() + "%");
```

## Running Specific Tests

To test individual components, you can create a simple test class:

```java
// Create TestRunner.java in src/test/java/com/smartparking/
public class TestRunner {
    public static void main(String[] args) {
        // Your test code here
    }
}
```

Then compile and run:
```bash
javac -d target/classes -cp target/classes src/test/java/com/smartparking/TestRunner.java
java -cp target/classes com.smartparking.TestRunner
```

## Expected Output Examples

### Successful Check-In
```
✓ Car ABC-123 parked at spot: FL-001-SPOT-046
```

### Successful Check-Out
```
✓ Car ABC-123 exited
  Duration: 125 minutes
  Fee: $20.0
```

### No Spots Available
```
✗ No spot available for BUS-999
```

### Availability Information
```
ParkingAvailability{lotId='LOT-001', totalSpots=165, availableSpots=160, 
occupiedSpots=5, occupancyRate=3.03%}
```

## Common Issues and Solutions

### Issue: "Build failed" - Java not found
**Solution**: Ensure Java JDK is installed and `javac` is in your PATH
```bash
java -version
javac -version
```

### Issue: "ClassNotFoundException"
**Solution**: Make sure you're running from the correct directory and using the correct classpath
```bash
cd "/home/vi/airtribe/ Smart Parking Lot System"
java -cp target/classes com.smartparking.SmartParkingLotApp
```

### Issue: "No spots available" during concurrent tests
**Solution**: This is expected behavior when the parking lot is full. Try with fewer concurrent vehicles or check out some vehicles first.

## Performance Testing

For stress testing, you can modify the concurrent operations section:

```java
// Test with 100 concurrent vehicles
for (int i = 1; i <= 100; i++) {
    executor.submit(() -> {
        // Check-in operation
    });
}
```

## Debugging Tips

1. **Add logging**: Add `System.out.println()` statements to track execution flow
2. **Check spot state**: Verify spots are being freed correctly after check-out
3. **Monitor locks**: The system uses locks - ensure they're not causing deadlocks
4. **Verify transactions**: Check that transaction IDs are unique

