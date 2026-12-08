package com.technova.helpdesk.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TicketEstimate(
        BigDecimal minHours,
        BigDecimal maxHours,
        LocalDateTime expectedResolutionAt,
        boolean assessmentRequired) {

    public static TicketEstimate requiresAssessment() {
        return new TicketEstimate(null, null, null, true);
    }
}
