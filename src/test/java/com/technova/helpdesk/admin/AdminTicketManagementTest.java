package com.technova.helpdesk.admin;

import com.technova.helpdesk.dao.AdminTicketDAO;
import com.technova.helpdesk.exception.ServiceException;
import com.technova.helpdesk.model.AdminTicketFilter;
import com.technova.helpdesk.service.AdminTicketServiceImpl;
import com.technova.helpdesk.service.AdminUserService;
import com.technova.helpdesk.servlet.TicketManagementServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdminTicketManagementTest {
    @Test
    void ticketServiceNormalizesAndPassesCombinedFilters() {
        AdminTicketDAO dao = mock(AdminTicketDAO.class);
        when(dao.findTickets(any())).thenReturn(List.of());
        AdminTicketServiceImpl service = new AdminTicketServiceImpl(dao);
        AdminTicketFilter requestFilter = new AdminTicketFilter(
                "printer", "in_progress", "critical", "hardware", 4L, 9L, true);

        service.searchTickets(requestFilter);

        org.mockito.ArgumentCaptor<AdminTicketFilter> captor =
                org.mockito.ArgumentCaptor.forClass(AdminTicketFilter.class);
        verify(dao).findTickets(captor.capture());
        org.junit.jupiter.api.Assertions.assertEquals(
                new AdminTicketFilter("printer", "IN_PROGRESS", "CRITICAL", "HARDWARE", 4L, 9L, true),
                captor.getValue());
    }

    @Test
    void ticketServiceRejectsUnsupportedStatusBeforeQuery() {
        AdminTicketDAO dao = mock(AdminTicketDAO.class);
        AdminTicketServiceImpl service = new AdminTicketServiceImpl(dao);

        assertThrows(ServiceException.class, () -> service.searchTickets(
                new AdminTicketFilter(null, "NOT_A_STATUS", null, null, null, null, false)));

        verify(dao, never()).findTickets(any());
    }

    @Test
    void ticketManagementServletRequiresAdminRole() throws Exception {
        TestableTicketManagementServlet servlet = new TestableTicketManagementServlet(
                new AdminTicketServiceImpl(mock(AdminTicketDAO.class)), mock(AdminUserService.class));
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("role")).thenReturn("ENGINEER");

        servlet.callDoGet(request, response);

        verify(response).sendError(HttpServletResponse.SC_FORBIDDEN);
    }

    private static class TestableTicketManagementServlet extends TicketManagementServlet {
        TestableTicketManagementServlet(com.technova.helpdesk.service.AdminTicketService ticketService,
                                        AdminUserService userService) {
            super(ticketService, userService);
        }

        void callDoGet(HttpServletRequest request, HttpServletResponse response) throws Exception {
            super.doGet(request, response);
        }
    }
}
