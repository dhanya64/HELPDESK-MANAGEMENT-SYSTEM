package com.technova.helpdesk.servlet;

import com.technova.helpdesk.exception.ServiceException;
import com.technova.helpdesk.model.AdminProfileView;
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

@WebServlet(name = "AdminProfileServlet", urlPatterns = "/admin/profile")
public class AdminProfileServlet extends HttpServlet {
    private final UserService userService;

    public AdminProfileServlet() {
        this(new UserServiceImpl());
    }

    public AdminProfileServlet(UserService userService) {
        this.userService = Objects.requireNonNull(userService);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (!isAdmin(session)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        User user = currentUser(session);
        if (user == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        request.setAttribute("profile", toView(user));
        request.setAttribute("csrfToken", CsrfToken.ensureToken(session));
        if ("true".equals(request.getParameter("updated"))) {
            request.setAttribute("successMessage", "Profile updated successfully.");
        }
        request.getRequestDispatcher("/WEB-INF/views/admin/profile.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (!isAdmin(session)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        if (!CsrfToken.isValid(session, request.getParameter("csrfToken"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token.");
            return;
        }
        User current = currentUser(session);
        if (current == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        String name = request.getParameter("name");
        String phone = request.getParameter("phone");
        if (name == null || name.isBlank() || name.trim().length() > 100) {
            request.setAttribute("errorMessage", "Name is required and must not exceed 100 characters.");
        } else if (phone != null && !phone.isBlank() && !phone.trim().matches("^[0-9+()\\-\\s]{7,20}$")) {
            request.setAttribute("errorMessage", "Phone number is invalid.");
        } else {
            User update = new User();
            update.setId(current.getId());
            update.setName(name.trim());
            update.setEmail(current.getEmail());
            update.setRole(current.getRole());
            update.setPhone(phone == null || phone.isBlank() ? null : phone.trim());
            update.setDepartmentId(current.getDepartmentId());
            update.setActive(current.isActive());
            try {
                if (userService.updateUser(update)) {
                    session.setAttribute("userName", update.getName());
                    response.sendRedirect(request.getContextPath() + "/admin/profile?updated=true");
                    return;
                }
                request.setAttribute("errorMessage", "Profile could not be updated.");
            } catch (ServiceException e) {
                request.setAttribute("errorMessage", e.getMessage());
            }
        }
        request.setAttribute("csrfToken", CsrfToken.ensureToken(session));
        request.setAttribute("profile", toView(current));
        request.getRequestDispatcher("/WEB-INF/views/admin/profile.jsp").forward(request, response);
    }

    private User currentUser(HttpSession session) {
        Object value = session.getAttribute("userId");
        try {
            long id = Long.parseLong(String.valueOf(value));
            User user = userService.getUserById(id);
            return user != null && "ADMIN".equalsIgnoreCase(user.getRole()) ? user : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private AdminProfileView toView(User user) {
        return new AdminProfileView(user.getId(), user.getName(), user.getEmail(), user.getRole(),
                user.getPhone(), user.getDepartmentId(), user.isActive());
    }

    private boolean isAdmin(HttpSession session) {
        return session != null && "ADMIN".equalsIgnoreCase(String.valueOf(session.getAttribute("role")));
    }
}
