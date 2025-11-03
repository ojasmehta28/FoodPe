package com.foodpe.backend.notification.dto;

import com.foodpe.backend.notification.model.NotificationEntity;
import com.foodpe.backend.notification.model.NotificationType;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for presenting a notification to the client.
 */
public class UserNotificationDTO {
    private Long id;
    private String title;
    private String message;
    private NotificationType type;
    private boolean isRead;
    private String data;
    private LocalDateTime createdAt;

    // Constructor from Entity (assumes NotificationEntity exists)
    public UserNotificationDTO(NotificationEntity entity) {
        this.id = entity.getId();
        this.title = entity.getTitle();
        this.message = entity.getMessage();
        this.type = entity.getType();
        this.isRead = entity.isRead();
        this.data = entity.getData();
        this.createdAt = entity.getCreatedAt();
    }

    // Default Constructor (required for JSON deserialization)
    public UserNotificationDTO() {}

    // Getters and Setters (omitted for brevity, but should be present in real code)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public NotificationType getType() { return type; }
    public void setType(NotificationType type) { this.type = type; }
    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }
    public String getData() { return data; }
    public void setData(String data) { this.data = data; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
