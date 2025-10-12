package com.foodpe.backend.model;

/**
 * Defines the lifecycle status of a user subscription.
 */
public enum SubscriptionStatus {
    ACTIVE,
    PAUSED,
    EXPIRED,
    CANCELLED,
    PENDING_PAYMENT
}
