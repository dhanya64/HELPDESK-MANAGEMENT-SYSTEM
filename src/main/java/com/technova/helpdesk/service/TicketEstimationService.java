package com.technova.helpdesk.service;

import com.technova.helpdesk.dao.TicketCategoryDAO;
import com.technova.helpdesk.dao.TicketCategoryDAOImpl;
import com.technova.helpdesk.exception.ServiceException;
import com.technova.helpdesk.model.TicketCategory;
import com.technova.helpdesk.model.TicketEstimate;
import com.technova.helpdesk.util.BusinessTime;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class TicketEstimationService {
    private static final List<String> PRIORITIES = List.of("LOW", "MEDIUM", "HIGH", "CRITICAL");
    private final TicketCategoryDAO categoryDAO;

    public TicketEstimationService() {
        this(new TicketCategoryDAOImpl());
    }

    public TicketEstimationService(TicketCategoryDAO categoryDAO) {
        this.categoryDAO = categoryDAO;
    }

    public List<TicketCategory> getActiveCategories() {
        return categoryDAO.findActive();
    }

    public List<TicketCategory> getAllCategories() {
        return categoryDAO.findAll();
    }

    public Map<String, BigDecimal> getPriorityFactors() {
        return categoryDAO.findPriorityFactors();
    }

    public TicketEstimate estimate(String categoryCode, String priority, LocalDateTime start) {
        String normalizedPriority = priority == null ? "" : priority.trim().toUpperCase();
        if (!PRIORITIES.contains(normalizedPriority)) {
            throw new ServiceException("Choose a valid ticket priority.");
        }
        TicketCategory category = categoryDAO.findByCode(categoryCode);
        if (category == null || !category.active()) {
            throw new ServiceException("Choose an active ticket category.");
        }
        if (category.assessmentRequired()) {
            return TicketEstimate.requiresAssessment();
        }
        BigDecimal factor = categoryDAO.findPriorityFactor(normalizedPriority);
        if (factor == null || factor.signum() <= 0) {
            throw new ServiceException("No estimate is configured for this priority.");
        }
        BigDecimal min = category.estimateMinHours().multiply(factor).setScale(1, RoundingMode.HALF_UP);
        BigDecimal max = category.estimateMaxHours().multiply(factor).setScale(1, RoundingMode.HALF_UP);
        return new TicketEstimate(min, max, BusinessTime.addWorkingHours(start, max), false);
    }

    public boolean updateCategory(TicketCategory category) {
        if (category == null || category.code() == null || category.code().isBlank()) {
            throw new ServiceException("A category code is required.");
        }
        if (!category.assessmentRequired()
                && (category.estimateMinHours() == null || category.estimateMaxHours() == null
                || category.estimateMinHours().signum() <= 0
                || category.estimateMaxHours().compareTo(category.estimateMinHours()) < 0)) {
            throw new ServiceException("Category estimates must be positive and the maximum must not be less than the minimum.");
        }
        return categoryDAO.update(category);
    }

    public boolean updatePriorityFactor(String priority, BigDecimal factor) {
        if (!PRIORITIES.contains(priority) || factor == null
                || factor.compareTo(new BigDecimal("0.10")) < 0
                || factor.compareTo(new BigDecimal("5.00")) > 0) {
            throw new ServiceException("Priority factor must be between 0.10 and 5.00.");
        }
        return categoryDAO.updatePriorityFactor(priority, factor);
    }
}
