package com.technova.helpdesk.service;

import com.technova.helpdesk.dao.TicketDAO;
import com.technova.helpdesk.dao.TicketDAOImpl;
import com.technova.helpdesk.dao.UserDAO;
import com.technova.helpdesk.dao.UserDAOImpl;
import com.technova.helpdesk.exception.ServiceException;
import com.technova.helpdesk.model.Ticket;
import com.technova.helpdesk.model.User;
import com.technova.helpdesk.util.BusinessTime;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * Business logic implementation of {@link TicketService}.
 */
public class TicketServiceImpl implements TicketService {

    private static final Set<String> ALLOWED_CATEGORIES = Set.of(
            "CABIN_DOOR_BROKEN", "AC_PROBLEM", "CHAIR_BROKEN", "ELECTRICAL_PROBLEMS",
            "COMPUTER_LAPTOP_ISSUES", "INTERNET_NETWORK_ISSUES", "LIGHTING_PROBLEMS",
            "PLUMBING_PROBLEMS", "FURNITURE_ISSUES", "OTHER",
            "SOFTWARE", "HARDWARE", "NETWORK", "DATABASE", "CLOUD", "GENERAL"
    );

    private static final Set<String> ALLOWED_PRIORITIES = Set.of(
            "LOW", "MEDIUM", "HIGH", "CRITICAL"
    );

    private final TicketDAO ticketDAO;
    private final UserDAO userDAO;

    /**
     * Constructor injection for TicketDAO and UserDAO.
     *
     * @param ticketDAO Data access object for ticket operations
     * @param userDAO   Data access object for user validation
     */
    public TicketServiceImpl(TicketDAO ticketDAO, UserDAO userDAO) {
        this.ticketDAO = ticketDAO;
        this.userDAO = userDAO;
    }

    /**
     * Default constructor for standard Servlet lifecycle usage.
     */
    public TicketServiceImpl() {
        this(new TicketDAOImpl(), new UserDAOImpl());
    }

    @Override
    public boolean createTicket(Ticket ticket) {
        if (ticket == null) {
            throw new ServiceException("Ticket cannot be null.");
        }
        if (ticket.getCustomerId() == null) {
            throw new ServiceException("Ticket must be associated with a valid employee ID.");
        }

        // Validate subject
        if (ticket.getSubject() == null || ticket.getSubject().trim().isEmpty()) {
            throw new ServiceException("Ticket subject cannot be empty.");
        }
        ticket.setSubject(ticket.getSubject().trim());

        // Validate description
        if (ticket.getDescription() == null || ticket.getDescription().trim().isEmpty()) {
            throw new ServiceException("Ticket description cannot be empty.");
        }
        ticket.setDescription(ticket.getDescription().trim());

        if (ticket.getLocation() == null || ticket.getLocation().trim().isEmpty()) {
            throw new ServiceException("Office location or cabin number is required.");
        }
        ticket.setLocation(ticket.getLocation().trim());

        // Validate category
        String category = ticket.getCategory() != null ? ticket.getCategory().trim().toUpperCase() : "OTHER";
        if (!ALLOWED_CATEGORIES.contains(category)) {
            throw new ServiceException("Invalid category: " + category + ". Allowed: SOFTWARE, HARDWARE, NETWORK, DATABASE, CLOUD, OTHER.");
        }
        ticket.setCategory(category);
        if ("OTHER".equals(category)
                && (ticket.getOtherCategoryDescription() == null
                || ticket.getOtherCategoryDescription().trim().isEmpty())) {
            throw new ServiceException("Describe the issue when selecting Other.");
        }
        if (ticket.getOtherCategoryDescription() != null) {
            ticket.setOtherCategoryDescription(ticket.getOtherCategoryDescription().trim());
        }

        // Validate priority
        String priority = ticket.getPriority() != null ? ticket.getPriority().trim().toUpperCase() : "MEDIUM";
        if (!ALLOWED_PRIORITIES.contains(priority)) {
            throw new ServiceException("Invalid priority: " + priority + ". Allowed: LOW, MEDIUM, HIGH, CRITICAL.");
        }
        ticket.setPriority(priority);

        // Initial status: OPEN / NEW
        if (ticket.getStatus() == null || ticket.getStatus().trim().isEmpty()) {
            ticket.setStatus("OPEN");
        } else {
            ticket.setStatus(ticket.getStatus().trim().toUpperCase());
        }

        LocalDateTime now = LocalDateTime.now();
        ticket.setCreatedAt(now);
        ticket.setUpdatedAt(now);

        return ticketDAO.save(ticket);
    }

    @Override
    public Ticket getTicketById(Long id) {
        if (id == null) {
            return null;
        }
        return ticketDAO.findById(id);
    }

    @Override
    public List<Ticket> getAllTickets() {
        return ticketDAO.findAll();
    }

    @Override
    public List<Ticket> getCustomerTickets(Long customerId) {
        if (customerId == null) {
            return List.of();
        }
        return ticketDAO.findByCustomerId(customerId);
    }

    @Override
    public List<Ticket> getEngineerTickets(Long engineerId) {
        if (engineerId == null) {
            return List.of();
        }
        return ticketDAO.findByEngineerId(engineerId);
    }

    @Override
    public List<Ticket> getTicketsByStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            return List.of();
        }
        return ticketDAO.findByStatus(status.trim().toUpperCase());
    }

    @Override
    public List<Ticket> getTicketsByPriority(String priority) {
        if (priority == null || priority.trim().isEmpty()) {
            return List.of();
        }
        return ticketDAO.findByPriority(priority.trim().toUpperCase());
    }

    @Override
    public boolean assignEngineer(Long ticketId, Long engineerId) {
        if (ticketId == null) {
            throw new ServiceException("Ticket ID is required for engineer assignment.");
        }

        Ticket ticket = ticketDAO.findById(ticketId);
        if (ticket == null) {
            throw new ServiceException("Ticket with ID " + ticketId + " does not exist.");
        }

        if (engineerId != null) {
            User engineer = userDAO.findById(engineerId);
            if (engineer == null) {
                throw new ServiceException("User with ID " + engineerId + " does not exist.");
            }
            if (!"ENGINEER".equalsIgnoreCase(engineer.getRole())) {
                throw new ServiceException("User is not a Support Engineer (role: " + engineer.getRole() + ").");
            }
        }

        boolean assigned = ticketDAO.assignEngineer(ticketId, engineerId);
        if (assigned) {
            ticket.setAssignedEngineerId(engineerId);
            // If ticket was in initial state (OPEN or NEW), transition to ASSIGNED
            String currentStatus = ticket.getStatus();
            if ("OPEN".equalsIgnoreCase(currentStatus) || "NEW".equalsIgnoreCase(currentStatus)) {
                ticketDAO.updateStatus(ticketId, "ASSIGNED");
                ticket.setStatus("ASSIGNED");
            }
        }
        return assigned;
    }

    @Override
    public boolean updateTicket(Ticket ticket) {
        if (ticket == null || ticket.getId() == null) {
            throw new ServiceException("Ticket and Ticket ID are required for update.");
        }

        Ticket existing = ticketDAO.findById(ticket.getId());
        if (existing == null) {
            throw new ServiceException("Ticket with ID " + ticket.getId() + " does not exist.");
        }

        if (ticket.getSubject() != null && !ticket.getSubject().trim().isEmpty()) {
            existing.setSubject(ticket.getSubject().trim());
        }

        if (ticket.getDescription() != null && !ticket.getDescription().trim().isEmpty()) {
            existing.setDescription(ticket.getDescription().trim());
        }

        if (ticket.getCategory() != null) {
            String cat = ticket.getCategory().trim().toUpperCase();
            if (!ALLOWED_CATEGORIES.contains(cat)) {
                throw new ServiceException("Invalid category: " + cat);
            }
            existing.setCategory(cat);
        }

        if (ticket.getPriority() != null) {
            String prio = ticket.getPriority().trim().toUpperCase();
            if (!ALLOWED_PRIORITIES.contains(prio)) {
                throw new ServiceException("Invalid priority: " + prio);
            }
            existing.setPriority(prio);
        }

        return ticketDAO.update(existing);
    }

    @Override
    public boolean updateTicketStatus(Long ticketId, String newStatus) {
        if (ticketId == null || newStatus == null || newStatus.trim().isEmpty()) {
            throw new ServiceException("Ticket ID and target status are required.");
        }

        Ticket ticket = ticketDAO.findById(ticketId);
        if (ticket == null) {
            throw new ServiceException("Ticket with ID " + ticketId + " does not exist.");
        }

        String target = newStatus.trim().toUpperCase();
        String current = ticket.getStatus() != null ? ticket.getStatus().trim().toUpperCase() : "OPEN";

        // Validate workflow transitions
        if (!isValidTransition(current, target)) {
            throw new ServiceException("Invalid ticket status transition from " + current + " to " + target + ".");
        }

        LocalDateTime now = LocalDateTime.now();
        if ("RESOLVED".equals(target)) {
            ticket.setResolvedAt(now);
        } else if ("CLOSED".equals(target)) {
            ticket.setClosedAt(now);
            if (ticket.getResolvedAt() == null) {
                ticket.setResolvedAt(now);
            }
        } else if ("IN_PROGRESS".equals(target) || "OPEN".equals(target) || "NEW".equals(target)) {
            // Reopening ticket
            if ("RESOLVED".equals(current) || "CLOSED".equals(current)) {
                ticket.setResolvedAt(null);
                ticket.setClosedAt(null);
            }
        }

        ticket.setStatus(target);
        ticket.setUpdatedAt(now);

        return ticketDAO.update(ticket);
    }

    @Override
    public boolean updateAssignedTicketStatus(Long engineerId, Long ticketId, String newStatus) {
        if (engineerId == null || engineerId < 1 || ticketId == null || ticketId < 1
                || newStatus == null || newStatus.trim().isEmpty()) {
            throw new ServiceException("Engineer ID, ticket ID, and target status are required.");
        }

        Ticket ticket = ticketDAO.findById(ticketId);
        if (ticket == null || !engineerId.equals(ticket.getAssignedEngineerId())) {
            throw new ServiceException("Ticket is not assigned to this Engineer.");
        }

        String target = newStatus.trim().toUpperCase();
        if ("ASSIGNED".equals(target)) {
            throw new ServiceException("Engineers cannot assign or reassign tickets.");
        }
        String current = ticket.getStatus() != null ? ticket.getStatus().trim().toUpperCase() : "OPEN";
        if (!isValidTransition(current, target)) {
            throw new ServiceException("Invalid ticket status transition from " + current + " to " + target + ".");
        }
        return ticketDAO.updateStatusForEngineer(ticketId, engineerId, current, target);
    }

    @Override
    public boolean updateAssignedTicketEstimate(Long engineerId, Long ticketId,
                                                BigDecimal minHours, BigDecimal maxHours) {
        if (engineerId == null || engineerId < 1 || ticketId == null || ticketId < 1
                || minHours == null || maxHours == null || minHours.signum() <= 0
                || maxHours.compareTo(minHours) < 0 || maxHours.compareTo(new BigDecimal("2000")) > 0) {
            throw new ServiceException("Enter a valid estimated time range.");
        }
        Ticket ticket = ticketDAO.findById(ticketId);
        if (ticket == null || !engineerId.equals(ticket.getAssignedEngineerId())) {
            throw new ServiceException("Ticket is not assigned to this Engineer.");
        }
        LocalDateTime dueAt = BusinessTime.addWorkingHours(LocalDateTime.now(), maxHours);
        return ticketDAO.updateEstimateForEngineer(ticketId, engineerId, minHours, maxHours, dueAt);
    }

    @Override
    public List<String> getAllowedEngineerStatuses(Long engineerId, Long ticketId) {
        if (engineerId == null || engineerId < 1 || ticketId == null || ticketId < 1) {
            throw new ServiceException("Engineer ID and ticket ID are required.");
        }
        Ticket ticket = ticketDAO.findById(ticketId);
        if (ticket == null || !engineerId.equals(ticket.getAssignedEngineerId())) {
            throw new ServiceException("Ticket is not assigned to this Engineer.");
        }
        String current = ticket.getStatus() == null ? "OPEN" : ticket.getStatus().trim().toUpperCase();
        return List.of("OPEN", "NEW", "IN_PROGRESS", "RESOLVED", "CLOSED").stream()
                .filter(target -> !target.equals(current) && isValidTransition(current, target))
                .toList();
    }

    @Override
    public boolean deleteTicket(Long id) {
        if (id == null) {
            throw new ServiceException("Cannot delete ticket without an ID.");
        }
        return ticketDAO.delete(id);
    }

    /**
     * Validates permitted ticket workflow transitions:
     * NEW/OPEN -> ASSIGNED -> IN_PROGRESS -> RESOLVED -> CLOSED
     * Allows reopening (RESOLVED/CLOSED -> IN_PROGRESS or OPEN/NEW).
     */
    private boolean isValidTransition(String current, String target) {
        if (current.equals(target)) {
            return true;
        }

        return switch (current) {
            case "OPEN", "NEW" -> target.equals("ASSIGNED") || target.equals("IN_PROGRESS") || target.equals("CLOSED");
            case "ASSIGNED" -> target.equals("IN_PROGRESS") || target.equals("OPEN") || target.equals("NEW") || target.equals("CLOSED");
            case "IN_PROGRESS" -> target.equals("RESOLVED") || target.equals("ASSIGNED") || target.equals("CLOSED");
            case "RESOLVED" -> target.equals("CLOSED") || target.equals("IN_PROGRESS") || target.equals("OPEN") || target.equals("NEW"); // Reopen allowed
            case "CLOSED" -> target.equals("OPEN") || target.equals("NEW") || target.equals("IN_PROGRESS"); // Reopen allowed
            default -> false;
        };
    }
}
