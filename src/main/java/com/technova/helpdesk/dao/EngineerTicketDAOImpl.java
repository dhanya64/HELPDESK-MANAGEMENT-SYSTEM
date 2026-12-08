package com.technova.helpdesk.dao;

import com.technova.helpdesk.exception.DAOException;
import com.technova.helpdesk.model.AdminTicketComment;
import com.technova.helpdesk.model.CustomerContactView;
import com.technova.helpdesk.model.EngineerTicketDetails;
import com.technova.helpdesk.model.EngineerTicketFilter;
import com.technova.helpdesk.model.Ticket;
import com.technova.helpdesk.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class EngineerTicketDAOImpl implements EngineerTicketDAO {
    private static final String TICKET_COLUMNS =
            "t.id, t.customer_id, t.assigned_engineer_id, t.subject, t.description, t.category, " +
            "t.location, t.other_category_description, t.estimated_min_hours, t.estimated_max_hours, " +
            "t.expected_resolution_at, t.priority, t.status, t.created_at, t.updated_at, t.resolved_at, t.closed_at";

    @Override
    public List<Ticket> findAssignedTickets(Long engineerId, EngineerTicketFilter filter) {
        StringBuilder sql = new StringBuilder("SELECT ").append(TICKET_COLUMNS)
                .append(" FROM tickets t WHERE t.assigned_engineer_id = ? ");
        List<Object> parameters = new ArrayList<>();
        parameters.add(engineerId);
        if (filter.searchTerm() != null && !filter.searchTerm().isBlank()) {
            String search = filter.searchTerm().trim();
            sql.append("AND (t.subject LIKE ? OR CAST(t.id AS CHAR) = ?) ");
            parameters.add("%" + escapeLike(search) + "%");
            parameters.add(search);
        }
        addEquals(sql, parameters, "t.status", filter.status());
        addEquals(sql, parameters, "t.priority", filter.priority());
        addEquals(sql, parameters, "t.category", filter.category());
        sql.append("ORDER BY t.created_at DESC, t.id DESC");
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            bind(statement, parameters);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<Ticket> tickets = new ArrayList<>();
                while (resultSet.next()) {
                    tickets.add(mapTicket(resultSet));
                }
                return tickets;
            }
        } catch (SQLException e) {
            throw new DAOException("Unable to load Engineer assigned tickets.", e);
        }
    }

    @Override
    public EngineerTicketDetails findAssignedTicketDetails(Long engineerId, Long ticketId) {
        String sql = "SELECT " + TICKET_COLUMNS + ", u.name AS customer_name, u.email AS customer_email, " +
                "u.phone AS customer_phone FROM tickets t JOIN users u ON u.id = t.customer_id " +
                "WHERE t.id = ? AND t.assigned_engineer_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, ticketId);
            statement.setLong(2, engineerId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                Ticket ticket = mapTicket(resultSet);
                CustomerContactView customer = new CustomerContactView(
                        ticket.getCustomerId(),
                        resultSet.getString("customer_name"),
                        resultSet.getString("customer_email"),
                        resultSet.getString("customer_phone"));
                return new EngineerTicketDetails(ticket, customer, findComments(connection, ticketId));
            }
        } catch (SQLException e) {
            throw new DAOException("Unable to load assigned ticket details.", e);
        }
    }

    @Override
    public boolean isAssignedToEngineer(Long engineerId, Long ticketId) {
        String sql = "SELECT 1 FROM tickets WHERE id = ? AND assigned_engineer_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, ticketId);
            statement.setLong(2, engineerId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException e) {
            throw new DAOException("Unable to verify ticket assignment.", e);
        }
    }

    private List<AdminTicketComment> findComments(Connection connection, Long ticketId) throws SQLException {
        String sql = """
                SELECT c.id, u.name AS author_name, c.comment, c.created_at
                FROM ticket_comments c JOIN users u ON u.id = c.user_id
                WHERE c.ticket_id = ? ORDER BY c.created_at ASC, c.id ASC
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

    private Ticket mapTicket(ResultSet resultSet) throws SQLException {
        long id = resultSet.getLong("id");
        long customerId = resultSet.getLong("customer_id");
        Timestamp createdAt = resultSet.getTimestamp("created_at");
        Timestamp updatedAt = resultSet.getTimestamp("updated_at");
        Timestamp resolvedAt = resultSet.getTimestamp("resolved_at");
        Timestamp closedAt = resultSet.getTimestamp("closed_at");
        long assignedId = resultSet.getLong("assigned_engineer_id");
        Long nullableAssignedId = resultSet.wasNull() ? null : assignedId;
        Ticket ticket = new Ticket(
                id,
                customerId,
                nullableAssignedId,
                resultSet.getString("subject"),
                resultSet.getString("description"),
                resultSet.getString("category"),
                resultSet.getString("priority"),
                resultSet.getString("status"),
                toLocalDateTime(createdAt),
                toLocalDateTime(updatedAt),
                toLocalDateTime(resolvedAt),
                toLocalDateTime(closedAt));
        ticket.setLocation(resultSet.getString("location"));
        ticket.setOtherCategoryDescription(resultSet.getString("other_category_description"));
        ticket.setEstimatedMinHours(resultSet.getBigDecimal("estimated_min_hours"));
        ticket.setEstimatedMaxHours(resultSet.getBigDecimal("estimated_max_hours"));
        Timestamp expectedAt = resultSet.getTimestamp("expected_resolution_at");
        ticket.setExpectedResolutionAt(toLocalDateTime(expectedAt));
        return ticket;
    }

    private java.time.LocalDateTime toLocalDateTime(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }

    private void addEquals(StringBuilder sql, List<Object> parameters, String column, String value) {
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
