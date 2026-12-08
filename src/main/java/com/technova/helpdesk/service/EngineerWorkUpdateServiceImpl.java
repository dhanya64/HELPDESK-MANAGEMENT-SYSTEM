package com.technova.helpdesk.service;

import com.technova.helpdesk.dao.EngineerWorkUpdateDAO;
import com.technova.helpdesk.dao.EngineerWorkUpdateDAOImpl;
import com.technova.helpdesk.exception.ServiceException;
import com.technova.helpdesk.model.EngineerWorkUpdateResult;
import com.technova.helpdesk.model.TicketComment;

import java.util.Objects;

public class EngineerWorkUpdateServiceImpl implements EngineerWorkUpdateService {
    private static final int MAX_COMMENT_LENGTH = 5000;
    private final EngineerWorkUpdateDAO workUpdateDAO;

    public EngineerWorkUpdateServiceImpl() {
        this(new EngineerWorkUpdateDAOImpl());
    }

    public EngineerWorkUpdateServiceImpl(EngineerWorkUpdateDAO workUpdateDAO) {
        this.workUpdateDAO = Objects.requireNonNull(workUpdateDAO);
    }

    @Override
    public EngineerWorkUpdateResult addComment(Long engineerId, Long ticketId, String comment) {
        if (engineerId == null || engineerId < 1 || ticketId == null || ticketId < 1) {
            throw new ServiceException("A valid Engineer and ticket are required.");
        }
        if (comment == null || comment.isBlank()) {
            throw new ServiceException("Work update cannot be empty.");
        }
        String normalized = comment.trim();
        if (normalized.length() > MAX_COMMENT_LENGTH) {
            throw new ServiceException("Work update must not exceed 5000 characters.");
        }
        return workUpdateDAO.saveCommentAndNotifyCustomer(
                engineerId, new TicketComment(ticketId, engineerId, normalized));
    }
}
