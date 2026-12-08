package com.technova.helpdesk.service;

import com.technova.helpdesk.dao.AdminAssignmentDAO;
import com.technova.helpdesk.dao.AdminAssignmentDAOImpl;
import com.technova.helpdesk.exception.ServiceException;
import com.technova.helpdesk.model.TicketAssignmentResult;

import java.util.Objects;

public class TicketAssignmentServiceImpl implements TicketAssignmentService {
    private final AdminAssignmentDAO assignmentDAO;

    public TicketAssignmentServiceImpl() {
        this(new AdminAssignmentDAOImpl());
    }

    public TicketAssignmentServiceImpl(AdminAssignmentDAO assignmentDAO) {
        this.assignmentDAO = Objects.requireNonNull(assignmentDAO);
    }

    @Override
    public TicketAssignmentResult assign(Long ticketId, Long engineerId) {
        if (ticketId == null || ticketId < 1 || engineerId == null || engineerId < 1) {
            throw new ServiceException("A valid ticket and engineer are required.");
        }
        TicketAssignmentResult result = assignmentDAO.assignTicketAndCreateNotifications(ticketId, engineerId);
        if (result == null) {
            throw new ServiceException("Ticket assignment did not return a result.");
        }
        return result;
    }
}
