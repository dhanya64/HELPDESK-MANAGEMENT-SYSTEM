package com.technova.helpdesk.model;

public record EngineerReportRow(Long engineerId, String engineerName, long completedTickets) {
    public Long getEngineerId() { return engineerId; }
    public String getEngineerName() { return engineerName; }
    public long getCompletedTickets() { return completedTickets; }
}
