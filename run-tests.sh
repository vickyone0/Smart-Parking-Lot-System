#!/bin/bash

# Test runner script for Smart Parking Lot System

echo "Building and running tests..."
echo ""

# Build main application first
./build.sh

# Compile test runner
echo "Compiling test runner..."
javac -d target/classes -sourcepath src/main/java src/test/java/com/smartparking/TestRunner.java

if [ $? -eq 0 ]; then
    echo ""
    echo "Running comprehensive tests..."
    echo ""
    java -cp target/classes com.smartparking.TestRunner
else
    echo "Failed to compile tests"
    exit 1
fi

