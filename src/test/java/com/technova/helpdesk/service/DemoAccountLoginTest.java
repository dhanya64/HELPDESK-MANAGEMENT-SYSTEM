package com.technova.helpdesk.service;

import com.technova.helpdesk.dao.UserDAO;
import com.technova.helpdesk.model.Admin;
import com.technova.helpdesk.model.Customer;
import com.technova.helpdesk.model.SupportEngineer;
import com.technova.helpdesk.model.User;
import com.technova.helpdesk.servlet.LoginServlet;
import com.technova.helpdesk.util.PasswordUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.mockito.Mockito.*;

class DemoAccountLoginTest {

    @ParameterizedTest
    @CsvSource({
            "customer.demo@technova.com, Customer@123, EMPLOYEE, /employee/dashboard",
            "engineer.demo@technova.com, Engineer@123, ENGINEER, /engineer/dashboard",
            "admin.demo@technova.com, Admin@123, ADMIN, /admin/dashboard"
    })
    void demoCredentialsAuthenticateAndRedirectToCorrectDashboard(
            String email, String password, String role, String dashboard) throws Exception {
        UserDAO userDAO = mock(UserDAO.class);
        User user = createUser(email, password, role);
        user.setPreferredLanguage("ta");
        when(userDAO.findByEmail(email)).thenReturn(user);

        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        when(request.getParameter("email")).thenReturn(email);
        when(request.getParameter("password")).thenReturn(password);
        when(request.getContextPath()).thenReturn("/HelpDeskManagementSystem");
        when(request.getSession(false)).thenReturn(null);
        when(request.getSession(true)).thenReturn(session);

        new LoginServlet(new AuthenticationServiceImpl(new UserServiceImpl(userDAO), userDAO))
                .doPost(request, response);

        verify(response).sendRedirect("/HelpDeskManagementSystem" + dashboard);
        verify(session).setAttribute("role", role);
        verify(session).setAttribute("userEmail", email);
        verify(session).setAttribute("language", "ta");
        verify(userDAO).findByEmail(email);
    }

    private User createUser(String email, String password, String role) {
        String passwordHash = PasswordUtil.hashPassword(password);
        return switch (role) {
            case "EMPLOYEE" -> new Customer("Demo Customer", email, passwordHash, null, null);
            case "ENGINEER" -> new SupportEngineer("Demo Engineer", email, passwordHash, null, null);
            case "ADMIN" -> new Admin("Demo Administrator", email, passwordHash, null, null);
            default -> throw new IllegalArgumentException("Unexpected demo role: " + role);
        };
    }
}
