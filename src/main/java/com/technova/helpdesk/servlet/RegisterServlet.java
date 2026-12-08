package com.technova.helpdesk.servlet;

import com.technova.helpdesk.exception.ServiceException;
import com.technova.helpdesk.service.AuthenticationService;
import com.technova.helpdesk.service.AuthenticationServiceImpl;
import com.technova.helpdesk.util.CsrfToken;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Controller handling public Employee registration.
 */
@WebServlet(name = "RegisterServlet", urlPatterns = {"/register"})
public class RegisterServlet extends HttpServlet {

    private final AuthenticationService authService;

    public RegisterServlet() {
        this.authService = new AuthenticationServiceImpl();
    }

    public RegisterServlet(AuthenticationService authService) {
        this.authService = authService;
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
        request.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(request, response);
    }

    private void redirectByRole(HttpServletRequest request, HttpServletResponse response, String role)
            throws IOException {
        String contextPath = request.getContextPath();
        if ("ADMIN".equalsIgnoreCase(role)) {
            response.sendRedirect(contextPath + "/admin/dashboard");
        } else if ("ENGINEER".equalsIgnoreCase(role)) {
            response.sendRedirect(contextPath + "/engineer/dashboard");
        } else {
            response.sendRedirect(contextPath + "/employee/dashboard");
        }
    }

    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String phone = request.getParameter("phone");

        try {
            authService.registerCustomer(name, email, password, phone);

            // Redirect to login page with success confirmation
            response.sendRedirect(request.getContextPath() + "/login?registered=true");
        } catch (ServiceException e) {
            request.setAttribute("errorMessage", e.getMessage());
            request.setAttribute("enteredName", name != null ? name.trim() : "");
            request.setAttribute("enteredEmail", email != null ? email.trim() : "");
            request.setAttribute("enteredPhone", phone != null ? phone.trim() : "");
            HttpSession session = request.getSession(true);
            request.setAttribute("csrfToken", CsrfToken.ensureToken(session));
            request.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(request, response);
        } catch (Exception e) {
            request.setAttribute("errorMessage", "Registration failed. Please try again.");
            HttpSession session = request.getSession(true);
            request.setAttribute("csrfToken", CsrfToken.ensureToken(session));
            request.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(request, response);
        }
    }
}
