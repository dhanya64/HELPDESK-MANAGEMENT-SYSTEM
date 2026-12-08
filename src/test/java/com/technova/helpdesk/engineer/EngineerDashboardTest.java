package com.technova.helpdesk.engineer;

import com.technova.helpdesk.dao.EngineerDashboardDAO;
import com.technova.helpdesk.model.EngineerDashboardStats;
import com.technova.helpdesk.service.EngineerDashboardService;
import com.technova.helpdesk.service.EngineerDashboardServiceImpl;
import com.technova.helpdesk.servlet.EngineerDashboardServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EngineerDashboardTest {
    @Test
    void dashboardServiceQueriesOnlyTheSpecifiedEngineer() {
        EngineerDashboardDAO dao = mock(EngineerDashboardDAO.class);
        EngineerDashboardStats expected = new EngineerDashboardStats(7, 2, 3, 2);
        when(dao.getStatistics(52L)).thenReturn(expected);
        when(dao.findRecentAssignedTickets(52L, 6)).thenReturn(List.of());
        EngineerDashboardServiceImpl service = new EngineerDashboardServiceImpl(dao);

        assertEquals(expected, service.getStatistics(52L));
        service.getRecentAssignedTickets(52L);

        verify(dao).getStatistics(52L);
        verify(dao).findRecentAssignedTickets(52L, 6);
    }

    @Test
    void dashboardServiceRejectsMissingEngineerId() {
        EngineerDashboardServiceImpl service = new EngineerDashboardServiceImpl(mock(EngineerDashboardDAO.class));

        org.junit.jupiter.api.Assertions.assertThrows(RuntimeException.class, () -> service.getStatistics(null));
    }

    @Test
    void dashboardServletRejectsNonEngineerSession() throws Exception {
        TestableEngineerDashboardServlet servlet = new TestableEngineerDashboardServlet(
                new EngineerDashboardServiceImpl(mock(EngineerDashboardDAO.class)));
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("role")).thenReturn("EMPLOYEE");

        servlet.callDoGet(request, response);

        verify(response).sendError(HttpServletResponse.SC_FORBIDDEN);
    }

    @Test
    void dashboardServletUsesLoggedInIdAndName() throws Exception {
        EngineerDashboardDAO dao = mock(EngineerDashboardDAO.class);
        EngineerDashboardStats stats = new EngineerDashboardStats(4, 1, 2, 1);
        when(dao.getStatistics(52L)).thenReturn(stats);
        when(dao.findRecentAssignedTickets(52L, 6)).thenReturn(List.of());
        TestableEngineerDashboardServlet servlet = new TestableEngineerDashboardServlet(
                new EngineerDashboardServiceImpl(dao));
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        RequestDispatcher dispatcher = mock(RequestDispatcher.class);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("role")).thenReturn("ENGINEER");
        when(session.getAttribute("userId")).thenReturn(52L);
        when(session.getAttribute("userName")).thenReturn("Engineer Name");
        when(request.getRequestDispatcher("/WEB-INF/views/engineer/dashboard.jsp")).thenReturn(dispatcher);

        servlet.callDoGet(request, response);

        verify(request).setAttribute("engineerName", "Engineer Name");
        verify(request).setAttribute("dashboardStats", stats);
        verify(dao).getStatistics(52L);
        verify(dispatcher).forward(request, response);
    }

    private static class TestableEngineerDashboardServlet extends EngineerDashboardServlet {
        TestableEngineerDashboardServlet(EngineerDashboardService service) {
            super(service);
        }

        void callDoGet(HttpServletRequest request, HttpServletResponse response) throws Exception {
            super.doGet(request, response);
        }
    }
}
