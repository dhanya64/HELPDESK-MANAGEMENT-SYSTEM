package com.technova.helpdesk.dao;

import com.technova.helpdesk.exception.DAOException;
import com.technova.helpdesk.model.Admin;
import com.technova.helpdesk.model.Customer;
import com.technova.helpdesk.model.SupportEngineer;
import com.technova.helpdesk.model.User;
import com.technova.helpdesk.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * JDBC implementation of {@link UserDAO}.
 * <p>
 * Implements polymorphism when retrieving users: maps role values to
 * {@link Customer}, {@link SupportEngineer}, or {@link Admin} instances.
 * </p>
 */
public class UserDAOImpl implements UserDAO {

    private static final Logger LOGGER = Logger.getLogger(UserDAOImpl.class.getName());

    private static final String SQL_SELECT_BY_ID =
            "SELECT id, name, email, password, role, phone, department_id, created_at, is_active, preferred_language FROM users WHERE id = ?";

    private static final String SQL_SELECT_BY_EMAIL =
            "SELECT id, name, email, password, role, phone, department_id, created_at, is_active, preferred_language FROM users WHERE email = ?";

    private static final String SQL_SELECT_ALL =
            "SELECT id, name, email, password, role, phone, department_id, created_at, is_active, preferred_language FROM users ORDER BY id ASC";

    private static final String SQL_SELECT_BY_ROLE =
            "SELECT id, name, email, password, role, phone, department_id, created_at, is_active, preferred_language FROM users WHERE role = ? ORDER BY id ASC";

    private static final String SQL_INSERT =
            "INSERT INTO users (name, email, password, role, phone, department_id, created_at, is_active, preferred_language) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
            "UPDATE users SET name = ?, email = ?, password = ?, role = ?, phone = ?, department_id = ?, is_active = ? WHERE id = ?";

    private static final String SQL_UPDATE_PREFERRED_LANGUAGE =
            "UPDATE users SET preferred_language = ? WHERE id = ?";

    private static final String SQL_USER_EXISTS =
            "SELECT 1 FROM users WHERE id = ?";

    private static final String SQL_DELETE =
            "DELETE FROM users WHERE id = ?";

    @Override
    public User findById(Long id) {
        if (id == null) {
            return null;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_BY_ID)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToUser(rs);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding user by id: " + id, e);
        }
        return null;
    }

    @Override
    public User findByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_BY_EMAIL)) {

            ps.setString(1, email.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToUser(rs);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding user by email: " + email, e);
            throw new DAOException("Unable to retrieve account by email.", e);
        }
        return null;
    }

    @Override
    public List<User> findAll() {
        List<User> users = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                users.add(mapRowToUser(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving all users", e);
        }
        return users;
    }

    @Override
    public List<User> findByRole(String role) {
        List<User> users = new ArrayList<>();
        if (role == null || role.trim().isEmpty()) {
            return users;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_BY_ROLE)) {

            ps.setString(1, role.trim().toUpperCase());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    users.add(mapRowToUser(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding users by role: " + role, e);
        }
        return users;
    }

    @Override
    public boolean save(User user) {
        if (user == null) {
            return false;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPassword());
            ps.setString(4, user.getRole());
            ps.setString(5, user.getPhone());

            if (user.getDepartmentId() != null) {
                ps.setInt(6, user.getDepartmentId());
            } else {
                ps.setNull(6, java.sql.Types.INTEGER);
            }

            LocalDateTime createdAt = user.getCreatedAt() != null ? user.getCreatedAt() : LocalDateTime.now();
            ps.setTimestamp(7, Timestamp.valueOf(createdAt));
            ps.setBoolean(8, user.isActive());
            ps.setString(9, user.getPreferredLanguage() == null ? "en" : user.getPreferredLanguage());

            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        user.setId(generatedKeys.getLong(1));
                    }
                }
                user.setCreatedAt(createdAt);
                return true;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saving user: " + user.getEmail(), e);
        }
        return false;
    }

    @Override
    public boolean update(User user) {
        if (user == null || user.getId() == null) {
            return false;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {

            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPassword());
            ps.setString(4, user.getRole());
            ps.setString(5, user.getPhone());

            if (user.getDepartmentId() != null) {
                ps.setInt(6, user.getDepartmentId());
            } else {
                ps.setNull(6, java.sql.Types.INTEGER);
            }

            ps.setBoolean(7, user.isActive());
            ps.setLong(8, user.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating user with ID: " + user.getId(), e);
        }
        return false;
    }

    @Override
    public boolean updatePreferredLanguage(Long userId, String language) {
        if (userId == null || language == null) {
            return false;
        }
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_PREFERRED_LANGUAGE)) {
            ps.setString(1, language);
            ps.setLong(2, userId);
            if (ps.executeUpdate() > 0) {
                return true;
            }
            try (PreparedStatement exists = conn.prepareStatement(SQL_USER_EXISTS)) {
                exists.setLong(1, userId);
                try (ResultSet rs = exists.executeQuery()) {
                    return rs.next();
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating preferred language for user ID: " + userId, e);
            throw new DAOException("Unable to save language preference.", e);
        }
    }

    @Override
    public boolean delete(Long id) {
        if (id == null) {
            return false;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {

            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error deleting user with ID: " + id, e);
        }
        return false;
    }

    @Override
    public List<Customer> findAllCustomers() {
        List<Customer> customers = new ArrayList<>();
        List<User> users = findByRole("EMPLOYEE");
        for (User u : users) {
            if (u instanceof Customer c) {
                customers.add(c);
            }
        }
        return customers;
    }

    @Override
    public List<SupportEngineer> findAllEngineers() {
        List<SupportEngineer> engineers = new ArrayList<>();
        List<User> users = findByRole("ENGINEER");
        for (User u : users) {
            if (u instanceof SupportEngineer se) {
                engineers.add(se);
            }
        }
        return engineers;
    }

    @Override
    public List<Admin> findAllAdmins() {
        List<Admin> admins = new ArrayList<>();
        List<User> users = findByRole("ADMIN");
        for (User u : users) {
            if (u instanceof Admin a) {
                admins.add(a);
            }
        }
        return admins;
    }

    /**
     * Maps a ResultSet row to the appropriate User polymorphic subtype.
     */
    private User mapRowToUser(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        String name = rs.getString("name");
        String email = rs.getString("email");
        String password = rs.getString("password");
        String role = rs.getString("role");
        String phone = rs.getString("phone");

        int deptIdVal = rs.getInt("department_id");
        Integer departmentId = rs.wasNull() ? null : deptIdVal;

        Timestamp createdTs = rs.getTimestamp("created_at");
        LocalDateTime createdAt = createdTs != null ? createdTs.toLocalDateTime() : null;
        boolean active = rs.getBoolean("is_active");
        String preferredLanguage = rs.getString("preferred_language");

        // Polymorphic instantiation based on role column
        User user;
        if ("EMPLOYEE".equalsIgnoreCase(role)) {
            user = new Customer(id, name, email, password, phone, departmentId, createdAt);
        } else if ("ENGINEER".equalsIgnoreCase(role)) {
            user = new SupportEngineer(id, name, email, password, phone, departmentId, createdAt);
        } else if ("ADMIN".equalsIgnoreCase(role)) {
            user = new Admin(id, name, email, password, phone, departmentId, createdAt);
        } else {
            user = new User(id, name, email, password, role, phone, departmentId, createdAt);
        }
        user.setActive(active);
        user.setPreferredLanguage(preferredLanguage == null ? "en" : preferredLanguage);
        return user;
    }
}
