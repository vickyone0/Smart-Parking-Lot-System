# Quick Start Guide

## 🚀 Running the Application

### Method 1: Run the Main Demo
```bash
./build.sh
java -cp target/classes com.smartparking.SmartParkingLotApp
```

### Method 2: Run Comprehensive Tests
```bash
./run-tests.sh
```

Or manually:
```bash
./build.sh
javac -d target/classes -sourcepath src/main/java src/test/java/com/smartparking/TestRunner.java
java -cp target/classes com.smartparking.TestRunner
```

## 📋 What Each Command Does

### `./build.sh`
- Compiles all Java source files
- Creates `target/classes` directory
- Outputs ready-to-run bytecode

### Main Application (`SmartParkingLotApp`)
- Creates a sample parking lot (3 floors, 165 spots)
- Demonstrates sequential check-in/check-out
- Tests concurrent operations (thread safety)
- Shows real-time availability updates

### Test Runner (`TestRunner`)
- **Test 1**: Basic check-in/check-out operations
- **Test 2**: Fee calculation for various scenarios
- **Test 3**: Spot allocation for different vehicle types
- **Test 4**: Concurrent operations stress test (20 vehicles)
- **Test 5**: Edge cases (duplicate check-ins, invalid operations)

## 🧪 Testing Individual Components

### Test Fee Calculation
```java
FeeCalculator calc = new FeeCalculator();
double fee = calc.calculateFee(VehicleType.CAR, 120); // 2 hours
System.out.println("Fee: $" + fee); // $20.00
```

### Test Spot Allocation
```java
SpotAllocator allocator = new SpotAllocator();
ParkingSpot spot = allocator.allocateSpot(floors, VehicleType.BUS);
```

### Check Availability
```java
ParkingAvailability avail = service.getAvailability("LOT-001");
System.out.println(avail.getAvailableSpots() + " spots available");
```

## 📊 Expected Output

### Successful Operations
```
✓ Car ABC-123 parked at spot: FL-001-SPOT-046
✓ Car ABC-123 exited
  Duration: 125 minutes
  Fee: $20.0
```

### System Information
```
ParkingAvailability{lotId='LOT-001', totalSpots=165, availableSpots=160, 
occupiedSpots=5, occupancyRate=3.03%}
```

## ⚠️ Troubleshooting

**Problem**: `command not found: javac`
- **Solution**: Install JDK: `sudo apt install default-jdk` (Linux) or download from Oracle/OpenJDK

**Problem**: `ClassNotFoundException`
- **Solution**: Make sure you're in the project root directory and run with: `java -cp target/classes com.smartparking.SmartParkingLotApp`

**Problem**: Build fails
- **Solution**: Check Java version: `java -version` (needs Java 8+)

## 📝 Custom Testing

Edit `src/main/java/com/smartparking/SmartParkingLotApp.java` to add your own test scenarios, or create a new test class in `src/test/java/com/smartparking/`.

