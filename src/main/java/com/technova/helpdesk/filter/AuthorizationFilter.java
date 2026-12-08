package com.technova.helpdesk.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Filter that enforces role-based authorization for the three system roles:
 * {@code EMPLOYEE}, {@code ENGINEER}, and {@code ADMIN}.
 * <p>
 * Ensures that authenticated users can only access endpoints and actions permitted
 * for their specific role, preventing privilege escalation and cross-role URL tampering.
 * Forbidden access attempts result in an HTTP 403 Forbidden response.
 * </p>
 */
public class AuthorizationFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Initialization if needed
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String contextPath = httpRequest.getContextPath();
        String uri = httpRequest.getRequestURI();
        String path = normalizePath(contextPath, uri);

        if (AuthenticationFilter.isPublicPath(path)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = httpRequest.getSession(false);
        String role = (session != null) ? (String) session.getAttribute("role") : null;

        // Verify role authorization based on target route prefix
        if (path.equals("/admin") || path.startsWith("/admin/")) {
            if (!"ADMIN".equalsIgnoreCase(role)) {
                handleForbidden(httpRequest, httpResponse, "ADMIN", role);
                return;
            }
        } else if (path.equals("/engineer") || path.startsWith("/engineer/")) {
            if (!"ENGINEER".equalsIgnoreCase(role)) {
                handleForbidden(httpRequest, httpResponse, "ENGINEER", role);
                return;
            }
        } else if (path.equals("/employee") || path.startsWith("/employee/")) {
            if (!"EMPLOYEE".equalsIgnoreCase(role)) {
                handleForbidden(httpRequest, httpResponse, "EMPLOYEE", role);
                return;
            }
        }

        // Access authorized
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // Cleanup if needed
    }

    /**
     * Responds with an HTTP 403 Forbidden status and renders the access-denied view.
     */
    private void handleForbidden(HttpServletRequest request, HttpServletResponse response,
                                 String requiredRole, String actualRole)
            throws IOException, ServletException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        AuthenticationFilter.setCacheControlHeaders(response);

        request.setAttribute("requiredRole", requiredRole);
        request.setAttribute("actualRole", actualRole != null ? actualRole : "ANONYMOUS");
        request.getRequestDispatcher("/WEB-INF/views/error/403.jsp").forward(request, response);
    }

    private String normalizePath(String contextPath, String uri) {
        if (uri == null || uri.isBlank()) {
            return "/";
        }

        String normalizedUri = uri.trim();
        if (contextPath != null && !contextPath.isBlank() && normalizedUri.startsWith(contextPath)) {
            normalizedUri = normalizedUri.substring(contextPath.length());
        }

        if (normalizedUri.isEmpty()) {
            return "/";
        }

        if (normalizedUri.contains(";")) {
            normalizedUri = normalizedUri.substring(0, normalizedUri.indexOf(';'));
        }

        return normalizedUri;
    }
}
