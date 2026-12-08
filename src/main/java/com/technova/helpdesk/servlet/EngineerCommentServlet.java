package com.technova.helpdesk.servlet;

import com.technova.helpdesk.exception.ServiceException;
import com.technova.helpdesk.model.EngineerWorkUpdateResult;
import com.technova.helpdesk.service.EngineerWorkUpdateService;
import com.technova.helpdesk.service.EngineerWorkUpdateServiceImpl;
import com.technova.helpdesk.util.CsrfToken;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Objects;

@WebServlet(name = "EngineerCommentServlet", urlPatterns = "/engineer/ticket-comments")
public class EngineerCommentServlet extends HttpServlet {
    private final EngineerWorkUpdateService workUpdateService;

    public EngineerCommentServlet() {
        this(new EngineerWorkUpdateServiceImpl());
    }

    public EngineerCommentServlet(EngineerWorkUpdateService workUpdateService) {
        this.workUpdateService = Objects.requireNonNull(workUpdateService);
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
            long ticketId = Long.parseLong(request.getParameter("ticketId"));
            if (ticketId < 1) {
                throw new NumberFormatException();
            }
            EngineerWorkUpdateResult result = workUpdateService.addComment(
                    engineerId, ticketId, request.getParameter("comment"));
            if (result == EngineerWorkUpdateResult.NOT_ASSIGNED) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND,
                        "Ticket was not found or is not assigned to you.");
                return;
            }
            response.sendRedirect(request.getContextPath()
                    + "/engineer/tickets?ticketId=" + ticketId + "&commentAdded=true");
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid ticket ID.");
        } catch (ServiceException e) {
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
}
