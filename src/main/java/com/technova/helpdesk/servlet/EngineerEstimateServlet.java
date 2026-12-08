package com.technova.helpdesk.servlet;

import com.technova.helpdesk.exception.ServiceException;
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
import java.math.BigDecimal;
import java.util.Objects;

@WebServlet(name = "EngineerEstimateServlet", urlPatterns = "/engineer/ticket-estimate")
public class EngineerEstimateServlet extends HttpServlet {
    private final TicketService ticketService;

    public EngineerEstimateServlet() {
        this(new TicketServiceImpl());
    }

    public EngineerEstimateServlet(TicketService ticketService) {
        this.ticketService = Objects.requireNonNull(ticketService);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"ENGINEER".equalsIgnoreCase(String.valueOf(session.getAttribute("role")))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        if (!CsrfToken.isValid(session, request.getParameter("csrfToken"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token.");
            return;
        }
        try {
            long engineerId = positiveLong(String.valueOf(session.getAttribute("userId")));
            long ticketId = positiveLong(request.getParameter("ticketId"));
            BigDecimal min = new BigDecimal(request.getParameter("minHours"));
            BigDecimal max = new BigDecimal(request.getParameter("maxHours"));
            if (!ticketService.updateAssignedTicketEstimate(engineerId, ticketId, min, max)) {
                response.sendError(HttpServletResponse.SC_CONFLICT, "Ticket assignment changed or estimate was not updated.");
                return;
            }
            response.sendRedirect(request.getContextPath() + "/engineer/tickets?ticketId="
                    + ticketId + "&estimateUpdated=true");
        } catch (NumberFormatException | ServiceException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        }
    }

    private long positiveLong(String value) {
        long id = Long.parseLong(value);
        if (id < 1) {
            throw new NumberFormatException();
        }
        return id;
    }
}
