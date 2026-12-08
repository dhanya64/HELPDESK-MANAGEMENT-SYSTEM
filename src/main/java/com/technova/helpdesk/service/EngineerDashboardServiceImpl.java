package com.technova.helpdesk.service;

import com.technova.helpdesk.dao.EngineerDashboardDAO;
import com.technova.helpdesk.dao.EngineerDashboardDAOImpl;
import com.technova.helpdesk.exception.ServiceException;
import com.technova.helpdesk.model.AdminTicketSummary;
import com.technova.helpdesk.model.EngineerDashboardStats;

import java.util.List;
import java.util.Objects;

public class EngineerDashboardServiceImpl implements EngineerDashboardService {
    private static final int RECENT_LIMIT = 6;
    private final EngineerDashboardDAO dashboardDAO;

    public EngineerDashboardServiceImpl() {
        this(new EngineerDashboardDAOImpl());
    }

    public EngineerDashboardServiceImpl(EngineerDashboardDAO dashboardDAO) {
        this.dashboardDAO = Objects.requireNonNull(dashboardDAO);
    }

    @Override
    public EngineerDashboardStats getStatistics(Long engineerId) {
        validateEngineerId(engineerId);
        return dashboardDAO.getStatistics(engineerId);
    }

    @Override
    public List<AdminTicketSummary> getRecentAssignedTickets(Long engineerId) {
        validateEngineerId(engineerId);
        return dashboardDAO.findRecentAssignedTickets(engineerId, RECENT_LIMIT);
    }

    private void validateEngineerId(Long engineerId) {
        if (engineerId == null || engineerId < 1) {
            throw new ServiceException("A valid Engineer session is required.");
        }
    }
}
