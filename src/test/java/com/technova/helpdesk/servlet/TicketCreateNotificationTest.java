package com.technova.helpdesk.servlet;

import com.technova.helpdesk.exception.DAOException;
import com.technova.helpdesk.exception.ServiceException;
import com.technova.helpdesk.model.Ticket;
import com.technova.helpdesk.model.TicketCategory;
import com.technova.helpdesk.model.TicketEstimate;
import com.technova.helpdesk.service.NotificationService;
import com.technova.helpdesk.service.TicketEstimationService;
import com.technova.helpdesk.service.TicketService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TicketCreateNotificationTest {

    @Test
    void notificationFailureDoesNotUndoTicketCreationOrInviteDuplicateSubmission() throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        TicketService ticketService = mock(TicketService.class);
        NotificationService notificationService = mock(NotificationService.class);
        TicketEstimationService estimationService = mock(TicketEstimationService.class);
        when(request.getSession(false)).thenReturn(session);
        when(request.getContextPath()).thenReturn("/HelpDeskManagementSystem");
        when(session.getAttribute("userId")).thenReturn(7L);
        when(session.getAttribute("csrfToken")).thenReturn("csrf-token");
        when(request.getParameter("csrfToken")).thenReturn("csrf-token");
        when(request.getParameter("subject")).thenReturn("Cannot sign in");
        when(request.getParameter("description")).thenReturn("Sign-in fails.");
        when(request.getParameter("category")).thenReturn("OTHER");
        when(request.getParameter("priority")).thenReturn("MEDIUM");
        when(estimationService.estimate(org.mockito.ArgumentMatchers.eq("OTHER"),
                org.mockito.ArgumentMatchers.eq("MEDIUM"), org.mockito.ArgumentMatchers.any()))
                .thenReturn(new TicketEstimate(new BigDecimal("1"), new BigDecimal("2"),
                        LocalDateTime.now().plusHours(2), false));
        doAnswer(invocation -> {
            ((Ticket) invocation.getArgument(0)).setId(123L);
            return true;
        }).when(ticketService).createTicket(org.mockito.ArgumentMatchers.any());
        when(notificationService.createNotification(org.mockito.ArgumentMatchers.any()))
                .thenThrow(new DAOException("Unable to save notification."));

        new TicketCreateServlet(ticketService, notificationService, estimationService).doPost(request, response);

        verify(ticketService).createTicket(org.mockito.ArgumentMatchers.argThat(ticket ->
                "OTHER".equals(ticket.getCategory())));
        verify(response).sendRedirect(
                "/HelpDeskManagementSystem/employee/my-tickets?ticketCreated=true&ticketId=123&notificationWarning=true");
    }

    @Test
    void categoryValidationErrorPreservesSelectionWhenRenderingFormAgain() throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        jakarta.servlet.RequestDispatcher dispatcher = mock(jakarta.servlet.RequestDispatcher.class);
        TicketService ticketService = mock(TicketService.class);
        NotificationService notificationService = mock(NotificationService.class);
        TicketEstimationService estimationService = mock(TicketEstimationService.class);
        TicketCategory category = new TicketCategory("AC_PROBLEM",
                new BigDecimal("4"), new BigDecimal("8"), false, true);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("userId")).thenReturn(7L);
        when(session.getAttribute("csrfToken")).thenReturn("csrf-token");
        when(request.getParameter("csrfToken")).thenReturn("csrf-token");
        when(request.getParameter("category")).thenReturn("AC_PROBLEM");
        when(request.getParameter("priority")).thenReturn("MEDIUM");
        when(request.getParameter("subject")).thenReturn("AC is not working");
        when(request.getParameter("description")).thenReturn("The office AC has stopped.");
        when(request.getParameter("location")).thenReturn("Cabin 204");
        when(estimationService.estimate(org.mockito.ArgumentMatchers.eq("AC_PROBLEM"),
                org.mockito.ArgumentMatchers.eq("MEDIUM"), org.mockito.ArgumentMatchers.any()))
                .thenThrow(new ServiceException("Choose an active ticket category."));
        when(estimationService.getActiveCategories()).thenReturn(List.of(category));
        when(request.getRequestDispatcher("/WEB-INF/views/customer/create-ticket.jsp")).thenReturn(dispatcher);

        new TicketCreateServlet(ticketService, notificationService, estimationService).doPost(request, response);

        verify(ticketService, org.mockito.Mockito.never()).createTicket(org.mockito.ArgumentMatchers.any());
        verify(request).setAttribute("enteredCategory", "AC_PROBLEM");
        verify(request).setAttribute("ticketCategories", List.of(category));
        verify(dispatcher).forward(request, response);
    }
}
