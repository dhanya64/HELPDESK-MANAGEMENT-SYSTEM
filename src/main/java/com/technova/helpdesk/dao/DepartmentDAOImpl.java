package com.technova.helpdesk.dao;

import com.technova.helpdesk.model.Department;
import com.technova.helpdesk.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * JDBC implementation of {@link DepartmentDAO}.
 */
public class DepartmentDAOImpl implements DepartmentDAO {

    private static final Logger LOGGER = Logger.getLogger(DepartmentDAOImpl.class.getName());

    private static final String SQL_SELECT_BY_ID =
            "SELECT id, name, description FROM departments WHERE id = ?";

    private static final String SQL_SELECT_ALL =
            "SELECT id, name, description FROM departments ORDER BY id ASC";

    private static final String SQL_INSERT =
            "INSERT INTO departments (name, description) VALUES (?, ?)";

    private static final String SQL_UPDATE =
            "UPDATE departments SET name = ?, description = ? WHERE id = ?";

    private static final String SQL_DELETE =
            "DELETE FROM departments WHERE id = ?";

    @Override
    public Department findById(Integer id) {
        if (id == null) {
            return null;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_BY_ID)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToDepartment(rs);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding department by id: " + id, e);
        }
        return null;
    }

    @Override
    public List<Department> findAll() {
        List<Department> departments = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                departments.add(mapRowToDepartment(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving all departments", e);
        }
        return departments;
    }

    @Override
    public boolean save(Department department) {
        if (department == null) {
            return false;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, department.getName());
            ps.setString(2, department.getDescription());

            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        department.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saving department: " + department.getName(), e);
        }
        return false;
    }

    @Override
    public boolean update(Department department) {
        if (department == null || department.getId() == null) {
            return false;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {

            ps.setString(1, department.getName());
            ps.setString(2, department.getDescription());
            ps.setInt(3, department.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating department ID: " + department.getId(), e);
        }
        return false;
    }

    @Override
    public boolean delete(Integer id) {
        if (id == null) {
            return false;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error deleting department ID: " + id, e);
        }
        return false;
    }

    private Department mapRowToDepartment(ResultSet rs) throws SQLException {
        Integer id = rs.getInt("id");
        String name = rs.getString("name");
        String description = rs.getString("description");
        return new Department(id, name, description);
    }
}
