package com.technova.helpdesk.servlet;

import com.technova.helpdesk.model.AdminTicketFilter;
import com.technova.helpdesk.model.TicketAssignmentResult;
import com.technova.helpdesk.service.AdminTicketService;
import com.technova.helpdesk.service.AdminTicketServiceImpl;
import com.technova.helpdesk.service.AdminUserService;
import com.technova.helpdesk.service.AdminUserServiceImpl;
import com.technova.helpdesk.service.TicketAssignmentService;
import com.technova.helpdesk.service.TicketAssignmentServiceImpl;
import com.technova.helpdesk.util.CsrfToken;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Objects;

@WebServlet(name = "AssignTicketServlet", urlPatterns = "/admin/assign-tickets")
public class AssignTicketServlet extends HttpServlet {
    private final TicketAssignmentService assignmentService;
    private final AdminTicketService ticketService;
    private final AdminUserService userService;

    public AssignTicketServlet() {
        this(new TicketAssignmentServiceImpl(), new AdminTicketServiceImpl(), new AdminUserServiceImpl());
    }

    public AssignTicketServlet(TicketAssignmentService assignmentService, AdminTicketService ticketService,
                               AdminUserService userService) {
        this.assignmentService = Objects.requireNonNull(assignmentService);
        this.ticketService = Objects.requireNonNull(ticketService);
        this.userService = Objects.requireNonNull(userService);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (!isAdmin(session)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        request.setAttribute("csrfToken", CsrfToken.ensureToken(session));
        request.setAttribute("openTickets", ticketService.searchTickets(
                new AdminTicketFilter(null, null, null, null, null, null, true)));
        request.setAttribute("engineers", userService.searchUsers("ENGINEER", "ACTIVE", null));
        request.getRequestDispatcher("/WEB-INF/views/admin/assign-tickets.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (!isAdmin(session)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        if (!CsrfToken.isValid(session, request.getParameter("csrfToken"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token.");
            return;
        }
        try {
            Long ticketId = parsePositiveId(request.getParameter("ticketId"), "ticket");
            Long engineerId = parsePositiveId(request.getParameter("engineerId"), "engineer");
            TicketAssignmentResult result = assignmentService.assign(ticketId, engineerId);
            if (result == TicketAssignmentResult.TICKET_NOT_FOUND) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Ticket was not found.");
                return;
            }
            if (result == TicketAssignmentResult.INVALID_ENGINEER) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Select an active support engineer.");
                return;
            }
            response.sendRedirect(request.getContextPath() + "/admin/assign-tickets?assigned=true");
        } catch (IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        }
    }

    private Long parsePositiveId(String value, String label) {
        try {
            long id = Long.parseLong(value);
            if (id < 1) {
                throw new NumberFormatException();
            }
            return id;
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException("Invalid " + label + " ID.");
        }
    }

    private boolean isAdmin(HttpSession session) {
        return session != null && "ADMIN".equalsIgnoreCase(String.valueOf(session.getAttribute("role")));
    }
}
