package com.technova.helpdesk.dao;

import com.technova.helpdesk.model.Ticket;

import java.util.List;

/**
 * Data Access Object interface for {@link Ticket} entities.
 */
public interface TicketDAO {

    /**
     * Finds a ticket by its primary key ID.
     *
     * @param id ticket ID
     * @return Ticket entity or null if not found
     */
    Ticket findById(Long id);

    /**
     * Retrieves all tickets.
     *
     * @return list of Ticket entities
     */
    List<Ticket> findAll();

    /**
     * Retrieves tickets submitted by a specific customer.
     *
     * @param customerId ID of the customer user
     * @return list of matching Ticket entities
     */
    List<Ticket> findByCustomerId(Long customerId);

    /**
     * Retrieves tickets assigned to a specific support engineer.
     *
     * @param engineerId ID of the engineer user
     * @return list of matching Ticket entities
     */
    List<Ticket> findByEngineerId(Long engineerId);

    /**
     * Retrieves tickets matching a given status (e.g., OPEN, IN_PROGRESS, RESOLVED, CLOSED).
     *
     * @param status ticket status
     * @return list of matching Ticket entities
     */
    List<Ticket> findByStatus(String status);

    /**
     * Retrieves tickets matching a given priority (e.g., LOW, MEDIUM, HIGH, CRITICAL).
     *
     * @param priority ticket priority
     * @return list of matching Ticket entities
     */
    List<Ticket> findByPriority(String priority);

    /**
     * Saves a new ticket.
     *
     * @param ticket entity to save
     * @return true if inserted, false otherwise
     */
    boolean save(Ticket ticket);

    /**
     * Updates an existing ticket's information.
     *
     * @param ticket entity with updated details
     * @return true if updated, false otherwise
     */
    boolean update(Ticket ticket);

    /**
     * Deletes a ticket by ID.
     *
     * @param id ticket ID
     * @return true if deleted, false otherwise
     */
    boolean delete(Long id);

    /**
     * Assigns a ticket to a support engineer.
     *
     * @param ticketId   ticket ID
     * @param engineerId support engineer ID (nullable to unassign)
     * @return true if assignment updated, false otherwise
     */
    boolean assignEngineer(Long ticketId, Long engineerId);

    /**
     * Updates the status of a ticket and manages resolved_at / closed_at timestamps.
     *
     * @param ticketId ticket ID
     * @param status   new status string
     * @return true if status updated, false otherwise
     */
    boolean updateStatus(Long ticketId, String status);

    /**
     * Updates status only if the ticket remains assigned to the Engineer and
     * still has the expected current status.
     */
    boolean updateStatusForEngineer(Long ticketId, Long engineerId, String expectedStatus, String newStatus);

    boolean updateEstimateForEngineer(Long ticketId, Long engineerId, java.math.BigDecimal minHours,
                                      java.math.BigDecimal maxHours, java.time.LocalDateTime expectedResolutionAt);
}
