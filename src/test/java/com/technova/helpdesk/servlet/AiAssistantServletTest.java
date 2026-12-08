package com.technova.helpdesk.servlet;

import com.technova.helpdesk.filter.AuthorizationFilter;
import com.technova.helpdesk.service.FaqAssistantService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AiAssistantServletTest {

    @Test
    void customerCanOpenAssistantAndReceivesCsrfTokenAndSuggestions() throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        RequestDispatcher dispatcher = mock(RequestDispatcher.class);
        FaqAssistantService assistantService = mock(FaqAssistantService.class);
        List<String> suggestions = List.of("How do I create a ticket?");

        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("userId")).thenReturn(15L);
        when(session.getAttribute("role")).thenReturn("EMPLOYEE");
        when(session.getAttribute("csrfToken")).thenReturn(null);
        when(session.getAttribute("language")).thenReturn("en");
        when(request.getRequestDispatcher("/WEB-INF/views/customer/ai-assistant.jsp")).thenReturn(dispatcher);
        when(assistantService.getSuggestedQuestions("en")).thenReturn(suggestions);

        new AiAssistantServlet(assistantService).doGet(request, response);

        verify(request).setAttribute("suggestedQuestions", suggestions);
        verify(request).setAttribute(eq("csrfToken"), anyString());
        verify(session).setAttribute(eq("csrfToken"), anyString());
        verify(dispatcher).forward(request, response);
    }

    @Test
    void unauthenticatedCustomerIsRedirectedToLogin() throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        when(request.getSession(false)).thenReturn(null);
        when(request.getContextPath()).thenReturn("/HelpDeskManagementSystem");

        new AiAssistantServlet(mock(FaqAssistantService.class)).doGet(request, response);

        verify(response).sendRedirect("/HelpDeskManagementSystem/login?authRequired=true");
    }

    @Test
    void nonCustomerSessionIsForbidden() throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("userId")).thenReturn(22L);
        when(session.getAttribute("role")).thenReturn("ENGINEER");

        new AiAssistantServlet(mock(FaqAssistantService.class)).doGet(request, response);

        verify(response).sendError(HttpServletResponse.SC_FORBIDDEN);
    }

    @Test
    void customerQuestionIsAnsweredAndStoredInSessionHistory() throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        FaqAssistantService assistantService = mock(FaqAssistantService.class);
        when(request.getSession(false)).thenReturn(session);
        when(request.getContextPath()).thenReturn("/HelpDeskManagementSystem");
        when(request.getParameter("csrfToken")).thenReturn("valid-token");
        when(request.getParameter("question")).thenReturn("How do I create a ticket?");
        when(session.getAttribute("userId")).thenReturn(15L);
        when(session.getAttribute("role")).thenReturn("EMPLOYEE");
        when(session.getAttribute("csrfToken")).thenReturn("valid-token");
        when(session.getAttribute("aiAssistantHistory")).thenReturn(null);
        when(session.getAttribute("language")).thenReturn("en");
        when(assistantService.getAnswer("How do I create a ticket?", "en")).thenReturn("Use Create Ticket.");

        new AiAssistantServlet(assistantService).doPost(request, response);

        verify(session).setAttribute(eq("aiAssistantHistory"), argThat(value ->
                value instanceof List<?> history
                        && history.size() == 2
                        && "You".equals(((com.technova.helpdesk.model.ChatMessage) history.get(0)).getSender())
                        && "Use Create Ticket.".equals(((com.technova.helpdesk.model.ChatMessage) history.get(1)).getContent())
        ));
        verify(response).sendRedirect("/HelpDeskManagementSystem/employee/ai-assistant");
    }

    @Test
    void invalidCsrfTokenCannotSendQuestion() throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        FaqAssistantService assistantService = mock(FaqAssistantService.class);
        when(request.getSession(false)).thenReturn(session);
        when(request.getParameter("csrfToken")).thenReturn("incorrect-token");
        when(request.getParameter("question")).thenReturn("Question");
        when(session.getAttribute("userId")).thenReturn(15L);
        when(session.getAttribute("role")).thenReturn("EMPLOYEE");
        when(session.getAttribute("csrfToken")).thenReturn("valid-token");

        new AiAssistantServlet(assistantService).doPost(request, response);

        verify(response).sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid form token.");
        verify(assistantService, never()).getAnswer(any());
    }

    @Test
    void customerCanClearSessionChatHistory() throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        when(request.getSession(false)).thenReturn(session);
        when(request.getContextPath()).thenReturn("/HelpDeskManagementSystem");
        when(request.getParameter("csrfToken")).thenReturn("valid-token");
        when(request.getParameter("action")).thenReturn("clear");
        when(session.getAttribute("userId")).thenReturn(15L);
        when(session.getAttribute("role")).thenReturn("EMPLOYEE");
        when(session.getAttribute("csrfToken")).thenReturn("valid-token");

        new AiAssistantServlet(mock(FaqAssistantService.class)).doPost(request, response);

        verify(session).removeAttribute("aiAssistantHistory");
        verify(response).sendRedirect("/HelpDeskManagementSystem/employee/ai-assistant");
    }

    @Test
    void customerRoleCanPassAuthorizationFilterForAssistantRoute() throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        FilterChain chain = mock(FilterChain.class);
        when(request.getContextPath()).thenReturn("/HelpDeskManagementSystem");
        when(request.getRequestURI()).thenReturn("/HelpDeskManagementSystem/employee/ai-assistant");
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("role")).thenReturn("EMPLOYEE");

        new AuthorizationFilter().doFilter(request, response, chain);

        verify(chain).doFilter(request, response);
        verify(response, never()).setStatus(HttpServletResponse.SC_FORBIDDEN);
    }

    @Test
    void engineerRoleCannotPassAuthorizationFilterForAssistantRoute() throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        RequestDispatcher dispatcher = mock(RequestDispatcher.class);
        FilterChain chain = mock(FilterChain.class);
        when(request.getContextPath()).thenReturn("/HelpDeskManagementSystem");
        when(request.getRequestURI()).thenReturn("/HelpDeskManagementSystem/employee/ai-assistant");
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("role")).thenReturn("ENGINEER");
        when(request.getRequestDispatcher("/WEB-INF/views/error/403.jsp")).thenReturn(dispatcher);

        new AuthorizationFilter().doFilter(request, response, chain);

        verify(response).setStatus(HttpServletResponse.SC_FORBIDDEN);
        verify(chain, never()).doFilter(any(), any());
    }
}
