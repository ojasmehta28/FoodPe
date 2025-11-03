package com.foodpe.backend.notification.config;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.foodpe.backend.notification.service.NotificationManagerService;

/**
 * Scheduled component to periodically clean up old notifications from the database.
 */
@Component
public class NotificationCleanupScheduler {
    
    @Autowired
    private NotificationManagerService notificationService;
    
    /**
     * Cleanup old notifications every day at 2 AM using a cron expression.
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanupOldNotifications() {
        notificationService.cleanupOldNotifications();
    }
}
