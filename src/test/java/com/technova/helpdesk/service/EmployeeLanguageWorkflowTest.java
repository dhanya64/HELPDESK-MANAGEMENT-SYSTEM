package com.technova.helpdesk.service;

import com.technova.helpdesk.dao.UserDAO;
import com.technova.helpdesk.exception.AuthenticationException;
import com.technova.helpdesk.exception.ServiceException;
import com.technova.helpdesk.model.Customer;
import com.technova.helpdesk.model.User;
import com.technova.helpdesk.servlet.LoginServlet;
import com.technova.helpdesk.servlet.RegisterServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

class EmployeeLanguageWorkflowTest {

    @Test
    void publicRegistrationCreatesEmployeeRole() {
        UserDAO userDAO = mock(UserDAO.class);
        when(userDAO.findByEmail("employee@example.com")).thenReturn(null);
        when(userDAO.save(org.mockito.ArgumentMatchers.any(User.class))).thenReturn(true);
        AuthenticationService service = new AuthenticationServiceImpl(new UserServiceImpl(userDAO), userDAO);

        User registered = service.registerCustomer("Employee Name", "employee@example.com", "Password123", null);

        assertEquals("EMPLOYEE", registered.getRole());
        verify(userDAO).save(org.mockito.ArgumentMatchers.argThat(user -> "EMPLOYEE".equals(user.getRole())));
    }

    @Test
    void loginPersistsAnonymousTamilSelectionAndRedirectsEmployee() throws Exception {
        User user = new Customer(21L, "Employee", "employee@example.com", "hash", null, null, null);
        user.setRole("EMPLOYEE");
        user.setPreferredLanguage("en");
        AuthenticationService authentication = mock(AuthenticationService.class);
        UserService userService = mock(UserService.class);
        when(authentication.authenticate("employee@example.com", "password")).thenReturn(user);
        when(userService.updatePreferredLanguage(21L, "ta")).thenReturn(true);

        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession anonymousSession = mock(HttpSession.class);
        HttpSession authenticatedSession = mock(HttpSession.class);
        when(request.getParameter("email")).thenReturn("employee@example.com");
        when(request.getParameter("password")).thenReturn("password");
        when(request.getContextPath()).thenReturn("/helpdesk");
        when(request.getSession(false)).thenReturn(anonymousSession);
        when(request.getSession(true)).thenReturn(authenticatedSession);
        when(anonymousSession.getAttribute("language")).thenReturn("ta");

        new LoginServlet(authentication, userService).doPost(request, response);

        verify(userService).updatePreferredLanguage(21L, "ta");
        verify(authenticatedSession).setAttribute("language", "ta");
        verify(response).sendRedirect("/helpdesk/employee/dashboard");
    }

    @Test
    void failedLoginPreservesLanguageAndProvidesExistingCsrfToken() throws Exception {
        AuthenticationService authentication = mock(AuthenticationService.class);
        when(authentication.authenticate("employee@example.com", "bad"))
                .thenThrow(new AuthenticationException("Invalid email or password."));
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        RequestDispatcher dispatcher = mock(RequestDispatcher.class);
        when(request.getParameter("email")).thenReturn("employee@example.com");
        when(request.getParameter("password")).thenReturn("bad");
        when(request.getSession(false)).thenReturn(session);
        when(request.getSession(true)).thenReturn(session);
        when(session.getAttribute("language")).thenReturn("ta");
        when(session.getAttribute("csrfToken")).thenReturn("existing-token");
        when(request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp")).thenReturn(dispatcher);

        new LoginServlet(authentication).doPost(request, response);

        verify(request).setAttribute("csrfToken", "existing-token");
        verify(session, never()).setAttribute(eq("language"), any());
        verify(dispatcher).forward(request, response);
    }

    @Test
    void failedRegistrationPreservesLanguageAndCreatesCsrfToken() throws Exception {
        AuthenticationService authentication = mock(AuthenticationService.class);
        when(authentication.registerCustomer("Employee", "employee@example.com", "password", null))
                .thenThrow(new ServiceException("Email is already registered."));
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        RequestDispatcher dispatcher = mock(RequestDispatcher.class);
        when(request.getParameter("name")).thenReturn("Employee");
        when(request.getParameter("email")).thenReturn("employee@example.com");
        when(request.getParameter("password")).thenReturn("password");
        when(request.getSession(true)).thenReturn(session);
        when(session.getAttribute("language")).thenReturn("ta");
        when(session.getAttribute("csrfToken")).thenReturn(null);
        when(request.getRequestDispatcher("/WEB-INF/views/auth/register.jsp")).thenReturn(dispatcher);

        new RegisterServlet(authentication).doPost(request, response);

        verify(request).setAttribute(eq("csrfToken"), org.mockito.ArgumentMatchers.argThat(token ->
                token instanceof String value && !value.isBlank()));
        verify(session).setAttribute(eq("csrfToken"), org.mockito.ArgumentMatchers.argThat(token ->
                token instanceof String value && !value.isBlank()));
        verify(session, never()).setAttribute(org.mockito.ArgumentMatchers.eq("language"),
                org.mockito.ArgumentMatchers.any());
        verify(dispatcher).forward(request, response);
    }
}
