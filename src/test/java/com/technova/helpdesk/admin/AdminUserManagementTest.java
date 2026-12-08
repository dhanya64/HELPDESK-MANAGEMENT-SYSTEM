package com.technova.helpdesk.admin;

import com.technova.helpdesk.model.AdminUserSummary;
import com.technova.helpdesk.model.SupportEngineer;
import com.technova.helpdesk.service.AdminUserService;
import com.technova.helpdesk.service.AdminUserServiceImpl;
import com.technova.helpdesk.service.DepartmentService;
import com.technova.helpdesk.service.UserService;
import com.technova.helpdesk.servlet.UserManagementServlet;
import com.technova.helpdesk.util.PasswordUtil;
import com.technova.helpdesk.exception.AuthenticationException;
import com.technova.helpdesk.dao.UserDAO;
import com.technova.helpdesk.service.AuthenticationServiceImpl;
import com.technova.helpdesk.model.User;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdminUserManagementTest {
    @Test
    void userManagementRejectsNonAdminRole() throws Exception {
        TestableUserManagementServlet servlet = new TestableUserManagementServlet(
                mock(AdminUserService.class), mock(DepartmentService.class));
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("role")).thenReturn("EMPLOYEE");

        servlet.callDoGet(request, response);

        verify(response).sendError(HttpServletResponse.SC_FORBIDDEN);
        verify(request, never()).getRequestDispatcher("/WEB-INF/views/admin/manage-users.jsp");
    }

    @Test
    void userManagementRejectsPostWithoutSessionCsrfToken() throws Exception {
        AdminUserService userService = mock(AdminUserService.class);
        TestableUserManagementServlet servlet = new TestableUserManagementServlet(
                userService, mock(DepartmentService.class));
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("role")).thenReturn("ADMIN");
        when(request.getParameter("csrfToken")).thenReturn("bad-token");

        servlet.callDoPost(request, response);

        verify(response).sendError(eq(HttpServletResponse.SC_FORBIDDEN), eq("Invalid CSRF token."));
        verify(userService, never()).createEngineer(any(), any(), any(), any(), any());
    }

    @Test
    void engineerCreationDoesNotAcceptARequestRoleAndRedirects() throws Exception {
        AdminUserService userService = mock(AdminUserService.class);
        TestableUserManagementServlet servlet = new TestableUserManagementServlet(
                userService, mock(DepartmentService.class));
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("role")).thenReturn("ADMIN");
        when(session.getAttribute("csrfToken")).thenReturn("session-token");
        when(request.getParameter("csrfToken")).thenReturn("session-token");
        when(request.getParameter("action")).thenReturn("create-engineer");
        when(request.getParameter("name")).thenReturn("New Engineer");
        when(request.getParameter("email")).thenReturn("engineer@example.com");
        when(request.getParameter("password")).thenReturn("secure-password");
        when(request.getParameter("phone")).thenReturn("1234567890");
        when(request.getContextPath()).thenReturn("/HelpDeskManagementSystem");
        when(userService.createEngineer("New Engineer", "engineer@example.com",
                "secure-password", "1234567890", null)).thenReturn(new SupportEngineer());

        servlet.callDoPost(request, response);

        verify(userService).createEngineer("New Engineer", "engineer@example.com",
                "secure-password", "1234567890", null);
        verify(response).sendRedirect("/HelpDeskManagementSystem/admin/users?updated=true");
    }

    @Test
    void engineerCreationAlwaysUsesEngineerRole() {
        com.technova.helpdesk.dao.AdminUserDAO adminUserDAO = mock(com.technova.helpdesk.dao.AdminUserDAO.class);
        UserService userService = mock(UserService.class);
        SupportEngineer saved = new SupportEngineer();
        when(userService.registerUser(any())).thenReturn(saved);
        AdminUserServiceImpl service = new AdminUserServiceImpl(adminUserDAO, userService);

        assertEquals(saved, service.createEngineer("Engineer", "engineer@example.com",
                "secure-password", null, null));
        org.mockito.ArgumentCaptor<User> userCaptor = org.mockito.ArgumentCaptor.forClass(User.class);
        verify(userService).registerUser(userCaptor.capture());
        assertEquals("ENGINEER", userCaptor.getValue().getRole());
    }

    @Test
    void deactivatedAccountCannotAuthenticateEvenWithCorrectPassword() {
        UserDAO userDAO = mock(UserDAO.class);
        User inactiveUser = new User(1L, "Inactive", "inactive@example.com",
                PasswordUtil.hashPassword("correct-password"), "EMPLOYEE", null, null, null);
        inactiveUser.setActive(false);
        when(userDAO.findByEmail("inactive@example.com")).thenReturn(inactiveUser);
        AuthenticationServiceImpl service = new AuthenticationServiceImpl(mock(UserService.class), userDAO);

        assertThrows(AuthenticationException.class,
                () -> service.authenticate("inactive@example.com", "correct-password"));
    }

    @Test
    void userSummaryDoesNotDefinePasswordProperty() {
        AdminUserSummary summary = new AdminUserSummary(
                7L, "Customer", "customer@example.com", "EMPLOYEE", null, null, null, true, null);

        assertEquals(7L, summary.id());
        org.junit.jupiter.api.Assertions.assertFalse(
                java.util.Arrays.stream(AdminUserSummary.class.getRecordComponents())
                        .anyMatch(component -> component.getName().toLowerCase().contains("password")));
    }

    private static class TestableUserManagementServlet extends UserManagementServlet {
        TestableUserManagementServlet(AdminUserService userService, DepartmentService departmentService) {
            super(userService, departmentService);
        }

        void callDoGet(HttpServletRequest request, HttpServletResponse response) throws Exception {
            super.doGet(request, response);
        }

        void callDoPost(HttpServletRequest request, HttpServletResponse response) throws Exception {
            super.doPost(request, response);
        }
    }
}
