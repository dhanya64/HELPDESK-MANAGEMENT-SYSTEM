package com.technova.helpdesk.servlet;

import com.technova.helpdesk.exception.DAOException;
import com.technova.helpdesk.model.Notification;
import com.technova.helpdesk.service.NotificationService;
import com.technova.helpdesk.service.NotificationServiceImpl;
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
 * Handles customer notification viewing and mark-as-read actions.
 */
@WebServlet(name = "NotificationServlet", urlPatterns = {
        "/employee/notifications", "/engineer/notifications", "/admin/notifications"})
public class NotificationServlet extends HttpServlet {

    private final NotificationService notificationService;

    public NotificationServlet() {
        this(new NotificationServiceImpl());
    }

    public NotificationServlet(NotificationService notificationService) {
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
        String routeRole = getRouteRole(request);
        if (routeRole == null || !routeRole.equalsIgnoreCase(String.valueOf(session.getAttribute("role")))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        Long userId = parseSessionUserId(session, response);
        if (userId == null) {
            return;
        }
        List<Notification> notifications;
        int unreadCount;
        try {
            notifications = notificationService.getUserNotifications(userId);
            unreadCount = notificationService.getUnreadNotifications(userId).size();
        } catch (DAOException e) {
            response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                    "Notifications are temporarily unavailable. Please try again later.");
            return;
        }
        request.setAttribute("notifications", notifications);
        request.setAttribute("unreadCount", unreadCount);
        String view = switch (routeRole) {
            case "ADMIN" -> "/WEB-INF/views/admin/notifications.jsp";
            case "ENGINEER" -> "/WEB-INF/views/engineer/notifications.jsp";
            default -> "/WEB-INF/views/customer/notifications.jsp";
        };
        if (!"EMPLOYEE".equals(routeRole)) {
            request.setAttribute("csrfToken", CsrfToken.ensureToken(session));
        }
        request.getRequestDispatcher(view).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login?authRequired=true");
            return;
        }
        String routeRole = getRouteRole(request);
        if (routeRole == null || !routeRole.equalsIgnoreCase(String.valueOf(session.getAttribute("role")))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        if (!"EMPLOYEE".equals(routeRole) && !CsrfToken.isValid(session, request.getParameter("csrfToken"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token.");
            return;
        }

        String action = request.getParameter("action");
        String notificationIdParam = request.getParameter("notificationId");

        if ("mark-read".equals(action) && notificationIdParam != null) {
            try {
                Long userId = parseSessionUserId(session, response);
                if (userId == null) {
                    return;
                }
                Long notificationId = Long.parseLong(notificationIdParam);
                if (!notificationService.markNotificationAsRead(notificationId, userId)) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN, "You cannot access another user's notification.");
                    return;
                }
            } catch (NumberFormatException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid notification ID.");
                return;
            }
        }

        response.sendRedirect(request.getContextPath()
                + switch (routeRole) {
                    case "ADMIN" -> "/admin/notifications";
                    case "ENGINEER" -> "/engineer/notifications";
                    default -> "/employee/notifications";
                });
    }

    private String getRouteRole(HttpServletRequest request) {
        return switch (request.getServletPath()) {
            case "/admin/notifications" -> "ADMIN";
            case "/engineer/notifications" -> "ENGINEER";
            case "/employee/notifications" -> "EMPLOYEE";
            default -> null;
        };
    }

    private Long parseSessionUserId(HttpSession session, HttpServletResponse response) throws IOException {
        try {
            long userId = Long.parseLong(String.valueOf(session.getAttribute("userId")));
            if (userId < 1) {
                throw new NumberFormatException();
            }
            return userId;
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return null;
        }
    }
}
