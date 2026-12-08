package com.technova.helpdesk.service;

import com.technova.helpdesk.model.FAQ;
import com.technova.helpdesk.util.Localization;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Answers helpdesk questions from the FAQ knowledge base, with a built-in fallback.
 * This service does not connect to a generative AI provider.
 */
public class FaqAssistantService {

    private static final int MAX_QUESTION_LENGTH = 500;
    private static final int MINIMUM_FAQ_MATCH_SCORE = 2;
    private static final Pattern NON_LETTER = Pattern.compile("[^a-z0-9]+");
    private static final Pattern NON_UNICODE_LETTER = Pattern.compile("[^\\p{L}\\p{N}]+");
    private static final Set<String> IGNORED_WORDS = Set.of(
            "a", "an", "and", "can", "do", "for", "how", "i", "in", "is", "it",
            "me", "my", "of", "the", "to", "what", "when", "where", "with"
    );
    private static final List<String> SUGGESTED_QUESTIONS = List.of(
            "How do I create a ticket?",
            "How can I check my ticket status?",
            "How long does ticket resolution take?",
            "How do I contact a support engineer?",
            "How can I reset my password?"
    );

    private final FAQService faqService;

    public FaqAssistantService() {
        this(new FAQServiceImpl());
    }

    public FaqAssistantService(FAQService faqService) {
        this.faqService = faqService;
    }

    public List<String> getSuggestedQuestions() {
        return SUGGESTED_QUESTIONS;
    }

    public List<String> getSuggestedQuestions(String language) {
        if (!"ta".equals(language)) {
            return SUGGESTED_QUESTIONS;
        }
        return List.of(
                Localization.message("assistant.suggestion.create", language),
                Localization.message("assistant.suggestion.status", language),
                Localization.message("assistant.suggestion.resolution", language),
                Localization.message("assistant.suggestion.engineer", language),
                Localization.message("assistant.suggestion.password", language));
    }

    public String getAnswer(String question) {
        return getAnswer(question, "en");
    }

    public String getAnswer(String question, String language) {
        String supportedLanguage = "ta".equals(language) ? "ta" : "en";
        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException(Localization.message("assistant.error.empty", supportedLanguage));
        }
        if (question.length() > MAX_QUESTION_LENGTH) {
            throw new IllegalArgumentException(Localization.message("assistant.error.long", supportedLanguage));
        }

        Set<String> questionTerms = terms(question, supportedLanguage);
        FAQ bestMatch = null;
        int bestScore = 0;
        for (FAQ faq : faqService.getFAQsByLanguage(supportedLanguage)) {
            int score = overlap(questionTerms, terms(faq.getQuestion(), supportedLanguage));
            if (score > bestScore) {
                bestMatch = faq;
                bestScore = score;
            }
        }
        if (bestMatch != null && bestScore >= MINIMUM_FAQ_MATCH_SCORE) {
            return bestMatch.getAnswer();
        }

        return fallbackAnswer(questionTerms, question, supportedLanguage);
    }

    private Set<String> terms(String text, String language) {
        Pattern delimiter = "ta".equals(language) ? NON_UNICODE_LETTER : NON_LETTER;
        Locale locale = Locale.forLanguageTag(language);
        return delimiter.splitAsStream(text.toLowerCase(locale))
                .filter(term -> !term.isBlank() && ("ta".equals(language) || !IGNORED_WORDS.contains(term)))
                .map(term -> "ta".equals(language) ? term : canonicalTerm(term))
                .collect(Collectors.toSet());
    }

    private String canonicalTerm(String term) {
        return switch (term) {
            case "create", "submit", "raise", "open" -> "create";
            case "check", "track", "progress", "status" -> "status";
            case "engineers" -> "engineer";
            case "tickets" -> "ticket";
            default -> term;
        };
    }

    private int overlap(Set<String> questionTerms, Set<String> faqTerms) {
        int score = 0;
        for (String term : questionTerms) {
            if (faqTerms.contains(term)) {
                score++;
            }
        }
        return score;
    }

    private String fallbackAnswer(Set<String> questionTerms, String question, String language) {
        String normalizedQuestion = question.toLowerCase(Locale.forLanguageTag(language));
        if (questionTerms.contains("password") || questionTerms.contains("reset") || questionTerms.contains("forgot")
                || normalizedQuestion.contains("கடவுச்சொல்") || normalizedQuestion.contains("மீட்டமை")) {
            return Localization.message("assistant.answer.password", language);
        }
        if (questionTerms.contains("resolution") || questionTerms.contains("resolve")
                || questionTerms.contains("long") || questionTerms.contains("time")
                || normalizedQuestion.contains("தீர்வு") || normalizedQuestion.contains("எவ்வளவு நேரம்")) {
            return Localization.message("assistant.answer.resolution", language);
        }
        if (questionTerms.contains("engineer") || questionTerms.contains("contact")
                || normalizedQuestion.contains("பொறியாளர்") || normalizedQuestion.contains("தொடர்பு")) {
            return Localization.message("assistant.answer.engineer", language);
        }
        if ((questionTerms.contains("ticket") && questionTerms.contains("status"))
                || (normalizedQuestion.contains("டிக்கெட்") && normalizedQuestion.contains("நிலை"))) {
            return Localization.message("assistant.answer.status", language);
        }
        if ((questionTerms.contains("ticket") && questionTerms.contains("create"))
                || (normalizedQuestion.contains("டிக்கெட்") && normalizedQuestion.contains("உருவாக்கு"))) {
            return Localization.message("assistant.answer.create", language);
        }
        return Localization.message("assistant.answer.fallback", language);
    }
}
