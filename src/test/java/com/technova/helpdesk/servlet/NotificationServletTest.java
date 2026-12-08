package com.technova.helpdesk.servlet;

import com.technova.helpdesk.exception.DAOException;
import com.technova.helpdesk.service.NotificationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class NotificationServletTest {

    @Test
    void notificationDatabaseFailureIsNotReportedAsAnEmptyInbox() throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        NotificationService notificationService = mock(NotificationService.class);
        when(request.getSession(false)).thenReturn(session);
        when(request.getServletPath()).thenReturn("/employee/notifications");
        when(session.getAttribute("userId")).thenReturn(7L);
        when(session.getAttribute("role")).thenReturn("EMPLOYEE");
        when(notificationService.getUserNotifications(7L))
                .thenThrow(new DAOException("Unable to load notifications."));

        new NotificationServlet(notificationService).doGet(request, response);

        verify(response).sendError(
                HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                "Notifications are temporarily unavailable. Please try again later.");
        verify(notificationService, never()).getUnreadNotifications(7L);
        verify(request, never()).getRequestDispatcher("/WEB-INF/views/employee/notifications.jsp");
    }
}
