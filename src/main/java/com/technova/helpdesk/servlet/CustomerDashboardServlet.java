package com.technova.helpdesk.servlet;

import com.technova.helpdesk.model.Notification;
import com.technova.helpdesk.model.Ticket;
import com.technova.helpdesk.service.NotificationService;
import com.technova.helpdesk.service.NotificationServiceImpl;
import com.technova.helpdesk.service.TicketService;
import com.technova.helpdesk.service.TicketServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/**
 * Customer dashboard that summarizes the logged-in customer's support activity.
 */
@WebServlet(name = "CustomerDashboardServlet", urlPatterns = "/employee/dashboard")
public class CustomerDashboardServlet extends HttpServlet {

    private final TicketService ticketService;
    private final NotificationService notificationService;

    public CustomerDashboardServlet() {
        this(new TicketServiceImpl(), new NotificationServiceImpl());
    }

    public CustomerDashboardServlet(TicketService ticketService) {
        this(ticketService, new NotificationServiceImpl());
    }

    public CustomerDashboardServlet(TicketService ticketService, NotificationService notificationService) {
        this.ticketService = ticketService;
        this.notificationService = notificationService;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login?authRequired=true");
            return;
        }

        Object userIdObject = session.getAttribute("userId");
        Long customerId;
        try {
            customerId = Long.parseLong(String.valueOf(userIdObject));
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/login?authRequired=true");
            return;
        }

        List<Ticket> customerTickets = ticketService.getCustomerTickets(customerId);
        customerTickets.sort(Comparator.comparing(Ticket::getCreatedAt, Comparator.nullsLast(LocalDateTime::compareTo)).reversed());

        List<Ticket> recentTickets = customerTickets.stream().limit(5).toList();

        List<Notification> unreadNotifications = notificationService.getUnreadNotifications(customerId);

        request.setAttribute("customerName", session.getAttribute("userName"));
        request.setAttribute("totalTickets", customerTickets.size());
        request.setAttribute("newTickets", countStatus(customerTickets, "NEW", "OPEN"));
        request.setAttribute("inProgressTickets", countStatus(customerTickets, "IN_PROGRESS"));
        request.setAttribute("resolvedTickets", countStatus(customerTickets, "RESOLVED"));
        request.setAttribute("unreadNotificationCount", unreadNotifications.size());
        request.setAttribute("recentTickets", recentTickets);

        request.getRequestDispatcher("/WEB-INF/views/customer/dashboard.jsp").forward(request, response);
    }

    private int countStatus(List<Ticket> tickets, String... statuses) {
        int count = 0;
        for (Ticket ticket : tickets) {
            String status = ticket.getStatus();
            if (status == null) {
                continue;
            }
            String normalized = status.trim().toUpperCase();
            for (String allowed : statuses) {
                if (allowed.equals(normalized)) {
                    count++;
                    break;
                }
            }
        }
        return count;
    }
}
