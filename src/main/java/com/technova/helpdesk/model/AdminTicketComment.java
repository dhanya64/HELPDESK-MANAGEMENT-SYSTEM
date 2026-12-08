package com.technova.helpdesk.model;

import java.time.LocalDateTime;

public record AdminTicketComment(Long id, String authorName, String comment, LocalDateTime createdAt) {
    public Long getId() { return id; }
    public String getAuthorName() { return authorName; }
    public String getComment() { return comment; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
