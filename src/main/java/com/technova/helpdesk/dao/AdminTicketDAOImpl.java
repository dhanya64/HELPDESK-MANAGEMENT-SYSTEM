package com.technova.helpdesk.dao;

import com.technova.helpdesk.exception.DAOException;
import com.technova.helpdesk.model.AdminTicketComment;
import com.technova.helpdesk.model.AdminTicketDetail;
import com.technova.helpdesk.model.AdminTicketFilter;
import com.technova.helpdesk.model.AdminTicketSummary;
import com.technova.helpdesk.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class AdminTicketDAOImpl implements AdminTicketDAO {
    private static final String TICKET_FIELDS = """
            SELECT t.id, t.subject, c.name AS customer_name, t.assigned_engineer_id,
                   e.name AS engineer_name,
                   t.status, t.priority, t.category, t.created_at
            FROM tickets t
            JOIN users c ON c.id = t.customer_id
            LEFT JOIN users e ON e.id = t.assigned_engineer_id
            """;
    private static final String TICKET_DETAILS_SQL = """
            SELECT t.id, t.subject, c.name AS customer_name, t.assigned_engineer_id,
                   e.name AS engineer_name, t.status, t.priority, t.category,
                   t.created_at, t.description
            FROM tickets t
            JOIN users c ON c.id = t.customer_id
            LEFT JOIN users e ON e.id = t.assigned_engineer_id
            WHERE t.id = ?
            """;

    @Override
    public List<AdminTicketSummary> findTickets(AdminTicketFilter filter) {
        StringBuilder sql = new StringBuilder(TICKET_FIELDS).append("WHERE 1 = 1 ");
        List<Object> parameters = new ArrayList<>();
        if (filter.searchTerm() != null && !filter.searchTerm().isBlank()) {
            String search = filter.searchTerm().trim();
            sql.append("AND (t.subject LIKE ? OR CAST(t.id AS CHAR) = ?) ");
            parameters.add("%" + escapeLike(search) + "%");
            parameters.add(search);
        }
        addEquals(sql, parameters, "t.status", filter.status());
        addEquals(sql, parameters, "t.priority", filter.priority());
        addEquals(sql, parameters, "t.category", filter.category());
        addEquals(sql, parameters, "t.customer_id", filter.customerId());
        addEquals(sql, parameters, "t.assigned_engineer_id", filter.engineerId());
        if (filter.unresolvedOnly()) {
            sql.append("AND t.status NOT IN ('RESOLVED', 'CLOSED') ");
        }
        sql.append("ORDER BY t.created_at DESC, t.id DESC");

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            bind(statement, parameters);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<AdminTicketSummary> tickets = new ArrayList<>();
                while (resultSet.next()) {
                    tickets.add(mapSummary(resultSet));
                }
                return tickets;
            }
        } catch (SQLException e) {
            throw new DAOException("Unable to search Admin tickets.", e);
        }
    }

    @Override
    public AdminTicketDetail findTicketDetails(Long ticketId) {
        AdminTicketSummary summary;
        String description;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(TICKET_DETAILS_SQL)) {
            statement.setLong(1, ticketId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                summary = mapSummary(resultSet);
                description = resultSet.getString("description");
            }
            return new AdminTicketDetail(summary, description, findComments(connection, ticketId));
        } catch (SQLException e) {
            throw new DAOException("Unable to load Admin ticket details.", e);
        }
    }

    private List<AdminTicketComment> findComments(Connection connection, Long ticketId) throws SQLException {
        String sql = """
                SELECT c.id, u.name AS author_name, c.comment, c.created_at
                FROM ticket_comments c
                JOIN users u ON u.id = c.user_id
                WHERE c.ticket_id = ?
                ORDER BY c.created_at ASC, c.id ASC
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, ticketId);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<AdminTicketComment> comments = new ArrayList<>();
                while (resultSet.next()) {
                    Timestamp createdAt = resultSet.getTimestamp("created_at");
                    comments.add(new AdminTicketComment(resultSet.getLong("id"),
                            resultSet.getString("author_name"), resultSet.getString("comment"),
                            createdAt == null ? null : createdAt.toLocalDateTime()));
                }
                return comments;
            }
        }
    }

    private AdminTicketSummary mapSummary(ResultSet resultSet) throws SQLException {
        Timestamp createdAt = resultSet.getTimestamp("created_at");
        long engineerId = resultSet.getLong("assigned_engineer_id");
        Long nullableEngineerId = resultSet.wasNull() ? null : engineerId;
        return new AdminTicketSummary(resultSet.getLong("id"), resultSet.getString("subject"),
                resultSet.getString("customer_name"), nullableEngineerId, resultSet.getString("engineer_name"),
                resultSet.getString("status"), resultSet.getString("priority"),
                resultSet.getString("category"), createdAt == null ? null : createdAt.toLocalDateTime());
    }

    private void addEquals(StringBuilder sql, List<Object> parameters, String column, Object value) {
        if (value != null) {
            sql.append("AND ").append(column).append(" = ? ");
            parameters.add(value);
        }
    }

    private void bind(PreparedStatement statement, List<Object> parameters) throws SQLException {
        for (int i = 0; i < parameters.size(); i++) {
            statement.setObject(i + 1, parameters.get(i));
        }
    }

    private String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
