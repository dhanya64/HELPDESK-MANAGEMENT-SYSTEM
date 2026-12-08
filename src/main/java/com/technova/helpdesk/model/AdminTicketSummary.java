package com.technova.helpdesk.model;

import java.time.LocalDateTime;

public record AdminTicketSummary(
        Long id,
        String subject,
        String customerName,
        Long engineerId,
        String engineerName,
        String status,
        String priority,
        String category,
        LocalDateTime createdAt) {
    public Long getId() { return id; }
    public String getSubject() { return subject; }
    public String getCustomerName() { return customerName; }
    public Long getEngineerId() { return engineerId; }
    public String getEngineerName() { return engineerName; }
    public String getStatus() { return status; }
    public String getPriority() { return priority; }
    public String getCategory() { return category; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
