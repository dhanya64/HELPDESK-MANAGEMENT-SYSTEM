package com.technova.helpdesk.model;

import java.time.LocalDateTime;

/**
 * Domain model representing a system notification delivered to a user.
 * <p>
 * Notifications inform users about ticket assignments, status transitions,
 * new comments, and feedback requests.
 * </p>
 */
public class Notification {

    private Long id;
    private Long userId;
    private String message;
    private String type;
    private boolean isRead;
    private LocalDateTime createdAt;

    /**
     * Default no-argument constructor.
     */
    public Notification() {
    }

    /**
     * Constructor for creating a new unread notification.
     */
    public Notification(Long userId, String message, String type) {
        this.userId = userId;
        this.message = message;
        this.type = (type != null && !type.trim().isEmpty()) ? type : "INFO";
        this.isRead = false;
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Full-field constructor for existing database records.
     */
    public Notification(Long id, Long userId, String message, String type, boolean isRead, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.message = message;
        this.type = type;
        this.isRead = isRead;
        this.createdAt = createdAt;
    }

    // =========================================================================
    // Getters and Setters (Encapsulation)
    // =========================================================================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Notification{" +
                "id=" + id +
                ", userId=" + userId +
                ", message='" + message + '\'' +
                ", type='" + type + '\'' +
                ", isRead=" + isRead +
                ", createdAt=" + createdAt +
                '}';
    }
}
