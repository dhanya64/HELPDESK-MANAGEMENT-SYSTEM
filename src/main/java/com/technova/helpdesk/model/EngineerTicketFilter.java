package com.technova.helpdesk.model;

public record EngineerTicketFilter(String searchTerm, String status, String priority, String category) {
    public String getSearchTerm() { return searchTerm; }
    public String getStatus() { return status; }
    public String getPriority() { return priority; }
    public String getCategory() { return category; }
}
