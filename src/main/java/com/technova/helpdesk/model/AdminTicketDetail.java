package com.technova.helpdesk.model;

import java.util.List;

public record AdminTicketDetail(AdminTicketSummary ticket, String description, List<AdminTicketComment> comments) {
    public AdminTicketSummary getTicket() { return ticket; }
    public String getDescription() { return description; }
    public List<AdminTicketComment> getComments() { return comments; }
}
