package com.technova.helpdesk.engineer;

import com.technova.helpdesk.dao.TicketDAO;
import com.technova.helpdesk.dao.UserDAO;
import com.technova.helpdesk.exception.ServiceException;
import com.technova.helpdesk.model.Ticket;
import com.technova.helpdesk.service.TicketServiceImpl;
import com.technova.helpdesk.servlet.EngineerTicketStatusServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EngineerStatusManagementTest {
    @Test
    void assignedEngineerCanUseExistingWorkflowTransition() {
        TicketDAO ticketDAO = mock(TicketDAO.class);
        Ticket ticket = ticket(20L, 7L, "IN_PROGRESS");
        when(ticketDAO.findById(20L)).thenReturn(ticket);
        when(ticketDAO.updateStatusForEngineer(20L, 7L, "IN_PROGRESS", "RESOLVED")).thenReturn(true);
        TicketServiceImpl service = new TicketServiceImpl(ticketDAO, mock(UserDAO.class));

        org.junit.jupiter.api.Assertions.assertTrue(service.updateAssignedTicketStatus(7L, 20L, "resolved"));

        verify(ticketDAO).updateStatusForEngineer(20L, 7L, "IN_PROGRESS", "RESOLVED");
    }

    @Test
    void engineerCannotChangeStatusOfAnotherEngineersTicket() {
        TicketDAO ticketDAO = mock(TicketDAO.class);
        when(ticketDAO.findById(20L)).thenReturn(ticket(20L, 8L, "IN_PROGRESS"));
        TicketServiceImpl service = new TicketServiceImpl(ticketDAO, mock(UserDAO.class));

        assertThrows(ServiceException.class, () -> service.updateAssignedTicketStatus(7L, 20L, "RESOLVED"));

        verify(ticketDAO, never()).updateStatusForEngineer(20L, 7L, "IN_PROGRESS", "RESOLVED");
    }

    @Test
    void engineerCannotAssignOrReassignOrUseInvalidTransition() {
        TicketDAO ticketDAO = mock(TicketDAO.class);
        when(ticketDAO.findById(20L)).thenReturn(ticket(20L, 7L, "OPEN"));
        TicketServiceImpl service = new TicketServiceImpl(ticketDAO, mock(UserDAO.class));

        assertThrows(ServiceException.class, () -> service.updateAssignedTicketStatus(7L, 20L, "ASSIGNED"));
        assertThrows(ServiceException.class, () -> service.updateAssignedTicketStatus(7L, 20L, "RESOLVED"));

        verify(ticketDAO, never()).updateStatusForEngineer(20L, 7L, "OPEN", "ASSIGNED");
        verify(ticketDAO, never()).updateStatusForEngineer(20L, 7L, "OPEN", "RESOLVED");
    }

    @Test
    void statusServletRequiresEngineerCsrfAndDoesNotUseSubmittedEngineerId() throws Exception {
        TicketServiceImpl service = mock(TicketServiceImpl.class);
        TestableStatusServlet servlet = new TestableStatusServlet(service);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("role")).thenReturn("ENGINEER");
        when(session.getAttribute("userId")).thenReturn(7L);
        when(session.getAttribute("csrfToken")).thenReturn("expected");
        when(request.getParameter("csrfToken")).thenReturn("expected");
        when(request.getParameter("ticketId")).thenReturn("20");
        when(request.getParameter("status")).thenReturn("IN_PROGRESS");
        when(request.getContextPath()).thenReturn("/HelpDeskManagementSystem");
        when(service.updateAssignedTicketStatus(7L, 20L, "IN_PROGRESS")).thenReturn(true);

        servlet.callDoPost(request, response);

        verify(service).updateAssignedTicketStatus(7L, 20L, "IN_PROGRESS");
        verify(response).sendRedirect("/HelpDeskManagementSystem/engineer/tickets?ticketId=20&updated=true");
    }

    private Ticket ticket(Long ticketId, Long engineerId, String status) {
        Ticket ticket = new Ticket();
        ticket.setId(ticketId);
        ticket.setAssignedEngineerId(engineerId);
        ticket.setStatus(status);
        return ticket;
    }

    private static class TestableStatusServlet extends EngineerTicketStatusServlet {
        TestableStatusServlet(com.technova.helpdesk.service.TicketService service) {
            super(service);
        }

        void callDoPost(HttpServletRequest request, HttpServletResponse response) throws Exception {
            super.doPost(request, response);
        }
    }
}
