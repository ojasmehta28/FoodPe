package com.foodpe.backend.notification.dto;

/**
 * Data Transfer Object for returning notification statistics to the client.
 */
public class NotificationStatsResponse {
    private Long totalRecentNotifications;
    private Long unreadCount;

    public NotificationStatsResponse(Long totalRecentNotifications, Long unreadCount) {
        this.totalRecentNotifications = totalRecentNotifications;
        this.unreadCount = unreadCount;
    }

    // Default Constructor
    public NotificationStatsResponse() {}

    // Getters and Setters
    public Long getTotalRecentNotifications() { return totalRecentNotifications; }
    public void setTotalRecentNotifications(Long totalRecentNotifications) { this.totalRecentNotifications = totalRecentNotifications; }
    public Long getUnreadCount() { return unreadCount; }
    public void setUnreadCount(Long unreadCount) { this.unreadCount = unreadCount; }
}
