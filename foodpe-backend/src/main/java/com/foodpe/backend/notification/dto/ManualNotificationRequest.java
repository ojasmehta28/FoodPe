package com.foodpe.backend.notification.dto;

import com.foodpe.backend.notification.model.NotificationType;
import java.util.List;

/**
 * Request body for an admin to send a manual notification.
 * This DTO supports sending to a list of users (userIds) OR a single user (userId).
 * It now provides both getType() (String) and getNotificationType() (Enum).
 */
public class ManualNotificationRequest {
    // For batch sending (optional)
    private List<Long> userIds;

    // For single user sending
    private Long userId; 
    
    private String title;
    private String message;
    
    // Field to hold the notification type string from the JSON request body
    private String type; 
    private String jsonData;


    // Default Constructor
    public ManualNotificationRequest() {}

    // Getters and Setters
    
    public List<Long> getUserIds() { return userIds; }
    public void setUserIds(List<Long> userIds) { this.userIds = userIds; }
    
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    // Getter 1: Used by NotificationType.valueOf(request.getType())
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    
    // Getter 2: The method now required by your other code. 
    // It converts the stored String 'type' into the NotificationType enum.
    public NotificationType getNotificationType() { 
        if (this.type == null) {
            throw new IllegalArgumentException("Notification type cannot be null in the request.");
        }
        // Assuming your enum is defined using UPPERCASE names (e.g., NotificationType.ORDER_STATUS)
        return NotificationType.valueOf(this.type.toUpperCase()); 
    }
    
    public String getJsonData() { return jsonData; }
    public void setJsonData(String jsonData) { this.jsonData = jsonData; }
}