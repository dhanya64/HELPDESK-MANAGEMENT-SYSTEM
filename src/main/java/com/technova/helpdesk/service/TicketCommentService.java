package com.technova.helpdesk.service;

import com.technova.helpdesk.model.TicketComment;

import java.util.List;

/**
 * Service interface defining business logic operations for Ticket Comments.
 */
public interface TicketCommentService {

    /**
     * Retrieves all comments associated with a ticket in chronological order.
     *
     * @param ticketId ticket ID
     * @return list of TicketComment entities
     */
    List<TicketComment> getCommentsForTicket(Long ticketId);

    /**
     * Adds a new comment after validating that the comment text is not empty
     * and that the ticket and user IDs are valid.
     *
     * @param comment comment entity to persist
     * @return true if added, false otherwise
     */
    boolean addComment(TicketComment comment);

    /**
     * Deletes a ticket comment by ID.
     *
     * @param id comment ID
     * @return true if deleted, false otherwise
     */
    boolean deleteComment(Long id);
}
