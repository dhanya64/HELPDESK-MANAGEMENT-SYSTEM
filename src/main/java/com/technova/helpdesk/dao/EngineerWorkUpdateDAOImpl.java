package com.technova.helpdesk.dao;

import com.technova.helpdesk.exception.DAOException;
import com.technova.helpdesk.model.EngineerWorkUpdateResult;
import com.technova.helpdesk.model.TicketComment;
import com.technova.helpdesk.util.DBConnection;
import com.technova.helpdesk.util.Localization;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class EngineerWorkUpdateDAOImpl implements EngineerWorkUpdateDAO {
    private static final String FIND_ASSIGNED_TICKET_SQL =
            "SELECT customer_id FROM tickets WHERE id = ? AND assigned_engineer_id = ? FOR UPDATE";
    private static final String FIND_CUSTOMER_LANGUAGE_SQL =
            "SELECT preferred_language FROM users WHERE id = ?";
    private static final String INSERT_COMMENT_SQL =
            "INSERT INTO ticket_comments (ticket_id, user_id, comment, created_at) VALUES (?, ?, ?, NOW())";
    private static final String INSERT_NOTIFICATION_SQL =
            "INSERT INTO notifications (user_id, message, type, is_read, created_at) " +
                    "VALUES (?, ?, 'TICKET_UPDATE', FALSE, NOW())";

    private final ConnectionFactory connectionFactory;

    public EngineerWorkUpdateDAOImpl() {
        this(DBConnection::getConnection);
    }

    public EngineerWorkUpdateDAOImpl(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    @Override
    public EngineerWorkUpdateResult saveCommentAndNotifyCustomer(Long engineerId, TicketComment comment) {
        try (Connection connection = connectionFactory.getConnection()) {
            connection.setAutoCommit(false);
            try {
                long customerId;
                try (PreparedStatement statement = connection.prepareStatement(FIND_ASSIGNED_TICKET_SQL)) {
                    statement.setLong(1, comment.getTicketId());
                    statement.setLong(2, engineerId);
                    try (ResultSet resultSet = statement.executeQuery()) {
                        if (!resultSet.next()) {
                            connection.rollback();
                            return EngineerWorkUpdateResult.NOT_ASSIGNED;
                        }
                        customerId = resultSet.getLong("customer_id");
                    }
                }

                String customerLanguage = findCustomerLanguage(connection, customerId);
                try (PreparedStatement statement = connection.prepareStatement(INSERT_COMMENT_SQL)) {
                    statement.setLong(1, comment.getTicketId());
                    statement.setLong(2, engineerId);
                    statement.setString(3, comment.getComment());
                    if (statement.executeUpdate() != 1) {
                        throw new SQLException("Ticket comment was not inserted.");
                    }
                }

                try (PreparedStatement statement = connection.prepareStatement(INSERT_NOTIFICATION_SQL)) {
                    statement.setLong(1, customerId);
                    statement.setString(2, Localization.message(
                            "notification.ticketUpdated", customerLanguage, comment.getTicketId()));
                    if (statement.executeUpdate() != 1) {
                        throw new SQLException("Employee notification was not inserted.");
                    }
                }

                connection.commit();
                return EngineerWorkUpdateResult.SAVED;
            } catch (SQLException | RuntimeException e) {
                rollback(connection, e);
                throw e;
            }
        } catch (SQLException e) {
            throw new DAOException("Unable to save Engineer work update.", e);
        }
    }

    private String findCustomerLanguage(Connection connection, long customerId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(FIND_CUSTOMER_LANGUAGE_SQL)) {
            statement.setLong(1, customerId);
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
