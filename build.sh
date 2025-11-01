#!/bin/bash

# Build script for Smart Parking Lot System

echo "Building Smart Parking Lot System..."

# Create output directory
mkdir -p target/classes

# Find all Java files and compile them
find src/main/java -name "*.java" -type f > sources.txt

# Compile Java files
javac -d target/classes -sourcepath src/main/java @sources.txt

if [ $? -eq 0 ]; then
    echo "Build successful!"
    echo "To run the application:"
    echo "  java -cp target/classes com.smartparking.SmartParkingLotApp"
else
    echo "Build failed!"
    exit 1
fi

# Cleanup
rm -f sources.txt

