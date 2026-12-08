package com.technova.helpdesk.dao;

import com.technova.helpdesk.exception.DAOException;
import com.technova.helpdesk.model.Notification;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertThrows;

class NotificationDAOImplTest {

    @Test
    void notificationLookupSurfacesDatabaseConnectionFailure() {
        NotificationDAOImpl dao = new NotificationDAOImpl(() -> {
            throw new SQLException("database unavailable");
        });

        assertThrows(DAOException.class, () -> dao.findByUserId(7L));
    }

    @Test
    void unreadLookupSurfacesDatabaseConnectionFailure() {
        NotificationDAOImpl dao = new NotificationDAOImpl(() -> {
            throw new SQLException("database unavailable");
        });

        assertThrows(DAOException.class, () -> dao.findUnreadByUserId(7L));
    }

    @Test
    void notificationInsertSurfacesDatabaseConnectionFailure() {
        NotificationDAOImpl dao = new NotificationDAOImpl(() -> {
            throw new SQLException("database unavailable");
        });

        assertThrows(DAOException.class,
                () -> dao.save(new Notification(7L, "Ticket update", "TICKET")));
    }
}
