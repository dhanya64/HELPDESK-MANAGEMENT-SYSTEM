package com.technova.helpdesk.dao;

import com.technova.helpdesk.model.TicketComment;

import java.util.List;

/**
 * Data Access Object interface for {@link TicketComment} entities.
 */
public interface TicketCommentDAO {

    /**
     * Retrieves all comments associated with a specific ticket.
     *
     * @param ticketId ticket ID
     * @return list of TicketComment entities ordered chronologically
     */
    List<TicketComment> findByTicketId(Long ticketId);

    /**
     * Saves a new ticket comment.
     *
     * @param comment entity to save
     * @return true if inserted, false otherwise
     */
    boolean save(TicketComment comment);

    /**
     * Deletes a ticket comment by ID.
     *
     * @param id comment ID
     * @return true if deleted, false otherwise
     */
    boolean delete(Long id);
}
