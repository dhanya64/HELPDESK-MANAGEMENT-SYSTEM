package com.technova.helpdesk.service;

import com.technova.helpdesk.model.TicketAssignmentResult;

public interface TicketAssignmentService {
    TicketAssignmentResult assign(Long ticketId, Long engineerId);
}
