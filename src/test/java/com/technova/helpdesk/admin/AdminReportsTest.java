package com.technova.helpdesk.admin;

import com.technova.helpdesk.dao.AdminReportDAO;
import com.technova.helpdesk.model.AdminReportsData;
import com.technova.helpdesk.model.CustomerReportRow;
import com.technova.helpdesk.model.EngineerReportRow;
import com.technova.helpdesk.model.FeedbackReport;
import com.technova.helpdesk.model.ReportCount;
import com.technova.helpdesk.service.AdminReportServiceImpl;
import com.technova.helpdesk.servlet.ReportsServlet;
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

class AdminReportsTest {
    @Test
    void reportsServiceReturnsAggregateValuesFromDao() {
        AdminReportDAO dao = mock(AdminReportDAO.class);
        AdminReportsData expected = new AdminReportsData(
                List.of(new ReportCount("RESOLVED", 4)),
                List.of(new ReportCount("CRITICAL", 2)),
                List.of(new ReportCount("NETWORK", 3)),
                List.of(new EngineerReportRow(8L, "Engineer", 3)),
                List.of(new CustomerReportRow(9L, "Customer", 2)),
                45.5,
                new FeedbackReport(5, 4.2),
                List.of(new ReportCount("5", 3)));
        when(dao.getReports()).thenReturn(expected);

        assertEquals(expected, new AdminReportServiceImpl(dao).getReports());
        verify(dao).getReports();
    }

    @Test
    void reportsServletRequiresAdminAndDoesNotQueryForUnauthorizedUsers() throws Exception {
        AdminReportDAO dao = mock(AdminReportDAO.class);
        TestableReportsServlet servlet = new TestableReportsServlet(new AdminReportServiceImpl(dao));
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("role")).thenReturn("ENGINEER");

        servlet.callDoGet(request, response);

        verify(response).sendError(HttpServletResponse.SC_FORBIDDEN);
        verify(dao, never()).getReports();
    }

    @Test
    void reportsServletForwardsDatabaseReportData() throws Exception {
        AdminReportDAO dao = mock(AdminReportDAO.class);
        AdminReportsData data = new AdminReportsData(List.of(), List.of(), List.of(),
                List.of(), List.of(), null, new FeedbackReport(0, null), List.of());
        when(dao.getReports()).thenReturn(data);
        TestableReportsServlet servlet = new TestableReportsServlet(new AdminReportServiceImpl(dao));
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        RequestDispatcher dispatcher = mock(RequestDispatcher.class);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("role")).thenReturn("ADMIN");
        when(request.getRequestDispatcher("/WEB-INF/views/admin/reports.jsp")).thenReturn(dispatcher);

        servlet.callDoGet(request, response);

        verify(request).setAttribute("reports", data);
        verify(dispatcher).forward(request, response);
    }

    private static class TestableReportsServlet extends ReportsServlet {
        TestableReportsServlet(AdminReportServiceImpl service) {
            super(service);
        }

        void callDoGet(HttpServletRequest request, HttpServletResponse response) throws Exception {
            super.doGet(request, response);
        }
    }
}
