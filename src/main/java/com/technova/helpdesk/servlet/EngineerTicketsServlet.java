package com.technova.helpdesk.servlet;

import com.technova.helpdesk.exception.ServiceException;
import com.technova.helpdesk.model.EngineerTicketFilter;
import com.technova.helpdesk.service.EngineerTicketService;
import com.technova.helpdesk.service.EngineerTicketServiceImpl;
import com.technova.helpdesk.service.TicketService;
import com.technova.helpdesk.service.TicketServiceImpl;
import com.technova.helpdesk.service.TicketEstimationService;
import com.technova.helpdesk.util.CsrfToken;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Objects;

@WebServlet(name = "EngineerTicketsServlet", urlPatterns = "/engineer/tickets")
public class EngineerTicketsServlet extends HttpServlet {
    private final EngineerTicketService ticketService;
    private final TicketService workflowService;
    private final TicketEstimationService estimationService;

    public EngineerTicketsServlet() {
        this(new EngineerTicketServiceImpl(), new TicketServiceImpl(), new TicketEstimationService());
    }

    public EngineerTicketsServlet(EngineerTicketService ticketService) {
        this(ticketService, new TicketServiceImpl(), new TicketEstimationService());
    }

    public EngineerTicketsServlet(EngineerTicketService ticketService, TicketService workflowService) {
        this(ticketService, workflowService, new TicketEstimationService());
    }

    public EngineerTicketsServlet(EngineerTicketService ticketService, TicketService workflowService,
                                  TicketEstimationService estimationService) {
        this.ticketService = Objects.requireNonNull(ticketService);
        this.workflowService = Objects.requireNonNull(workflowService);
        this.estimationService = Objects.requireNonNull(estimationService);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        Long engineerId = engineerIdFromSession(session);
        if (engineerId == null) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        try {
            EngineerTicketFilter filter = new EngineerTicketFilter(
                    request.getParameter("search"), request.getParameter("status"),
                    request.getParameter("priority"), request.getParameter("category"));
            request.setAttribute("ticketFilter", filter);
            request.setAttribute("tickets", ticketService.getAssignedTickets(engineerId, filter));
            request.setAttribute("ticketCategories", estimationService.getActiveCategories());
            String ticketId = request.getParameter("ticketId");
            if (ticketId != null && !ticketId.isBlank()) {
                long id = parseId(ticketId);
                var details = ticketService.getAssignedTicketDetails(engineerId, id);
                if (details == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                request.setAttribute("ticketDetails", details);
                request.setAttribute("allowedStatuses",
                        workflowService.getAllowedEngineerStatuses(engineerId, id));
            }
            request.setAttribute("engineerName", session.getAttribute("userName"));
            request.setAttribute("csrfToken", CsrfToken.ensureToken(session));
            request.getRequestDispatcher("/WEB-INF/views/engineer/my-tickets.jsp").forward(request, response);
        } catch (IllegalArgumentException | ServiceException e) {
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

    private long parseId(String value) {
        try {
            long id = Long.parseLong(value);
            if (id < 1) throw new NumberFormatException();
            return id;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid ticket ID.");
        }
    }
}
