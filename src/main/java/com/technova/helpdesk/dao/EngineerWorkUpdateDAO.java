package com.technova.helpdesk.dao;

import com.technova.helpdesk.model.EngineerWorkUpdateResult;
import com.technova.helpdesk.model.TicketComment;

public interface EngineerWorkUpdateDAO {
    EngineerWorkUpdateResult saveCommentAndNotifyCustomer(Long engineerId, TicketComment comment);
}
