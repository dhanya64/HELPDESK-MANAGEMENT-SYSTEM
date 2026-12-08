package com.technova.helpdesk.service;

import com.technova.helpdesk.dao.FAQDAO;
import com.technova.helpdesk.dao.FAQDAOImpl;
import com.technova.helpdesk.exception.ServiceException;
import com.technova.helpdesk.model.FAQ;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Business logic implementation of {@link FAQService}.
 */
public class FAQServiceImpl implements FAQService {

    private final FAQDAO faqDAO;

    /**
     * Constructor injection for FAQDAO.
     *
     * @param faqDAO Data access object for FAQ operations
     */
    public FAQServiceImpl(FAQDAO faqDAO) {
        this.faqDAO = faqDAO;
    }

    /**
     * Default constructor for standard Servlet lifecycle usage.
     */
    public FAQServiceImpl() {
        this(new FAQDAOImpl());
    }

    @Override
    public boolean createFAQ(FAQ faq) {
        if (faq == null) {
            throw new ServiceException("FAQ details cannot be null.");
        }
        if (faq.getQuestion() == null || faq.getQuestion().trim().isEmpty()) {
            throw new ServiceException("FAQ question cannot be empty.");
        }
        if (faq.getAnswer() == null || faq.getAnswer().trim().isEmpty()) {
            throw new ServiceException("FAQ answer cannot be empty.");
        }

        faq.setQuestion(faq.getQuestion().trim());
        faq.setAnswer(faq.getAnswer().trim());

        if (faq.getCategory() == null || faq.getCategory().trim().isEmpty()) {
            faq.setCategory("GENERAL");
        } else {
            faq.setCategory(faq.getCategory().trim());
        }

        if (faq.getLanguage() == null || faq.getLanguage().trim().isEmpty()) {
            faq.setLanguage("en");
        } else {
            faq.setLanguage(faq.getLanguage().trim().toLowerCase());
        }

        LocalDateTime now = LocalDateTime.now();
        faq.setCreatedAt(now);
        faq.setUpdatedAt(now);

        return faqDAO.save(faq);
    }

    @Override
    public FAQ getFAQById(Long id) {
        if (id == null) {
            return null;
        }
        return faqDAO.findById(id);
    }

    @Override
    public List<FAQ> getAllFAQs() {
        return faqDAO.findAll();
    }

    @Override
    public List<FAQ> getFAQsByCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            return List.of();
        }
        return faqDAO.findByCategory(category.trim());
    }

    @Override
    public List<FAQ> getFAQsByLanguage(String language) {
        if (language == null || language.trim().isEmpty()) {
            return List.of();
        }
        return faqDAO.findByLanguage(language.trim().toLowerCase());
    }

    @Override
    public boolean updateFAQ(FAQ faq) {
        if (faq == null || faq.getId() == null) {
            throw new ServiceException("Cannot update FAQ without an ID.");
        }
        if (faq.getQuestion() == null || faq.getQuestion().trim().isEmpty()) {
            throw new ServiceException("FAQ question cannot be empty.");
        }
        if (faq.getAnswer() == null || faq.getAnswer().trim().isEmpty()) {
            throw new ServiceException("FAQ answer cannot be empty.");
        }

        faq.setQuestion(faq.getQuestion().trim());
        faq.setAnswer(faq.getAnswer().trim());
        if (faq.getCategory() != null) {
            faq.setCategory(faq.getCategory().trim());
        }
        if (faq.getLanguage() != null) {
            faq.setLanguage(faq.getLanguage().trim().toLowerCase());
        }
        faq.setUpdatedAt(LocalDateTime.now());

        return faqDAO.update(faq);
    }

    @Override
    public boolean deleteFAQ(Long id) {
        if (id == null) {
            throw new ServiceException("Cannot delete FAQ without an ID.");
        }
        return faqDAO.delete(id);
    }
}
