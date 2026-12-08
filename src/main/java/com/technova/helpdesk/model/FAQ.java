package com.technova.helpdesk.model;

import java.time.LocalDateTime;

/**
 * Domain model representing a Frequently Asked Question (FAQ) knowledgebase entry.
 * <p>
 * Helps customers and users resolve common issues independently before raising a ticket.
 * </p>
 */
public class FAQ {

    private Long id;
    private String question;
    private String answer;
    private String category;
    private String language;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * Default no-argument constructor.
     */
    public FAQ() {
    }

    /**
     * Constructor for creating a new FAQ entry.
     */
    public FAQ(String question, String answer, String category, String language) {
        this.question = question;
        this.answer = answer;
        this.category = (category != null && !category.trim().isEmpty()) ? category : "GENERAL";
        this.language = (language != null && !language.trim().isEmpty()) ? language : "en";
        this.createdAt = LocalDateTime.now();
        this.updatedAt = this.createdAt;
    }

    /**
     * Full-field constructor for existing database records.
     */
    public FAQ(Long id, String question, String answer, String category, String language, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.question = question;
        this.answer = answer;
        this.category = category;
        this.language = language;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    // =========================================================================
    // Getters and Setters (Encapsulation)
    // =========================================================================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "FAQ{" +
                "id=" + id +
                ", question='" + question + '\'' +
                ", category='" + category + '\'' +
                ", language='" + language + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}
