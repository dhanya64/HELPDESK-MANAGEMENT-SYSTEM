package com.technova.helpdesk.service;

import com.technova.helpdesk.dao.TicketCategoryDAO;
import com.technova.helpdesk.exception.ServiceException;
import com.technova.helpdesk.model.TicketCategory;
import com.technova.helpdesk.model.TicketEstimate;
import com.technova.helpdesk.util.BusinessTime;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TicketEstimationServiceTest {
    private static final LocalDateTime START = LocalDateTime.of(2026, 11, 16, 9, 0);

    @Test
    void ticketCategoryExposesJavaBeanPropertiesForJspEl() {
        TicketCategory category = new TicketCategory(
                "AC_PROBLEM", new BigDecimal("4"), new BigDecimal("8"), false, true);

        assertEquals(category.code(), category.getCode());
        assertEquals(category.estimateMinHours(), category.getEstimateMinHours());
        assertEquals(category.estimateMaxHours(), category.getEstimateMaxHours());
        assertEquals(category.assessmentRequired(), category.isAssessmentRequired());
        assertEquals(category.active(), category.isActive());
    }

    @Test
    void defaultCategoriesProduceConfiguredMediumPriorityRanges() {
        TicketCategoryDAO dao = mock(TicketCategoryDAO.class);
        TicketEstimationService service = new TicketEstimationService(dao);
        List<TicketCategory> categories = List.of(
                category("CABIN_DOOR_BROKEN", "8", "16"),
                category("AC_PROBLEM", "4", "8"),
                category("CHAIR_BROKEN", "4", "8"),
                category("ELECTRICAL_PROBLEMS", "2", "8"),
                category("COMPUTER_LAPTOP_ISSUES", "2", "6"),
                category("INTERNET_NETWORK_ISSUES", "1", "4"),
                category("LIGHTING_PROBLEMS", "2", "8"),
                category("PLUMBING_PROBLEMS", "4", "8"),
                category("FURNITURE_ISSUES", "8", "16"));

        for (TicketCategory category : categories) {
            when(dao.findByCode(category.code())).thenReturn(category);
        }
        when(dao.findPriorityFactor("MEDIUM")).thenReturn(BigDecimal.ONE);

        for (TicketCategory category : categories) {
            TicketEstimate estimate = service.estimate(category.code(), "MEDIUM", START);
            assertDecimalEquals(category.estimateMinHours(), estimate.minHours());
            assertDecimalEquals(category.estimateMaxHours(), estimate.maxHours());
            assertEquals(BusinessTime.addWorkingHours(START, category.estimateMaxHours()),
                    estimate.expectedResolutionAt());
        }
    }

    @Test
    void priorityChangesTheEstimateAndOtherRequiresAssessment() {
        TicketCategoryDAO dao = mock(TicketCategoryDAO.class);
        TicketEstimationService service = new TicketEstimationService(dao);
        when(dao.findByCode("AC_PROBLEM")).thenReturn(category("AC_PROBLEM", "4", "8"));
        when(dao.findPriorityFactor("CRITICAL")).thenReturn(new BigDecimal("0.5"));
        when(dao.findByCode("OTHER")).thenReturn(
                new TicketCategory("OTHER", null, null, true, true));

        TicketEstimate critical = service.estimate("AC_PROBLEM", "CRITICAL", START);
        assertDecimalEquals(new BigDecimal("2"), critical.minHours());
        assertDecimalEquals(new BigDecimal("4"), critical.maxHours());
        assertTrue(service.estimate("OTHER", "MEDIUM", START).assessmentRequired());
    }

    @Test
    void inactiveCategoriesAndInvalidPrioritiesAreRejected() {
        TicketCategoryDAO dao = mock(TicketCategoryDAO.class);
        TicketEstimationService service = new TicketEstimationService(dao);
        when(dao.findByCode("AC_PROBLEM")).thenReturn(
                new TicketCategory("AC_PROBLEM", new BigDecimal("4"), new BigDecimal("8"), false, false));

        assertThrows(ServiceException.class, () -> service.estimate("AC_PROBLEM", "MEDIUM", START));
        assertThrows(ServiceException.class, () -> service.estimate("AC_PROBLEM", "URGENT", START));
    }

    @Test
    void expectedResolutionSkipsWeekendAndNonWorkingHours() {
        LocalDateTime fridayAfternoon = LocalDateTime.of(2026, 11, 13, 16, 0);

        assertEquals(LocalDateTime.of(2026, 11, 16, 10, 0),
                BusinessTime.addWorkingHours(fridayAfternoon, new BigDecimal("2")));
    }

    private TicketCategory category(String code, String min, String max) {
        return new TicketCategory(code, new BigDecimal(min), new BigDecimal(max), false, true);
    }

    private void assertDecimalEquals(BigDecimal expected, BigDecimal actual) {
        assertEquals(0, expected.compareTo(actual));
    }
}
