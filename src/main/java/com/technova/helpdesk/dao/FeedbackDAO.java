package com.technova.helpdesk.dao;

import com.technova.helpdesk.model.Feedback;

import java.util.List;

/**
 * Data Access Object interface for {@link Feedback} entities.
 */
public interface FeedbackDAO {

    /**
     * Finds feedback submitted for a specific ticket.
     *
     * @param ticketId ticket ID
     * @return Feedback entity or null if no feedback was submitted
     */
    Feedback findByTicketId(Long ticketId);

    /**
     * Retrieves all feedback records submitted by a specific customer.
     *
     * @param customerId customer user ID
     * @return list of Feedback entities
     */
    List<Feedback> findByCustomerId(Long customerId);

    /**
     * Saves a new customer feedback entry.
     *
     * @param feedback entity to save
     * @return true if inserted, false otherwise
     */
    boolean save(Feedback feedback);

    /**
     * Updates an existing feedback record.
     *
     * @param feedback entity with updated fields
     * @return true if updated, false otherwise
     */
    boolean update(Feedback feedback);
}
