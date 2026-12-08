package com.technova.helpdesk.servlet;

import com.technova.helpdesk.exception.ServiceException;
import com.technova.helpdesk.model.Feedback;
import com.technova.helpdesk.service.FeedbackService;
import com.technova.helpdesk.service.FeedbackServiceImpl;
import com.technova.helpdesk.util.CsrfToken;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Objects;

@WebServlet(name = "EmployeeFeedbackServlet", urlPatterns = "/employee/feedback")
public class EmployeeFeedbackServlet extends HttpServlet {
    private final FeedbackService feedbackService;

    public EmployeeFeedbackServlet() {
        this(new FeedbackServiceImpl());
    }

    public EmployeeFeedbackServlet(FeedbackService feedbackService) {
        this.feedbackService = Objects.requireNonNull(feedbackService);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"EMPLOYEE".equalsIgnoreCase(String.valueOf(session.getAttribute("role")))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        if (!CsrfToken.isValid(session, request.getParameter("csrfToken"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token.");
            return;
        }
        try {
            long ticketId = positiveLong(request.getParameter("ticketId"));
            int rating = Integer.parseInt(request.getParameter("rating"));
            String comments = request.getParameter("comments");
            Feedback feedback = new Feedback(ticketId,
                    Long.parseLong(String.valueOf(session.getAttribute("userId"))), rating, comments);
            feedbackService.submitFeedback(feedback);
            response.sendRedirect(request.getContextPath() + "/employee/my-tickets?ticketId="
                    + ticketId + "&feedbackSubmitted=true");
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
