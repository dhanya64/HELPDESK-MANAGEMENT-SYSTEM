package com.technova.helpdesk.servlet;

import com.technova.helpdesk.model.AdminUserSummary;
import com.technova.helpdesk.model.Department;
import com.technova.helpdesk.exception.ServiceException;
import com.technova.helpdesk.service.AdminUserService;
import com.technova.helpdesk.service.AdminUserServiceImpl;
import com.technova.helpdesk.service.DepartmentService;
import com.technova.helpdesk.service.DepartmentServiceImpl;
import com.technova.helpdesk.util.CsrfToken;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Objects;

@WebServlet(name = "UserManagementServlet", urlPatterns = "/admin/users")
public class UserManagementServlet extends HttpServlet {
    private final AdminUserService userService;
    private final DepartmentService departmentService;

    public UserManagementServlet() {
        this(new AdminUserServiceImpl(), new DepartmentServiceImpl());
    }

    public UserManagementServlet(AdminUserService userService, DepartmentService departmentService) {
        this.userService = Objects.requireNonNull(userService);
        this.departmentService = Objects.requireNonNull(departmentService);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (!isAdmin(session)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        request.setAttribute("csrfToken", CsrfToken.ensureToken(session));
        request.setAttribute("roleFilter", request.getParameter("role"));
        request.setAttribute("statusFilter", request.getParameter("status"));
        request.setAttribute("searchTerm", request.getParameter("search"));
        try {
            request.setAttribute("users", userService.searchUsers(
                    request.getParameter("role"), request.getParameter("status"), request.getParameter("search")));
        } catch (ServiceException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
            return;
        }
        request.setAttribute("departments", departmentService.getAllDepartments());
        String userId = request.getParameter("userId");
        if (userId != null && !userId.isBlank()) {
            try {
                AdminUserSummary selected = userService.getUser(parseId(userId));
                if (selected == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                request.setAttribute("selectedUser", selected);
            } catch (IllegalArgumentException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
        }
        request.getRequestDispatcher("/WEB-INF/views/admin/manage-users.jsp").forward(request, response);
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

        try {
            String action = request.getParameter("action");
            if ("toggle-active".equals(action)) {
                long userId = parseId(request.getParameter("userId"));
                boolean active = parseActive(request.getParameter("active"));
                if (!userService.setActive(userId, active)) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
            } else if ("create-engineer".equals(action)) {
                Integer departmentId = parseOptionalDepartment(request.getParameter("departmentId"));
                validateDepartment(departmentId);
                userService.createEngineer(request.getParameter("name"), request.getParameter("email"),
                        request.getParameter("password"), request.getParameter("phone"), departmentId);
            } else if ("update-user".equals(action)) {
                long userId = parseId(request.getParameter("userId"));
                Integer departmentId = parseOptionalDepartment(request.getParameter("departmentId"));
                validateDepartment(departmentId);
                if (!userService.updateDetails(userId, request.getParameter("name"), request.getParameter("email"),
                        request.getParameter("phone"), departmentId)) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
            } else {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Unsupported user management action.");
                return;
            }
            response.sendRedirect(request.getContextPath() + "/admin/users?updated=true");
        } catch (IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (ServiceException e) {
            request.setAttribute("errorMessage", e.getMessage());
            loadPageData(request, session);
            request.getRequestDispatcher("/WEB-INF/views/admin/manage-users.jsp").forward(request, response);
        }
    }

    private void loadPageData(HttpServletRequest request, HttpSession session) {
        request.setAttribute("csrfToken", CsrfToken.ensureToken(session));
        request.setAttribute("users", userService.searchUsers(null, null, null));
        request.setAttribute("departments", departmentService.getAllDepartments());
    }

    private void validateDepartment(Integer departmentId) {
        if (departmentId != null && departmentService.getDepartmentById(departmentId) == null) {
            throw new IllegalArgumentException("Selected department does not exist.");
        }
    }

    private boolean parseActive(String value) {
        if ("true".equalsIgnoreCase(value)) {
            return true;
        }
        if ("false".equalsIgnoreCase(value)) {
            return false;
        }
        throw new IllegalArgumentException("Invalid account status.");
    }

    private Integer parseOptionalDepartment(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            int departmentId = Integer.parseInt(value);
            if (departmentId < 1) {
                throw new NumberFormatException();
            }
            return departmentId;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid department.");
        }
    }

    private long parseId(String value) {
        try {
            long id = Long.parseLong(value);
            if (id < 1) {
                throw new NumberFormatException();
            }
            return id;
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException("Invalid user ID.");
        }
    }

    private boolean isAdmin(HttpSession session) {
        return session != null && "ADMIN".equalsIgnoreCase(String.valueOf(session.getAttribute("role")));
    }
}
