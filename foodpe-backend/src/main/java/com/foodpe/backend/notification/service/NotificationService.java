package com.foodpe.backend.notification.service;

import com.foodpe.backend.notification.dto.UserNotificationDTO;
import com.foodpe.backend.notification.dto.NotificationStatsResponse;
import com.foodpe.backend.exception.ResourceNotFoundException;
import com.foodpe.backend.notification.model.NotificationEntity;
import com.foodpe.backend.notification.model.NotificationType; // Correct import
import com.foodpe.backend.model.User;
import com.foodpe.backend.repository.UserRepository;
import com.foodpe.backend.notification.repository.NotificationRepository; // Correct import
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map; // <-- FIX: Imported Map from java.util

@Service("notificationService") // Added a qualifier just in case of conflict
@Transactional(readOnly = true)
public class NotificationService {
    
    @Autowired
    private NotificationRepository notificationRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired(required = false) // Use required=false if FCM setup is optional or configured elsewhere
    private FirebaseMessagingService fcmService; 
    
    /**
     * Create and send notification to a user
     */
    @Async
    @Transactional
    public void sendNotification(Long userId, String title, String message, NotificationType type) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        // Save notification in database
        NotificationEntity notification = new NotificationEntity(user, title, message, type);
        notificationRepository.save(notification);
        
        // Send push notification via FCM (if service is available)
        if (fcmService != null && user.getFcmToken() != null && !user.getFcmToken().isEmpty()) {
            fcmService.sendPushNotification(user.getFcmToken(), title, message);
        }
    }
    
    /**
     * Send notification with additional data
     */
    @Async
    @Transactional
    public void sendNotificationWithData(Long userId, String title, String message, 
                                        NotificationType type, String jsonData) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        NotificationEntity notification = new NotificationEntity(user, title, message, type);
        notification.setData(jsonData);
        notificationRepository.save(notification);
        
        if (fcmService != null && user.getFcmToken() != null && !user.getFcmToken().isEmpty()) {
            // Note: In a real app, you might need to convert jsonData to Map<String, String> here
            // Map.of() is available since Java 9. Assuming your project uses Java 9 or newer.
            fcmService.sendPushNotificationWithData(user.getFcmToken(), title, message, Map.of("data", jsonData));
        }
    }
    
    /**
     * Get user's notifications with pagination
     */
    public Page<UserNotificationDTO> getUserNotifications(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<NotificationEntity> notifications = notificationRepository
                .findByUserIdOrderByCreatedAtDesc(userId, pageable);
        
        return notifications.map(UserNotificationDTO::new);
    }
    
    /**
     * Get unread notifications
     */
    public Page<UserNotificationDTO> getUnreadNotifications(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<NotificationEntity> notifications = notificationRepository
                .findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId, pageable);
        
        return notifications.map(UserNotificationDTO::new);
    }
    
    /**
     * Get notification statistics
     */
    public NotificationStatsResponse getNotificationStats(Long userId) {
        Long unreadCount = notificationRepository.countByUserIdAndIsReadFalse(userId);
        
        // Get recent notifications (last 7 days)
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        // Using JpaRepository's custom method definition
        List<NotificationEntity> recentNotifications = notificationRepository
                .findRecentNotifications(userId, sevenDaysAgo);
        
        return new NotificationStatsResponse((long) recentNotifications.size(), unreadCount);
    }
    
    /**
     * Mark notification as read
     */
    @Transactional
    public void markAsRead(Long notificationId, Long userId) {
        NotificationEntity notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        
        if (!notification.getUser().getId().equals(userId)) {
            throw new IllegalStateException("Notification does not belong to this user");
        }
        
        notification.setRead(true);
        notificationRepository.save(notification);
    }
    
    /**
     * Mark all notifications as read
     */
    @Transactional
    public void markAllAsRead(Long userId) {
        notificationRepository.markAllAsReadByUserId(userId);
    }
    
    /**
     * Delete notification
     */
    @Transactional
    public void deleteNotification(Long notificationId, Long userId) {
        NotificationEntity notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        
        if (!notification.getUser().getId().equals(userId)) {
            throw new IllegalStateException("Notification does not belong to this user");
        }
        
        notificationRepository.delete(notification);
    }
    
    // ==================== SCHEDULER/CLEANUP ====================
    
    /**
     * Cleanup old notifications (scheduled task)
     */
    @Transactional
    public void cleanupOldNotifications() {
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        notificationRepository.deleteByCreatedAtBefore(thirtyDaysAgo);
    }
    
    // ==================== PREDEFINED NOTIFICATION TEMPLATES ====================
    
    public void sendSubscriptionPurchasedNotification(Long userId, String restaurantName, Integer totalMeals) {
        String title = "Subscription Activated! 🎉";
        String message = String.format("Your subscription to %s is now active. You have %d meals available.", 
                restaurantName, totalMeals);
        sendNotification(userId, title, message, NotificationType.SUBSCRIPTION_PURCHASED);
    }
    
    public void sendSubscriptionExpiringNotification(Long userId, String restaurantName, int daysLeft) {
        String title = "Subscription Expiring Soon ⏰";
        String message = String.format("Your subscription to %s will expire in %d days. Renew now!", 
                restaurantName, daysLeft);
        sendNotification(userId, title, message, NotificationType.SUBSCRIPTION_EXPIRING_SOON);
    }
    
    public void sendMealVerifiedNotification(Long userId, String restaurantName, Integer remainingMeals) {
        String title = "Meal Verified ✅";
        String message = String.format("Enjoy your meal at %s! You have %d meals remaining.", 
                restaurantName, remainingMeals);
        sendNotification(userId, title, message, NotificationType.MEAL_VERIFIED);
    }
    
    public void sendWalletCreditedNotification(Long userId, Double amount) {
        String title = "Wallet Credited 💰";
        String message = String.format("₹%.2f has been added to your wallet.", amount);
        sendNotification(userId, title, message, NotificationType.WALLET_CREDITED);
    }
}
