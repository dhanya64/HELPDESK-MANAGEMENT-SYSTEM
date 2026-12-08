package com.technova.helpdesk.servlet;

import com.technova.helpdesk.exception.ServiceException;
import com.technova.helpdesk.model.EngineerProfileView;
import com.technova.helpdesk.model.User;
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
import java.util.Objects;

@WebServlet(name = "EngineerProfileServlet", urlPatterns = "/engineer/profile")
public class EngineerProfileServlet extends HttpServlet {
    private static final String VIEW = "/WEB-INF/views/engineer/profile.jsp";
    private static final String PHONE_PATTERN = "^[0-9+()\\-\\s]{7,20}$";

    private final UserService userService;

    public EngineerProfileServlet() {
        this(new UserServiceImpl());
    }

    public EngineerProfileServlet(UserService userService) {
        this.userService = Objects.requireNonNull(userService);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        Long engineerId = engineerIdFromSession(session);
        if (engineerId == null) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        User user = userService.getUserById(engineerId);
        if (!isEngineer(user)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        request.setAttribute("profile", toView(user));
        request.setAttribute("csrfToken", CsrfToken.ensureToken(session));
        request.setAttribute("successMessage", request.getParameter("updated") == null
                ? null : "Profile updated successfully.");
        request.getRequestDispatcher(VIEW).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        Long engineerId = engineerIdFromSession(session);
        if (engineerId == null) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        if (!CsrfToken.isValid(session, request.getParameter("csrfToken"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token.");
            return;
        }

        User user = userService.getUserById(engineerId);
        if (!isEngineer(user)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String name = request.getParameter("name");
        String phone = request.getParameter("phone");
        try {
            validate(name, phone);
            user.setName(name.trim());
            user.setPhone(phone == null || phone.trim().isEmpty() ? null : phone.trim());
            if (!userService.updateUser(user)) {
                throw new ServiceException("Unable to save profile changes.");
            }
            session.setAttribute("userName", user.getName());
            response.sendRedirect(request.getContextPath() + "/engineer/profile?updated=true");
        } catch (IllegalArgumentException | ServiceException e) {
            request.setAttribute("profile", toView(user));
            request.setAttribute("csrfToken", CsrfToken.ensureToken(session));
            request.setAttribute("errorMessage", e.getMessage());
            request.getRequestDispatcher(VIEW).forward(request, response);
        }
    }

    private void validate(String name, String phone) {
        if (name == null || name.trim().isEmpty() || name.trim().length() > 100) {
            throw new IllegalArgumentException("Name is required and must be 100 characters or fewer.");
        }
        if (phone != null && !phone.trim().isEmpty() && !phone.trim().matches(PHONE_PATTERN)) {
            throw new IllegalArgumentException("Phone number must contain 7 to 20 valid characters.");
        }
    }

    private boolean isEngineer(User user) {
        return user != null && "ENGINEER".equalsIgnoreCase(user.getRole());
    }

    private EngineerProfileView toView(User user) {
        return new EngineerProfileView(user.getName(), user.getEmail(), user.getPhone(), user.getRole());
    }

    private Long engineerIdFromSession(HttpSession session) {
        if (session == null || !"ENGINEER".equalsIgnoreCase(String.valueOf(session.getAttribute("role")))) {
            return null;
        }
        try {
            long id = Long.parseLong(String.valueOf(session.getAttribute("userId")));
            return id > 0 ? id : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
