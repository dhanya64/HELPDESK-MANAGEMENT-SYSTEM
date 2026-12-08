package com.technova.helpdesk.service;

import com.technova.helpdesk.model.EngineerTicketDetails;
import com.technova.helpdesk.model.EngineerTicketFilter;
import com.technova.helpdesk.model.Ticket;

import java.util.List;

public interface EngineerTicketService {
    List<Ticket> getAssignedTickets(Long engineerId, EngineerTicketFilter filter);

    EngineerTicketDetails getAssignedTicketDetails(Long engineerId, Long ticketId);

    boolean isAssignedToEngineer(Long engineerId, Long ticketId);
}
