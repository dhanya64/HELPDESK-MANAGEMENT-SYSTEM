package com.technova.helpdesk.util;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.ResourceBundle;

public final class Localization {
    private Localization() {
    }

    public static String message(String key, String language, Object... arguments) {
        Locale locale = "ta".equals(language) ? Locale.forLanguageTag("ta") : Locale.ENGLISH;
        ResourceBundle bundle = ResourceBundle.getBundle("messages", locale);
        String pattern = bundle.getString(key);
        return arguments.length == 0 ? pattern : new MessageFormat(pattern, locale).format(arguments);
    }
}
