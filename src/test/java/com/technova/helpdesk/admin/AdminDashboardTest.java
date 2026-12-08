package com.technova.helpdesk.admin;

import com.technova.helpdesk.dao.AdminDashboardDAO;
import com.technova.helpdesk.model.AdminDashboardStats;
import com.technova.helpdesk.service.AdminDashboardServiceImpl;
import com.technova.helpdesk.servlet.AdminDashboardServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdminDashboardTest {
    @Test
    void serviceReturnsDatabaseDashboardStatistics() {
        AdminDashboardDAO dao = mock(AdminDashboardDAO.class);
        AdminDashboardStats stats = new AdminDashboardStats(13, 4, 25, 5, 6, 3, 7, 4, 2);
        when(dao.getStatistics()).thenReturn(stats);
        when(dao.findRecentTickets(8)).thenReturn(List.of());
        when(dao.findEngineerWorkload()).thenReturn(List.of());

        AdminDashboardServiceImpl service = new AdminDashboardServiceImpl(dao);

        org.junit.jupiter.api.Assertions.assertEquals(stats, service.getStatistics());
        org.junit.jupiter.api.Assertions.assertTrue(service.getRecentTickets().isEmpty());
        org.junit.jupiter.api.Assertions.assertTrue(service.getEngineerWorkload().isEmpty());
        verify(dao).findRecentTickets(8);
        verify(dao).findEngineerWorkload();
    }

    @Test
    void dashboardServletRejectsNonAdminSession() throws Exception {
        TestableAdminDashboardServlet servlet = new TestableAdminDashboardServlet(
                new AdminDashboardServiceImpl(mock(AdminDashboardDAO.class)));
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("role")).thenReturn("EMPLOYEE");

        servlet.callDoGet(request, response);

        verify(response).sendError(HttpServletResponse.SC_FORBIDDEN);
        verify(request, never()).getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp");
    }

    @Test
    void dashboardServletForwardsDatabaseBackedValuesForAdmin() throws Exception {
        AdminDashboardDAO dao = mock(AdminDashboardDAO.class);
        AdminDashboardStats stats = new AdminDashboardStats(3, 2, 8, 1, 2, 3, 1, 1, 1);
        when(dao.getStatistics()).thenReturn(stats);
        when(dao.findRecentTickets(8)).thenReturn(List.of());
        when(dao.findEngineerWorkload()).thenReturn(List.of());
        TestableAdminDashboardServlet servlet = new TestableAdminDashboardServlet(
                new AdminDashboardServiceImpl(dao));

        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        RequestDispatcher dispatcher = mock(RequestDispatcher.class);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("role")).thenReturn("ADMIN");
        when(session.getAttribute("userName")).thenReturn("Administrator");
        when(request.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp")).thenReturn(dispatcher);

        servlet.callDoGet(request, response);

        verify(request).setAttribute("dashboardStats", stats);
        verify(request).setAttribute("adminName", "Administrator");
        verify(dispatcher).forward(request, response);
    }

    private static class TestableAdminDashboardServlet extends AdminDashboardServlet {
        TestableAdminDashboardServlet(AdminDashboardServiceImpl service) {
            super(service);
        }

        void callDoGet(HttpServletRequest request, HttpServletResponse response) throws Exception {
            super.doGet(request, response);
        }
    }
}
