package com.technova.helpdesk.service;

import com.technova.helpdesk.model.Notification;

import java.util.List;

/**
 * Service interface defining business logic operations for User Notifications.
 */
public interface NotificationService {

    /**
     * Creates and dispatches a notification to a user.
     *
     * @param notification notification entity to save
     * @return true if created, false otherwise
     */
    boolean createNotification(Notification notification);

    /**
     * Retrieves all notifications for a user in reverse chronological order.
     *
     * @param userId user ID
     * @return list of Notification entities
     */
    List<Notification> getUserNotifications(Long userId);

    /**
     * Retrieves only unread notifications for a user.
     *
     * @param userId user ID
     * @return list of unread Notification entities
     */
    List<Notification> getUnreadNotifications(Long userId);

    /**
     * Marks a notification as read.
     *
     * @param id notification ID
     * @return true if marked, false otherwise
     */
    boolean markNotificationAsRead(Long id);

    boolean markNotificationAsRead(Long id, Long userId);

    /**
     * Deletes a notification by ID.
     *
     * @param id notification ID
     * @return true if deleted, false otherwise
     */
    boolean deleteNotification(Long id);
}
