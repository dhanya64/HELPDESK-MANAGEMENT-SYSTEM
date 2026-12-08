package com.technova.helpdesk.dao;

import com.technova.helpdesk.model.EngineerTicketDetails;
import com.technova.helpdesk.model.EngineerTicketFilter;
import com.technova.helpdesk.model.Ticket;

import java.util.List;

public interface EngineerTicketDAO {
    List<Ticket> findAssignedTickets(Long engineerId, EngineerTicketFilter filter);

    EngineerTicketDetails findAssignedTicketDetails(Long engineerId, Long ticketId);

    boolean isAssignedToEngineer(Long engineerId, Long ticketId);
}
