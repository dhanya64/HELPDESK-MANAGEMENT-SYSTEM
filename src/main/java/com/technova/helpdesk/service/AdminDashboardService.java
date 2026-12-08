package com.technova.helpdesk.service;

import com.technova.helpdesk.model.AdminDashboardStats;
import com.technova.helpdesk.model.AdminTicketSummary;
import com.technova.helpdesk.model.EngineerWorkload;

import java.util.List;

public interface AdminDashboardService {
    AdminDashboardStats getStatistics();

    List<AdminTicketSummary> getRecentTickets();

    List<EngineerWorkload> getEngineerWorkload();
}
