package com.technova.helpdesk.servlet;

import com.technova.helpdesk.service.TicketService;
import com.technova.helpdesk.service.TicketServiceImpl;
import com.technova.helpdesk.util.CsrfToken;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Objects;

@WebServlet(name = "EngineerTicketStatusServlet", urlPatterns = "/engineer/ticket-status")
public class EngineerTicketStatusServlet extends HttpServlet {
    private final TicketService ticketService;

    public EngineerTicketStatusServlet() {
        this(new TicketServiceImpl());
    }

    public EngineerTicketStatusServlet(TicketService ticketService) {
        this.ticketService = Objects.requireNonNull(ticketService);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        Long engineerId = engineerIdFromSession(session);
        if (engineerId == null) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        if (!CsrfToken.isValid(session, request.getParameter("csrfToken"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token.");
            return;
        }
        try {
            long ticketId = parsePositiveId(request.getParameter("ticketId"));
            String status = request.getParameter("status");
            if (status == null || status.isBlank()) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Ticket status is required.");
                return;
            }
            if (!ticketService.updateAssignedTicketStatus(engineerId, ticketId, status)) {
                response.sendError(HttpServletResponse.SC_CONFLICT, "Ticket assignment or status changed. Reload and retry.");
                return;
            }
            response.sendRedirect(request.getContextPath() + "/engineer/tickets?ticketId=" + ticketId + "&updated=true");
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid ticket ID.");
        } catch (com.technova.helpdesk.exception.ServiceException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        }
    }

    private Long engineerIdFromSession(HttpSession session) {
        if (session == null || !"ENGINEER".equalsIgnoreCase(String.valueOf(session.getAttribute("role")))) {
            return null;
        }
        try {
            long id = Long.parseLong(String.valueOf(session.getAttribute("userId")));
            return id > 0 ? id : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private long parsePositiveId(String value) {
        long id = Long.parseLong(value);
        if (id < 1) {
            throw new NumberFormatException();
        }
        return id;
    }
}
