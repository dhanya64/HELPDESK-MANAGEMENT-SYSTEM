package com.technova.helpdesk.engineer;

import com.technova.helpdesk.model.EngineerProfileView;
import com.technova.helpdesk.model.Notification;
import com.technova.helpdesk.model.User;
import com.technova.helpdesk.service.NotificationService;
import com.technova.helpdesk.service.UserService;
import com.technova.helpdesk.servlet.EngineerProfileServlet;
import com.technova.helpdesk.servlet.NotificationServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EngineerProfileNotificationTest {
    @Test
    void notificationsAreRetrievedForSessionEngineer() throws Exception {
        NotificationService service = mock(NotificationService.class);
        TestableNotificationServlet servlet = new TestableNotificationServlet(service);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        RequestDispatcher dispatcher = mock(RequestDispatcher.class);
        Notification notification = new Notification(22L, "Ticket assigned", "ASSIGNMENT");

        when(request.getServletPath()).thenReturn("/engineer/notifications");
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("role")).thenReturn("ENGINEER");
        when(session.getAttribute("userId")).thenReturn(17L);
        when(request.getRequestDispatcher("/WEB-INF/views/engineer/notifications.jsp")).thenReturn(dispatcher);
        when(service.getUserNotifications(17L)).thenReturn(List.of(notification));
        when(service.getUnreadNotifications(17L)).thenReturn(List.of(notification));

        servlet.callDoGet(request, response);

        verify(service).getUserNotifications(17L);
        verify(request).setAttribute("notifications", List.of(notification));
        verify(request).setAttribute("unreadCount", 1);
        verify(dispatcher).forward(request, response);
    }

    @Test
    void engineerCanOnlyMarkNotificationReadForSessionUser() throws Exception {
        NotificationService service = mock(NotificationService.class);
        TestableNotificationServlet servlet = new TestableNotificationServlet(service);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        when(request.getServletPath()).thenReturn("/engineer/notifications");
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("role")).thenReturn("ENGINEER");
        when(session.getAttribute("userId")).thenReturn(17L);
        when(session.getAttribute("csrfToken")).thenReturn("csrf");
        when(request.getParameter("csrfToken")).thenReturn("csrf");
        when(request.getParameter("action")).thenReturn("mark-read");
        when(request.getParameter("notificationId")).thenReturn("22");
        when(request.getContextPath()).thenReturn("");
        when(service.markNotificationAsRead(22L, 17L)).thenReturn(true);

        servlet.callDoPost(request, response);

        verify(service).markNotificationAsRead(22L, 17L);
        verify(response).sendRedirect("/engineer/notifications");
    }

    @Test
    void engineerProfileUpdateUsesSessionIdAndPreservesPrivilegedFields() throws Exception {
        UserService service = mock(UserService.class);
        TestableProfileServlet servlet = new TestableProfileServlet(service);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        User user = engineer(17L);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("role")).thenReturn("ENGINEER");
        when(session.getAttribute("userId")).thenReturn(17L);
        when(session.getAttribute("csrfToken")).thenReturn("csrf");
        when(request.getParameter("csrfToken")).thenReturn("csrf");
        when(request.getParameter("name")).thenReturn("Updated Engineer");
        when(request.getParameter("phone")).thenReturn("+1 555 123 4567");
        when(request.getContextPath()).thenReturn("/helpdesk");
        when(service.getUserById(17L)).thenReturn(user);
        when(service.updateUser(any(User.class))).thenReturn(true);

        servlet.callDoPost(request, response);

        verify(service).getUserById(17L);
        verify(service).updateUser(user);
        org.junit.jupiter.api.Assertions.assertEquals("Updated Engineer", user.getName());
        org.junit.jupiter.api.Assertions.assertEquals("+1 555 123 4567", user.getPhone());
        org.junit.jupiter.api.Assertions.assertEquals("ENGINEER", user.getRole());
        org.junit.jupiter.api.Assertions.assertEquals("engineer@example.com", user.getEmail());
        verify(session).setAttribute("userName", "Updated Engineer");
        verify(response).sendRedirect("/helpdesk/engineer/profile?updated=true");
    }

    @Test
    void engineerProfileRejectsInvalidPhoneAndDoesNotSave() throws Exception {
        UserService service = mock(UserService.class);
        TestableProfileServlet servlet = new TestableProfileServlet(service);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("role")).thenReturn("ENGINEER");
        when(session.getAttribute("userId")).thenReturn(17L);
        when(session.getAttribute("csrfToken")).thenReturn("csrf");
        when(request.getParameter("csrfToken")).thenReturn("csrf");
        when(request.getParameter("name")).thenReturn("Name");
        when(request.getParameter("phone")).thenReturn("not a phone");
        when(request.getRequestDispatcher("/WEB-INF/views/engineer/profile.jsp"))
                .thenReturn(mock(RequestDispatcher.class));
        when(service.getUserById(17L)).thenReturn(engineer(17L));

        servlet.callDoPost(request, response);

        verify(service, never()).updateUser(any(User.class));
        verify(request).setAttribute("errorMessage", "Phone number must contain 7 to 20 valid characters.");
    }

    @Test
    void engineerProfileRejectsNonEngineerAccount() throws Exception {
        UserService service = mock(UserService.class);
        TestableProfileServlet servlet = new TestableProfileServlet(service);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        User customer = engineer(17L);
        customer.setRole("EMPLOYEE");
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("role")).thenReturn("ENGINEER");
        when(session.getAttribute("userId")).thenReturn(17L);
        when(service.getUserById(17L)).thenReturn(customer);

        servlet.callDoGet(request, response);

        verify(response).sendError(HttpServletResponse.SC_FORBIDDEN);
    }

    @Test
    void profileViewModelDoesNotExposePassword() {
        EngineerProfileView profile = new EngineerProfileView("Engineer", "engineer@example.com", null, "ENGINEER");
        assertInstanceOf(EngineerProfileView.class, profile);
        org.junit.jupiter.api.Assertions.assertFalse(java.util.Arrays.stream(profile.getClass().getMethods())
                .anyMatch(method -> method.getName().toLowerCase().contains("password")));
    }

    private User engineer(Long id) {
        User user = new User();
        user.setId(id);
        user.setName("Engineer");
        user.setEmail("engineer@example.com");
        user.setPhone("5551234567");
        user.setRole("ENGINEER");
        user.setPassword("secret-hash-not-for-view");
        return user;
    }

    private static class TestableNotificationServlet extends NotificationServlet {
        TestableNotificationServlet(NotificationService service) {
            super(service);
        }

        void callDoGet(HttpServletRequest request, HttpServletResponse response) throws Exception {
            super.doGet(request, response);
        }

        void callDoPost(HttpServletRequest request, HttpServletResponse response) throws Exception {
            super.doPost(request, response);
        }
    }

    private static class TestableProfileServlet extends EngineerProfileServlet {
        TestableProfileServlet(UserService service) {
            super(service);
        }

        void callDoGet(HttpServletRequest request, HttpServletResponse response) throws Exception {
            super.doGet(request, response);
        }

        void callDoPost(HttpServletRequest request, HttpServletResponse response) throws Exception {
            super.doPost(request, response);
        }
    }
}
