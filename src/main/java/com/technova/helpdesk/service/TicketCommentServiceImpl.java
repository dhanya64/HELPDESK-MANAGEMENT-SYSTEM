package com.technova.helpdesk.service;

import com.technova.helpdesk.dao.TicketCommentDAO;
import com.technova.helpdesk.dao.TicketCommentDAOImpl;
import com.technova.helpdesk.dao.TicketDAO;
import com.technova.helpdesk.dao.TicketDAOImpl;
import com.technova.helpdesk.exception.ServiceException;
import com.technova.helpdesk.model.TicketComment;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Business logic implementation of {@link TicketCommentService}.
 */
public class TicketCommentServiceImpl implements TicketCommentService {

    private final TicketCommentDAO ticketCommentDAO;
    private final TicketDAO ticketDAO;

    /**
     * Constructor injection for TicketCommentDAO and TicketDAO.
     *
     * @param ticketCommentDAO Data access object for comment operations
     * @param ticketDAO        Data access object for ticket operations
     */
    public TicketCommentServiceImpl(TicketCommentDAO ticketCommentDAO, TicketDAO ticketDAO) {
        this.ticketCommentDAO = ticketCommentDAO;
        this.ticketDAO = ticketDAO;
    }

    /**
     * Default constructor for standard Servlet lifecycle usage.
     */
    public TicketCommentServiceImpl() {
        this(new TicketCommentDAOImpl(), new TicketDAOImpl());
    }

    @Override
    public List<TicketComment> getCommentsForTicket(Long ticketId) {
        if (ticketId == null) {
            return List.of();
        }
        return ticketCommentDAO.findByTicketId(ticketId);
    }

    @Override
    public boolean addComment(TicketComment comment) {
        if (comment == null) {
            throw new ServiceException("Comment cannot be null.");
        }
        if (comment.getTicketId() == null) {
            throw new ServiceException("Comment must be associated with a valid ticket ID.");
        }
        if (comment.getUserId() == null) {
            throw new ServiceException("Comment must be associated with a valid user ID.");
        }
        if (comment.getComment() == null || comment.getComment().trim().isEmpty()) {
            throw new ServiceException("Comment text cannot be empty.");
        }

        // Verify ticket exists
        if (ticketDAO.findById(comment.getTicketId()) == null) {
            throw new ServiceException("Cannot add comment: ticket with ID " + comment.getTicketId() + " does not exist.");
        }

        comment.setComment(comment.getComment().trim());
        if (comment.getCreatedAt() == null) {
            comment.setCreatedAt(LocalDateTime.now());
        }

        return ticketCommentDAO.save(comment);
    }

    @Override
    public boolean deleteComment(Long id) {
        if (id == null) {
            throw new ServiceException("Cannot delete comment without an ID.");
        }
        return ticketCommentDAO.delete(id);
    }
}
