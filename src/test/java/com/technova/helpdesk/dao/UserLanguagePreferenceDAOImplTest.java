package com.technova.helpdesk.dao;

import com.technova.helpdesk.util.DBConnection;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.sql.Connection;
import java.sql.PreparedStatement;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserLanguagePreferenceDAOImplTest {

    @Test
    void updatesPreferredLanguageColumnForExistingMySqlUser() throws Exception {
        Connection connection = mock(Connection.class);
        PreparedStatement statement = mock(PreparedStatement.class);
        when(connection.prepareStatement("UPDATE users SET preferred_language = ? WHERE id = ?"))
                .thenReturn(statement);
        when(statement.executeUpdate()).thenReturn(1);

        try (MockedStatic<DBConnection> dbConnection = mockStatic(DBConnection.class)) {
            dbConnection.when(DBConnection::getConnection).thenReturn(connection);

            assertTrue(new UserDAOImpl().updatePreferredLanguage(34L, "ta"));
        }

        verify(statement).setString(1, "ta");
        verify(statement).setLong(2, 34L);
        verify(statement).executeUpdate();
    }
}
