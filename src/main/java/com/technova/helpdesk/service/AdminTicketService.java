package com.technova.helpdesk.service;

import com.technova.helpdesk.model.AdminTicketDetail;
import com.technova.helpdesk.model.AdminTicketFilter;
import com.technova.helpdesk.model.AdminTicketSummary;

import java.util.List;

public interface AdminTicketService {
    List<AdminTicketSummary> searchTickets(AdminTicketFilter filter);

    AdminTicketDetail getTicketDetails(Long ticketId);
}
