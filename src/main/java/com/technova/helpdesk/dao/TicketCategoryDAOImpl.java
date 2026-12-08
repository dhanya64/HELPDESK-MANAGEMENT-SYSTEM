package com.technova.helpdesk.dao;

import com.technova.helpdesk.exception.DAOException;
import com.technova.helpdesk.model.TicketCategory;
import com.technova.helpdesk.util.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;

public class TicketCategoryDAOImpl implements TicketCategoryDAO {
    private static final String CATEGORY_COLUMNS =
            "category_code, estimate_min_hours, estimate_max_hours, assessment_required, is_active";

    @Override
    public List<TicketCategory> findAll() {
        return find("SELECT " + CATEGORY_COLUMNS + " FROM ticket_categories ORDER BY category_code");
    }

    @Override
    public List<TicketCategory> findActive() {
        return find("SELECT " + CATEGORY_COLUMNS + " FROM ticket_categories WHERE is_active = TRUE ORDER BY category_code");
    }

    @Override
    public TicketCategory findByCode(String code) {
        if (code == null || code.isBlank()) {
            return null;
        }
        String sql = "SELECT " + CATEGORY_COLUMNS + " FROM ticket_categories WHERE category_code = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, code);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? map(resultSet) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("Unable to load ticket category.", e);
        }
    }

    @Override
    public boolean update(TicketCategory category) {
        String sql = """
                UPDATE ticket_categories
                SET estimate_min_hours = ?, estimate_max_hours = ?,
                    assessment_required = ?, is_active = ?
                WHERE category_code = ?
                """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            setCategoryValues(statement, category);
            statement.setString(5, category.code());
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DAOException("Unable to update ticket category configuration.", e);
        }
    }

    @Override
    public boolean create(TicketCategory category) {
        String sql = """
                INSERT INTO ticket_categories
                    (category_code, estimate_min_hours, estimate_max_hours, assessment_required, is_active)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, category.code());
            setNullable(statement, 2, category.estimateMinHours());
            setNullable(statement, 3, category.estimateMaxHours());
            statement.setBoolean(4, category.assessmentRequired());
            statement.setBoolean(5, category.active());
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DAOException("Unable to create ticket category.", e);
        }
    }

    @Override
    public BigDecimal findPriorityFactor(String priority) {
        String sql = "SELECT estimate_factor FROM ticket_priority_factors WHERE priority = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, priority);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getBigDecimal("estimate_factor") : null;
            }
        } catch (SQLException e) {
            throw new DAOException("Unable to load ticket priority estimate factor.", e);
        }
    }

    @Override
    public Map<String, BigDecimal> findPriorityFactors() {
        String sql = "SELECT priority, estimate_factor FROM ticket_priority_factors ORDER BY FIELD(priority, 'CRITICAL', 'HIGH', 'MEDIUM', 'LOW')";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            Map<String, BigDecimal> factors = new LinkedHashMap<>();
            while (resultSet.next()) {
                factors.put(resultSet.getString("priority"), resultSet.getBigDecimal("estimate_factor"));
            }
            return factors;
        } catch (SQLException e) {
            throw new DAOException("Unable to load priority estimate factors.", e);
        }
    }

    @Override
    public boolean updatePriorityFactor(String priority, BigDecimal factor) {
        String sql = "UPDATE ticket_priority_factors SET estimate_factor = ? WHERE priority = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBigDecimal(1, factor);
            statement.setString(2, priority);
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DAOException("Unable to update priority estimate factor.", e);
        }
    }

    private List<TicketCategory> find(String sql) {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            List<TicketCategory> categories = new ArrayList<>();
            while (resultSet.next()) {
                categories.add(map(resultSet));
            }
            return categories;
        } catch (SQLException e) {
            throw new DAOException("Unable to load ticket categories.", e);
        }
    }

    private TicketCategory map(ResultSet resultSet) throws SQLException {
        return new TicketCategory(
                resultSet.getString("category_code"),
                resultSet.getBigDecimal("estimate_min_hours"),
                resultSet.getBigDecimal("estimate_max_hours"),
                resultSet.getBoolean("assessment_required"),
                resultSet.getBoolean("is_active"));
    }

    private void setCategoryValues(PreparedStatement statement, TicketCategory category) throws SQLException {
        setNullable(statement, 1, category.estimateMinHours());
        setNullable(statement, 2, category.estimateMaxHours());
        statement.setBoolean(3, category.assessmentRequired());
        statement.setBoolean(4, category.active());
    }

    private void setNullable(PreparedStatement statement, int index, BigDecimal value) throws SQLException {
        if (value == null) {
            statement.setNull(index, java.sql.Types.DECIMAL);
        } else {
            statement.setBigDecimal(index, value);
        }
    }
}
