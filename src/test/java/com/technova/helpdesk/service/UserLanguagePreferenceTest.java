package com.technova.helpdesk.service;

import com.technova.helpdesk.dao.UserDAO;
import com.technova.helpdesk.exception.ServiceException;
import org.junit.jupiter.api.Test;

import java.util.ResourceBundle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class UserLanguagePreferenceTest {

    @Test
    void persistsSupportedLanguagePreferences() {
        UserDAO userDAO = mock(UserDAO.class);
        UserService service = new UserServiceImpl(userDAO);

        service.updatePreferredLanguage(21L, "ta");

        verify(userDAO).updatePreferredLanguage(21L, "ta");
    }

    @Test
    void rejectsUnsupportedLanguageCodes() {
        UserDAO userDAO = mock(UserDAO.class);
        UserService service = new UserServiceImpl(userDAO);

        assertThrows(ServiceException.class, () -> service.updatePreferredLanguage(21L, "fr"));
    }

    @Test
    void tamilMessagesAreLoadedAsUtf8ResourceBundleValues() {
        ResourceBundle tamil = ResourceBundle.getBundle("messages", java.util.Locale.forLanguageTag("ta"));

        assertEquals("விருப்பமான மொழி", tamil.getString("language.label"));
        assertEquals("முகப்புப் பலகை", tamil.getString("nav.dashboard"));
    }
}
