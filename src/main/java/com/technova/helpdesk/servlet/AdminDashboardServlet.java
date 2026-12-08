package com.technova.helpdesk.servlet;

import com.technova.helpdesk.service.AdminDashboardService;
import com.technova.helpdesk.service.AdminDashboardServiceImpl;
import com.technova.helpdesk.service.TicketService;
import com.technova.helpdesk.service.TicketServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Objects;

@WebServlet(name = "AdminDashboardServlet", urlPatterns = "/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {
    private final AdminDashboardService dashboardService;
    private final TicketService ticketService;

    public AdminDashboardServlet() {
        this(new AdminDashboardServiceImpl(), new TicketServiceImpl());
    }

    public AdminDashboardServlet(AdminDashboardService dashboardService) {
        this(dashboardService, null);
    }

    public AdminDashboardServlet(AdminDashboardService dashboardService, TicketService ticketService) {
        this.dashboardService = Objects.requireNonNull(dashboardService);
        this.ticketService = ticketService;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equalsIgnoreCase(String.valueOf(session.getAttribute("role")))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        request.setAttribute("dashboardStats", dashboardService.getStatistics());
        request.setAttribute("recentTickets", dashboardService.getRecentTickets());
        request.setAttribute("engineerWorkload", dashboardService.getEngineerWorkload());
        if (ticketService != null) {
            request.setAttribute("overdueTickets", ticketService.getAllTickets().stream()
                    .filter(com.technova.helpdesk.model.Ticket::isOverdue)
                    .toList());
        }
        request.setAttribute("adminName", session.getAttribute("userName"));
        request.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(request, response);
    }
}
