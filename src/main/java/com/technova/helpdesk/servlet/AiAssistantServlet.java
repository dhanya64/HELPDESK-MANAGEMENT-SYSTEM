package com.technova.helpdesk.servlet;

import com.technova.helpdesk.model.ChatMessage;
import com.technova.helpdesk.service.FaqAssistantService;
import com.technova.helpdesk.util.CsrfToken;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Serves the customer-only, session-scoped FAQ assistant.
 */
@WebServlet(name = "AiAssistantServlet", urlPatterns = "/employee/ai-assistant")
public class AiAssistantServlet extends HttpServlet {

    private static final String HISTORY_ATTRIBUTE = "aiAssistantHistory";
    private static final int MAX_HISTORY_MESSAGES = 40;
    private static final int MAX_QUESTION_LENGTH = 500;

    private final FaqAssistantService assistantService;

    public AiAssistantServlet() {
        this(new FaqAssistantService());
    }

    public AiAssistantServlet(FaqAssistantService assistantService) {
        this.assistantService = assistantService;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = requireCustomerSession(request, response);
        if (session == null) {
            return;
        }
        render(request, response, session);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = requireCustomerSession(request, response);
        if (session == null) {
            return;
        }
        if (!CsrfToken.isValid(session, request.getParameter("csrfToken"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid form token.");
            return;
        }

        List<ChatMessage> history = getHistory(session);
        String action = request.getParameter("action");
        if ("clear".equals(action)) {
            session.removeAttribute(HISTORY_ATTRIBUTE);
            response.sendRedirect(request.getContextPath() + "/employee/ai-assistant");
            return;
        }

        String question = request.getParameter("question");
        if (question == null || question.isBlank()) {
            request.setAttribute("errorMessage", "Enter a question or choose a suggested question.");
            render(request, response, session);
            return;
        }
        question = question.trim();
        if (question.length() > MAX_QUESTION_LENGTH) {
            request.setAttribute("errorMessage", "Questions must be 500 characters or fewer.");
            request.setAttribute("enteredQuestion", question.substring(0, MAX_QUESTION_LENGTH));
            render(request, response, session);
            return;
        }

        history.add(new ChatMessage("You", question));
        String language = "ta".equals(session.getAttribute("language")) ? "ta" : "en";
        history.add(new ChatMessage("TechNova AI Assistant", assistantService.getAnswer(question, language)));
        while (history.size() > MAX_HISTORY_MESSAGES) {
            history.remove(0);
        }
        session.setAttribute(HISTORY_ATTRIBUTE, history);
        response.sendRedirect(request.getContextPath() + "/employee/ai-assistant");
    }

    private HttpSession requireCustomerSession(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login?authRequired=true");
            return null;
        }
        Object role = session.getAttribute("role");
        if (!(role instanceof String userRole) || !"EMPLOYEE".equalsIgnoreCase(userRole)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return null;
        }
        return session;
    }

    private void render(HttpServletRequest request, HttpServletResponse response, HttpSession session)
            throws ServletException, IOException {
        request.setAttribute("messages", getHistory(session));
        String language = "ta".equals(session.getAttribute("language")) ? "ta" : "en";
        request.setAttribute("suggestedQuestions", assistantService.getSuggestedQuestions(language));
        request.setAttribute("csrfToken", CsrfToken.ensureToken(session));
        request.getRequestDispatcher("/WEB-INF/views/customer/ai-assistant.jsp").forward(request, response);
    }

    private List<ChatMessage> getHistory(HttpSession session) {
        Object storedHistory = session.getAttribute(HISTORY_ATTRIBUTE);
        if (storedHistory instanceof List<?> entries) {
            List<ChatMessage> history = new ArrayList<>();
            for (Object entry : entries) {
                if (entry instanceof ChatMessage message) {
                    history.add(message);
                }
            }
            return history;
        }
        return new ArrayList<>();
    }
}
