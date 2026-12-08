package com.technova.helpdesk.service;

import com.technova.helpdesk.model.FAQ;

import java.util.List;

/**
 * Service interface defining business logic operations for FAQ knowledgebase articles.
 */
public interface FAQService {

    /**
     * Creates a new FAQ entry after validating that question and answer are not empty.
     *
     * @param faq entity to create
     * @return true if created, false otherwise
     */
    boolean createFAQ(FAQ faq);

    /**
     * Retrieves an FAQ article by its primary key ID.
     *
     * @param id FAQ ID
     * @return FAQ entity or null if not found
     */
    FAQ getFAQById(Long id);

    /**
     * Retrieves all FAQ knowledgebase articles.
     *
     * @return list of FAQ entities
     */
    List<FAQ> getAllFAQs();

    /**
     * Searches and filters FAQs by category.
     *
     * @param category category name
     * @return list of matching FAQ entities
     */
    List<FAQ> getFAQsByCategory(String category);

    /**
     * Searches and filters FAQs by language code.
     *
     * @param language language code (e.g., 'en')
     * @return list of matching FAQ entities
     */
    List<FAQ> getFAQsByLanguage(String language);

    /**
     * Updates an existing FAQ article.
     *
     * @param faq entity with updated details
     * @return true if updated, false otherwise
     */
    boolean updateFAQ(FAQ faq);

    /**
     * Deletes an FAQ article by ID.
     *
     * @param id FAQ ID
     * @return true if deleted, false otherwise
     */
    boolean deleteFAQ(Long id);
}
