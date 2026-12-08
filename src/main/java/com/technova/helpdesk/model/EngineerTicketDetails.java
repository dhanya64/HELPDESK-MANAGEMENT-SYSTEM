package com.technova.helpdesk.model;

import java.util.List;

public record EngineerTicketDetails(Ticket ticket, CustomerContactView customer, List<AdminTicketComment> comments) {
    public Ticket getTicket() { return ticket; }
    public CustomerContactView getCustomer() { return customer; }
    public List<AdminTicketComment> getComments() { return comments; }
}
