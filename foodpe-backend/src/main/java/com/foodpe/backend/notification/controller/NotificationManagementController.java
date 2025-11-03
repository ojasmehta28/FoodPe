package com.foodpe.backend.notification.controller;

import com.foodpe.backend.notification.dto.UserNotificationDTO;
import com.foodpe.backend.notification.dto.NotificationStatsResponse;
import com.foodpe.backend.notification.dto.ManualNotificationRequest;
import com.foodpe.backend.notification.model.NotificationType;
import com.foodpe.backend.notification.service.NotificationManagerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for managing user notifications and manual notifications by admins.
 */
@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationManagementController {

    private final NotificationManagerService notificationManagerService;

    @Autowired
    public NotificationManagementController(NotificationManagerService notificationManagerService) {
        this.notificationManagerService = notificationManagerService;
    }

    // =========================================================================
    // USER ENDPOINTS (User must be authenticated, User ID resolved from token)
    // =========================================================================

    /**
     * Get paginated notifications for the current authenticated user.
     * @param userId The ID of the authenticated user (typically resolved from security context).
     * @param pageable Pagination information (page, size, sort).
     * @return A page of UserNotificationDTO.
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<Page<UserNotificationDTO>> getNotifications(
            @PathVariable Long userId,
            Pageable pageable) {
        Page<UserNotificationDTO> notifications = notificationManagerService.getUserNotifications(
                userId, pageable.getPageNumber(), pageable.getPageSize());
        return ResponseEntity.ok(notifications);
    }

    /**
     * Get paginated unread notifications for the current authenticated user.
     */
    @GetMapping("/user/{userId}/unread")
    public ResponseEntity<Page<UserNotificationDTO>> getUnreadNotifications(
            @PathVariable Long userId,
            Pageable pageable) {
        Page<UserNotificationDTO> notifications = notificationManagerService.getUnreadNotifications(
                userId, pageable.getPageNumber(), pageable.getPageSize());
        return ResponseEntity.ok(notifications);
    }

    /**
     * Get statistics (e.g., unread count) for the user.
     */
    @GetMapping("/user/{userId}/stats")
    public ResponseEntity<NotificationStatsResponse> getNotificationStats(@PathVariable Long userId) {
        NotificationStatsResponse stats = notificationManagerService.getNotificationStats(userId);
        return ResponseEntity.ok(stats);
    }

    /**
     * Mark a specific notification as read.
     */
    @PutMapping("/user/{userId}/mark-read/{notificationId}")
    public ResponseEntity<Void> markNotificationAsRead(
            @PathVariable Long userId,
            @PathVariable Long notificationId) {
        notificationManagerService.markAsRead(notificationId, userId);
        return ResponseEntity.ok().build();
    }

    /**
     * Mark all notifications for a user as read.
     */
    @PutMapping("/user/{userId}/mark-all-read")
    public ResponseEntity<Void> markAllNotificationsAsRead(@PathVariable Long userId) {
        notificationManagerService.markAllAsRead(userId);
        return ResponseEntity.ok().build();
    }

    /**
     * Delete a specific notification.
     */
    @DeleteMapping("/user/{userId}/{notificationId}")
    public ResponseEntity<Void> deleteNotification(
            @PathVariable Long userId,
            @PathVariable Long notificationId) {
        notificationManagerService.deleteNotification(notificationId, userId);
        return ResponseEntity.noContent().build();
    }

    // =========================================================================
    // ADMIN ENDPOINTS (Requires ADMIN role, used for sending manual notifications)
    // =========================================================================

    /**
     * Admin endpoint to send a manual notification to a list of user IDs.
     */
    @PostMapping("/admin/manual-send")
    public ResponseEntity<String> sendManualNotification(
            @RequestBody ManualNotificationRequest request) {

        List<Long> userIds = request.getUserIds();
        String title = request.getTitle();
        String message = request.getMessage();
        String data = request.getJsonData();
        NotificationType type = request.getNotificationType() != null ? 
                                request.getNotificationType() : NotificationType.ADMIN_MESSAGE;

        for (Long userId : userIds) {
            if (data != null && !data.isEmpty()) {
                notificationManagerService.sendNotificationWithData(userId, title, message, type, data);
            } else {
                notificationManagerService.sendNotification(userId, title, message, type);
            }
        }

        return ResponseEntity.ok("Manual notification request accepted for " + userIds.size() + " users.");
    }
}
