package com.technova.helpdesk.service;

import com.technova.helpdesk.model.Ticket;

import java.util.List;

/**
 * Service interface defining business logic operations and workflow management for Tickets.
 */
public interface TicketService {

    /**
     * Creates a new support ticket after validating:
     * (non-empty subject/description, allowed categories, allowed priorities).
     *
     * @param ticket ticket entity to create
     * @return true if created, false otherwise
     */
    boolean createTicket(Ticket ticket);

    /**
     * Retrieves a ticket by its primary key ID.
     *
     * @param id ticket ID
     * @return Ticket entity or null if not found
     */
    Ticket getTicketById(Long id);

    /**
     * Retrieves all tickets in the system.
     *
     * @return list of Ticket entities
     */
    List<Ticket> getAllTickets();

    /**
     * Retrieves tickets submitted by a specific customer.
     *
     * @param customerId customer user ID
     * @return list of matching Ticket entities
     */
    List<Ticket> getCustomerTickets(Long customerId);

    /**
     * Retrieves tickets assigned to a specific support engineer.
     *
     * @param engineerId support engineer user ID
     * @return list of matching Ticket entities
     */
    List<Ticket> getEngineerTickets(Long engineerId);

    /**
     * Retrieves tickets matching a given status.
     *
     * @param status status filter
     * @return list of matching Ticket entities
     */
    List<Ticket> getTicketsByStatus(String status);

    /**
     * Retrieves tickets matching a given priority.
     *
     * @param priority priority filter
     * @return list of matching Ticket entities
     */
    List<Ticket> getTicketsByPriority(String priority);

    /**
     * Assigns a ticket to a validated Support Engineer.
     * Automatically transitions status to ASSIGNED if ticket was NEW/OPEN.
     *
     * @param ticketId   ticket ID
     * @param engineerId support engineer user ID
     * @return true if assigned, false otherwise
     */
    boolean assignEngineer(Long ticketId, Long engineerId);

    /**
     * Updates ticket content (subject, description, category, priority).
     *
     * @param ticket ticket entity with updated details
     * @return true if updated, false otherwise
     */
    boolean updateTicket(Ticket ticket);

    /**
     * Transitions a ticket to a new workflow status after validating permitted transitions.
     * Automatically manages resolved_at and closed_at timestamps.
     *
     * @param ticketId  ticket ID
     * @param newStatus target status (NEW/OPEN, ASSIGNED, IN_PROGRESS, RESOLVED, CLOSED)
     * @return true if updated, false otherwise
     */
    boolean updateTicketStatus(Long ticketId, String newStatus);

    boolean updateAssignedTicketStatus(Long engineerId, Long ticketId, String newStatus);

    boolean updateAssignedTicketEstimate(Long engineerId, Long ticketId,
                                          java.math.BigDecimal minHours, java.math.BigDecimal maxHours);

    java.util.List<String> getAllowedEngineerStatuses(Long engineerId, Long ticketId);

    /**
     * Deletes a ticket by ID.
     *
     * @param id ticket ID
     * @return true if deleted, false otherwise
     */
    boolean deleteTicket(Long id);
}
