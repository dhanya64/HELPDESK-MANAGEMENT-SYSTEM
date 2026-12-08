package com.technova.helpdesk.dao;

import com.technova.helpdesk.exception.DAOException;
import com.technova.helpdesk.model.AdminTicketSummary;
import com.technova.helpdesk.model.EngineerDashboardStats;
import com.technova.helpdesk.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class EngineerDashboardDAOImpl implements EngineerDashboardDAO {
    private static final String STATISTICS_SQL = """
            SELECT COUNT(*) AS total_assigned,
                   COALESCE(SUM(status IN ('NEW', 'OPEN', 'ASSIGNED')), 0) AS new_or_assigned,
                   COALESCE(SUM(status = 'IN_PROGRESS'), 0) AS in_progress,
                   COALESCE(SUM(status = 'RESOLVED'), 0) AS resolved
            FROM tickets
            WHERE assigned_engineer_id = ?
            """;

    private static final String RECENT_TICKETS_SQL = """
            SELECT t.id, t.subject, c.name AS customer_name, t.assigned_engineer_id,
                   e.name AS engineer_name, t.status, t.priority, t.category, t.created_at
            FROM tickets t
            JOIN users c ON c.id = t.customer_id
            JOIN users e ON e.id = t.assigned_engineer_id
            WHERE t.assigned_engineer_id = ?
            ORDER BY t.created_at DESC, t.id DESC
            LIMIT ?
            """;

    @Override
    public EngineerDashboardStats getStatistics(Long engineerId) {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(STATISTICS_SQL)) {
            statement.setLong(1, engineerId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new DAOException("Engineer dashboard statistics query returned no result.");
                }
                return new EngineerDashboardStats(
                        resultSet.getLong("total_assigned"),
                        resultSet.getLong("new_or_assigned"),
                        resultSet.getLong("in_progress"),
                        resultSet.getLong("resolved"));
            }
        } catch (SQLException e) {
            throw new DAOException("Unable to load Engineer dashboard statistics.", e);
        }
    }

    @Override
    public List<AdminTicketSummary> findRecentAssignedTickets(Long engineerId, int limit) {
        if (limit < 1 || limit > 100) {
            throw new IllegalArgumentException("Recent ticket limit must be between 1 and 100.");
        }
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(RECENT_TICKETS_SQL)) {
            statement.setLong(1, engineerId);
            statement.setInt(2, limit);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<AdminTicketSummary> tickets = new ArrayList<>();
                while (resultSet.next()) {
                    Timestamp createdAt = resultSet.getTimestamp("created_at");
                    tickets.add(new AdminTicketSummary(
                            resultSet.getLong("id"),
                            resultSet.getString("subject"),
                            resultSet.getString("customer_name"),
                            resultSet.getLong("assigned_engineer_id"),
                            resultSet.getString("engineer_name"),
                            resultSet.getString("status"),
                            resultSet.getString("priority"),
                            resultSet.getString("category"),
                            createdAt == null ? null : createdAt.toLocalDateTime()));
                }
                return tickets;
            }
        } catch (SQLException e) {
            throw new DAOException("Unable to load recent assigned tickets.", e);
        }
    }
}
