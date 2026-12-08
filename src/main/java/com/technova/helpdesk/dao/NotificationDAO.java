package com.technova.helpdesk.dao;

import com.technova.helpdesk.model.Notification;

import java.util.List;

/**
 * Data Access Object interface for {@link Notification} entities.
 */
public interface NotificationDAO {

    /**
     * Retrieves all notifications sent to a specific user.
     *
     * @param userId user ID
     * @return list of Notification entities ordered by creation date descending
     */
    List<Notification> findByUserId(Long userId);

    /**
     * Retrieves only unread notifications for a specific user.
     *
     * @param userId user ID
     * @return list of unread Notification entities
     */
    List<Notification> findUnreadByUserId(Long userId);

    /**
     * Saves a new notification.
     *
     * @param notification entity to save
     * @return true if inserted, false otherwise
     */
    boolean save(Notification notification);

    /**
     * Marks a notification as read.
     *
     * @param id notification ID
     * @return true if updated, false otherwise
     */
    boolean markAsRead(Long id);

    boolean markAsReadForUser(Long id, Long userId);

    /**
     * Deletes a notification by ID.
     *
     * @param id notification ID
     * @return true if deleted, false otherwise
     */
    boolean delete(Long id);
}
