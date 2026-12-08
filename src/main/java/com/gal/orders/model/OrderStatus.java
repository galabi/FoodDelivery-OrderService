package com.gal.orders.model;

// Delivery lifecycle: WAITING -> ASSIGNED -> ON_THE_WAY -> DELIVERED.
public enum OrderStatus {
    WAITING,
    ASSIGNED,
    ON_THE_WAY,
    DELIVERED
}
