package com.technova.helpdesk.servlet;

import com.technova.helpdesk.exception.AuthenticationException;
import com.technova.helpdesk.model.User;
import com.technova.helpdesk.service.AuthenticationService;
import com.technova.helpdesk.service.AuthenticationServiceImpl;
import com.technova.helpdesk.service.UserService;
import com.technova.helpdesk.service.UserServiceImpl;
import com.technova.helpdesk.util.CsrfToken;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Controller handling user authentication and role-based dispatching.
 */
@WebServlet(name = "LoginServlet", urlPatterns = {"/login"})
public class LoginServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(LoginServlet.class.getName());

    private final AuthenticationService authService;
    private final UserService userService;

    public LoginServlet() {
        this(new AuthenticationServiceImpl(), new UserServiceImpl());
    }

    public LoginServlet(AuthenticationService authService) {
        this(authService, new UserServiceImpl());
    }

    public LoginServlet(AuthenticationService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    @Override
    public void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("userId") != null) {
            String role = (String) session.getAttribute("role");
            redirectByRole(request, response, role);
            return;
        }

        HttpSession anonymousSession = request.getSession(true);
        request.setAttribute("csrfToken", CsrfToken.ensureToken(anonymousSession));
        request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
    }

    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        try {
            User user = authService.authenticate(email, password);
            if (!isSupportedRole(user.getRole())) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }

            // Prevent session fixation by invalidating any existing session and creating a new session ID
            HttpSession existingSession = request.getSession(false);
            String selectedLanguage = existingSession == null ? null
                    : String.valueOf(existingSession.getAttribute("language"));
            if (!"en".equals(selectedLanguage) && !"ta".equals(selectedLanguage)) {
                selectedLanguage = null;
            }
            if (selectedLanguage != null) {
                try {
                    if (userService.updatePreferredLanguage(user.getId(), selectedLanguage)) {
                        user.setPreferredLanguage(selectedLanguage);
                    }
                } catch (RuntimeException e) {
                    LOGGER.log(Level.WARNING, "Unable to persist the selected login language.", e);
                }
            }
            if (existingSession != null) {
                existingSession.invalidate();
            }
            HttpSession session = request.getSession(true);
            session.setAttribute("userId", user.getId());
            session.setAttribute("userName", user.getName());
            session.setAttribute("userEmail", user.getEmail());
            session.setAttribute("role", user.getRole());
            String preferredLanguage = selectedLanguage != null ? selectedLanguage
                    : ("ta".equals(user.getPreferredLanguage()) ? "ta" : "en");
            session.setAttribute("language", preferredLanguage);

            // Role-based redirection
            redirectByRole(request, response, user.getRole());
        } catch (AuthenticationException e) {
            request.setAttribute("errorMessage", e.getMessage());
            request.setAttribute("enteredEmail", email != null ? email.trim() : "");
            HttpSession session = request.getSession(true);
            request.setAttribute("csrfToken", CsrfToken.ensureToken(session));
            request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
        } catch (Exception e) {
            request.setAttribute("errorMessage", "An error occurred during login. Please try again.");
            HttpSession session = request.getSession(true);
            request.setAttribute("csrfToken", CsrfToken.ensureToken(session));
            request.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(request, response);
        }
    }

    private void redirectByRole(HttpServletRequest request, HttpServletResponse response, String role)
            throws IOException {
        String contextPath = request.getContextPath();
        if ("ADMIN".equalsIgnoreCase(role)) {
            response.sendRedirect(contextPath + "/admin/dashboard");
        } else if ("ENGINEER".equalsIgnoreCase(role)) {
            response.sendRedirect(contextPath + "/engineer/dashboard");
        } else if ("EMPLOYEE".equalsIgnoreCase(role)) {
            response.sendRedirect(contextPath + "/employee/dashboard");
        } else {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
        }
    }

    private boolean isSupportedRole(String role) {
        return "ADMIN".equalsIgnoreCase(role)
                || "ENGINEER".equalsIgnoreCase(role)
                || "EMPLOYEE".equalsIgnoreCase(role);
    }
}
