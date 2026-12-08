package com.technova.helpdesk.customer;

import com.technova.helpdesk.model.Customer;
import com.technova.helpdesk.model.Notification;
import com.technova.helpdesk.model.Ticket;
import com.technova.helpdesk.service.NotificationService;
import com.technova.helpdesk.service.TicketService;
import com.technova.helpdesk.service.UserService;
import com.technova.helpdesk.servlet.CustomerDashboardServlet;
import com.technova.helpdesk.servlet.CustomerProfileServlet;
import com.technova.helpdesk.servlet.NotificationServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerModuleTest {

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @Mock
    private HttpSession session;

    @Mock
    private RequestDispatcher dispatcher;

    @Test
    void customerDashboardCalculatesStatsAndUnreadCount() throws Exception {
        TicketService ticketService = org.mockito.Mockito.mock(TicketService.class);
        NotificationService notificationService = org.mockito.Mockito.mock(NotificationService.class);
        TestableCustomerDashboardServlet servlet = new TestableCustomerDashboardServlet(ticketService, notificationService);

        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("userId")).thenReturn(42L);
        when(session.getAttribute("userName")).thenReturn("Alice Customer");
        when(ticketService.getCustomerTickets(42L)).thenReturn(new ArrayList<>(List.of(
                createTicket(1L, "OPEN"),
                createTicket(2L, "NEW"),
                createTicket(3L, "IN_PROGRESS"),
                createTicket(4L, "RESOLVED")
        )));
        when(notificationService.getUnreadNotifications(42L)).thenReturn(List.of(
                new Notification(42L, "Ticket update", "INFO")
        ));
        when(request.getRequestDispatcher("/WEB-INF/views/customer/dashboard.jsp")).thenReturn(dispatcher);

        servlet.callDoGet(request, response);

        verify(request).setAttribute("totalTickets", 4);
        verify(request).setAttribute("newTickets", 2);
        verify(request).setAttribute("inProgressTickets", 1);
        verify(request).setAttribute("resolvedTickets", 1);
        verify(request).setAttribute("unreadNotificationCount", 1);
    }

    @Test
    void customerProfileUpdateRejectsInvalidName() throws Exception {
        UserService userService = org.mockito.Mockito.mock(UserService.class);
        TestableCustomerProfileServlet servlet = new TestableCustomerProfileServlet(userService);

        Customer customer = new Customer(7L, "Alice Customer", "alice@example.com", "hashed", "9876543210", 1, LocalDateTime.now());
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("userId")).thenReturn(7L);
        when(userService.getUserById(7L)).thenReturn(customer);
        when(request.getParameter("name")).thenReturn(" ");
        when(request.getParameter("phone")).thenReturn("1234567890");
        when(request.getRequestDispatcher("/WEB-INF/views/customer/profile.jsp")).thenReturn(dispatcher);

        servlet.callDoPost(request, response);

        verify(request).setAttribute(eq("errorMessage"), org.mockito.ArgumentMatchers.contains("Name is required."));
        verify(userService, never()).updateUser(any());
    }

    @Test
    void customerProfileUpdatePreservesRoleAndSavesOwnedFields() throws Exception {
        UserService userService = org.mockito.Mockito.mock(UserService.class);
        TestableCustomerProfileServlet servlet = new TestableCustomerProfileServlet(userService);

        Customer customer = new Customer(9L, "Alice Customer", "alice@example.com", "hashed", "1111111111", 1, LocalDateTime.now());
        when(request.getSession(false)).thenReturn(session);
        when(request.getContextPath()).thenReturn("/HelpDeskManagementSystem");
        when(session.getAttribute("userId")).thenReturn(9L);
        when(userService.getUserById(9L)).thenReturn(customer);
        when(request.getParameter("name")).thenReturn("Alice Updated");
        when(request.getParameter("phone")).thenReturn("2223334444");
        when(userService.updateUser(any())).thenReturn(true);

        servlet.callDoPost(request, response);

        verify(userService).updateUser(org.mockito.ArgumentMatchers.argThat(user ->
                "Alice Updated".equals(user.getName())
                        && "2223334444".equals(user.getPhone())
                        && "EMPLOYEE".equalsIgnoreCase(user.getRole())
        ));
        verify(response).sendRedirect("/HelpDeskManagementSystem/employee/profile?updated=true");
    }

    @Test
    void notificationServletLoadsNotificationsForCurrentCustomer() throws Exception {
        NotificationService notificationService = org.mockito.Mockito.mock(NotificationService.class);
        TestableNotificationServlet servlet = new TestableNotificationServlet(notificationService);

        Notification mine = new Notification(12L, "Your ticket has been received", "TICKET");
        mine.setId(12L);
        when(request.getServletPath()).thenReturn("/employee/notifications");
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("role")).thenReturn("EMPLOYEE");
        when(session.getAttribute("userId")).thenReturn(12L);
        when(notificationService.getUserNotifications(12L)).thenReturn(List.of(mine));
        when(notificationService.getUnreadNotifications(12L)).thenReturn(List.of(mine));
        when(request.getRequestDispatcher("/WEB-INF/views/customer/notifications.jsp")).thenReturn(dispatcher);

        servlet.callDoGet(request, response);

        verify(request).setAttribute(eq("notifications"), eq(List.of(mine)));
        verify(request).setAttribute("unreadCount", 1);
    }

    @Test
    void notificationServletRejectsMarkAsReadForOtherUsersNotification() throws Exception {
        NotificationService notificationService = org.mockito.Mockito.mock(NotificationService.class);
        TestableNotificationServlet servlet = new TestableNotificationServlet(notificationService);

        Notification myNotification = new Notification(1L, "Ticket update", "INFO");
        myNotification.setId(77L);
        when(request.getServletPath()).thenReturn("/employee/notifications");
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("role")).thenReturn("EMPLOYEE");
        when(session.getAttribute("userId")).thenReturn(1L);
        when(request.getParameter("action")).thenReturn("mark-read");
        when(request.getParameter("notificationId")).thenReturn("88");
        when(notificationService.markNotificationAsRead(88L, 1L)).thenReturn(false);

        servlet.callDoPost(request, response);

        verify(response).sendError(HttpServletResponse.SC_FORBIDDEN, "You cannot access another user's notification.");
        verify(notificationService, never()).markNotificationAsRead(anyLong());
        verify(notificationService).markNotificationAsRead(88L, 1L);
    }

    @Test
    void notificationServletMarksOwnedNotificationAsRead() throws Exception {
        NotificationService notificationService = org.mockito.Mockito.mock(NotificationService.class);
        TestableNotificationServlet servlet = new TestableNotificationServlet(notificationService);

        Notification myNotification = new Notification(3L, "Ticket update", "INFO");
        myNotification.setId(45L);
        when(request.getServletPath()).thenReturn("/employee/notifications");
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("role")).thenReturn("EMPLOYEE");
        when(request.getContextPath()).thenReturn("/HelpDeskManagementSystem");
        when(session.getAttribute("userId")).thenReturn(3L);
        when(request.getParameter("action")).thenReturn("mark-read");
        when(request.getParameter("notificationId")).thenReturn("45");
        when(notificationService.markNotificationAsRead(45L, 3L)).thenReturn(true);

        servlet.callDoPost(request, response);

        verify(notificationService).markNotificationAsRead(45L, 3L);
        verify(response).sendRedirect("/HelpDeskManagementSystem/employee/notifications");
    }

    private Ticket createTicket(Long id, String status) {
        Ticket ticket = new Ticket();
        ticket.setId(id);
        ticket.setCustomerId(42L);
        ticket.setSubject("Ticket " + id);
        ticket.setDescription("Issue description");
        ticket.setCategory("SOFTWARE");
        ticket.setPriority("MEDIUM");
        ticket.setStatus(status);
        ticket.setCreatedAt(LocalDateTime.now());
        ticket.setUpdatedAt(LocalDateTime.now());
        return ticket;
    }

    private static class TestableCustomerDashboardServlet extends CustomerDashboardServlet {
        TestableCustomerDashboardServlet(com.technova.helpdesk.service.TicketService ticketService,
                                        com.technova.helpdesk.service.NotificationService notificationService) {
            super(ticketService, notificationService);
        }

        void callDoGet(HttpServletRequest request, HttpServletResponse response) throws Exception {
            super.doGet(request, response);
        }
    }

    private static class TestableCustomerProfileServlet extends CustomerProfileServlet {
        TestableCustomerProfileServlet(UserService userService) {
            super(userService);
        }

        void callDoPost(HttpServletRequest request, HttpServletResponse response) throws Exception {
            super.doPost(request, response);
        }
    }

    private static class TestableNotificationServlet extends NotificationServlet {
        TestableNotificationServlet(NotificationService notificationService) {
            super(notificationService);
        }

        void callDoGet(HttpServletRequest request, HttpServletResponse response) throws Exception {
            super.doGet(request, response);
        }

        void callDoPost(HttpServletRequest request, HttpServletResponse response) throws Exception {
            super.doPost(request, response);
        }
    }
}
