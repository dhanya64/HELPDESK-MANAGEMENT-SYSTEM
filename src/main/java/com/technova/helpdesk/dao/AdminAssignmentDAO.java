package com.technova.helpdesk.dao;

import com.technova.helpdesk.model.TicketAssignmentResult;

public interface AdminAssignmentDAO {
    TicketAssignmentResult assignTicketAndCreateNotifications(Long ticketId, Long engineerId);
}
