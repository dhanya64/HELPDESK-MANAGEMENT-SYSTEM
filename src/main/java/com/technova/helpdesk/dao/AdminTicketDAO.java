package com.technova.helpdesk.dao;

import com.technova.helpdesk.model.AdminTicketDetail;
import com.technova.helpdesk.model.AdminTicketFilter;
import com.technova.helpdesk.model.AdminTicketSummary;

import java.util.List;

public interface AdminTicketDAO {
    List<AdminTicketSummary> findTickets(AdminTicketFilter filter);

    AdminTicketDetail findTicketDetails(Long ticketId);
}
