package com.foodpe.backend.notification.model;

/**
 * Defines the types of notifications that can be sent or stored.
 */
public enum NotificationType {
    ADMIN_MESSAGE,
    SUBSCRIPTION_PURCHASED,
    SUBSCRIPTION_EXPIRING_SOON,
    MEAL_VERIFIED,
    WALLET_CREDITED,
    ORDER_STATUS_UPDATE,
    PROMOTION
}
