package com.foodpe.backend.notification.controller;

import com.foodpe.backend.notification.dto.UserNotificationDTO; 
import com.foodpe.backend.notification.dto.NotificationStatsResponse; 
import com.foodpe.backend.notification.dto.ManualNotificationRequest;
import com.foodpe.backend.notification.model.NotificationType;
import com.foodpe.backend.notification.service.NotificationManagerService; 
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for user-facing notification API endpoints.
 */
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    
    @Autowired
    private NotificationManagerService notificationService;
    
    /**
     * Get user's paginated notifications.
     * GET /api/notifications/user/{userId}?page=0&size=20
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<Page<UserNotificationDTO>> getUserNotifications(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Page<UserNotificationDTO> notifications = notificationService.getUserNotifications(userId, page, size);
        return ResponseEntity.ok(notifications);
    }
    
    /**
     * Get paginated unread notifications.
     * GET /api/notifications/user/{userId}/unread?page=0&size=20
     */
    @GetMapping("/user/{userId}/unread")
    public ResponseEntity<Page<UserNotificationDTO>> getUnreadNotifications(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Page<UserNotificationDTO> notifications = notificationService.getUnreadNotifications(userId, page, size);
        return ResponseEntity.ok(notifications);
    }
    
    /**
     * Get notification statistics (unread count and recent count).
     * GET /api/notifications/user/{userId}/stats
     */
    @GetMapping("/user/{userId}/stats")
    public ResponseEntity<NotificationStatsResponse> getNotificationStats(@PathVariable Long userId) {
        NotificationStatsResponse stats = notificationService.getNotificationStats(userId);
        return ResponseEntity.ok(stats);
    }
    
    /**
     * Mark a specific notification as read.
     * PUT /api/notifications/{notificationId}/read?userId={userId}
     */
    @PutMapping("/{notificationId}/read")
    public ResponseEntity<String> markAsRead(
            @PathVariable Long notificationId,
            @RequestParam Long userId) {
        
        notificationService.markAsRead(notificationId, userId);
        return ResponseEntity.ok("Notification marked as read");
    }
    
    /**
     * Mark all notifications for a user as read.
     * PUT /api/notifications/user/{userId}/read-all
     */
    @PutMapping("/user/{userId}/read-all")
    public ResponseEntity<String> markAllAsRead(@PathVariable Long userId) {
        notificationService.markAllAsRead(userId);
        return ResponseEntity.ok("All notifications marked as read");
    }
    
    /**
     * Delete a specific notification.
     * DELETE /api/notifications/{notificationId}?userId={userId}
     */
    @DeleteMapping("/{notificationId}")
    public ResponseEntity<String> deleteNotification(
            @PathVariable Long notificationId,
            @RequestParam Long userId) {
        
        notificationService.deleteNotification(notificationId, userId);
        return ResponseEntity.ok("Notification deleted successfully");
    }
    
    /**
     * Send a manual notification (intended for admin/internal use).
     * POST /api/notifications/send
     */
    @PostMapping("/send")
    public ResponseEntity<String> sendNotification(@Valid @RequestBody ManualNotificationRequest request) {
        notificationService.sendNotification(
                request.getUserId(), // Now works with the updated DTO
                request.getTitle(),
                request.getMessage(),
                NotificationType.valueOf(request.getType()) // Now works with the updated DTO
        );
        return ResponseEntity.ok("Notification sent successfully");
    }
}