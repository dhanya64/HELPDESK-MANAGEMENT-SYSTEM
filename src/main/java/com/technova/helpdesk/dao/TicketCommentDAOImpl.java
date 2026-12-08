package com.technova.helpdesk.dao;

import com.technova.helpdesk.model.TicketComment;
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
 * JDBC implementation of {@link TicketCommentDAO}.
 */
public class TicketCommentDAOImpl implements TicketCommentDAO {

    private static final Logger LOGGER = Logger.getLogger(TicketCommentDAOImpl.class.getName());

    private static final String SQL_SELECT_BY_TICKET_ID =
            "SELECT id, ticket_id, user_id, comment, created_at FROM ticket_comments WHERE ticket_id = ? ORDER BY created_at ASC";

    private static final String SQL_INSERT =
            "INSERT INTO ticket_comments (ticket_id, user_id, comment, created_at) VALUES (?, ?, ?, ?)";

    private static final String SQL_DELETE =
            "DELETE FROM ticket_comments WHERE id = ?";

    @Override
    public List<TicketComment> findByTicketId(Long ticketId) {
        List<TicketComment> comments = new ArrayList<>();
        if (ticketId == null) {
            return comments;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_BY_TICKET_ID)) {

            ps.setLong(1, ticketId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    comments.add(mapRowToComment(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding comments for ticket ID: " + ticketId, e);
        }
        return comments;
    }

    @Override
    public boolean save(TicketComment comment) {
        if (comment == null) {
            return false;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, comment.getTicketId());
            ps.setLong(2, comment.getUserId());
            ps.setString(3, comment.getComment());

            LocalDateTime createdAt = comment.getCreatedAt() != null ? comment.getCreatedAt() : LocalDateTime.now();
            ps.setTimestamp(4, Timestamp.valueOf(createdAt));

            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        comment.setId(generatedKeys.getLong(1));
                    }
                }
                comment.setCreatedAt(createdAt);
                return true;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saving ticket comment for ticket ID: " + comment.getTicketId(), e);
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
            LOGGER.log(Level.SEVERE, "Error deleting ticket comment ID: " + id, e);
        }
        return false;
    }

    private TicketComment mapRowToComment(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        Long ticketId = rs.getLong("ticket_id");
        Long userId = rs.getLong("user_id");
        String comment = rs.getString("comment");

        Timestamp createdTs = rs.getTimestamp("created_at");
        LocalDateTime createdAt = createdTs != null ? createdTs.toLocalDateTime() : null;

        return new TicketComment(id, ticketId, userId, comment, createdAt);
    }
}
