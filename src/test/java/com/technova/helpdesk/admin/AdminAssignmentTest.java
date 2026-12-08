package com.technova.helpdesk.admin;

import com.technova.helpdesk.dao.AdminAssignmentDAOImpl;
import com.technova.helpdesk.dao.AdminAssignmentDAO;
import com.technova.helpdesk.dao.ConnectionFactory;
import com.technova.helpdesk.exception.ServiceException;
import com.technova.helpdesk.model.TicketAssignmentResult;
import com.technova.helpdesk.service.TicketAssignmentServiceImpl;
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

class AdminAssignmentTest {
    @Test
    void assignmentTransactionUpdatesTicketAndCreatesBothNotifications() throws Exception {
        Connection connection = mock(Connection.class);
        PreparedStatement findTicket = mock(PreparedStatement.class);
        PreparedStatement findEngineer = mock(PreparedStatement.class);
        PreparedStatement updateTicket = mock(PreparedStatement.class);
        PreparedStatement insertNotification = mock(PreparedStatement.class);
        PreparedStatement findCustomerLanguage = mock(PreparedStatement.class);
        ResultSet ticketResult = mock(ResultSet.class);
        ResultSet engineerResult = mock(ResultSet.class);
        ResultSet languageResult = mock(ResultSet.class);
        when(connection.prepareStatement(anyString())).thenAnswer(invocation -> {
            String sql = invocation.getArgument(0);
            if (sql.startsWith("SELECT customer_id")) return findTicket;
            if (sql.startsWith("SELECT role")) return findEngineer;
            if (sql.startsWith("SELECT preferred_language")) return findCustomerLanguage;
            if (sql.startsWith("UPDATE tickets")) return updateTicket;
            if (sql.startsWith("INSERT INTO notifications")) return insertNotification;
            throw new IllegalArgumentException("Unexpected SQL: " + sql);
        });
        when(findTicket.executeQuery()).thenReturn(ticketResult);
        when(ticketResult.next()).thenReturn(true);
        when(ticketResult.getLong("customer_id")).thenReturn(15L);
        when(ticketResult.getString("subject")).thenReturn("Email issue");
        when(findEngineer.executeQuery()).thenReturn(engineerResult);
        when(engineerResult.next()).thenReturn(true);
        when(engineerResult.getString("role")).thenReturn("ENGINEER");
        when(engineerResult.getString("preferred_language")).thenReturn("en");
        when(engineerResult.getBoolean("is_active")).thenReturn(true);
        when(findCustomerLanguage.executeQuery()).thenReturn(languageResult);
        when(languageResult.next()).thenReturn(true);
        when(languageResult.getString("preferred_language")).thenReturn("en");
        when(updateTicket.executeUpdate()).thenReturn(1);
        when(insertNotification.executeUpdate()).thenReturn(1);
        ConnectionFactory connectionFactory = () -> connection;
        AdminAssignmentDAOImpl dao = new AdminAssignmentDAOImpl(connectionFactory);

        assertEquals(TicketAssignmentResult.ASSIGNED, dao.assignTicketAndCreateNotifications(42L, 7L));

        verify(connection).setAutoCommit(false);
        verify(updateTicket).setLong(1, 7L);
        verify(updateTicket).setLong(2, 42L);
        verify(insertNotification).setLong(1, 7L);
        verify(insertNotification).setString(2, "Ticket #42 has been assigned to you: Email issue");
        verify(insertNotification).setLong(1, 15L);
        verify(insertNotification).setString(2, "Your ticket #42 has been assigned to a support engineer.");
        verify(insertNotification, org.mockito.Mockito.times(2)).executeUpdate();
        verify(connection).commit();
    }

    @Test
    void invalidEngineerRollsBackBeforeTicketOrNotificationWrites() throws Exception {
        Connection connection = mock(Connection.class);
        PreparedStatement findTicket = mock(PreparedStatement.class);
        PreparedStatement findEngineer = mock(PreparedStatement.class);
        ResultSet ticketResult = mock(ResultSet.class);
        ResultSet engineerResult = mock(ResultSet.class);
        when(connection.prepareStatement(anyString())).thenAnswer(invocation -> {
            String sql = invocation.getArgument(0);
            if (sql.startsWith("SELECT customer_id")) return findTicket;
            if (sql.startsWith("SELECT role")) return findEngineer;
            if (sql.startsWith("SELECT preferred_language")) throw new AssertionError("Should not load language for invalid engineer");
            throw new IllegalArgumentException("Unexpected SQL: " + sql);
        });
        when(findTicket.executeQuery()).thenReturn(ticketResult);
        when(ticketResult.next()).thenReturn(true);
        when(ticketResult.getLong("customer_id")).thenReturn(15L);
        when(ticketResult.getString("subject")).thenReturn("Email issue");
        when(findEngineer.executeQuery()).thenReturn(engineerResult);
        when(engineerResult.next()).thenReturn(true);
        when(engineerResult.getString("role")).thenReturn("EMPLOYEE");
        AdminAssignmentDAOImpl dao = new AdminAssignmentDAOImpl(() -> connection);

        assertEquals(TicketAssignmentResult.INVALID_ENGINEER, dao.assignTicketAndCreateNotifications(42L, 9L));

        verify(connection).rollback();
        verify(connection, never()).commit();
        verify(connection, never()).prepareStatement(org.mockito.ArgumentMatchers.startsWith("UPDATE tickets"));
        verify(connection, never()).prepareStatement(org.mockito.ArgumentMatchers.startsWith("INSERT INTO notifications"));
    }

    @Test
    void assignmentServiceRejectsInvalidIdsWithoutCallingDao() {
        AdminAssignmentDAO dao = mock(AdminAssignmentDAO.class);
        TicketAssignmentServiceImpl service = new TicketAssignmentServiceImpl(dao);

        assertThrows(ServiceException.class, () -> service.assign(0L, 5L));

        verify(dao, never()).assignTicketAndCreateNotifications(0L, 5L);
    }
}
