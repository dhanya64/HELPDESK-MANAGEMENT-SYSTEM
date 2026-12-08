package com.technova.helpdesk.filter;

import com.technova.helpdesk.model.Admin;
import com.technova.helpdesk.model.Customer;
import com.technova.helpdesk.model.SupportEngineer;
import com.technova.helpdesk.service.AuthenticationService;
import com.technova.helpdesk.servlet.LoginServlet;
import com.technova.helpdesk.servlet.LogoutServlet;
import jakarta.servlet.FilterChain;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit and integration tests for Session Management and Authorization Filters.
 * <p>
 * Tests cover all 9 verification scenarios required by Step 8:
 * 1. User authenticates successfully -> session created with correct attributes.
 * 2. Unauthenticated user attempts protected URL -> redirected to login.
 * 3. EMPLOYEE attempts /admin/* -> HTTP 403 Forbidden.
 * 4. EMPLOYEE attempts /engineer/* -> HTTP 403 Forbidden.
 * 5. ENGINEER attempts /admin/* -> HTTP 403 Forbidden.
 * 6. ADMIN accesses /admin/* -> allowed through filter chain.
 * 7. Logout -> session invalidated, redirect to login, cache headers prevent replay.
 * 8. Session fixation defense verified (session ID renewed on login).
 * 9. Public static assets and login/register accessible without session.
 * </p>
 */
@ExtendWith(MockitoExtension.class)
public class SessionAndAuthorizationFilterTest {

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private HttpSession session;

    @Mock
    private HttpSession oldSession;

    @Mock
    private FilterChain filterChain;

    @Mock
    private RequestDispatcher requestDispatcher;

    @Mock
    private AuthenticationService authService;

    private AuthenticationFilter authenticationFilter;
    private AuthorizationFilter authorizationFilter;

    @BeforeEach
    void setUp() {
        authenticationFilter = new AuthenticationFilter();
        authorizationFilter = new AuthorizationFilter();
        lenient().when(request.getContextPath()).thenReturn("/HelpDeskManagementSystem");
    }

    // =========================================================================
    // Scenario 1: User authenticates successfully -> session with correct attributes
    // =========================================================================
    @Test
    @DisplayName("Scenario 1: Successful login establishes authenticated session with correct attributes")
    void testSuccessfulLoginCreatesSessionWithCorrectAttributes() throws Exception {
        Customer customer = new Customer(101L, "Alice Customer", "alice@technova.com",
                "hashedpwd", "9876543210", 1, LocalDateTime.now());

        when(request.getParameter("email")).thenReturn("alice@technova.com");
        when(request.getParameter("password")).thenReturn("SecurePassword123!");
        when(request.getSession(false)).thenReturn(null);
        when(request.getSession(true)).thenReturn(session);
        when(authService.authenticate("alice@technova.com", "SecurePassword123!")).thenReturn(customer);

        LoginServlet loginServlet = new LoginServlet(authService);
        loginServlet.doPost(request, response);

        // Verify session attributes
        verify(session).setAttribute("userId", 101L);
        verify(session).setAttribute("userName", "Alice Customer");
        verify(session).setAttribute("userEmail", "alice@technova.com");
        verify(session).setAttribute("role", "EMPLOYEE");

        // Verify redirect to customer dashboard
        verify(response).sendRedirect("/HelpDeskManagementSystem/employee/dashboard");
    }

    @Test
    @DisplayName("Login rejects legacy and unknown role values instead of treating them as EMPLOYEE")
    void testLoginFailsClosedForLegacyCustomerRole() throws Exception {
        Customer legacyCustomer = new Customer(102L, "Legacy Customer", "legacy@technova.com",
                "hashedpwd", "9876543210", 1, LocalDateTime.now());
        legacyCustomer.setRole("CUSTOMER");
        when(request.getParameter("email")).thenReturn("legacy@technova.com");
        when(request.getParameter("password")).thenReturn("SecurePassword123!");
        when(authService.authenticate("legacy@technova.com", "SecurePassword123!")).thenReturn(legacyCustomer);

        new LoginServlet(authService).doPost(request, response);

        verify(response).sendError(HttpServletResponse.SC_FORBIDDEN);
        verify(request, never()).getSession(true);
        verify(response, never()).sendRedirect(anyString());
    }

    // =========================================================================
    // Scenario 2: Unauthenticated user attempts protected URL -> redirect to login
    // =========================================================================
    @Test
    @DisplayName("Scenario 2: Unauthenticated user accessing protected route is redirected to /login?authRequired=true")
    void testUnauthenticatedUserAccessingProtectedUrlRedirectsToLogin() throws IOException, ServletException {
        when(request.getRequestURI()).thenReturn("/HelpDeskManagementSystem/employee/dashboard");
        when(request.getSession(false)).thenReturn(null);

        authenticationFilter.doFilter(request, response, filterChain);

        // Verify cache control headers to prevent caching sensitive redirect
        verify(response).setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        verify(response).setHeader("Pragma", "no-cache");
        verify(response).setDateHeader("Expires", 0L);

        // Verify redirect to login with authRequired flag
        verify(response).sendRedirect("/HelpDeskManagementSystem/login?authRequired=true");

        // Verify chain was NOT continued
        verify(filterChain, never()).doFilter(any(), any());
    }

    @Test
    @DisplayName("Authentication filter does not overwrite the selected session language during navigation")
    void testAuthenticationFilterPreservesSelectedLanguage() throws IOException, ServletException {
        when(request.getRequestURI()).thenReturn("/HelpDeskManagementSystem/employee/notifications");
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("userId")).thenReturn(101L);
        lenient().when(session.getAttribute("language")).thenReturn("ta");
        when(session.getAttribute("csrfToken")).thenReturn("csrf-token");

        authenticationFilter.doFilter(request, response, filterChain);

        verify(session, never()).setAttribute(eq("language"), any());
        verify(filterChain).doFilter(request, response);
    }

    // =========================================================================
    // Scenario 3: EMPLOYEE attempts /admin/* -> HTTP 403 Forbidden
    // =========================================================================
    @Test
    @DisplayName("Scenario 3: EMPLOYEE attempting /admin/* receives HTTP 403 Forbidden and 403 view")
    void testCustomerBlockedFromAdminUrlWith403() throws IOException, ServletException {
        when(request.getRequestURI()).thenReturn("/HelpDeskManagementSystem/admin/dashboard");
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("role")).thenReturn("EMPLOYEE");
        when(request.getRequestDispatcher("/WEB-INF/views/error/403.jsp")).thenReturn(requestDispatcher);

        authorizationFilter.doFilter(request, response, filterChain);

        verify(response).setStatus(HttpServletResponse.SC_FORBIDDEN);
        verify(request).setAttribute("requiredRole", "ADMIN");
        verify(request).setAttribute("actualRole", "EMPLOYEE");
        verify(requestDispatcher).forward(request, response);
        verify(filterChain, never()).doFilter(any(), any());
    }

    // =========================================================================
    // Scenario 4: EMPLOYEE attempts /engineer/* -> HTTP 403 Forbidden
    // =========================================================================
    @Test
    @DisplayName("Scenario 4: EMPLOYEE attempting /engineer/* receives HTTP 403 Forbidden and 403 view")
    void testCustomerBlockedFromEngineerUrlWith403() throws IOException, ServletException {
        when(request.getRequestURI()).thenReturn("/HelpDeskManagementSystem/engineer/tickets");
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("role")).thenReturn("EMPLOYEE");
        when(request.getRequestDispatcher("/WEB-INF/views/error/403.jsp")).thenReturn(requestDispatcher);

        authorizationFilter.doFilter(request, response, filterChain);

        verify(response).setStatus(HttpServletResponse.SC_FORBIDDEN);
        verify(request).setAttribute("requiredRole", "ENGINEER");
        verify(request).setAttribute("actualRole", "EMPLOYEE");
        verify(requestDispatcher).forward(request, response);
        verify(filterChain, never()).doFilter(any(), any());
    }

    // =========================================================================
    // Scenario 5: ENGINEER attempts /admin/* -> HTTP 403 Forbidden
    // =========================================================================
    @Test
    @DisplayName("Scenario 5: ENGINEER attempting /admin/* receives HTTP 403 Forbidden and 403 view")
    void testEngineerBlockedFromAdminUrlWith403() throws IOException, ServletException {
        when(request.getRequestURI()).thenReturn("/HelpDeskManagementSystem/admin/settings");
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("role")).thenReturn("ENGINEER");
        when(request.getRequestDispatcher("/WEB-INF/views/error/403.jsp")).thenReturn(requestDispatcher);

        authorizationFilter.doFilter(request, response, filterChain);

        verify(response).setStatus(HttpServletResponse.SC_FORBIDDEN);
        verify(request).setAttribute("requiredRole", "ADMIN");
        verify(request).setAttribute("actualRole", "ENGINEER");
        verify(requestDispatcher).forward(request, response);
        verify(filterChain, never()).doFilter(any(), any());
    }

    // =========================================================================
    // Scenario 6: ADMIN accesses /admin/* -> allowed through filter chain
    // =========================================================================
    @Test
    @DisplayName("Scenario 6: ADMIN accessing /admin/* is authorized and passes through filter chain")
    void testAdminAllowedOnAdminUrl() throws IOException, ServletException {
        when(request.getRequestURI()).thenReturn("/HelpDeskManagementSystem/admin/dashboard");
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("role")).thenReturn("ADMIN");

        authorizationFilter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        verify(response, never()).setStatus(HttpServletResponse.SC_FORBIDDEN);
    }

    // Additional Role Validations: ENGINEER on engineer routes, EMPLOYEE on customer routes
    @Test
    @DisplayName("ENGINEER accessing /engineer/dashboard is authorized and passes filter chain")
    void testEngineerAllowedOnEngineerUrl() throws IOException, ServletException {
        when(request.getRequestURI()).thenReturn("/HelpDeskManagementSystem/engineer/dashboard");
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("role")).thenReturn("ENGINEER");

        authorizationFilter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        verify(response, never()).setStatus(HttpServletResponse.SC_FORBIDDEN);
    }

    @Test
    @DisplayName("EMPLOYEE accessing /employee/dashboard is authorized and passes filter chain")
    void testCustomerAllowedOnCustomerUrl() throws IOException, ServletException {
        when(request.getRequestURI()).thenReturn("/HelpDeskManagementSystem/employee/dashboard");
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("role")).thenReturn("EMPLOYEE");

        authorizationFilter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        verify(response, never()).setStatus(HttpServletResponse.SC_FORBIDDEN);
    }

    @Test
    @DisplayName("EMPLOYEE can access all employee features")
    void employeeCanAccessEmployeeRoutes() throws Exception {
        String[] employeeRoutes = {
                "/employee/dashboard",
                "/employee/create-ticket",
                "/employee/my-tickets",
                "/employee/profile",
                "/employee/notifications",
                "/employee/ai-assistant",
                "/employee/feedback"
        };

        for (String route : employeeRoutes) {
            HttpServletRequest routeRequest = mock(HttpServletRequest.class);
            HttpServletResponse routeResponse = mock(HttpServletResponse.class);
            HttpSession employeeSession = mock(HttpSession.class);
            FilterChain routeChain = mock(FilterChain.class);
            when(routeRequest.getContextPath()).thenReturn("/HelpDeskManagementSystem");
            when(routeRequest.getRequestURI()).thenReturn("/HelpDeskManagementSystem" + route);
            when(routeRequest.getSession(false)).thenReturn(employeeSession);
            when(employeeSession.getAttribute("role")).thenReturn("EMPLOYEE");

            authorizationFilter.doFilter(routeRequest, routeResponse, routeChain);

            verify(routeChain).doFilter(routeRequest, routeResponse);
            verify(routeResponse, never()).setStatus(HttpServletResponse.SC_FORBIDDEN);
        }
    }

    @Test
    @DisplayName("Legacy CUSTOMER role does not satisfy the EMPLOYEE route requirement")
    void legacyCustomerRoleIsDeniedFromEmployeeRoutes() throws Exception {
        when(request.getRequestURI()).thenReturn("/HelpDeskManagementSystem/employee/create-ticket");
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("role")).thenReturn("CUSTOMER");
        when(request.getRequestDispatcher("/WEB-INF/views/error/403.jsp")).thenReturn(requestDispatcher);

        authorizationFilter.doFilter(request, response, filterChain);

        verify(response).setStatus(HttpServletResponse.SC_FORBIDDEN);
        verify(request).setAttribute("requiredRole", "EMPLOYEE");
        verify(request).setAttribute("actualRole", "CUSTOMER");
        verify(requestDispatcher).forward(request, response);
        verify(filterChain, never()).doFilter(any(), any());
    }

    @Test
    @DisplayName("ENGINEER accessing /employee/* is blocked with HTTP 403 Forbidden")
    void testEngineerBlockedFromCustomerUrl() throws IOException, ServletException {
        when(request.getRequestURI()).thenReturn("/HelpDeskManagementSystem/employee/profile");
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("role")).thenReturn("ENGINEER");
        when(request.getRequestDispatcher("/WEB-INF/views/error/403.jsp")).thenReturn(requestDispatcher);

        authorizationFilter.doFilter(request, response, filterChain);

        verify(response).setStatus(HttpServletResponse.SC_FORBIDDEN);
        verify(request).setAttribute("requiredRole", "EMPLOYEE");
        verify(request).setAttribute("actualRole", "ENGINEER");
        verify(filterChain, never()).doFilter(any(), any());
    }

    // =========================================================================
    // Scenario 7: Logout -> session invalidated, redirect, cache headers prevent replay
    // =========================================================================
    @Test
    @DisplayName("Scenario 7: Logout invalidates session, sets Cache-Control headers, and redirects to /login?loggedOut=true")
    void testLogoutInvalidatesSessionAndSetsCacheHeaders() throws Exception {
        when(request.getSession(false)).thenReturn(session);

        LogoutServlet logoutServlet = new LogoutServlet();
        logoutServlet.doGet(request, response);

        // Verify session was invalidated
        verify(session).invalidate();

        // Verify cache control headers prevent browser back button replay
        verify(response).setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        verify(response).setHeader("Pragma", "no-cache");
        verify(response).setDateHeader("Expires", 0L);

        // Verify redirect to login
        verify(response).sendRedirect("/HelpDeskManagementSystem/login?loggedOut=true");
    }

    // =========================================================================
    // Scenario 8: Session fixation defense verified (session renewed on login)
    // =========================================================================
    @Test
    @DisplayName("Scenario 8: Pre-existing session is invalidated upon authentication to defend against session fixation")
    void testSessionFixationDefenseOnLogin() throws Exception {
        Admin admin = new Admin(1L, "Sys Admin", "admin@technova.com",
                "hashedpwd", "1122334455", 1, LocalDateTime.now());

        when(request.getParameter("email")).thenReturn("admin@technova.com");
        when(request.getParameter("password")).thenReturn("AdminSecret123!");
        when(request.getSession(false)).thenReturn(oldSession);
        when(request.getSession(true)).thenReturn(session);
        when(authService.authenticate("admin@technova.com", "AdminSecret123!")).thenReturn(admin);

        LoginServlet loginServlet = new LoginServlet(authService);
        loginServlet.doPost(request, response);

        // Verify pre-existing session was invalidated before creating fresh session
        verify(oldSession).invalidate();

        // Verify new session receives authenticated user details
        verify(session).setAttribute("userId", 1L);
        verify(session).setAttribute("userName", "Sys Admin");
        verify(session).setAttribute("userEmail", "admin@technova.com");
        verify(session).setAttribute("role", "ADMIN");

        // Verify redirect to admin dashboard
        verify(response).sendRedirect("/HelpDeskManagementSystem/admin/dashboard");
    }

    // =========================================================================
    // Scenario 9: Public static assets and login/register accessible without session
    // =========================================================================
    @Test
    @DisplayName("Scenario 9a: Home page is accessible publicly without session")
    void testHomePagePubliclyAccessible() throws IOException, ServletException {
        when(request.getRequestURI()).thenReturn("/HelpDeskManagementSystem/");

        authenticationFilter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        verify(response, never()).sendRedirect(anyString());
    }

    @Test
    @DisplayName("Scenario 9b: Login endpoint is accessible publicly without session")
    void testLoginPubliclyAccessible() throws IOException, ServletException {
        when(request.getRequestURI()).thenReturn("/HelpDeskManagementSystem/login");

        authenticationFilter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        verify(response, never()).sendRedirect(anyString());
    }

    @Test
    @DisplayName("Scenario 9c: Register endpoint is accessible publicly without session")
    void testRegisterPubliclyAccessible() throws IOException, ServletException {
        when(request.getRequestURI()).thenReturn("/HelpDeskManagementSystem/register");

        authenticationFilter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        verify(response, never()).sendRedirect(anyString());
    }

    @Test
    @DisplayName("Scenario 9d: CSS stylesheet is accessible publicly without session")
    void testCssPubliclyAccessible() throws IOException, ServletException {
        when(request.getRequestURI()).thenReturn("/HelpDeskManagementSystem/css/style.css");

        authenticationFilter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        verify(response, never()).sendRedirect(anyString());
    }

    @Test
    @DisplayName("Scenario 9e: Image assets are accessible publicly without session")
    void testImagesPubliclyAccessible() throws IOException, ServletException {
        when(request.getRequestURI()).thenReturn("/HelpDeskManagementSystem/images/logo.png");

        authenticationFilter.doFilter(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        verify(response, never()).sendRedirect(anyString());
    }

    @Test
    @DisplayName("Scenario 9f: Authenticated user accessing protected URL sets cache headers and proceeds")
    void testAuthenticatedUserAccessingProtectedUrlSetsCacheHeaders() throws IOException, ServletException {
        when(request.getRequestURI()).thenReturn("/HelpDeskManagementSystem/employee/dashboard");
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("userId")).thenReturn(101L);

        authenticationFilter.doFilter(request, response, filterChain);

        // Verify cache control headers
        verify(response).setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        verify(response).setHeader("Pragma", "no-cache");
        verify(response).setDateHeader("Expires", 0L);

        // Verify continued down chain
        verify(filterChain).doFilter(request, response);
    }
}
