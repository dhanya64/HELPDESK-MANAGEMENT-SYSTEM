package com.technova.helpdesk.servlet;

import com.technova.helpdesk.service.AdminReportService;
import com.technova.helpdesk.service.AdminReportServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Objects;

@WebServlet(name = "ReportsServlet", urlPatterns = "/admin/reports")
public class ReportsServlet extends HttpServlet {
    private final AdminReportService reportService;

    public ReportsServlet() {
        this(new AdminReportServiceImpl());
    }

    public ReportsServlet(AdminReportService reportService) {
        this.reportService = Objects.requireNonNull(reportService);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equalsIgnoreCase(String.valueOf(session.getAttribute("role")))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        request.setAttribute("reports", reportService.getReports());
        request.getRequestDispatcher("/WEB-INF/views/admin/reports.jsp").forward(request, response);
    }
}
