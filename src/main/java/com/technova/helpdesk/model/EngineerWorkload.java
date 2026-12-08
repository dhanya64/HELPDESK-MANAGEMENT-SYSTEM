package com.technova.helpdesk.model;

public record EngineerWorkload(Long engineerId, String engineerName, long assignedTickets) {
    public Long getEngineerId() { return engineerId; }
    public String getEngineerName() { return engineerName; }
    public long getAssignedTickets() { return assignedTickets; }
}
