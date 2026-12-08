package com.technova.helpdesk.dao;

import com.technova.helpdesk.exception.DAOException;
import com.technova.helpdesk.model.TicketAssignmentResult;
import com.technova.helpdesk.util.DBConnection;
import com.technova.helpdesk.util.Localization;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AdminAssignmentDAOImpl implements AdminAssignmentDAO {
    private static final String FIND_TICKET_SQL =
            "SELECT customer_id, subject FROM tickets WHERE id = ? FOR UPDATE";
    private static final String FIND_ENGINEER_SQL =
            "SELECT role, is_active, preferred_language FROM users WHERE id = ? FOR UPDATE";
    private static final String FIND_LANGUAGE_SQL =
            "SELECT preferred_language FROM users WHERE id = ?";
    private static final String UPDATE_ASSIGNMENT_SQL =
            "UPDATE tickets SET assigned_engineer_id = ?, " +
                    "status = CASE WHEN status IN ('NEW', 'OPEN') THEN 'ASSIGNED' ELSE status END, " +
                    "updated_at = NOW() WHERE id = ?";
    private static final String INSERT_NOTIFICATION_SQL =
            "INSERT INTO notifications (user_id, message, type, is_read, created_at) " +
                    "VALUES (?, ?, 'TICKET_ASSIGNMENT', FALSE, NOW())";

    private final ConnectionFactory connectionFactory;

    public AdminAssignmentDAOImpl() {
        this(DBConnection::getConnection);
    }

    public AdminAssignmentDAOImpl(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    @Override
    public TicketAssignmentResult assignTicketAndCreateNotifications(Long ticketId, Long engineerId) {
        try (Connection connection = connectionFactory.getConnection()) {
            connection.setAutoCommit(false);
            try {
                long customerId;
                String subject;
                String customerLanguage;
                try (PreparedStatement statement = connection.prepareStatement(FIND_TICKET_SQL)) {
                    statement.setLong(1, ticketId);
                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (!resultSet.next()) {
                            connection.rollback();
                            return TicketAssignmentResult.TICKET_NOT_FOUND;
                        }
                        customerId = resultSet.getLong("customer_id");
                        subject = resultSet.getString("subject");
                    }
                }
                String engineerLanguage;
                try (PreparedStatement statement = connection.prepareStatement(FIND_ENGINEER_SQL)) {
                    statement.setLong(1, engineerId);
                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (!resultSet.next() || !"ENGINEER".equalsIgnoreCase(resultSet.getString("role"))
                                || !resultSet.getBoolean("is_active")) {
                            connection.rollback();
                            return TicketAssignmentResult.INVALID_ENGINEER;
                        }
                        engineerLanguage = resultSet.getString("preferred_language");
                    }
                }
                customerLanguage = findPreferredLanguage(connection, customerId);

                try (PreparedStatement statement = connection.prepareStatement(UPDATE_ASSIGNMENT_SQL)) {
                    statement.setLong(1, engineerId);
                    statement.setLong(2, ticketId);
                    if (statement.executeUpdate() != 1) {
                        connection.rollback();
                        return TicketAssignmentResult.TICKET_NOT_FOUND;
                    }
                }

                String safeSubject = subject == null ? "your ticket" : subject;
                try (PreparedStatement statement = connection.prepareStatement(INSERT_NOTIFICATION_SQL)) {
                    statement.setLong(1, engineerId);
                    statement.setString(2, Localization.message(
                            "notification.assignedEngineer", engineerLanguage, ticketId, safeSubject));
                    statement.executeUpdate();
                    statement.setLong(1, customerId);
                    statement.setString(2, Localization.message(
                            "notification.assignedCustomer", customerLanguage, ticketId));
                    statement.executeUpdate();
                }
                connection.commit();
                return TicketAssignmentResult.ASSIGNED;
            } catch (SQLException | RuntimeException e) {
                rollback(connection, e);
                throw e;
            }
        } catch (SQLException e) {
            throw new DAOException("Unable to assign ticket and create notifications.", e);
        }
    }

    private String findPreferredLanguage(Connection connection, long userId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(FIND_LANGUAGE_SQL)) {
            statement.setLong(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next() && "ta".equals(resultSet.getString("preferred_language"))) {
                    return "ta";
                }
            }
        }
        return "en";
    }

    private void rollback(Connection connection, Exception originalFailure) {
        try {
            connection.rollback();
        } catch (SQLException rollbackFailure) {
            originalFailure.addSuppressed(rollbackFailure);
        }
    }
}
