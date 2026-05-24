package com.restaurant.model;

/**
 * Enum representing user roles in the Restaurant Management System
 * 
 * ADMIN - Full system access, user and restaurant management
 * CHEF - Kitchen operations, order fulfillment, menu view
 * WAITER - Order creation, table management, customer interaction
 */
public enum Role {
    ADMIN,
    CHEF,
    WAITER,
    USER
}
