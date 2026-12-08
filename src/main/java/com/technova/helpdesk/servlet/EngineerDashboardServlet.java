package com.technova.helpdesk.servlet;

import com.technova.helpdesk.service.EngineerDashboardService;
import com.technova.helpdesk.service.EngineerDashboardServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Objects;

@WebServlet(name = "EngineerDashboardServlet", urlPatterns = "/engineer/dashboard")
public class EngineerDashboardServlet extends HttpServlet {
    private final EngineerDashboardService dashboardService;

    public EngineerDashboardServlet() {
        this(new EngineerDashboardServiceImpl());
    }

    public EngineerDashboardServlet(EngineerDashboardService dashboardService) {
        this.dashboardService = Objects.requireNonNull(dashboardService);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"ENGINEER".equalsIgnoreCase(String.valueOf(session.getAttribute("role")))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        long engineerId;
        try {
            engineerId = Long.parseLong(String.valueOf(session.getAttribute("userId")));
            if (engineerId < 1) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        request.setAttribute("engineerName", session.getAttribute("userName"));
        request.setAttribute("dashboardStats", dashboardService.getStatistics(engineerId));
        request.setAttribute("recentTickets", dashboardService.getRecentAssignedTickets(engineerId));
        request.getRequestDispatcher("/WEB-INF/views/engineer/dashboard.jsp").forward(request, response);
    }
}
