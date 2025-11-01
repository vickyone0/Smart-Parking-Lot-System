package com.smartparking.model;

/**
 * Status of a parking transaction
 */
public enum TransactionStatus {
    ACTIVE,      // Vehicle is currently parked
    COMPLETED    // Vehicle has exited and fee is paid
}

