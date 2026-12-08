package com.technova.helpdesk.model;

import java.math.BigDecimal;

public record TicketCategory(
        String code,
        BigDecimal estimateMinHours,
        BigDecimal estimateMaxHours,
        boolean assessmentRequired,
        boolean active) {

    public String getCode() {
        return code;
    }

    public BigDecimal getEstimateMinHours() {
        return estimateMinHours;
    }

    public BigDecimal getEstimateMaxHours() {
        return estimateMaxHours;
    }

    public boolean isAssessmentRequired() {
        return assessmentRequired;
    }

    public boolean isActive() {
        return active;
    }
}
