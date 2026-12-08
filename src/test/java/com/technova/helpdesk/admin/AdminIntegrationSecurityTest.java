package com.technova.helpdesk.admin;

import com.technova.helpdesk.model.Admin;
import com.technova.helpdesk.model.AdminTicketFilter;
import com.technova.helpdesk.model.Notification;
import com.technova.helpdesk.model.TicketAssignmentResult;
import com.technova.helpdesk.model.User;
import com.technova.helpdesk.service.AdminTicketService;
import com.technova.helpdesk.service.AdminUserService;
import com.technova.helpdesk.service.TicketAssignmentService;
import com.technova.helpdesk.service.UserService;
import com.technova.helpdesk.servlet.AdminProfileServlet;
import com.technova.helpdesk.servlet.AssignTicketServlet;
import com.technova.helpdesk.servlet.NotificationServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdminIntegrationSecurityTest {
    @Test
    void adminProfileUpdateRequiresCsrfAndDoesNotSubmitPasswordOrRoleChanges() throws Exception {
        UserService userService = mock(UserService.class);
        TestableAdminProfileServlet servlet = new TestableAdminProfileServlet(userService);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        Admin admin = new Admin(11L, "Original Admin", "admin@example.com", "stored-hash",
                "1111111111", null, LocalDateTime.now());
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("role")).thenReturn("ADMIN");
        when(session.getAttribute("userId")).thenReturn(11L);
        when(session.getAttribute("csrfToken")).thenReturn("valid-token");
        when(request.getParameter("csrfToken")).thenReturn("valid-token");
        when(request.getParameter("name")).thenReturn("Updated Admin");
        when(request.getParameter("phone")).thenReturn("2223334444");
        when(userService.getUserById(11L)).thenReturn(admin);
        when(userService.updateUser(any(User.class))).thenReturn(true);
        when(request.getContextPath()).thenReturn("/HelpDeskManagementSystem");

        servlet.callDoPost(request, response);

        org.mockito.ArgumentCaptor<User> userCaptor = org.mockito.ArgumentCaptor.forClass(User.class);
        verify(userService).updateUser(userCaptor.capture());
        User submitted = userCaptor.getValue();
        assertEquals("ADMIN", submitted.getRole());
        assertEquals("admin@example.com", submitted.getEmail());
        assertEquals("Updated Admin", submitted.getName());
        org.junit.jupiter.api.Assertions.assertNull(submitted.getPassword());
        verify(response).sendRedirect("/HelpDeskManagementSystem/admin/profile?updated=true");
    }

    @Test
    void adminProfileRejectsInvalidCsrfBeforeLoadingOrUpdatingAccount() throws Exception {
        UserService userService = mock(UserService.class);
        TestableAdminProfileServlet servlet = new TestableAdminProfileServlet(userService);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("role")).thenReturn("ADMIN");
        when(session.getAttribute("csrfToken")).thenReturn("expected");
        when(request.getParameter("csrfToken")).thenReturn("attacker");

        servlet.callDoPost(request, response);

        verify(response).sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token.");
        verify(userService, never()).getUserById(any());
        verify(userService, never()).updateUser(any());
    }

    @Test
    void adminNotificationReadUsesCsrfAndOwnsSessionUser() throws Exception {
        com.technova.helpdesk.service.NotificationService notificationService =
                mock(com.technova.helpdesk.service.NotificationService.class);
        TestableNotificationServlet servlet = new TestableNotificationServlet(notificationService);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        Notification notification = new Notification(22L, "Assigned ticket", "TICKET_ASSIGNMENT");
        notification.setId(5L);
        when(request.getServletPath()).thenReturn("/admin/notifications");
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("role")).thenReturn("ADMIN");
        when(session.getAttribute("userId")).thenReturn(22L);
        when(session.getAttribute("csrfToken")).thenReturn("csrf");
        when(request.getParameter("csrfToken")).thenReturn("csrf");
        when(request.getParameter("action")).thenReturn("mark-read");
        when(request.getParameter("notificationId")).thenReturn("5");
        when(notificationService.getUserNotifications(22L)).thenReturn(List.of(notification));
        when(notificationService.markNotificationAsRead(5L, 22L)).thenReturn(true);
        when(request.getContextPath()).thenReturn("/HelpDeskManagementSystem");

        servlet.callDoPost(request, response);

        verify(notificationService).markNotificationAsRead(5L, 22L);
        verify(response).sendRedirect("/HelpDeskManagementSystem/admin/notifications");
    }

    @Test
    void assignmentRejectsInvalidEngineerResultFromTransactionalService() throws Exception {
        TicketAssignmentService assignmentService = mock(TicketAssignmentService.class);
        TestableAssignTicketServlet servlet = new TestableAssignTicketServlet(assignmentService,
                mock(AdminTicketService.class), mock(AdminUserService.class));
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("role")).thenReturn("ADMIN");
        when(session.getAttribute("csrfToken")).thenReturn("csrf");
        when(request.getParameter("csrfToken")).thenReturn("csrf");
        when(request.getParameter("ticketId")).thenReturn("31");
        when(request.getParameter("engineerId")).thenReturn("44");
        when(assignmentService.assign(31L, 44L)).thenReturn(TicketAssignmentResult.INVALID_ENGINEER);

        servlet.callDoPost(request, response);

        verify(response).sendError(HttpServletResponse.SC_BAD_REQUEST, "Select an active support engineer.");
    }

    @Test
    void adminNotificationRouteRejectsNonAdminEvenIfSessionExists() throws Exception {
        TestableNotificationServlet servlet = new TestableNotificationServlet(
                mock(com.technova.helpdesk.service.NotificationService.class));
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        when(request.getServletPath()).thenReturn("/admin/notifications");
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("role")).thenReturn("EMPLOYEE");
        when(session.getAttribute("userId")).thenReturn(2L);

        servlet.callDoGet(request, response);

        verify(response).sendError(HttpServletResponse.SC_FORBIDDEN);
    }

    private static class TestableAdminProfileServlet extends AdminProfileServlet {
        TestableAdminProfileServlet(UserService userService) {
            super(userService);
        }

        void callDoPost(HttpServletRequest request, HttpServletResponse response) throws Exception {
            super.doPost(request, response);
        }
    }

    private static class TestableNotificationServlet extends NotificationServlet {
        TestableNotificationServlet(com.technova.helpdesk.service.NotificationService service) {
            super(service);
        }

        void callDoGet(HttpServletRequest request, HttpServletResponse response) throws Exception {
            super.doGet(request, response);
        }

        void callDoPost(HttpServletRequest request, HttpServletResponse response) throws Exception {
            super.doPost(request, response);
        }
    }

    private static class TestableAssignTicketServlet extends AssignTicketServlet {
        TestableAssignTicketServlet(TicketAssignmentService assignmentService, AdminTicketService ticketService,
                                    AdminUserService userService) {
            super(assignmentService, ticketService, userService);
        }

        void callDoPost(HttpServletRequest request, HttpServletResponse response) throws Exception {
            super.doPost(request, response);
        }
    }
}
