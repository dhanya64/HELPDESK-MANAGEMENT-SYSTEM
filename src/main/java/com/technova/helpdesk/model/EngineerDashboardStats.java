package com.technova.helpdesk.model;

public record EngineerDashboardStats(long totalAssigned, long newOrAssigned, long inProgress, long resolved) {
    public long getTotalAssigned() { return totalAssigned; }
    public long getNewOrAssigned() { return newOrAssigned; }
    public long getInProgress() { return inProgress; }
    public long getResolved() { return resolved; }
}
