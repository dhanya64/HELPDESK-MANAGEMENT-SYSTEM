package com.technova.helpdesk.dao;

import com.technova.helpdesk.model.AdminTicketSummary;
import com.technova.helpdesk.model.EngineerDashboardStats;

import java.util.List;

public interface EngineerDashboardDAO {
    EngineerDashboardStats getStatistics(Long engineerId);

    List<AdminTicketSummary> findRecentAssignedTickets(Long engineerId, int limit);
}
