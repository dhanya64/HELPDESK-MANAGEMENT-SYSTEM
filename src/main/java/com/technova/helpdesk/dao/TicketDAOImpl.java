package com.technova.helpdesk.dao;

import com.technova.helpdesk.model.Ticket;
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
 * JDBC implementation of {@link TicketDAO}.
 */
public class TicketDAOImpl implements TicketDAO {

    private static final Logger LOGGER = Logger.getLogger(TicketDAOImpl.class.getName());

    private static final String SQL_SELECT_BY_ID =
            "SELECT id, customer_id, assigned_engineer_id, subject, description, category, location, other_category_description, estimated_min_hours, estimated_max_hours, expected_resolution_at, priority, status, created_at, updated_at, resolved_at, closed_at FROM tickets WHERE id = ?";

    private static final String SQL_SELECT_ALL =
            "SELECT id, customer_id, assigned_engineer_id, subject, description, category, location, other_category_description, estimated_min_hours, estimated_max_hours, expected_resolution_at, priority, status, created_at, updated_at, resolved_at, closed_at FROM tickets ORDER BY created_at DESC";

    private static final String SQL_SELECT_BY_CUSTOMER =
            "SELECT id, customer_id, assigned_engineer_id, subject, description, category, location, other_category_description, estimated_min_hours, estimated_max_hours, expected_resolution_at, priority, status, created_at, updated_at, resolved_at, closed_at FROM tickets WHERE customer_id = ? ORDER BY created_at DESC";

    private static final String SQL_SELECT_BY_ENGINEER =
            "SELECT id, customer_id, assigned_engineer_id, subject, description, category, location, other_category_description, estimated_min_hours, estimated_max_hours, expected_resolution_at, priority, status, created_at, updated_at, resolved_at, closed_at FROM tickets WHERE assigned_engineer_id = ? ORDER BY created_at DESC";

    private static final String SQL_SELECT_BY_STATUS =
            "SELECT id, customer_id, assigned_engineer_id, subject, description, category, location, other_category_description, estimated_min_hours, estimated_max_hours, expected_resolution_at, priority, status, created_at, updated_at, resolved_at, closed_at FROM tickets WHERE status = ? ORDER BY created_at DESC";

    private static final String SQL_SELECT_BY_PRIORITY =
            "SELECT id, customer_id, assigned_engineer_id, subject, description, category, location, other_category_description, estimated_min_hours, estimated_max_hours, expected_resolution_at, priority, status, created_at, updated_at, resolved_at, closed_at FROM tickets WHERE priority = ? ORDER BY created_at DESC";

    private static final String SQL_INSERT =
            "INSERT INTO tickets (customer_id, assigned_engineer_id, subject, description, category, location, other_category_description, estimated_min_hours, estimated_max_hours, expected_resolution_at, priority, status, created_at, updated_at, resolved_at, closed_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
            "UPDATE tickets SET customer_id = ?, assigned_engineer_id = ?, subject = ?, description = ?, category = ?, location = ?, other_category_description = ?, estimated_min_hours = ?, estimated_max_hours = ?, expected_resolution_at = ?, priority = ?, status = ?, updated_at = ?, resolved_at = ?, closed_at = ? WHERE id = ?";

    private static final String SQL_DELETE =
            "DELETE FROM tickets WHERE id = ?";

    private static final String SQL_ASSIGN_ENGINEER =
            "UPDATE tickets SET assigned_engineer_id = ?, updated_at = NOW() WHERE id = ?";

    private static final String SQL_UPDATE_STATUS =
            "UPDATE tickets SET status = ?, updated_at = NOW(), " +
            "resolved_at = CASE WHEN ? = 'RESOLVED' AND resolved_at IS NULL THEN NOW() ELSE resolved_at END, " +
            "closed_at = CASE WHEN ? = 'CLOSED' AND closed_at IS NULL THEN NOW() ELSE closed_at END " +
            "WHERE id = ?";

    private static final String SQL_UPDATE_STATUS_FOR_ENGINEER =
            "UPDATE tickets SET status = ?, updated_at = NOW(), " +
            "resolved_at = CASE WHEN ? = 'RESOLVED' AND resolved_at IS NULL THEN NOW() " +
            "WHEN ? IN ('OPEN', 'NEW', 'IN_PROGRESS') AND status IN ('RESOLVED', 'CLOSED') THEN NULL " +
            "ELSE resolved_at END, " +
            "closed_at = CASE WHEN ? = 'CLOSED' AND closed_at IS NULL THEN NOW() " +
            "WHEN ? IN ('OPEN', 'NEW', 'IN_PROGRESS') AND status IN ('RESOLVED', 'CLOSED') THEN NULL " +
            "ELSE closed_at END " +
            "WHERE id = ? AND assigned_engineer_id = ? AND status = ?";

    private static final String SQL_UPDATE_ESTIMATE_FOR_ENGINEER =
            "UPDATE tickets SET estimated_min_hours = ?, estimated_max_hours = ?, " +
            "expected_resolution_at = ?, updated_at = NOW() WHERE id = ? AND assigned_engineer_id = ?";

    @Override
    public Ticket findById(Long id) {
        if (id == null) {
            return null;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_BY_ID)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToTicket(rs);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding ticket by id: " + id, e);
        }
        return null;
    }

    @Override
    public List<Ticket> findAll() {
        List<Ticket> tickets = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                tickets.add(mapRowToTicket(rs));
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error retrieving all tickets", e);
        }
        return tickets;
    }

    @Override
    public List<Ticket> findByCustomerId(Long customerId) {
        List<Ticket> tickets = new ArrayList<>();
        if (customerId == null) {
            return tickets;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_BY_CUSTOMER)) {

            ps.setLong(1, customerId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tickets.add(mapRowToTicket(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding tickets for customer ID: " + customerId, e);
        }
        return tickets;
    }

    @Override
    public List<Ticket> findByEngineerId(Long engineerId) {
        List<Ticket> tickets = new ArrayList<>();
        if (engineerId == null) {
            return tickets;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_BY_ENGINEER)) {

            ps.setLong(1, engineerId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tickets.add(mapRowToTicket(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding tickets for engineer ID: " + engineerId, e);
        }
        return tickets;
    }

    @Override
    public List<Ticket> findByStatus(String status) {
        List<Ticket> tickets = new ArrayList<>();
        if (status == null || status.trim().isEmpty()) {
            return tickets;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_BY_STATUS)) {

            ps.setString(1, status.trim().toUpperCase());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tickets.add(mapRowToTicket(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding tickets by status: " + status, e);
        }
        return tickets;
    }

    @Override
    public List<Ticket> findByPriority(String priority) {
        List<Ticket> tickets = new ArrayList<>();
        if (priority == null || priority.trim().isEmpty()) {
            return tickets;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_BY_PRIORITY)) {

            ps.setString(1, priority.trim().toUpperCase());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tickets.add(mapRowToTicket(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding tickets by priority: " + priority, e);
        }
        return tickets;
    }

    @Override
    public boolean save(Ticket ticket) {
        if (ticket == null) {
            return false;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, ticket.getCustomerId());

            if (ticket.getAssignedEngineerId() != null) {
                ps.setLong(2, ticket.getAssignedEngineerId());
            } else {
                ps.setNull(2, java.sql.Types.BIGINT);
            }

            ps.setString(3, ticket.getSubject());
            ps.setString(4, ticket.getDescription());
            ps.setString(5, ticket.getCategory());
            ps.setString(6, ticket.getLocation());
            ps.setString(7, ticket.getOtherCategoryDescription());
            ps.setBigDecimal(8, ticket.getEstimatedMinHours());
            ps.setBigDecimal(9, ticket.getEstimatedMaxHours());
            setTimestamp(ps, 10, ticket.getExpectedResolutionAt());
            ps.setString(11, ticket.getPriority());
            ps.setString(12, ticket.getStatus() != null ? ticket.getStatus() : "OPEN");

            LocalDateTime createdAt = ticket.getCreatedAt() != null ? ticket.getCreatedAt() : LocalDateTime.now();
            LocalDateTime updatedAt = ticket.getUpdatedAt() != null ? ticket.getUpdatedAt() : createdAt;
            ps.setTimestamp(13, Timestamp.valueOf(createdAt));
            ps.setTimestamp(14, Timestamp.valueOf(updatedAt));

            if (ticket.getResolvedAt() != null) {
                ps.setTimestamp(15, Timestamp.valueOf(ticket.getResolvedAt()));
            } else {
                ps.setNull(15, java.sql.Types.TIMESTAMP);
            }

            if (ticket.getClosedAt() != null) {
                ps.setTimestamp(16, Timestamp.valueOf(ticket.getClosedAt()));
            } else {
                ps.setNull(16, java.sql.Types.TIMESTAMP);
            }

            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        ticket.setId(generatedKeys.getLong(1));
                    }
                }
                ticket.setCreatedAt(createdAt);
                ticket.setUpdatedAt(updatedAt);
                return true;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saving ticket: " + ticket.getSubject(), e);
        }
        return false;
    }

    @Override
    public boolean update(Ticket ticket) {
        if (ticket == null || ticket.getId() == null) {
            return false;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {

            ps.setLong(1, ticket.getCustomerId());

            if (ticket.getAssignedEngineerId() != null) {
                ps.setLong(2, ticket.getAssignedEngineerId());
            } else {
                ps.setNull(2, java.sql.Types.BIGINT);
            }

            ps.setString(3, ticket.getSubject());
            ps.setString(4, ticket.getDescription());
            ps.setString(5, ticket.getCategory());
            ps.setString(6, ticket.getLocation());
            ps.setString(7, ticket.getOtherCategoryDescription());
            ps.setBigDecimal(8, ticket.getEstimatedMinHours());
            ps.setBigDecimal(9, ticket.getEstimatedMaxHours());
            setTimestamp(ps, 10, ticket.getExpectedResolutionAt());
            ps.setString(11, ticket.getPriority());
            ps.setString(12, ticket.getStatus());

            LocalDateTime updatedAt = LocalDateTime.now();
            ps.setTimestamp(13, Timestamp.valueOf(updatedAt));

            if (ticket.getResolvedAt() != null) {
                ps.setTimestamp(14, Timestamp.valueOf(ticket.getResolvedAt()));
            } else {
                ps.setNull(14, java.sql.Types.TIMESTAMP);
            }

            if (ticket.getClosedAt() != null) {
                ps.setTimestamp(15, Timestamp.valueOf(ticket.getClosedAt()));
            } else {
                ps.setNull(15, java.sql.Types.TIMESTAMP);
            }

            ps.setLong(16, ticket.getId());

            boolean success = ps.executeUpdate() > 0;
            if (success) {
                ticket.setUpdatedAt(updatedAt);
            }
            return success;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating ticket ID: " + ticket.getId(), e);
        }
        return false;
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
            LOGGER.log(Level.SEVERE, "Error deleting ticket ID: " + id, e);
        }
        return false;
    }

    @Override
    public boolean assignEngineer(Long ticketId, Long engineerId) {
        if (ticketId == null) {
            return false;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_ASSIGN_ENGINEER)) {

            if (engineerId != null) {
                ps.setLong(1, engineerId);
            } else {
                ps.setNull(1, java.sql.Types.BIGINT);
            }

            ps.setLong(2, ticketId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error assigning engineer " + engineerId + " to ticket " + ticketId, e);
        }
        return false;
    }

    @Override
    public boolean updateStatus(Long ticketId, String status) {
        if (ticketId == null || status == null || status.trim().isEmpty()) {
            return false;
        }

        String normalizedStatus = status.trim().toUpperCase();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_STATUS)) {

            ps.setString(1, normalizedStatus);
            ps.setString(2, normalizedStatus);
            ps.setString(3, normalizedStatus);
            ps.setLong(4, ticketId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating status for ticket ID: " + ticketId, e);
        }
        return false;
    }

    @Override
    public boolean updateStatusForEngineer(Long ticketId, Long engineerId, String expectedStatus, String newStatus) {
        if (ticketId == null || engineerId == null || expectedStatus == null || newStatus == null) {
            return false;
        }
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_STATUS_FOR_ENGINEER)) {
            ps.setString(1, newStatus);
            ps.setString(2, newStatus);
            ps.setString(3, newStatus);
            ps.setString(4, newStatus);
            ps.setString(5, newStatus);
            ps.setLong(6, ticketId);
            ps.setLong(7, engineerId);
            ps.setString(8, expectedStatus);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating ticket status for Engineer. Ticket ID: " + ticketId, e);
            return false;
        }
    }

    @Override
    public boolean updateEstimateForEngineer(Long ticketId, Long engineerId,
                                             java.math.BigDecimal minHours, java.math.BigDecimal maxHours,
                                             LocalDateTime expectedResolutionAt) {
        if (ticketId == null || engineerId == null || minHours == null || maxHours == null
                || expectedResolutionAt == null) {
            return false;
        }
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_UPDATE_ESTIMATE_FOR_ENGINEER)) {
            statement.setBigDecimal(1, minHours);
            statement.setBigDecimal(2, maxHours);
            statement.setTimestamp(3, Timestamp.valueOf(expectedResolutionAt));
            statement.setLong(4, ticketId);
            statement.setLong(5, engineerId);
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating ticket estimate. Ticket ID: " + ticketId, e);
            return false;
        }
    }

    private Ticket mapRowToTicket(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        Long customerId = rs.getLong("customer_id");

        long engIdVal = rs.getLong("assigned_engineer_id");
        Long assignedEngineerId = rs.wasNull() ? null : engIdVal;

        String subject = rs.getString("subject");
        String description = rs.getString("description");
        String category = rs.getString("category");
        String priority = rs.getString("priority");
        String status = rs.getString("status");

        Timestamp createdTs = rs.getTimestamp("created_at");
        LocalDateTime createdAt = createdTs != null ? createdTs.toLocalDateTime() : null;

        Timestamp updatedTs = rs.getTimestamp("updated_at");
        LocalDateTime updatedAt = updatedTs != null ? updatedTs.toLocalDateTime() : null;

        Timestamp resolvedTs = rs.getTimestamp("resolved_at");
        LocalDateTime resolvedAt = resolvedTs != null ? resolvedTs.toLocalDateTime() : null;

        Timestamp closedTs = rs.getTimestamp("closed_at");
        LocalDateTime closedAt = closedTs != null ? closedTs.toLocalDateTime() : null;

        Ticket ticket = new Ticket(id, customerId, assignedEngineerId, subject, description,
                category, priority, status, createdAt, updatedAt, resolvedAt, closedAt);
        ticket.setLocation(rs.getString("location"));
        ticket.setOtherCategoryDescription(rs.getString("other_category_description"));
        ticket.setEstimatedMinHours(rs.getBigDecimal("estimated_min_hours"));
        ticket.setEstimatedMaxHours(rs.getBigDecimal("estimated_max_hours"));
        Timestamp expectedTs = rs.getTimestamp("expected_resolution_at");
        ticket.setExpectedResolutionAt(expectedTs == null ? null : expectedTs.toLocalDateTime());
        return ticket;
    }

    private void setTimestamp(PreparedStatement statement, int index, LocalDateTime value) throws SQLException {
        if (value == null) {
            statement.setNull(index, java.sql.Types.TIMESTAMP);
        } else {
            statement.setTimestamp(index, Timestamp.valueOf(value));
        }
    }
}
