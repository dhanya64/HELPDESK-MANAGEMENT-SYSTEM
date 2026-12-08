package com.technova.helpdesk.service;

import com.technova.helpdesk.model.EngineerWorkUpdateResult;

public interface EngineerWorkUpdateService {
    EngineerWorkUpdateResult addComment(Long engineerId, Long ticketId, String comment);
}
