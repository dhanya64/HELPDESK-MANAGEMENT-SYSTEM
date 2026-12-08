package com.technova.helpdesk.service;

import com.technova.helpdesk.dao.FeedbackDAO;
import com.technova.helpdesk.dao.FeedbackDAOImpl;
import com.technova.helpdesk.dao.TicketDAO;
import com.technova.helpdesk.dao.TicketDAOImpl;
import com.technova.helpdesk.exception.ServiceException;
import com.technova.helpdesk.model.Feedback;
import com.technova.helpdesk.model.Ticket;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Business logic implementation of {@link FeedbackService}.
 */
public class FeedbackServiceImpl implements FeedbackService {

    private final FeedbackDAO feedbackDAO;
    private final TicketDAO ticketDAO;

    /**
     * Constructor injection for FeedbackDAO and TicketDAO.
     *
     * @param feedbackDAO Data access object for feedback operations
     * @param ticketDAO   Data access object for ticket operations
     */
    public FeedbackServiceImpl(FeedbackDAO feedbackDAO, TicketDAO ticketDAO) {
        this.feedbackDAO = feedbackDAO;
        this.ticketDAO = ticketDAO;
    }

    /**
     * Default constructor for standard Servlet lifecycle usage.
     */
    public FeedbackServiceImpl() {
        this(new FeedbackDAOImpl(), new TicketDAOImpl());
    }

    @Override
    public boolean submitFeedback(Feedback feedback) {
        if (feedback == null) {
            throw new ServiceException("Feedback cannot be null.");
        }
        if (feedback.getTicketId() == null) {
            throw new ServiceException("Feedback must be linked to a valid ticket ID.");
        }
        if (feedback.getCustomerId() == null) {
            throw new ServiceException("Feedback must be submitted by a valid employee ID.");
        }

        // Validate rating range (1 to 5)
        if (feedback.getRating() < 1 || feedback.getRating() > 5) {
            throw new ServiceException("Feedback rating must be between 1 and 5 stars (provided: " + feedback.getRating() + ").");
        }

        // Validate that ticket exists
        Ticket ticket = ticketDAO.findById(feedback.getTicketId());
        if (ticket == null) {
            throw new ServiceException("Cannot submit feedback: ticket with ID " + feedback.getTicketId() + " does not exist.");
        }

        // Verify ticket belongs to customer
        if (!ticket.getCustomerId().equals(feedback.getCustomerId())) {
            throw new ServiceException("Employee is not authorized to submit feedback for this ticket.");
        }
        if (!"RESOLVED".equalsIgnoreCase(ticket.getStatus()) && !"CLOSED".equalsIgnoreCase(ticket.getStatus())) {
            throw new ServiceException("Feedback can only be submitted after ticket resolution.");
        }

        // Prevent duplicate feedback
        Feedback existing = feedbackDAO.findByTicketId(feedback.getTicketId());
        if (existing != null) {
            throw new ServiceException("Feedback has already been submitted for ticket ID: " + feedback.getTicketId());
        }

        if (feedback.getComments() != null) {
            feedback.setComments(feedback.getComments().trim());
        }

        if (feedback.getCreatedAt() == null) {
            feedback.setCreatedAt(LocalDateTime.now());
        }

        return feedbackDAO.save(feedback);
    }

    @Override
    public Feedback getFeedbackByTicket(Long ticketId) {
        if (ticketId == null) {
            return null;
        }
        return feedbackDAO.findByTicketId(ticketId);
    }

    @Override
    public List<Feedback> getCustomerFeedback(Long customerId) {
        if (customerId == null) {
            return List.of();
        }
        return feedbackDAO.findByCustomerId(customerId);
    }

    @Override
    public boolean updateFeedback(Feedback feedback) {
        if (feedback == null || feedback.getId() == null) {
            throw new ServiceException("Feedback and feedback ID are required for update.");
        }
        if (feedback.getRating() < 1 || feedback.getRating() > 5) {
            throw new ServiceException("Rating must be between 1 and 5.");
        }
        if (feedback.getComments() != null) {
            feedback.setComments(feedback.getComments().trim());
        }
        return feedbackDAO.update(feedback);
    }
}
