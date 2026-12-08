package com.technova.helpdesk.service;

import com.technova.helpdesk.model.AdminTicketSummary;
import com.technova.helpdesk.model.EngineerDashboardStats;

import java.util.List;

public interface EngineerDashboardService {
    EngineerDashboardStats getStatistics(Long engineerId);

    List<AdminTicketSummary> getRecentAssignedTickets(Long engineerId);
}
