package com.foodpe.backend.notification.service;

import com.google.firebase.messaging.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Map; // Import Map

/**
 * Service responsible for integration with Firebase Cloud Messaging (FCM).
 */
@Service
public class FirebaseMessagingService {
    
    private static final Logger logger = LoggerFactory.getLogger(FirebaseMessagingService.class);
    
    /**
     * Send push notification to a single device without custom data payload.
     */
    @Async
    public void sendPushNotification(String fcmToken, String title, String body) {
        if (fcmToken == null || fcmToken.isEmpty()) {
            logger.warn("FCM Token is null or empty. Skipping push notification.");
            return;
        }
        
        try {
            Message message = Message.builder()
                    .setToken(fcmToken)
                    .setNotification(com.google.firebase.messaging.Notification.builder()
                            .setTitle(title)
                            .setBody(body)
                            .build())
                    .setAndroidConfig(AndroidConfig.builder()
                            .setPriority(AndroidConfig.Priority.HIGH)
                            .build())
                    .setApnsConfig(ApnsConfig.builder()
                            .setAps(Aps.builder()
                                    .setSound("default")
                                    .build())
                            .build())
                    .build();
            
            String response = FirebaseMessaging.getInstance().send(message);
            logger.info("Successfully sent FCM message: " + response);
            
        } catch (FirebaseMessagingException e) {
            logger.error("Error sending FCM notification to token {}: {}", fcmToken, e.getMessage());
        }
    }
    
    /**
     * Send push notification with custom data payload for more complex handling on the client side.
     * The dataPayload map is sent directly as the custom data.
     * * @param dataPayload A map containing the key-value pairs to send in the data field.
     */
    @Async
    public void sendPushNotificationWithData(String fcmToken, String title, String body, Map<String, String> dataPayload) {
        if (fcmToken == null || fcmToken.isEmpty()) {
            logger.warn("FCM Token is null or empty. Skipping push notification with data.");
            return;
        }

        try {
            Message message = Message.builder()
                    .setToken(fcmToken)
                    .setNotification(com.google.firebase.messaging.Notification.builder()
                            .setTitle(title)
                            .setBody(body)
                            .build())
                    .putAllData(dataPayload) // <-- FIX: Using the passed Map directly
                    .setAndroidConfig(AndroidConfig.builder()
                            .setPriority(AndroidConfig.Priority.HIGH)
                            .build())
                    .setApnsConfig(ApnsConfig.builder()
                            .setAps(Aps.builder()
                                    .setSound("default")
                                    .setBadge(1)
                                    .build())
                            .build())
                    .build();
            
            String response = FirebaseMessaging.getInstance().send(message);
            logger.info("Successfully sent FCM message with data: " + response);
            
        } catch (FirebaseMessagingException e) {
            logger.error("Error sending FCM notification with data to token {}: {}", fcmToken, e.getMessage());
        }
    }
}
