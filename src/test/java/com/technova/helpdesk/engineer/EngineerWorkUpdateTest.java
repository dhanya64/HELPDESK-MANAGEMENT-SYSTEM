package com.technova.helpdesk.engineer;

import com.technova.helpdesk.dao.ConnectionFactory;
import com.technova.helpdesk.dao.EngineerWorkUpdateDAO;
import com.technova.helpdesk.dao.EngineerWorkUpdateDAOImpl;
import com.technova.helpdesk.exception.ServiceException;
import com.technova.helpdesk.model.EngineerWorkUpdateResult;
import com.technova.helpdesk.service.EngineerWorkUpdateService;
import com.technova.helpdesk.service.EngineerWorkUpdateServiceImpl;
import com.technova.helpdesk.servlet.EngineerCommentServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EngineerWorkUpdateTest {
    @Test
    void workUpdateInsertsCommentAndCustomerNotificationInOneTransaction() throws Exception {
        Connection connection = mock(Connection.class);
        PreparedStatement findAssigned = mock(PreparedStatement.class);
        PreparedStatement insertComment = mock(PreparedStatement.class);
        PreparedStatement insertNotification = mock(PreparedStatement.class);
        PreparedStatement findCustomerLanguage = mock(PreparedStatement.class);
        ResultSet assignment = mock(ResultSet.class);
        ResultSet language = mock(ResultSet.class);
        when(connection.prepareStatement(anyString())).thenAnswer(invocation -> {
            String sql = invocation.getArgument(0);
            if (sql.startsWith("SELECT customer_id")) return findAssigned;
            if (sql.startsWith("SELECT preferred_language")) return findCustomerLanguage;
            if (sql.startsWith("INSERT INTO ticket_comments")) return insertComment;
            if (sql.startsWith("INSERT INTO notifications")) return insertNotification;
            throw new IllegalArgumentException("Unexpected SQL: " + sql);
        });
        when(findAssigned.executeQuery()).thenReturn(assignment);
        when(assignment.next()).thenReturn(true);
        when(assignment.getLong("customer_id")).thenReturn(15L);
        when(findCustomerLanguage.executeQuery()).thenReturn(language);
        when(language.next()).thenReturn(true);
        when(language.getString("preferred_language")).thenReturn("ta");
        when(insertComment.executeUpdate()).thenReturn(1);
        when(insertNotification.executeUpdate()).thenReturn(1);
        ConnectionFactory connectionFactory = () -> connection;
        EngineerWorkUpdateDAOImpl dao = new EngineerWorkUpdateDAOImpl(connectionFactory);

        assertEquals(EngineerWorkUpdateResult.SAVED, dao.saveCommentAndNotifyCustomer(
                7L, new com.technova.helpdesk.model.TicketComment(42L, 7L, "Investigating issue")));

        verify(findAssigned).setLong(1, 42L);
        verify(findAssigned).setLong(2, 7L);
        verify(insertComment).setLong(2, 7L);
        verify(insertNotification).setLong(1, 15L);
        verify(insertNotification).setString(2, "ஆதரவு பொறியாளர் டிக்கெட் #42 குறித்து புதுப்பிப்பைச் சேர்த்துள்ளார்.");
        verify(connection).commit();
    }

    @Test
    void workUpdateRefusesTicketNotAssignedToEngineer() throws Exception {
        Connection connection = mock(Connection.class);
        PreparedStatement findAssigned = mock(PreparedStatement.class);
        ResultSet assignment = mock(ResultSet.class);
        when(connection.prepareStatement(anyString())).thenReturn(findAssigned);
        when(findAssigned.executeQuery()).thenReturn(assignment);
        when(assignment.next()).thenReturn(false);
        EngineerWorkUpdateDAOImpl dao = new EngineerWorkUpdateDAOImpl(() -> connection);

        assertEquals(EngineerWorkUpdateResult.NOT_ASSIGNED, dao.saveCommentAndNotifyCustomer(
                7L, new com.technova.helpdesk.model.TicketComment(42L, 7L, "update")));

        verify(connection).rollback();
        verify(connection, never()).commit();
        verify(connection, never()).prepareStatement(org.mockito.ArgumentMatchers.startsWith("INSERT INTO"));
    }

    @Test
    void workUpdateServiceValidatesCommentContentAndLength() {
        EngineerWorkUpdateDAO dao = mock(EngineerWorkUpdateDAO.class);
        EngineerWorkUpdateService service = new EngineerWorkUpdateServiceImpl(dao);

        assertThrows(ServiceException.class, () -> service.addComment(7L, 42L, " "));
        assertThrows(ServiceException.class, () -> service.addComment(7L, 42L, "x".repeat(5001)));

        verify(dao, never()).saveCommentAndNotifyCustomer(org.mockito.ArgumentMatchers.anyLong(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    void commentServletRequiresEngineerSessionAndCsrf() throws Exception {
        EngineerWorkUpdateService workService = mock(EngineerWorkUpdateService.class);
        TestableCommentServlet servlet = new TestableCommentServlet(workService);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("role")).thenReturn("ENGINEER");
        when(session.getAttribute("userId")).thenReturn(7L);
        when(session.getAttribute("csrfToken")).thenReturn("valid");
        when(request.getParameter("csrfToken")).thenReturn("invalid");

        servlet.callDoPost(request, response);

        verify(response).sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token.");
        verify(workService, never()).addComment(org.mockito.ArgumentMatchers.anyLong(),
                org.mockito.ArgumentMatchers.anyLong(), org.mockito.ArgumentMatchers.anyString());
    }

    private static class TestableCommentServlet extends EngineerCommentServlet {
        TestableCommentServlet(EngineerWorkUpdateService service) {
            super(service);
        }

        void callDoPost(HttpServletRequest request, HttpServletResponse response) throws Exception {
            super.doPost(request, response);
        }
    }
}
