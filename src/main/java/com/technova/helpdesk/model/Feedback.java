package com.technova.helpdesk.model;

import java.time.LocalDateTime;

/**
 * Domain model representing customer feedback and rating for a resolved ticket.
 * <p>
 * Customers provide a satisfaction score (1 to 5 stars) and optional feedback comments.
 * </p>
 */
public class Feedback {

    private Long id;
    private Long ticketId;
    private Long customerId;
    private int rating;
    private String comments;
    private LocalDateTime createdAt;

    /**
     * Default no-argument constructor.
     */
    public Feedback() {
    }

    /**
     * Constructor for creating a new Feedback entry.
     */
    public Feedback(Long ticketId, Long customerId, int rating, String comments) {
        this.ticketId = ticketId;
        this.customerId = customerId;
        this.rating = rating;
        this.comments = comments;
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Full-field constructor for existing database records.
     */
    public Feedback(Long id, Long ticketId, Long customerId, int rating, String comments, LocalDateTime createdAt) {
        this.id = id;
        this.ticketId = ticketId;
        this.customerId = customerId;
        this.rating = rating;
        this.comments = comments;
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

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getComments() {
        return comments;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Feedback{" +
                "id=" + id +
                ", ticketId=" + ticketId +
                ", customerId=" + customerId +
                ", rating=" + rating +
                ", comments='" + comments + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
