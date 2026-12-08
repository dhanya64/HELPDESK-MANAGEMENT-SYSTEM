package com.technova.helpdesk.model;

import java.time.LocalDateTime;

/**
 * Domain model representing a comment or note added to a support ticket.
 * <p>
 * Comments can be contributed by Customers (updates, additional details)
 * or Support Engineers (troubleshooting progress, resolution instructions).
 * </p>
 */
public class TicketComment {

    private Long id;
    private Long ticketId;
    private Long userId;
    private String comment;
    private LocalDateTime createdAt;

    /**
     * Default no-argument constructor.
     */
    public TicketComment() {
    }

    /**
     * Constructor for creating a new comment.
     */
    public TicketComment(Long ticketId, Long userId, String comment) {
        this.ticketId = ticketId;
        this.userId = userId;
        this.comment = comment;
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Full-field constructor for existing database records.
     */
    public TicketComment(Long id, Long ticketId, Long userId, String comment, LocalDateTime createdAt) {
        this.id = id;
        this.ticketId = ticketId;
        this.userId = userId;
        this.comment = comment;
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

    public Long getTicketId() {
        return ticketId;
    }

    public void setTicketId(Long ticketId) {
        this.ticketId = ticketId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "TicketComment{" +
                "id=" + id +
                ", ticketId=" + ticketId +
                ", userId=" + userId +
                ", comment='" + comment + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
