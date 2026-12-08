package com.technova.helpdesk.dao;

import com.technova.helpdesk.model.FAQ;

import java.util.List;

/**
 * Data Access Object interface for {@link FAQ} knowledgebase entities.
 */
public interface FAQDAO {

    /**
     * Finds a FAQ entry by ID.
     *
     * @param id FAQ ID
     * @return FAQ entity or null if not found
     */
    FAQ findById(Long id);

    /**
     * Retrieves all FAQ entries.
     *
     * @return list of FAQ entities
     */
    List<FAQ> findAll();

    /**
     * Retrieves FAQ entries belonging to a specific category.
     *
     * @param category category name
     * @return list of matching FAQ entities
     */
    List<FAQ> findByCategory(String category);

    /**
     * Retrieves FAQ entries in a specific language (e.g., 'en').
     *
     * @param language language code
     * @return list of matching FAQ entities
     */
    List<FAQ> findByLanguage(String language);

    /**
     * Saves a new FAQ entry.
     *
     * @param faq entity to save
     * @return true if inserted, false otherwise
     */
    boolean save(FAQ faq);

    /**
     * Updates an existing FAQ entry.
     *
     * @param faq entity with updated details
     * @return true if updated, false otherwise
     */
    boolean update(FAQ faq);

    /**
     * Deletes a FAQ entry by ID.
     *
     * @param id FAQ ID
     * @return true if deleted, false otherwise
     */
    boolean delete(Long id);
}
