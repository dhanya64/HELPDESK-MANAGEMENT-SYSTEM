package com.technova.helpdesk.dao;

import com.technova.helpdesk.exception.DAOException;
import com.technova.helpdesk.model.AdminReportsData;
import com.technova.helpdesk.model.CustomerReportRow;
import com.technova.helpdesk.model.EngineerReportRow;
import com.technova.helpdesk.model.FeedbackReport;
import com.technova.helpdesk.model.ReportCount;
import com.technova.helpdesk.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AdminReportDAOImpl implements AdminReportDAO {
    @Override
    public AdminReportsData getReports() {
        try (Connection connection = DBConnection.getConnection()) {
            return new AdminReportsData(
                    groupedCounts(connection, "SELECT status AS label, COUNT(*) AS count FROM tickets GROUP BY status ORDER BY status"),
                    groupedCounts(connection, "SELECT priority AS label, COUNT(*) AS count FROM tickets GROUP BY priority ORDER BY priority"),
                    groupedCounts(connection, "SELECT category AS label, COUNT(*) AS count FROM tickets GROUP BY category ORDER BY category"),
                    engineerRows(connection),
                    customerRows(connection),
                    averageResolutionMinutes(connection),
                    feedbackReport(connection),
                    groupedCounts(connection, "SELECT CAST(rating AS CHAR) AS label, COUNT(*) AS count " +
                            "FROM feedback GROUP BY rating ORDER BY rating"));
        } catch (SQLException e) {
            throw new DAOException("Unable to load Admin reports.", e);
        }
    }

    private List<ReportCount> groupedCounts(Connection connection, String sql) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            List<ReportCount> rows = new ArrayList<>();
            while (resultSet.next()) {
                rows.add(new ReportCount(resultSet.getString("label"), resultSet.getLong("count")));
            }
            return rows;
        }
    }

    private List<EngineerReportRow> engineerRows(Connection connection) throws SQLException {
        String sql = """
                SELECT u.id, u.name, COUNT(t.id) AS completed_count
                FROM users u
                LEFT JOIN tickets t ON t.assigned_engineer_id = u.id
                    AND t.status IN ('RESOLVED', 'CLOSED')
                WHERE u.role = 'ENGINEER'
                GROUP BY u.id, u.name
                ORDER BY completed_count DESC, u.name
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            List<EngineerReportRow> rows = new ArrayList<>();
            while (resultSet.next()) {
                rows.add(new EngineerReportRow(resultSet.getLong("id"),
                        resultSet.getString("name"), resultSet.getLong("completed_count")));
            }
            return rows;
        }
    }

    private List<CustomerReportRow> customerRows(Connection connection) throws SQLException {
        String sql = """
                SELECT u.id, u.name, COUNT(t.id) AS ticket_count
                FROM users u
                LEFT JOIN tickets t ON t.customer_id = u.id
                WHERE u.role = 'EMPLOYEE'
                GROUP BY u.id, u.name
                ORDER BY ticket_count DESC, u.name
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            List<CustomerReportRow> rows = new ArrayList<>();
            while (resultSet.next()) {
                rows.add(new CustomerReportRow(resultSet.getLong("id"),
                        resultSet.getString("name"), resultSet.getLong("ticket_count")));
            }
            return rows;
        }
    }

    private Double averageResolutionMinutes(Connection connection) throws SQLException {
        String sql = "SELECT AVG(TIMESTAMPDIFF(SECOND, created_at, resolved_at)) / 60.0 AS average_minutes " +
                "FROM tickets WHERE resolved_at IS NOT NULL";
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (!resultSet.next()) {
                return null;
            }
            double average = resultSet.getDouble("average_minutes");
            return resultSet.wasNull() ? null : average;
        }
    }

    private FeedbackReport feedbackReport(Connection connection) throws SQLException {
        String sql = "SELECT COUNT(*) AS response_count, AVG(rating) AS average_rating FROM feedback";
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            if (!resultSet.next()) {
                throw new DAOException("Feedback aggregate query returned no result.");
            }
            long count = resultSet.getLong("response_count");
            double average = resultSet.getDouble("average_rating");
            Double averageRating = resultSet.wasNull() ? null : average;
            return new FeedbackReport(count, averageRating);
        }
    }
}
