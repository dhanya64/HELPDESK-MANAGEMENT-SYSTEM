package com.technova.helpdesk.service;

import com.technova.helpdesk.dao.AdminTicketDAO;
import com.technova.helpdesk.dao.AdminTicketDAOImpl;
import com.technova.helpdesk.exception.ServiceException;
import com.technova.helpdesk.model.AdminTicketDetail;
import com.technova.helpdesk.model.AdminTicketFilter;
import com.technova.helpdesk.model.AdminTicketSummary;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

public class AdminTicketServiceImpl implements AdminTicketService {
    private static final Set<String> STATUSES =
            Set.of("NEW", "OPEN", "ASSIGNED", "IN_PROGRESS", "RESOLVED", "CLOSED");
    private static final Set<String> PRIORITIES = Set.of("LOW", "MEDIUM", "HIGH", "CRITICAL");
    private static final Set<String> CATEGORIES =
            Set.of("CABIN_DOOR_BROKEN", "AC_PROBLEM", "CHAIR_BROKEN", "ELECTRICAL_PROBLEMS",
                    "COMPUTER_LAPTOP_ISSUES", "INTERNET_NETWORK_ISSUES", "LIGHTING_PROBLEMS",
                    "PLUMBING_PROBLEMS", "FURNITURE_ISSUES", "SOFTWARE", "HARDWARE",
                    "NETWORK", "DATABASE", "CLOUD", "OTHER", "GENERAL");
    private final AdminTicketDAO ticketDAO;

    public AdminTicketServiceImpl() {
        this(new AdminTicketDAOImpl());
    }

    public AdminTicketServiceImpl(AdminTicketDAO ticketDAO) {
        this.ticketDAO = Objects.requireNonNull(ticketDAO);
    }

    @Override
    public List<AdminTicketSummary> searchTickets(AdminTicketFilter filter) {
        if (filter == null) {
            filter = new AdminTicketFilter(null, null, null, null, null, null, false);
        }
        if (filter.searchTerm() != null && filter.searchTerm().length() > 255) {
            throw new ServiceException("Ticket search must not exceed 255 characters.");
        }
        validateChoice(filter.status(), STATUSES, "status");
        validateChoice(filter.priority(), PRIORITIES, "priority");
        validateChoice(filter.category(), CATEGORIES, "category");
        validateId(filter.customerId(), "employee");
        validateId(filter.engineerId(), "engineer");
        AdminTicketFilter normalized = new AdminTicketFilter(
                filter.searchTerm() == null ? null : filter.searchTerm().trim(),
                normalize(filter.status()), normalize(filter.priority()), normalize(filter.category()),
                filter.customerId(), filter.engineerId(), filter.unresolvedOnly());
        return ticketDAO.findTickets(normalized);
    }

    @Override
    public AdminTicketDetail getTicketDetails(Long ticketId) {
        validateId(ticketId, "ticket");
        return ticketDAO.findTicketDetails(ticketId);
    }

    private void validateChoice(String value, Set<String> allowed, String label) {
        if (value != null && !value.isBlank() && !allowed.contains(value.trim().toUpperCase(Locale.ROOT))) {
            throw new ServiceException("Invalid ticket " + label + " filter.");
        }
    }

    private String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim().toUpperCase(Locale.ROOT);
    }

    private void validateId(Long id, String label) {
        if (id != null && id < 1) {
            throw new ServiceException("Invalid " + label + " ID.");
        }
    }
}
