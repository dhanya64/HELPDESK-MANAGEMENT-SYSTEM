package com.technova.helpdesk.dao;

import com.technova.helpdesk.exception.DAOException;
import com.technova.helpdesk.model.AdminDashboardStats;
import com.technova.helpdesk.model.AdminTicketSummary;
import com.technova.helpdesk.model.EngineerWorkload;
import com.technova.helpdesk.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class AdminDashboardDAOImpl implements AdminDashboardDAO {
    private static final String STATISTICS_SQL = """
            SELECT
              (SELECT COUNT(*) FROM users WHERE role = 'EMPLOYEE') AS total_customers,
              (SELECT COUNT(*) FROM users WHERE role = 'ENGINEER') AS total_engineers,
              COUNT(*) AS total_tickets,
              COALESCE(SUM(status IN ('NEW', 'OPEN')), 0) AS new_tickets,
              COALESCE(SUM(status = 'ASSIGNED'), 0) AS assigned_tickets,
              COALESCE(SUM(status = 'IN_PROGRESS'), 0) AS in_progress_tickets,
              COALESCE(SUM(status = 'RESOLVED'), 0) AS resolved_tickets,
              COALESCE(SUM(status = 'CLOSED'), 0) AS closed_tickets,
              COALESCE(SUM(priority = 'CRITICAL'), 0) AS critical_tickets
            FROM tickets
            """;

    private static final String RECENT_TICKETS_SQL = """
            SELECT t.id, t.subject, c.name AS customer_name, t.assigned_engineer_id,
                   e.name AS engineer_name,
                   t.status, t.priority, t.category, t.created_at
            FROM tickets t
            JOIN users c ON c.id = t.customer_id
            LEFT JOIN users e ON e.id = t.assigned_engineer_id
            ORDER BY t.created_at DESC, t.id DESC
            LIMIT ?
            """;

    private static final String ENGINEER_WORKLOAD_SQL = """
            SELECT u.id AS engineer_id, u.name AS engineer_name, COUNT(t.id) AS assigned_tickets
            FROM users u
            LEFT JOIN tickets t ON t.assigned_engineer_id = u.id
            WHERE u.role = 'ENGINEER'
            GROUP BY u.id, u.name
            ORDER BY assigned_tickets DESC, u.name ASC
            """;

    @Override
    public AdminDashboardStats getStatistics() {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(STATISTICS_SQL);
             ResultSet resultSet = statement.executeQuery()) {
            if (!resultSet.next()) {
                throw new DAOException("Dashboard statistics query returned no result.");
            }
            return new AdminDashboardStats(
                    resultSet.getLong("total_customers"),
                    resultSet.getLong("total_engineers"),
                    resultSet.getLong("total_tickets"),
                    resultSet.getLong("new_tickets"),
                    resultSet.getLong("assigned_tickets"),
                    resultSet.getLong("in_progress_tickets"),
                    resultSet.getLong("resolved_tickets"),
                    resultSet.getLong("closed_tickets"),
                    resultSet.getLong("critical_tickets"));
        } catch (SQLException e) {
            throw new DAOException("Unable to load Admin dashboard statistics.", e);
        }
    }

    @Override
    public List<AdminTicketSummary> findRecentTickets(int limit) {
        if (limit < 1 || limit > 100) {
            throw new IllegalArgumentException("Recent ticket limit must be between 1 and 100.");
        }
        List<AdminTicketSummary> tickets = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(RECENT_TICKETS_SQL)) {
            statement.setInt(1, limit);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Timestamp createdAt = resultSet.getTimestamp("created_at");
                    tickets.add(new AdminTicketSummary(
                            resultSet.getLong("id"),
                            resultSet.getString("subject"),
                            resultSet.getString("customer_name"),
                            nullableLong(resultSet, "assigned_engineer_id"),
                            resultSet.getString("engineer_name"),
                            resultSet.getString("status"),
                            resultSet.getString("priority"),
                            resultSet.getString("category"),
                            createdAt == null ? null : createdAt.toLocalDateTime()));
                }
            }
            return tickets;
        } catch (SQLException e) {
            throw new DAOException("Unable to load recently created tickets.", e);
        }
    }

    @Override
    public List<EngineerWorkload> findEngineerWorkload() {
        List<EngineerWorkload> workload = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(ENGINEER_WORKLOAD_SQL);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                workload.add(new EngineerWorkload(
                        resultSet.getLong("engineer_id"),
                        resultSet.getString("engineer_name"),
                        resultSet.getLong("assigned_tickets")));
            }
            return workload;
        } catch (SQLException e) {
            throw new DAOException("Unable to load Engineer workload.", e);
        }
    }

    private Long nullableLong(ResultSet resultSet, String column) throws SQLException {
        long value = resultSet.getLong(column);
        return resultSet.wasNull() ? null : value;
    }
}
