package com.technova.helpdesk.servlet;

import com.technova.helpdesk.exception.ServiceException;
import com.technova.helpdesk.exception.DAOException;
import com.technova.helpdesk.service.UserService;
import com.technova.helpdesk.service.UserServiceImpl;
import com.technova.helpdesk.util.CsrfToken;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Objects;
import java.util.Set;

@WebServlet(name = "LanguageServlet", urlPatterns = "/language")
public class LanguageServlet extends HttpServlet {
    private final UserService userService;

    public LanguageServlet() {
        this(new UserServiceImpl());
    }

    public LanguageServlet(UserService userService) {
        this.userService = Objects.requireNonNull(userService);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);
        if (session == null || !CsrfToken.isValid(session, request.getParameter("csrfToken"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String language = request.getParameter("language");
        if (!"en".equals(language) && !"ta".equals(language)) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Unsupported language selection.");
            return;
        }

        if (session.getAttribute("userId") != null) {
            Object role = session.getAttribute("role");
            if (!(role instanceof String roleName)
                    || !("EMPLOYEE".equals(roleName) || "ENGINEER".equals(roleName) || "ADMIN".equals(roleName))) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }

            try {
                long userId = Long.parseLong(String.valueOf(session.getAttribute("userId")));
                if (!userService.updatePreferredLanguage(userId, language)) {
                    response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                            "Unable to save your language preference.");
                    return;
                }
            } catch (NumberFormatException | ServiceException | DAOException e) {
                response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                        "Unable to save your language preference.");
                return;
            }
        }

        session.setAttribute("language", language);
        response.sendRedirect(safeReturnPath(
                request.getContextPath(),
                request.getParameter("returnTo"),
                String.valueOf(session.getAttribute("role"))));
    }

    private String safeReturnPath(String contextPath, String returnTo, String role) {
        String normalizedContextPath = contextPath == null || "/".equals(contextPath) ? "" : contextPath;
        String contextRoot = normalizedContextPath + "/";
        if (returnTo == null || returnTo.contains("\\")
                || returnTo.chars().anyMatch(Character::isISOControl)) {
            return contextRoot;
        }

        try {
            URI target = new URI(returnTo);
            String path = target.getPath();
            if (target.isAbsolute() || target.getAuthority() != null || target.getFragment() != null
                    || path == null || !path.startsWith(contextRoot)
                    || !isPublicRoleRoute(path.substring(normalizedContextPath.length()), role)) {
                return contextRoot;
            }
            return path + (target.getRawQuery() == null ? "" : "?" + target.getRawQuery());
        } catch (URISyntaxException e) {
            return contextRoot;
        }
    }

    private boolean isPublicRoleRoute(String route, String role) {
        Set<String> routes = switch (role) {
            case "ADMIN" -> Set.of(
                    "/admin/dashboard", "/admin/users", "/admin/tickets", "/admin/assign-tickets",
                    "/admin/reports", "/admin/notifications", "/admin/profile", "/admin/ticket-categories");
            case "ENGINEER" -> Set.of(
                    "/engineer/dashboard", "/engineer/tickets", "/engineer/profile",
                    "/engineer/notifications");
            case "EMPLOYEE" -> Set.of(
                    "/employee/dashboard", "/employee/create-ticket", "/employee/my-tickets",
                    "/employee/notifications", "/employee/profile", "/employee/ai-assistant");
            default -> Set.of("/login", "/register", "/");
        };
        return routes.contains(route);
    }
}
