package com.technova.helpdesk.dao;

import com.technova.helpdesk.model.TicketCategory;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface TicketCategoryDAO {
    List<TicketCategory> findAll();

    List<TicketCategory> findActive();

    TicketCategory findByCode(String code);

    boolean update(TicketCategory category);

    boolean create(TicketCategory category);

    BigDecimal findPriorityFactor(String priority);

    Map<String, BigDecimal> findPriorityFactors();

    boolean updatePriorityFactor(String priority, BigDecimal factor);
}
