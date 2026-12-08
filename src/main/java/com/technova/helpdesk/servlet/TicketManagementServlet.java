package com.technova.helpdesk.servlet;

import com.technova.helpdesk.model.AdminTicketFilter;
import com.technova.helpdesk.exception.ServiceException;
import com.technova.helpdesk.service.AdminTicketService;
import com.technova.helpdesk.service.AdminTicketServiceImpl;
import com.technova.helpdesk.service.AdminUserService;
import com.technova.helpdesk.service.AdminUserServiceImpl;
import com.technova.helpdesk.service.TicketEstimationService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Objects;

@WebServlet(name = "TicketManagementServlet", urlPatterns = "/admin/tickets")
public class TicketManagementServlet extends HttpServlet {
    private final AdminTicketService ticketService;
    private final AdminUserService userService;
    private final TicketEstimationService estimationService;

    public TicketManagementServlet() {
        this(new AdminTicketServiceImpl(), new AdminUserServiceImpl(), new TicketEstimationService());
    }

    public TicketManagementServlet(AdminTicketService ticketService, AdminUserService userService) {
        this(ticketService, userService, new TicketEstimationService());
    }

    public TicketManagementServlet(AdminTicketService ticketService, AdminUserService userService,
                                   TicketEstimationService estimationService) {
        this.ticketService = Objects.requireNonNull(ticketService);
        this.userService = Objects.requireNonNull(userService);
        this.estimationService = Objects.requireNonNull(estimationService);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equalsIgnoreCase(String.valueOf(session.getAttribute("role")))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        try {
            Long customerId = parseOptionalId(request.getParameter("customerId"));
            Long engineerId = parseOptionalId(request.getParameter("engineerId"));
            boolean unresolved = "true".equalsIgnoreCase(request.getParameter("unresolved"));
            AdminTicketFilter filter = new AdminTicketFilter(request.getParameter("search"),
                    request.getParameter("status"), request.getParameter("priority"),
                    request.getParameter("category"), customerId, engineerId, unresolved);
            request.setAttribute("tickets", ticketService.searchTickets(filter));
            request.setAttribute("ticketFilter", filter);
            request.setAttribute("customers", userService.searchUsers("EMPLOYEE", null, null));
            request.setAttribute("engineers", userService.searchUsers("ENGINEER", null, null));
            request.setAttribute("ticketCategories", estimationService.getAllCategories());
            String ticketId = request.getParameter("ticketId");
            if (ticketId != null && !ticketId.isBlank()) {
                request.setAttribute("ticketDetails", ticketService.getTicketDetails(parseId(ticketId)));
                if (request.getAttribute("ticketDetails") == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
            }
            request.getRequestDispatcher("/WEB-INF/views/admin/manage-tickets.jsp").forward(request, response);
        } catch (IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (ServiceException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        }
    }

    private Long parseOptionalId(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return parseId(value);
    }

    private Long parseId(String value) {
        try {
            long id = Long.parseLong(value);
            if (id < 1) {
                throw new NumberFormatException();
            }
            return id;
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException("Invalid ticket or user ID.");
        }
    }
}
