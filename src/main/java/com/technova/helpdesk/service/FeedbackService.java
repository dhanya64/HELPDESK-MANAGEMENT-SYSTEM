package com.technova.helpdesk.service;

import com.technova.helpdesk.model.Feedback;

import java.util.List;

/**
 * Service interface defining business logic operations for Ticket Feedback.
 */
public interface FeedbackService {

    /**
     * Submits customer feedback for a resolved ticket after validating:
     * (rating between 1 and 5, valid ticket and customer, preventing duplicate feedback).
     *
     * @param feedback feedback entity to submit
     * @return true if submitted, false otherwise
     */
    boolean submitFeedback(Feedback feedback);

    /**
     * Retrieves feedback submitted for a specific ticket.
     *
     * @param ticketId ticket ID
     * @return Feedback entity or null if not yet provided
     */
    Feedback getFeedbackByTicket(Long ticketId);

    /**
     * Retrieves all feedback submitted by a specific customer.
     *
     * @param customerId customer user ID
     * @return list of Feedback entities
     */
    List<Feedback> getCustomerFeedback(Long customerId);

    /**
     * Updates an existing feedback rating and comments.
     *
     * @param feedback feedback entity with updated values
     * @return true if updated, false otherwise
     */
    boolean updateFeedback(Feedback feedback);
}
