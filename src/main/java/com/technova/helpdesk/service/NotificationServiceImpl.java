package com.technova.helpdesk.service;

import com.technova.helpdesk.dao.NotificationDAO;
import com.technova.helpdesk.dao.NotificationDAOImpl;
import com.technova.helpdesk.exception.ServiceException;
import com.technova.helpdesk.model.Notification;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Business logic implementation of {@link NotificationService}.
 */
public class NotificationServiceImpl implements NotificationService {

    private final NotificationDAO notificationDAO;

    /**
     * Constructor injection for NotificationDAO.
     *
     * @param notificationDAO Data access object for notification operations
     */
    public NotificationServiceImpl(NotificationDAO notificationDAO) {
        this.notificationDAO = notificationDAO;
    }

    /**
     * Default constructor for standard Servlet lifecycle usage.
     */
    public NotificationServiceImpl() {
        this(new NotificationDAOImpl());
    }

    @Override
    public boolean createNotification(Notification notification) {
        if (notification == null) {
            throw new ServiceException("Notification cannot be null.");
        }
        if (notification.getUserId() == null) {
            throw new ServiceException("Notification must target a valid user ID.");
        }
        if (notification.getMessage() == null || notification.getMessage().trim().isEmpty()) {
            throw new ServiceException("Notification message cannot be empty.");
        }

        notification.setMessage(notification.getMessage().trim());
        if (notification.getType() == null || notification.getType().trim().isEmpty()) {
            notification.setType("INFO");
        } else {
            notification.setType(notification.getType().trim().toUpperCase());
        }

        if (notification.getCreatedAt() == null) {
            notification.setCreatedAt(LocalDateTime.now());
        }

        return notificationDAO.save(notification);
    }

    @Override
    public List<Notification> getUserNotifications(Long userId) {
        if (userId == null) {
            return List.of();
        }
        return notificationDAO.findByUserId(userId);
    }

    @Override
    public List<Notification> getUnreadNotifications(Long userId) {
        if (userId == null) {
            return List.of();
        }
        return notificationDAO.findUnreadByUserId(userId);
    }

    @Override
    public boolean markNotificationAsRead(Long id) {
        if (id == null) {
            throw new ServiceException("Notification ID is required to mark as read.");
        }
        return notificationDAO.markAsRead(id);
    }

    @Override
    public boolean markNotificationAsRead(Long id, Long userId) {
        if (id == null || userId == null) {
            throw new ServiceException("Notification and user IDs are required.");
        }
        return notificationDAO.markAsReadForUser(id, userId);
    }

    @Override
    public boolean deleteNotification(Long id) {
        if (id == null) {
            throw new ServiceException("Cannot delete notification without an ID.");
        }
        return notificationDAO.delete(id);
    }
}
