package com.smsvar;

/** State of an order. */
public enum OrderStatus {
    /** No code yet. */
    WAITING,
    /** The code arrived. */
    RECEIVED,
    /** Cancelled or expired; the price was refunded to the balance. */
    CANCELLED
}
