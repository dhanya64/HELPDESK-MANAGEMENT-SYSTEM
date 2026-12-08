
package com.technova.helpdesk.model;

public record AdminDashboardStats(
        long totalEmployees,
        long totalEngineers,
        long totalTickets,
        long newTickets,
        long assignedTickets,
        long inProgressTickets,
        long resolvedTickets,
        long closedTickets,
        long criticalTickets) {

    public long getTotalEmployees() { return totalEmployees; }
    public long getTotalEngineers() { return totalEngineers; }
    public long getTotalTickets() { return totalTickets; }
    public long getNewTickets() { return newTickets; }
    public long getAssignedTickets() { return assignedTickets; }
    public long getInProgressTickets() { return inProgressTickets; }
    public long getResolvedTickets() { return resolvedTickets; }
    public long getClosedTickets() { return closedTickets; }
    public long getCriticalTickets() { return criticalTickets; }
}
