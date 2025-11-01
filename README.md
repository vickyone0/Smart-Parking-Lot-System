# Smart Parking Lot System

A comprehensive low-level architecture design for a backend system that manages vehicle entry/exit, parking space allocation, and fee calculation for a multi-floor parking lot.

## Features

- **Automatic Spot Allocation**: Intelligently assigns parking spots based on vehicle size (motorcycle, car, bus)
- **Check-In/Check-Out Management**: Tracks entry and exit times for all vehicles
- **Dynamic Fee Calculation**: Calculates fees based on parking duration and vehicle type
- **Real-Time Availability**: Provides up-to-date information about parking spot availability
- **Thread-Safe Operations**: Handles concurrent vehicle entries/exits using locks
- **Best-Fit Algorithm**: Optimizes spot allocation by using the smallest suitable spot

## Architecture Overview

### Core Components

1. **Data Models** (`model` package)
   - `Vehicle`: Represents a vehicle with license plate and type
   - `ParkingSpot`: Individual parking spot with type and occupancy status
   - `Floor`: Collection of parking spots on a single floor
   - `ParkingLot`: Entire parking facility with multiple floors
   - `ParkingTransaction`: Tracks parking sessions with entry/exit times and fees

2. **Services** (`service` package)
   - `ParkingService`: Main service orchestrating check-in/check-out operations
   - `FeeCalculator`: Calculates parking fees based on duration and vehicle type

3. **Algorithm** (`algorithm` package)
   - `SpotAllocator`: Implements best-fit algorithm for efficient spot allocation

4. **Repository** (`repository` package)
   - `ParkingRepository`: Thread-safe data storage and retrieval layer

## Data Model

### Vehicle Types
- **MOTORCYCLE**: Requires 1 standard space
- **CAR**: Requires 1 standard space
- **BUS**: Requires 2 standard spaces

### Spot Types
- **MOTORCYCLE**: Accommodates motorcycles only
- **COMPACT**: Accommodates motorcycles and cars
- **STANDARD**: Accommodates motorcycles and cars
- **LARGE**: Accommodates all vehicle types (2 standard spaces)

## Fee Calculation

- **Minimum Charge**: $2.00 (for parking ≤ 1 hour)
- **Hourly Rates**:
  - Motorcycle: $5.00/hour
  - Car: $10.00/hour
  - Bus: $25.00/hour
- **Long-Term Discount**: 15% discount for parking > 24 hours
- Charges are rounded to 2 decimal places

## Concurrency Handling

The system uses multiple locking strategies to ensure thread safety:

1. **Check-In Lock**: Prevents race conditions during vehicle entry
2. **Check-Out Lock**: Prevents race conditions during vehicle exit
3. **Per-Spot Locks**: Fine-grained locking to prevent double allocation of specific spots

## Spot Allocation Algorithm

The system uses a **Best-Fit** strategy:
1. Searches all floors for available spots
2. Filters spots that can accommodate the vehicle type
3. Selects the smallest suitable spot (to reserve larger spots for bigger vehicles)
4. Prioritizes lower floor IDs when multiple spots have the same capacity

## Usage Example

```java
// Initialize the system
ParkingRepository repository = new ParkingRepository();
ParkingService service = new ParkingService(repository);

// Create parking lot
ParkingLot lot = ParkingLotBuilder.createSampleParkingLot();
repository.saveParkingLot(lot);

// Check-in a vehicle
ParkingTransaction txn = service.checkIn("ABC-123", VehicleType.CAR, lot.getLotId());

// Check-out a vehicle
ParkingTransaction completed = service.checkOut("ABC-123");
System.out.println("Fee: $" + completed.getFee());

// Get availability
ParkingAvailability availability = service.getAvailability(lot.getLotId());
```

## Running the Application

```bash
# Compile
javac -d target/classes src/main/java/com/smartparking/**/*.java

# Run
java -cp target/classes com.smartparking.SmartParkingLotApp
```

## Sample Parking Lot Configuration

The demo creates a parking lot with:
- **3 Floors**
- **Floor 1 (Ground)**: 50 spots (10 motorcycle, 20 compact, 15 standard, 5 large)
- **Floor 2 (First)**: 60 spots (12 motorcycle, 25 compact, 18 standard, 5 large)
- **Floor 3 (Second)**: 55 spots (10 motorcycle, 22 compact, 18 standard, 5 large)
- **Total**: 165 parking spots

## Design Decisions

1. **Best-Fit Algorithm**: Chosen to maximize utilization by using smaller spots for smaller vehicles, leaving larger spots available for buses and other large vehicles.

2. **Thread-Safe Collections**: Uses `ConcurrentHashMap` for repository storage to support concurrent access without explicit synchronization.

3. **Fine-Grained Locking**: Per-spot locks provide better concurrency than a single global lock, allowing multiple operations on different spots simultaneously.

4. **Separate Check-In/Check-Out Locks**: Different locks for entry and exit allow check-ins and check-outs to proceed in parallel when possible.

5. **Time-Based Fee Calculation**: Uses `System.currentTimeMillis()` for accurate duration tracking, with support for both active and completed transactions.

## Future Enhancements

- Database persistence (replace in-memory storage)
- Reservation system for advance booking
- Payment integration
- Real-time notifications
- Analytics and reporting
- Multi-tenant support (multiple parking lots)
- Integration with sensors/IoT devices
- Mobile app API

