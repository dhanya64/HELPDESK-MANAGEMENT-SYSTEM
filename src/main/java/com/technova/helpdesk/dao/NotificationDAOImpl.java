package com.technova.helpdesk.dao;

import com.technova.helpdesk.exception.DAOException;
import com.technova.helpdesk.model.Notification;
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
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * JDBC implementation of {@link NotificationDAO}.
 */
public class NotificationDAOImpl implements NotificationDAO {

    private static final Logger LOGGER = Logger.getLogger(NotificationDAOImpl.class.getName());

    private static final String SQL_SELECT_BY_USER_ID =
            "SELECT id, user_id, message, type, is_read, created_at FROM notifications WHERE user_id = ? ORDER BY created_at DESC";

    private static final String SQL_SELECT_UNREAD_BY_USER_ID =
            "SELECT id, user_id, message, type, is_read, created_at FROM notifications WHERE user_id = ? AND is_read = FALSE ORDER BY created_at DESC";

    private static final String SQL_INSERT =
            "INSERT INTO notifications (user_id, message, type, is_read, created_at) VALUES (?, ?, ?, ?, ?)";

    private static final String SQL_MARK_AS_READ =
            "UPDATE notifications SET is_read = TRUE WHERE id = ?";

    private static final String SQL_MARK_AS_READ_FOR_USER =
            "UPDATE notifications SET is_read = TRUE WHERE id = ? AND user_id = ?";

    private static final String SQL_DELETE =
            "DELETE FROM notifications WHERE id = ?";

    private final ConnectionFactory connectionFactory;

    public NotificationDAOImpl() {
        this(DBConnection::getConnection);
    }

    public NotificationDAOImpl(ConnectionFactory connectionFactory) {
        this.connectionFactory = Objects.requireNonNull(connectionFactory);
    }

    @Override
    public List<Notification> findByUserId(Long userId) {
        List<Notification> notifications = new ArrayList<>();
        if (userId == null) {
            return notifications;
        }

        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_BY_USER_ID)) {

            ps.setLong(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    notifications.add(mapRowToNotification(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding notifications for user ID: " + userId, e);
            throw new DAOException("Unable to load notifications.", e);
        }
        return notifications;
    }

    @Override
    public List<Notification> findUnreadByUserId(Long userId) {
        List<Notification> notifications = new ArrayList<>();
        if (userId == null) {
            return notifications;
        }

        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT_UNREAD_BY_USER_ID)) {

            ps.setLong(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    notifications.add(mapRowToNotification(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding unread notifications for user ID: " + userId, e);
            throw new DAOException("Unable to load unread notifications.", e);
        }
        return notifications;
    }

    @Override
    public boolean save(Notification notification) {
        if (notification == null) {
            return false;
        }

        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, notification.getUserId());
            ps.setString(2, notification.getMessage());
            ps.setString(3, notification.getType() != null ? notification.getType() : "INFO");
            ps.setBoolean(4, notification.isRead());

            LocalDateTime createdAt = notification.getCreatedAt() != null ? notification.getCreatedAt() : LocalDateTime.now();
            ps.setTimestamp(5, Timestamp.valueOf(createdAt));

            int affectedRows = ps.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        notification.setId(generatedKeys.getLong(1));
                    }
                }
                notification.setCreatedAt(createdAt);
                return true;
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error saving notification for user ID: " + notification.getUserId(), e);
            throw new DAOException("Unable to save notification.", e);
        }
        return false;
    }

    @Override
    public boolean markAsRead(Long id) {
        if (id == null) {
            return false;
        }

        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_MARK_AS_READ)) {

            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error marking notification as read with ID: " + id, e);
            throw new DAOException("Unable to mark notification as read.", e);
        }
    }

    @Override
    public boolean markAsReadForUser(Long id, Long userId) {
        if (id == null || userId == null) {
            return false;
        }
        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_MARK_AS_READ_FOR_USER)) {
            ps.setLong(1, id);
            ps.setLong(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error marking notification as read for user ID: " + userId, e);
            throw new DAOException("Unable to mark notification as read.", e);
        }
    }

    @Override
    public boolean delete(Long id) {
        if (id == null) {
            return false;
        }

        try (Connection conn = connectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {

            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error deleting notification ID: " + id, e);
            throw new DAOException("Unable to delete notification.", e);
        }
    }

    private Notification mapRowToNotification(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        Long userId = rs.getLong("user_id");
        String message = rs.getString("message");
        String type = rs.getString("type");
        boolean isRead = rs.getBoolean("is_read");

        Timestamp createdTs = rs.getTimestamp("created_at");
        LocalDateTime createdAt = createdTs != null ? createdTs.toLocalDateTime() : null;

        return new Notification(id, userId, message, type, isRead, createdAt);
    }
}
