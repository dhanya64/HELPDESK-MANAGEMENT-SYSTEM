package com.technova.helpdesk.service;

import com.technova.helpdesk.dao.AdminDashboardDAO;
import com.technova.helpdesk.dao.AdminDashboardDAOImpl;
import com.technova.helpdesk.model.AdminDashboardStats;
import com.technova.helpdesk.model.AdminTicketSummary;
import com.technova.helpdesk.model.EngineerWorkload;

import java.util.List;
import java.util.Objects;

public class AdminDashboardServiceImpl implements AdminDashboardService {
    private static final int RECENT_TICKET_LIMIT = 8;
    private final AdminDashboardDAO dashboardDAO;

    public AdminDashboardServiceImpl() {
        this(new AdminDashboardDAOImpl());
    }

    public AdminDashboardServiceImpl(AdminDashboardDAO dashboardDAO) {
        this.dashboardDAO = Objects.requireNonNull(dashboardDAO);
    }

    @Override
    public AdminDashboardStats getStatistics() {
        return dashboardDAO.getStatistics();
    }

    @Override
    public List<AdminTicketSummary> getRecentTickets() {
        return dashboardDAO.findRecentTickets(RECENT_TICKET_LIMIT);
    }

    @Override
    public List<EngineerWorkload> getEngineerWorkload() {
        return dashboardDAO.findEngineerWorkload();
    }
}
