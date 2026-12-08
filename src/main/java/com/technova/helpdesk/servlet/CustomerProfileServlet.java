package com.technova.helpdesk.servlet;

import com.technova.helpdesk.model.User;
import com.technova.helpdesk.service.UserService;
import com.technova.helpdesk.service.UserServiceImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Displays and updates the logged-in customer's profile details.
 */
@WebServlet(name = "CustomerProfileServlet", urlPatterns = "/employee/profile")
public class CustomerProfileServlet extends HttpServlet {

    private final UserService userService;

    public CustomerProfileServlet() {
        this(new UserServiceImpl());
    }

    public CustomerProfileServlet(UserService userService) {
        this.userService = userService;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login?authRequired=true");
            return;
        }

        Long userId = Long.parseLong(String.valueOf(session.getAttribute("userId")));
        User user = userService.getUserById(userId);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login?authRequired=true");
            return;
        }

        request.setAttribute("profileUser", user);
        request.setAttribute("successMessage", request.getParameter("updated") != null ? "Profile updated successfully." : null);
        request.setAttribute("errorMessage", request.getParameter("error") != null ? "Unable to update profile." : null);
        request.getRequestDispatcher("/WEB-INF/views/customer/profile.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login?authRequired=true");
            return;
        }

        try {
            Long userId = Long.parseLong(String.valueOf(session.getAttribute("userId")));
            User currentUser = userService.getUserById(userId);
            if (currentUser == null || !"EMPLOYEE".equalsIgnoreCase(currentUser.getRole())) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied.");
                return;
            }

            String newName = request.getParameter("name");
            String newPhone = request.getParameter("phone");

            if (newName == null || newName.trim().isEmpty()) {
                throw new IllegalArgumentException("Name is required.");
            }

            if (newPhone != null && !newPhone.trim().isEmpty()) {
                String normalizedPhone = newPhone.trim();
                if (!normalizedPhone.matches("^[0-9+()\\-\\s]{7,20}$")) {
                    throw new IllegalArgumentException("Phone number is invalid.");
                }
                currentUser.setPhone(normalizedPhone);
            }

            currentUser.setName(newName.trim());
            currentUser.setEmail(currentUser.getEmail());
            currentUser.setRole(currentUser.getRole());
            currentUser.setPassword(currentUser.getPassword());
            currentUser.setDepartmentId(currentUser.getDepartmentId());

            boolean updated = userService.updateUser(currentUser);
            if (!updated) {
                throw new IllegalArgumentException("Unable to update profile.");
            }

            session.setAttribute("userName", currentUser.getName());
            response.sendRedirect(request.getContextPath() + "/employee/profile?updated=true");
        } catch (IllegalArgumentException e) {
            request.setAttribute("errorMessage", e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/customer/profile.jsp").forward(request, response);
        } catch (Exception e) {
            request.setAttribute("errorMessage", "An unexpected error occurred while updating your profile.");
            request.getRequestDispatcher("/WEB-INF/views/customer/profile.jsp").forward(request, response);
        }
    }
}
