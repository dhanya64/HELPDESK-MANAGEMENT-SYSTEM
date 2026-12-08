package com.technova.helpdesk.servlet;

import com.technova.helpdesk.model.Ticket;
import com.technova.helpdesk.model.TicketComment;
import com.technova.helpdesk.model.Feedback;
import com.technova.helpdesk.service.TicketCommentService;
import com.technova.helpdesk.service.TicketCommentServiceImpl;
import com.technova.helpdesk.service.FeedbackService;
import com.technova.helpdesk.service.FeedbackServiceImpl;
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
import java.util.List;

/**
 * Lists all tickets that belong to the logged-in customer.
 */
@WebServlet(name = "MyTicketsServlet", urlPatterns = "/employee/my-tickets")
public class MyTicketsServlet extends HttpServlet {

    private final TicketService ticketService;
    private final TicketCommentService commentService;
    private final FeedbackService feedbackService;

    public MyTicketsServlet() {
        this(new TicketServiceImpl(), new TicketCommentServiceImpl(), new FeedbackServiceImpl());
    }

    public MyTicketsServlet(TicketService ticketService) {
        this(ticketService, new TicketCommentServiceImpl(), new FeedbackServiceImpl());
    }

    public MyTicketsServlet(TicketService ticketService, TicketCommentService commentService,
                            FeedbackService feedbackService) {
        this.ticketService = ticketService;
        this.commentService = commentService;
        this.feedbackService = feedbackService;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login?authRequired=true");
            return;
        }

        Long customerId = Long.parseLong(String.valueOf(session.getAttribute("userId")));
        List<Ticket> tickets = ticketService.getCustomerTickets(customerId);
        request.setAttribute("tickets", tickets);
        request.setAttribute("csrfToken", CsrfToken.ensureToken(session));
        String ticketId = request.getParameter("ticketId");
        if (ticketId != null && !ticketId.isBlank()) {
            long id;
            try {
                id = Long.parseLong(ticketId);
            } catch (NumberFormatException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid ticket ID.");
                return;
            }
            Ticket selected = tickets.stream()
                    .filter(ticket -> id == ticket.getId())
                    .findFirst()
                    .orElse(null);
            if (selected == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            List<TicketComment> comments = commentService.getCommentsForTicket(id);
            Feedback feedback = feedbackService.getFeedbackByTicket(id);
            request.setAttribute("ticketDetails", selected);
            request.setAttribute("ticketComments", comments);
            request.setAttribute("ticketFeedback", feedback);
        }
        request.getRequestDispatcher("/WEB-INF/views/customer/my-tickets.jsp").forward(request, response);
    }
}
