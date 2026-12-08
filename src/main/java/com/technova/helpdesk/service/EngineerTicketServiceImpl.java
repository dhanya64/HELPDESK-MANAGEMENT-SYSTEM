package com.technova.helpdesk.service;

import com.technova.helpdesk.dao.EngineerTicketDAO;
import com.technova.helpdesk.dao.EngineerTicketDAOImpl;
import com.technova.helpdesk.exception.ServiceException;
import com.technova.helpdesk.model.EngineerTicketDetails;
import com.technova.helpdesk.model.EngineerTicketFilter;
import com.technova.helpdesk.model.Ticket;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

public class EngineerTicketServiceImpl implements EngineerTicketService {
    private static final Set<String> STATUSES =
            Set.of("NEW", "OPEN", "ASSIGNED", "IN_PROGRESS", "RESOLVED", "CLOSED");
    private static final Set<String> PRIORITIES = Set.of("LOW", "MEDIUM", "HIGH", "CRITICAL");
    private static final Set<String> CATEGORIES =
            Set.of("CABIN_DOOR_BROKEN", "AC_PROBLEM", "CHAIR_BROKEN", "ELECTRICAL_PROBLEMS",
                    "COMPUTER_LAPTOP_ISSUES", "INTERNET_NETWORK_ISSUES", "LIGHTING_PROBLEMS",
                    "PLUMBING_PROBLEMS", "FURNITURE_ISSUES", "SOFTWARE", "HARDWARE",
                    "NETWORK", "DATABASE", "CLOUD", "OTHER", "GENERAL");
    private final EngineerTicketDAO ticketDAO;

    public EngineerTicketServiceImpl() {
        this(new EngineerTicketDAOImpl());
    }

    public EngineerTicketServiceImpl(EngineerTicketDAO ticketDAO) {
        this.ticketDAO = Objects.requireNonNull(ticketDAO);
    }

    @Override
    public List<Ticket> getAssignedTickets(Long engineerId, EngineerTicketFilter filter) {
        requireEngineer(engineerId);
        if (filter == null) {
            filter = new EngineerTicketFilter(null, null, null, null);
        }
        if (filter.searchTerm() != null && filter.searchTerm().length() > 255) {
            throw new ServiceException("Ticket search must not exceed 255 characters.");
        }
        validateChoice(filter.status(), STATUSES, "status");
        validateChoice(filter.priority(), PRIORITIES, "priority");
        validateChoice(filter.category(), CATEGORIES, "category");
        return ticketDAO.findAssignedTickets(engineerId, new EngineerTicketFilter(
                filter.searchTerm() == null ? null : filter.searchTerm().trim(),
                normalize(filter.status()), normalize(filter.priority()), normalize(filter.category())));
    }

    @Override
    public EngineerTicketDetails getAssignedTicketDetails(Long engineerId, Long ticketId) {
        requireEngineer(engineerId);
        if (ticketId == null || ticketId < 1) {
            throw new ServiceException("A valid ticket ID is required.");
        }
        return ticketDAO.findAssignedTicketDetails(engineerId, ticketId);
    }

    @Override
    public boolean isAssignedToEngineer(Long engineerId, Long ticketId) {
        requireEngineer(engineerId);
        if (ticketId == null || ticketId < 1) {
            return false;
        }
        return ticketDAO.isAssignedToEngineer(engineerId, ticketId);
    }

    private void requireEngineer(Long engineerId) {
        if (engineerId == null || engineerId < 1) {
            throw new ServiceException("A valid Engineer session is required.");
        }
    }

    private void validateChoice(String value, Set<String> options, String field) {
        if (value != null && !value.isBlank() && !options.contains(value.trim().toUpperCase(Locale.ROOT))) {
            throw new ServiceException("Invalid ticket " + field + " filter.");
        }
    }

    private String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim().toUpperCase(Locale.ROOT);
    }
}
