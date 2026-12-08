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
import com.technova.helpdesk.util.CsrfToken;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Filter that enforces authentication across protected application routes.
 * <p>
 * Unauthenticated requests attempting to access protected endpoints are redirected
 * to the login page. Public pages (login, registration, home, static assets)
 * are allowed through without restriction. Cache-control headers are attached to
 * protected responses to prevent browser back-button navigation leaks after logout.
 * </p>
 */
public class AuthenticationFilter implements Filter {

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

        // 1. Allow public pages and static resources
        if (isPublicPath(path)) {
            chain.doFilter(request, response);
            return;
        }

        // 2. Check for active authenticated session
        HttpSession session = httpRequest.getSession(false);
        boolean isAuthenticated = (session != null && session.getAttribute("userId") != null);

        if (!isAuthenticated) {
            // Unauthenticated: Prevent caching and redirect to login
            setCacheControlHeaders(httpResponse);
            httpResponse.sendRedirect(contextPath + "/login?authRequired=true");
            return;
        }

        httpRequest.setCharacterEncoding(StandardCharsets.UTF_8.name());
        httpRequest.setAttribute("csrfToken", CsrfToken.ensureToken(session));

        // 3. Authenticated: Attach cache-control headers and continue down chain
        setCacheControlHeaders(httpResponse);
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        // Cleanup if needed
    }

    /**
     * Determines whether the given path corresponds to a publicly accessible endpoint.
     */
    public static boolean isPublicPath(String path) {
        if (path == null || path.isBlank()) {
            return true;
        }

        String normalized = path.trim();
        if (normalized.contains(";")) {
            normalized = normalized.substring(0, normalized.indexOf(';'));
        }

        if ("/".equals(normalized) || "/index".equals(normalized) || "/index.jsp".equals(normalized)) {
            return true;
        }

        // Internal server forwards
        if (normalized.startsWith("/WEB-INF/")) {
            return true;
        }

        // Public auth endpoints and common public JSP pages
        if (normalized.equals("/login") || normalized.equals("/login/") || normalized.equals("/login.jsp")
                || normalized.equals("/register") || normalized.equals("/register/") || normalized.equals("/register.jsp")
                || normalized.equals("/language") || normalized.equals("/language/")
                || normalized.equals("/logout") || normalized.equals("/logout/")
                || normalized.equals("/about") || normalized.equals("/about.jsp")
                || normalized.equals("/contact") || normalized.equals("/contact.jsp")
                || normalized.equals("/faq") || normalized.equals("/faq.jsp")) {
            return true;
        }

        // Static resources (CSS, images, icons, fonts)
        if (normalized.startsWith("/css/") || normalized.endsWith(".css")
                || normalized.startsWith("/fonts/") || normalized.endsWith(".woff") || normalized.endsWith(".woff2")
                || normalized.endsWith(".ttf") || normalized.endsWith(".eot") || normalized.endsWith(".otf")
                || normalized.startsWith("/images/") || normalized.endsWith(".ico") || normalized.endsWith(".png")
                || normalized.endsWith(".jpg") || normalized.endsWith(".jpeg") || normalized.endsWith(".svg")
                || normalized.endsWith(".gif") || normalized.endsWith(".webp") || normalized.endsWith(".bmp")) {
            return true;
        }

        return false;
    }

    private static String normalizePath(String contextPath, String uri) {
        if (uri == null || uri.isBlank()) {
            return "";
        }

        String normalizedUri = uri.trim();
        if (contextPath != null && !contextPath.isBlank() && normalizedUri.startsWith(contextPath)) {
            normalizedUri = normalizedUri.substring(contextPath.length());
        }

        if (normalizedUri.isEmpty()) {
            return "/";
        }

        return normalizedUri;
    }

    /**
     * Sets standard HTTP cache-control headers to prevent browser caching of sensitive pages.
     */
    public static void setCacheControlHeaders(HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
    }
}
