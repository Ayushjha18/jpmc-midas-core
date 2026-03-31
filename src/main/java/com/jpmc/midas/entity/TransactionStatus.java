package com.jpmc.midas.entity;

/**
 * Lifecycle states a {@link Transaction} can move through.
 */
public enum TransactionStatus {

    /** Received but not yet processed. */
    PENDING,

    /** Currently being validated / settled. */
    PROCESSING,

    /** Successfully completed. */
    COMPLETED,

    /** Rejected due to validation or business-rule failure. */
    FAILED,

    /** Reversed after initial completion. */
    REVERSED
}
