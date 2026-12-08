package com.technova.helpdesk.model;

public record AdminTicketFilter(
        String searchTerm,
        String status,
        String priority,
        String category,
        Long customerId,
        Long engineerId,
        boolean unresolvedOnly) {
    public String getSearchTerm() { return searchTerm; }
    public String getStatus() { return status; }
    public String getPriority() { return priority; }
    public String getCategory() { return category; }
    public Long getCustomerId() { return customerId; }
    public Long getEngineerId() { return engineerId; }
    public boolean isUnresolvedOnly() { return unresolvedOnly; }
}
