package com.technova.helpdesk.dao;

import com.technova.helpdesk.model.Feedback;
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
 * JDBC implementation of {@link FeedbackDAO}.
 */
public class FeedbackDAOImpl implements FeedbackDAO {

    private static final Logger LOGGER = Logger.getLogger(FeedbackDAOImpl.class.getName());

    private static final String SQL_SELECT_BY_TICKET_ID =
            "SELECT id, ticket_id, customer_id, rating, comments, created_at FROM feedback WHERE ticket_id = ?";

    private static final String SQL_SELECT_BY_CUSTOMER_ID =
            "SELECT id, ticket_id, customer_id, rating, comments, created_at FROM feedback WHERE customer_id = ? ORDER BY created_at DESC";

    private static final String SQL_INSERT =
            "INSERT INTO feedback (ticket_id, customer_id, rating, comments, created_at) VALUES (?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
            "UPDATE feedback SET rating = ?, comments = ? WHERE id = ?";

    @Override
    public Feedback findByTicketId(Long ticketId) {
        if (ticketId == null) {
            return null;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_BY_TICKET_ID)) {

            ps.setLong(1, ticketId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToFeedback(rs);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding feedback for ticket ID: " + ticketId, e);
        }
        return null;
    }

    @Override
    public List<Feedback> findByCustomerId(Long customerId) {
        List<Feedback> feedbackList = new ArrayList<>();
        if (customerId == null) {
            return feedbackList;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_BY_CUSTOMER_ID)) {

            ps.setLong(1, customerId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    feedbackList.add(mapRowToFeedback(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding feedback for customer ID: " + customerId, e);
        }
        return feedbackList;
    }

    @Override
    public boolean save(Feedback feedback) {
        if (feedback == null) {
            return false;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, feedback.getTicketId());
            ps.setLong(2, feedback.getCustomerId());
            ps.setInt(3, feedback.getRating());
            ps.setString(4, feedback.getComments());

            LocalDateTime createdAt = feedback.getCreatedAt() != null ? feedback.getCreatedAt() : LocalDateTime.now();
            ps.setTimestamp(5, Timestamp.valueOf(createdAt));

            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        feedback.setId(generatedKeys.getLong(1));
                    }
                }
                feedback.setCreatedAt(createdAt);
                return true;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saving feedback for ticket ID: " + feedback.getTicketId(), e);
        }
        return false;
    }

    @Override
    public boolean update(Feedback feedback) {
        if (feedback == null || feedback.getId() == null) {
            return false;
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {

            ps.setInt(1, feedback.getRating());
            ps.setString(2, feedback.getComments());
            ps.setLong(3, feedback.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating feedback ID: " + feedback.getId(), e);
        }
        return false;
    }

    private Feedback mapRowToFeedback(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        Long ticketId = rs.getLong("ticket_id");
        Long customerId = rs.getLong("customer_id");
        int rating = rs.getInt("rating");
        String comments = rs.getString("comments");

        Timestamp createdTs = rs.getTimestamp("created_at");
        LocalDateTime createdAt = createdTs != null ? createdTs.toLocalDateTime() : null;

        return new Feedback(id, ticketId, customerId, rating, comments, createdAt);
    }
}
