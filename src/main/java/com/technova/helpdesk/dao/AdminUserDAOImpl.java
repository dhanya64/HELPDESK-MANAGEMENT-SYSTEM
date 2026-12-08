package com.technova.helpdesk.dao;

import com.technova.helpdesk.exception.DAOException;
import com.technova.helpdesk.model.AdminUserSummary;
import com.technova.helpdesk.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class AdminUserDAOImpl implements AdminUserDAO {
    private static final String USER_FIELDS =
            "SELECT u.id, u.name, u.email, u.role, u.phone, u.department_id, d.name AS department_name, u.is_active, u.created_at " +
            "FROM users u LEFT JOIN departments d ON d.id = u.department_id ";

    @Override
    public List<AdminUserSummary> searchUsers(String role, String accountStatus, String searchTerm) {
        StringBuilder sql = new StringBuilder(USER_FIELDS)
                .append("WHERE u.role IN ('EMPLOYEE', 'ENGINEER') ");
        List<Object> parameters = new ArrayList<>();
        if (role != null && !role.isBlank()) {
            sql.append("AND u.role = ? ");
            parameters.add(role);
        }
        if ("ACTIVE".equals(accountStatus)) {
            sql.append("AND u.is_active = TRUE ");
        } else if ("INACTIVE".equals(accountStatus)) {
            sql.append("AND u.is_active = FALSE ");
        }
        if (searchTerm != null && !searchTerm.isBlank()) {
            sql.append("AND (u.name LIKE ? OR u.email LIKE ? OR CAST(u.id AS CHAR) = ?) ");
            String pattern = "%" + escapeLike(searchTerm.trim()) + "%";
            parameters.add(pattern);
            parameters.add(pattern);
            parameters.add(searchTerm.trim());
        }
        sql.append("ORDER BY u.role, u.name, u.id");

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            bind(statement, parameters);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<AdminUserSummary> users = new ArrayList<>();
                while (resultSet.next()) {
                    users.add(mapUser(resultSet));
                }
                return users;
            }
        } catch (SQLException e) {
            throw new DAOException("Unable to search employee and engineer accounts.", e);
        }
    }

    @Override
    public AdminUserSummary findUserSummary(Long userId) {
        if (userId == null) {
            return null;
        }
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     USER_FIELDS + "WHERE u.id = ? AND u.role IN ('EMPLOYEE', 'ENGINEER')")) {
            statement.setLong(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? mapUser(resultSet) : null;
            }
        } catch (SQLException e) {
            throw new DAOException("Unable to load user details.", e);
        }
    }

    @Override
    public boolean emailInUse(String email, Long excludingUserId) {
        String sql = "SELECT 1 FROM users WHERE email = ? AND id <> ? LIMIT 1";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            statement.setLong(2, excludingUserId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        } catch (SQLException e) {
            throw new DAOException("Unable to validate user email address.", e);
        }
    }

    @Override
    public boolean setUserActive(Long userId, boolean active) {
        String sql = "UPDATE users SET is_active = ? WHERE id = ? AND role IN ('EMPLOYEE', 'ENGINEER')";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBoolean(1, active);
            statement.setLong(2, userId);
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DAOException("Unable to change user account status.", e);
        }
    }

    @Override
    public boolean updatePermittedDetails(Long userId, String name, String email, String phone, Integer departmentId) {
        String sql = "UPDATE users SET name = ?, email = ?, phone = ?, department_id = ? " +
                "WHERE id = ? AND role IN ('EMPLOYEE', 'ENGINEER')";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            statement.setString(2, email);
            statement.setString(3, phone);
            if (departmentId == null) {
                statement.setNull(4, java.sql.Types.INTEGER);
            } else {
                statement.setInt(4, departmentId);
            }
            statement.setLong(5, userId);
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DAOException("Unable to update user details.", e);
        }
    }

    private void bind(PreparedStatement statement, List<Object> parameters) throws SQLException {
        for (int i = 0; i < parameters.size(); i++) {
            statement.setObject(i + 1, parameters.get(i));
        }
    }

    private AdminUserSummary mapUser(ResultSet resultSet) throws SQLException {
        int departmentId = resultSet.getInt("department_id");
        Integer nullableDepartmentId = resultSet.wasNull() ? null : departmentId;
        Timestamp createdAt = resultSet.getTimestamp("created_at");
        return new AdminUserSummary(
                resultSet.getLong("id"),
                resultSet.getString("name"),
                resultSet.getString("email"),
                resultSet.getString("role"),
                resultSet.getString("phone"),
                nullableDepartmentId,
                resultSet.getString("department_name"),
                resultSet.getBoolean("is_active"),
                createdAt == null ? null : createdAt.toLocalDateTime());
    }

    private String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
