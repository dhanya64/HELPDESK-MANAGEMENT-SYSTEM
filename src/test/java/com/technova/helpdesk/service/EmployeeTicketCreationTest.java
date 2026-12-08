package com.technova.helpdesk.service;

import com.technova.helpdesk.dao.TicketDAO;
import com.technova.helpdesk.dao.UserDAO;
import com.technova.helpdesk.exception.ServiceException;
import com.technova.helpdesk.model.Ticket;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EmployeeTicketCreationTest {
    private static final List<String> CATEGORIES = List.of(
            "CABIN_DOOR_BROKEN", "AC_PROBLEM", "CHAIR_BROKEN", "ELECTRICAL_PROBLEMS",
            "COMPUTER_LAPTOP_ISSUES", "INTERNET_NETWORK_ISSUES", "LIGHTING_PROBLEMS",
            "PLUMBING_PROBLEMS", "FURNITURE_ISSUES", "OTHER");

    @Test
    void acceptsAllEmployeeIssueCategories() {
        TicketDAO ticketDAO = mock(TicketDAO.class);
        when(ticketDAO.save(any(Ticket.class))).thenReturn(true);
        TicketServiceImpl service = new TicketServiceImpl(ticketDAO, mock(UserDAO.class));

        for (String category : CATEGORIES) {
            Ticket ticket = new Ticket(18L, "Office issue", "Issue details", category, "MEDIUM");
            ticket.setLocation("Cabin 204");
            if ("OTHER".equals(category)) {
                ticket.setOtherCategoryDescription("Projector connection issue");
            }
            assertTrue(service.createTicket(ticket), category);
        }

        verify(ticketDAO, org.mockito.Mockito.times(CATEGORIES.size())).save(any(Ticket.class));
    }

    @Test
    void requiresAnOtherDescriptionForOtherCategory() {
        TicketDAO ticketDAO = mock(TicketDAO.class);
        TicketServiceImpl service = new TicketServiceImpl(ticketDAO, mock(UserDAO.class));
        Ticket ticket = new Ticket(18L, "Office issue", "Issue details", "OTHER", "MEDIUM");
        ticket.setLocation("Cabin 204");

        assertThrows(ServiceException.class, () -> service.createTicket(ticket));
    }
}
