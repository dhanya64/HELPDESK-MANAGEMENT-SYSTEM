package com.technova.helpdesk.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Domain model representing a Support Ticket in the HelpDesk system.
 * <p>
 * Encapsulates the entire ticket lifecycle: submission by customer,
 * categorization, engineer assignment, resolution, and closure.
 * </p>
 */
public class Ticket {

    private Long id;
    private Long customerId;
    private Long assignedEngineerId;
    private String subject;
    private String description;
    private String category;
    private String location;
    private String otherCategoryDescription;
    private BigDecimal estimatedMinHours;
    private BigDecimal estimatedMaxHours;
    private LocalDateTime expectedResolutionAt;
    private String priority;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime resolvedAt;
    private LocalDateTime closedAt;

    /**
     * Default no-argument constructor.
     */
    public Ticket() {
    }

    /**
     * Constructor for creating a new Ticket submission.
     * Initializes default status to 'OPEN' and timestamps to now.
     */
    public Ticket(Long customerId, String subject, String description, String category, String priority) {
        this.customerId = customerId;
        this.subject = subject;
        this.description = description;
        this.category = (category != null && !category.trim().isEmpty()) ? category : "GENERAL";
        this.priority = (priority != null && !priority.trim().isEmpty()) ? priority : "MEDIUM";
        this.status = "OPEN";
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    /**
     * Full-field constructor for instantiating Ticket from database records.
     */
    public Ticket(Long id, Long customerId, Long assignedEngineerId, String subject, String description,
                  String category, String priority, String status, LocalDateTime createdAt,
                  LocalDateTime updatedAt, LocalDateTime resolvedAt, LocalDateTime closedAt) {
        this.id = id;
        this.customerId = customerId;
        this.assignedEngineerId = assignedEngineerId;
        this.subject = subject;
        this.description = description;
        this.category = category;
        this.priority = priority;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.resolvedAt = resolvedAt;
        this.closedAt = closedAt;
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

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Long getAssignedEngineerId() {
        return assignedEngineerId;
    }

    public void setAssignedEngineerId(Long assignedEngineerId) {
        this.assignedEngineerId = assignedEngineerId;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getOtherCategoryDescription() {
        return otherCategoryDescription;
    }

    public void setOtherCategoryDescription(String otherCategoryDescription) {
        this.otherCategoryDescription = otherCategoryDescription;
    }

    public BigDecimal getEstimatedMinHours() {
        return estimatedMinHours;
    }

    public void setEstimatedMinHours(BigDecimal estimatedMinHours) {
        this.estimatedMinHours = estimatedMinHours;
    }

    public BigDecimal getEstimatedMaxHours() {
        return estimatedMaxHours;
    }

    public void setEstimatedMaxHours(BigDecimal estimatedMaxHours) {
        this.estimatedMaxHours = estimatedMaxHours;
    }

    public LocalDateTime getExpectedResolutionAt() {
        return expectedResolutionAt;
    }

    public void setExpectedResolutionAt(LocalDateTime expectedResolutionAt) {
        this.expectedResolutionAt = expectedResolutionAt;
    }

    public boolean isOverdue() {
        return expectedResolutionAt != null
                && resolvedAt == null
                && !"CLOSED".equalsIgnoreCase(status)
                && !"RESOLVED".equalsIgnoreCase(status)
                && expectedResolutionAt.isBefore(LocalDateTime.now());
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(LocalDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public LocalDateTime getClosedAt() {
        return closedAt;
    }

    public void setClosedAt(LocalDateTime closedAt) {
        this.closedAt = closedAt;
    }

    @Override
    public String toString() {
        return "Ticket{" +
                "id=" + id +
                ", customerId=" + customerId +
                ", assignedEngineerId=" + assignedEngineerId +
                ", subject='" + subject + '\'' +
                ", category='" + category + '\'' +
                ", priority='" + priority + '\'' +
                ", status='" + status + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                ", resolvedAt=" + resolvedAt +
                ", closedAt=" + closedAt +
                '}';
    }
}
