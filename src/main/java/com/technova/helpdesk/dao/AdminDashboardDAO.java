package com.technova.helpdesk.dao;

import com.technova.helpdesk.model.AdminDashboardStats;
import com.technova.helpdesk.model.AdminTicketSummary;
import com.technova.helpdesk.model.EngineerWorkload;

import java.util.List;

public interface AdminDashboardDAO {
    AdminDashboardStats getStatistics();

    List<AdminTicketSummary> findRecentTickets(int limit);

    List<EngineerWorkload> findEngineerWorkload();
}
