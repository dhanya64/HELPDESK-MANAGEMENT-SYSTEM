package com.technova.helpdesk.servlet;

import com.technova.helpdesk.exception.ServiceException;
import com.technova.helpdesk.model.TicketCategory;
import com.technova.helpdesk.service.TicketEstimationService;
import com.technova.helpdesk.util.CsrfToken;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;

@WebServlet(name = "AdminTicketCategoryServlet", urlPatterns = "/admin/ticket-categories")
public class AdminTicketCategoryServlet extends HttpServlet {
    private final TicketEstimationService estimationService;

    public AdminTicketCategoryServlet() {
        this(new TicketEstimationService());
    }

    public AdminTicketCategoryServlet(TicketEstimationService estimationService) {
        this.estimationService = estimationService;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equalsIgnoreCase(String.valueOf(session.getAttribute("role")))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        request.setAttribute("ticketCategories", estimationService.getAllCategories());
        request.setAttribute("priorityFactors", estimationService.getPriorityFactors());
        request.setAttribute("csrfToken", CsrfToken.ensureToken(session));
        request.getRequestDispatcher("/WEB-INF/views/admin/ticket-categories.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equalsIgnoreCase(String.valueOf(session.getAttribute("role")))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        if (!CsrfToken.isValid(session, request.getParameter("csrfToken"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token.");
            return;
        }
        try {
            String action = request.getParameter("action");
            if ("category".equals(action)) {
                boolean assessment = request.getParameter("assessmentRequired") != null;
                BigDecimal min = assessment ? null : decimal(request.getParameter("minHours"));
                BigDecimal max = assessment ? null : decimal(request.getParameter("maxHours"));
                TicketCategory category = new TicketCategory(
                        request.getParameter("categoryCode"), min, max, assessment,
                        request.getParameter("active") != null);
                if (!estimationService.updateCategory(category)) {
                    response.sendError(HttpServletResponse.SC_CONFLICT, "Category configuration was not updated.");
                    return;
                }
            } else if ("priority".equals(action)) {
                if (!estimationService.updatePriorityFactor(
                        request.getParameter("priority"), decimal(request.getParameter("factor")))) {
                    response.sendError(HttpServletResponse.SC_CONFLICT, "Priority factor was not updated.");
                    return;
                }
            } else {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Unsupported configuration action.");
                return;
            }
            response.sendRedirect(request.getContextPath() + "/admin/ticket-categories?updated=true");
        } catch (IllegalArgumentException | ServiceException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        }
    }

    private BigDecimal decimal(String value) {
        try {
            BigDecimal number = new BigDecimal(value);
            if (number.signum() <= 0) {
                throw new NumberFormatException();
            }
            return number;
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException("Enter a positive numeric estimate.");
        }
    }
}
