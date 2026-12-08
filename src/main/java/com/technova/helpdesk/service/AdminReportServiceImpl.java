package com.technova.helpdesk.service;

import com.technova.helpdesk.dao.AdminReportDAO;
import com.technova.helpdesk.dao.AdminReportDAOImpl;
import com.technova.helpdesk.model.AdminReportsData;

import java.util.Objects;

public class AdminReportServiceImpl implements AdminReportService {
    private final AdminReportDAO reportDAO;

    public AdminReportServiceImpl() {
        this(new AdminReportDAOImpl());
    }

    public AdminReportServiceImpl(AdminReportDAO reportDAO) {
        this.reportDAO = Objects.requireNonNull(reportDAO);
    }

    @Override
    public AdminReportsData getReports() {
        return reportDAO.getReports();
    }
}
