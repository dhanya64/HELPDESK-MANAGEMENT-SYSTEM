package com.technova.helpdesk.web;

import com.technova.helpdesk.servlet.LanguageServlet;
import jakarta.servlet.annotation.WebServlet;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JspTranslationKeyTest {

    private static final Pattern MESSAGE_KEY =
            Pattern.compile("<fmt:message\\b[^>]*\\bkey=\"([^\"]+)\"");

    @Test
    void everyStaticJspMessageKeyExistsInEnglishAndTamilBundles() throws IOException {
        Path webapp = Path.of("src/main/webapp");
        List<Path> translatedPages = new ArrayList<>();
        try (Stream<Path> paths = Files.walk(webapp)) {
            paths.filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".jsp") || path.toString().endsWith(".jspf"))
                    .filter(JspTranslationKeyTest::usesMessageTags)
                    .forEach(translatedPages::add);
        }

        Properties english = loadProperties("src/main/resources/messages_en.properties");
        Properties tamil = loadProperties("src/main/resources/messages_ta.properties");
        List<String> missing = new ArrayList<>();
        for (Path page : translatedPages) {
            String source = Files.readString(page, StandardCharsets.UTF_8);
            Matcher matcher = MESSAGE_KEY.matcher(source);
            while (matcher.find()) {
                String key = matcher.group(1);
                if (!key.contains("${")
                        && (!english.containsKey(key) || !tamil.containsKey(key))) {
                    missing.add(page + " -> " + key);
                }
            }
        }

        assertTrue(missing.isEmpty(), "Missing translation keys: " + missing);
    }

    @Test
    void englishAndTamilBundlesHaveMatchingKeys() throws IOException {
        Properties english = loadProperties("src/main/resources/messages_en.properties");
        Properties tamil = loadProperties("src/main/resources/messages_ta.properties");

        assertEquals(english.stringPropertyNames(), tamil.stringPropertyNames(),
                "English and Tamil message keys must match");
    }

    @Test
    void translatedJspPagesIncludeLocalizationImmediatelyAfterPageDirective() throws IOException {
        Path webapp = Path.of("src/main/webapp");
        List<String> missingIncludes = new ArrayList<>();
        try (Stream<Path> paths = Files.walk(webapp)) {
            paths.filter(path -> path.toString().endsWith(".jsp"))
                    .filter(JspTranslationKeyTest::usesMessageTags)
                    .forEach(path -> {
                        try {
                            List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
                            if (lines.size() < 2 || !lines.get(0).startsWith("<%@ page")
                                    || !lines.get(0).contains("contentType=\"text/html; charset=UTF-8\"")
                                    || !lines.get(0).contains("pageEncoding=\"UTF-8\"")
                                    || !lines.get(1).contains("/WEB-INF/views/common/localization.jspf")) {
                                missingIncludes.add(path.toString());
                            }
                        } catch (IOException e) {
                            throw new IllegalStateException("Unable to read JSP " + path, e);
                        }
                    });
        }

        assertTrue(missingIncludes.isEmpty(),
                "Translated JSPs missing the common localization include: " + missingIncludes);
    }

    @Test
    void sharedLocalizationUsesTheSessionLanguageWithoutWritingIt() throws IOException {
        String fragment = Files.readString(
                Path.of("src/main/webapp/WEB-INF/views/common/localization.jspf"),
                StandardCharsets.UTF_8);

        assertTrue(fragment.contains("${sessionScope.language eq 'ta' ? 'ta' : 'en'}"));
        assertTrue(!fragment.contains("scope=\"session\""));
        assertTrue(fragment.indexOf("<fmt:setLocale") < fragment.indexOf("<fmt:setBundle"));
        assertTrue(fragment.contains("<fmt:setBundle basename=\"messages\" var=\"msg\" />"));
    }

    @Test
    void languageSelectorPostsToMappedContextRelativeServletWithEnglishAndTamilOptions() throws Exception {
        String fragment = Files.readString(
                Path.of("src/main/webapp/WEB-INF/views/common/language-selector.jspf"),
                StandardCharsets.UTF_8);
        WebServlet mapping = LanguageServlet.class.getAnnotation(WebServlet.class);

        assertTrue(fragment.contains("method=\"post\""));
        assertTrue(fragment.contains("action=\"${pageContext.request.contextPath}/language\""));
        assertTrue(fragment.contains("jakarta.servlet.forward.request_uri"));
        assertTrue(!fragment.contains("pageContext.request.requestURI"));
        assertTrue(fragment.contains("name=\"language\""));
        assertTrue(fragment.contains("<option value=\"en\""));
        assertTrue(fragment.contains("key=\"language.english\""));
        assertTrue(fragment.contains("<option value=\"ta\""));
        assertTrue(fragment.contains("key=\"language.tamil\""));
        assertEquals(List.of("/language"), List.of(mapping.urlPatterns()));
    }

    @Test
    void tamilMessagesAreReadAsUtf8() throws IOException {
        Properties tamil = loadProperties("src/main/resources/messages_ta.properties");

        assertEquals("விருப்பமான மொழி", tamil.getProperty("language.label"));
        String source = Files.readString(Path.of("src/main/resources/messages_ta.properties"),
                StandardCharsets.UTF_8);
        assertTrue(source.contains("விருப்பமான மொழி"));
        assertTrue(source.matches("(?s).*\\p{IsTamil}.*"), "Tamil bundle must contain readable Tamil characters");
    }

    private static boolean usesMessageTags(Path path) {
        try {
            return Files.readString(path, StandardCharsets.UTF_8).contains("<fmt:message");
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read JSP " + path, e);
        }
    }

    private static Properties loadProperties(String file) throws IOException {
        Properties properties = new Properties();
        try (var reader = Files.newBufferedReader(Path.of(file), StandardCharsets.UTF_8)) {
            properties.load(reader);
        }
        return properties;
    }
}
