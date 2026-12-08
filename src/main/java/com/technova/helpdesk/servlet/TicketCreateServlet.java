package com.technova.helpdesk.servlet;

import com.technova.helpdesk.exception.DAOException;
import com.technova.helpdesk.model.Notification;
import com.technova.helpdesk.model.Ticket;
import com.technova.helpdesk.service.NotificationService;
import com.technova.helpdesk.service.NotificationServiceImpl;
import com.technova.helpdesk.service.TicketService;
import com.technova.helpdesk.service.TicketServiceImpl;
import com.technova.helpdesk.service.TicketEstimationService;
import com.technova.helpdesk.model.TicketEstimate;
import com.technova.helpdesk.util.BusinessTime;
import com.technova.helpdesk.util.CsrfToken;
import com.technova.helpdesk.util.Localization;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Creates a new support ticket for the logged-in customer.
 */
@WebServlet(name = "TicketCreateServlet", urlPatterns = "/employee/create-ticket")
public class TicketCreateServlet extends HttpServlet {

    private static final Logger LOGGER = Logger.getLogger(TicketCreateServlet.class.getName());

    private final TicketService ticketService;
    private final NotificationService notificationService;
    private final TicketEstimationService estimationService;

    public TicketCreateServlet() {
        this(new TicketServiceImpl(), new NotificationServiceImpl(), new TicketEstimationService());
    }

    public TicketCreateServlet(TicketService ticketService) {
        this(ticketService, new NotificationServiceImpl(), new TicketEstimationService());
    }

    public TicketCreateServlet(TicketService ticketService, NotificationService notificationService) {
        this(ticketService, notificationService, new TicketEstimationService());
    }

    public TicketCreateServlet(TicketService ticketService, NotificationService notificationService,
                               TicketEstimationService estimationService) {
        this.ticketService = ticketService;
        this.notificationService = notificationService;
        this.estimationService = estimationService;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login?authRequired=true");
            return;
        }

        prepareForm(request, session);
        request.getRequestDispatcher("/WEB-INF/views/customer/create-ticket.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login?authRequired=true");
            return;
        }
        if (!CsrfToken.isValid(session, request.getParameter("csrfToken"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token.");
            return;
        }

        try {
            String category = request.getParameter("category");
            String priority = request.getParameter("priority");
            if ("estimate".equals(request.getParameter("action"))) {
                request.setAttribute("estimate", estimationService.estimate(category, priority,
                        java.time.LocalDateTime.now()));
                preserveFormValues(request);
                prepareForm(request, session);
                request.getRequestDispatcher("/WEB-INF/views/customer/create-ticket.jsp").forward(request, response);
                return;
            }

            Long customerId = Long.parseLong(String.valueOf(session.getAttribute("userId")));
            Ticket ticket = new Ticket();
            ticket.setCustomerId(customerId);
            ticket.setSubject(request.getParameter("subject"));
            ticket.setDescription(request.getParameter("description"));
            ticket.setCategory(category);
            ticket.setPriority(priority);
            ticket.setLocation(request.getParameter("location"));
            ticket.setOtherCategoryDescription(request.getParameter("otherCategoryDescription"));
            TicketEstimate estimate = estimationService.estimate(category, priority, java.time.LocalDateTime.now());
            ticket.setEstimatedMinHours(estimate.minHours());
            ticket.setEstimatedMaxHours(estimate.maxHours());
            ticket.setExpectedResolutionAt(estimate.expectedResolutionAt());

            boolean notificationWarning = false;
            if (ticketService.createTicket(ticket)) {
                Notification notification = new Notification();
                notification.setUserId(customerId);
                String language = "ta".equals(session.getAttribute("language")) ? "ta" : "en";
                notification.setMessage(Localization.message(
                        "notification.ticketSubmitted", language, ticket.getId()));
                notification.setType("TICKET");
                notification.setRead(false);
                try {
                    notificationWarning = !notificationService.createNotification(notification);
                } catch (DAOException e) {
                    LOGGER.log(Level.WARNING,
                            "Ticket #" + ticket.getId() + " was created, but its customer notification was not saved.", e);
                    notificationWarning = true;
                }
            }
            response.sendRedirect(request.getContextPath() + "/employee/my-tickets?ticketCreated=true&ticketId="
                    + ticket.getId()
                    + (notificationWarning ? "&notificationWarning=true" : ""));
        } catch (Exception e) {
            request.setAttribute("errorMessage", e.getMessage());
            preserveFormValues(request);
            prepareForm(request, session);
            request.getRequestDispatcher("/WEB-INF/views/customer/create-ticket.jsp").forward(request, response);
        }
    }

    private void prepareForm(HttpServletRequest request, HttpSession session) {
        request.setAttribute("ticketCategories", estimationService.getActiveCategories());
        request.setAttribute("csrfToken", CsrfToken.ensureToken(session));
    }

    private void preserveFormValues(HttpServletRequest request) {
        request.setAttribute("enteredSubject", request.getParameter("subject"));
        request.setAttribute("enteredDescription", request.getParameter("description"));
        request.setAttribute("enteredCategory", request.getParameter("category"));
        request.setAttribute("enteredPriority", request.getParameter("priority"));
        request.setAttribute("enteredLocation", request.getParameter("location"));
        request.setAttribute("enteredOtherDescription", request.getParameter("otherCategoryDescription"));
    }
}
