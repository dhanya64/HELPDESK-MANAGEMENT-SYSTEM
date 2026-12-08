package com.technova.helpdesk.engineer;

import com.technova.helpdesk.dao.EngineerTicketDAO;
import com.technova.helpdesk.exception.ServiceException;
import com.technova.helpdesk.model.EngineerTicketDetails;
import com.technova.helpdesk.model.EngineerTicketFilter;
import com.technova.helpdesk.model.Ticket;
import com.technova.helpdesk.service.EngineerTicketService;
import com.technova.helpdesk.service.EngineerTicketServiceImpl;
import com.technova.helpdesk.service.TicketEstimationService;
import com.technova.helpdesk.service.TicketService;
import com.technova.helpdesk.servlet.EngineerTicketsServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EngineerTicketAccessTest {
    @Test
    void filtersAreNormalizedAndScopedToSessionEngineerId() {
        EngineerTicketDAO dao = mock(EngineerTicketDAO.class);
        when(dao.findAssignedTickets(71L,
                new EngineerTicketFilter("vpn", "IN_PROGRESS", "HIGH", "NETWORK"))).thenReturn(List.of());
        EngineerTicketServiceImpl service = new EngineerTicketServiceImpl(dao);

        service.getAssignedTickets(71L, new EngineerTicketFilter("vpn", "in_progress", "high", "network"));

        verify(dao).findAssignedTickets(71L,
                new EngineerTicketFilter("vpn", "IN_PROGRESS", "HIGH", "NETWORK"));
    }

    @Test
    void rejectsUnsupportedFiltersBeforeDataAccess() {
        EngineerTicketDAO dao = mock(EngineerTicketDAO.class);
        EngineerTicketServiceImpl service = new EngineerTicketServiceImpl(dao);

        assertThrows(ServiceException.class, () -> service.getAssignedTickets(71L,
                new EngineerTicketFilter(null, "ALL_TICKETS", null, null)));

        verify(dao, never()).findAssignedTickets(any(), any());
    }

    @Test
    void detailQueryReturnsNoDataWhenTicketIsNotAssignedToEngineer() {
        EngineerTicketDAO dao = mock(EngineerTicketDAO.class);
        when(dao.findAssignedTicketDetails(71L, 800L)).thenReturn(null);
        EngineerTicketServiceImpl service = new EngineerTicketServiceImpl(dao);

        EngineerTicketDetails details = service.getAssignedTicketDetails(71L, 800L);

        assertNull(details);
        verify(dao).findAssignedTicketDetails(71L, 800L);
    }

    @Test
    void ticketListServletUsesEngineerIdentityFromSession() throws Exception {
        EngineerTicketService service = mock(EngineerTicketService.class);
        TicketEstimationService estimationService = mock(TicketEstimationService.class);
        when(estimationService.getActiveCategories()).thenReturn(List.of());
        TestableEngineerTicketsServlet servlet = new TestableEngineerTicketsServlet(
                service, mock(TicketService.class), estimationService);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        RequestDispatcher dispatcher = mock(RequestDispatcher.class);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("role")).thenReturn("ENGINEER");
        when(session.getAttribute("userId")).thenReturn(71L);
        when(request.getParameter("search")).thenReturn(null);
        when(request.getParameter("status")).thenReturn(null);
        when(request.getParameter("priority")).thenReturn(null);
        when(request.getParameter("category")).thenReturn(null);
        when(service.getAssignedTickets(71L, new EngineerTicketFilter(null, null, null, null)))
                .thenReturn(List.of(new Ticket()));
        when(request.getRequestDispatcher("/WEB-INF/views/engineer/my-tickets.jsp")).thenReturn(dispatcher);

        servlet.callDoGet(request, response);

        verify(service).getAssignedTickets(71L, new EngineerTicketFilter(null, null, null, null));
        verify(dispatcher).forward(request, response);
    }

    @Test
    void ticketListServletRejectsNonEngineer() throws Exception {
        TestableEngineerTicketsServlet servlet = new TestableEngineerTicketsServlet(mock(EngineerTicketService.class));
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("role")).thenReturn("ADMIN");

        servlet.callDoGet(request, response);

        verify(response).sendError(HttpServletResponse.SC_FORBIDDEN);
    }

    private static class TestableEngineerTicketsServlet extends EngineerTicketsServlet {
        TestableEngineerTicketsServlet(EngineerTicketService service) {
            super(service);
        }

        TestableEngineerTicketsServlet(EngineerTicketService service, TicketService workflowService,
                                       TicketEstimationService estimationService) {
            super(service, workflowService, estimationService);
        }

        void callDoGet(HttpServletRequest request, HttpServletResponse response) throws Exception {
            super.doGet(request, response);
        }
    }
}
