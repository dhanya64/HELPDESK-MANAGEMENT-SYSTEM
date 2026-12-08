package com.technova.helpdesk.service;

import com.technova.helpdesk.dao.AdminUserDAO;
import com.technova.helpdesk.dao.AdminUserDAOImpl;
import com.technova.helpdesk.exception.ServiceException;
import com.technova.helpdesk.model.AdminUserSummary;
import com.technova.helpdesk.model.SupportEngineer;
import com.technova.helpdesk.model.User;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

public class AdminUserServiceImpl implements AdminUserService {
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[0-9+()\\-\\s]{7,20}$");

    private final AdminUserDAO adminUserDAO;
    private final UserService userService;

    public AdminUserServiceImpl() {
        this(new AdminUserDAOImpl(), new UserServiceImpl());
    }

    public AdminUserServiceImpl(AdminUserDAO adminUserDAO, UserService userService) {
        this.adminUserDAO = Objects.requireNonNull(adminUserDAO);
        this.userService = Objects.requireNonNull(userService);
    }

    @Override
    public List<AdminUserSummary> searchUsers(String role, String accountStatus, String searchTerm) {
        String normalizedRole = normalizeRole(role);
        String normalizedStatus = accountStatus == null || accountStatus.isBlank()
                ? null : accountStatus.trim().toUpperCase(Locale.ROOT);
        if (normalizedStatus != null && !List.of("ACTIVE", "INACTIVE").contains(normalizedStatus)) {
            throw new ServiceException("Invalid account status filter.");
        }
        if (searchTerm != null && searchTerm.length() > 150) {
            throw new ServiceException("User search must not exceed 150 characters.");
        }
        return adminUserDAO.searchUsers(normalizedRole, normalizedStatus, searchTerm);
    }

    @Override
    public AdminUserSummary getUser(Long userId) {
        if (userId == null || userId < 1) {
            throw new ServiceException("A valid user ID is required.");
        }
        return adminUserDAO.findUserSummary(userId);
    }

    @Override
    public boolean setActive(Long userId, boolean active) {
        if (userId == null || userId < 1) {
            throw new ServiceException("A valid user ID is required.");
        }
        if (adminUserDAO.findUserSummary(userId) == null) {
            throw new ServiceException("Employee or engineer account was not found.");
        }
        return adminUserDAO.setUserActive(userId, active);
    }

    @Override
    public boolean updateDetails(Long userId, String name, String email, String phone, Integer departmentId) {
        if (userId == null || userId < 1) {
            throw new ServiceException("A valid user ID is required.");
        }
        if (adminUserDAO.findUserSummary(userId) == null) {
            throw new ServiceException("Employee or engineer account was not found.");
        }
        String normalizedName = required(name, "Name");
        if (normalizedName.length() > 100) {
            throw new ServiceException("Name must not exceed 100 characters.");
        }
        String normalizedEmail = required(email, "Email").toLowerCase(Locale.ROOT);
        if (normalizedEmail.length() > 150 || !EMAIL_PATTERN.matcher(normalizedEmail).matches()) {
            throw new ServiceException("A valid email address is required.");
        }
        if (adminUserDAO.emailInUse(normalizedEmail, userId)) {
            throw new ServiceException("Email address is already in use by another account.");
        }
        String normalizedPhone = phone == null || phone.isBlank() ? null : phone.trim();
        if (normalizedPhone != null && !PHONE_PATTERN.matcher(normalizedPhone).matches()) {
            throw new ServiceException("Phone number is invalid.");
        }
        if (departmentId != null && departmentId < 1) {
            throw new ServiceException("Invalid department.");
        }
        return adminUserDAO.updatePermittedDetails(userId, normalizedName, normalizedEmail,
                normalizedPhone, departmentId);
    }

    @Override
    public SupportEngineer createEngineer(String name, String email, String password, String phone, Integer departmentId) {
        String normalizedName = required(name, "Name");
        String normalizedEmail = required(email, "Email").toLowerCase(Locale.ROOT);
        if (normalizedName.length() > 100 || normalizedEmail.length() > 150
                || !EMAIL_PATTERN.matcher(normalizedEmail).matches()) {
            throw new ServiceException("Enter a valid name and email address.");
        }
        if (password == null || password.length() < 10 || password.length() > 128) {
            throw new ServiceException("Password must contain between 10 and 128 characters.");
        }
        String normalizedPhone = phone == null || phone.isBlank() ? null : phone.trim();
        if (normalizedPhone != null && !PHONE_PATTERN.matcher(normalizedPhone).matches()) {
            throw new ServiceException("Phone number is invalid.");
        }
        SupportEngineer engineer = new SupportEngineer(normalizedName, normalizedEmail, password,
                normalizedPhone, departmentId);
        User created = userService.registerUser(engineer);
        if (!(created instanceof SupportEngineer supportEngineer)) {
            throw new ServiceException("Engineer account could not be created.");
        }
        return supportEngineer;
    }

    private String normalizeRole(String role) {
        if (role == null || role.isBlank()) {
            return null;
        }
        String normalized = role.trim().toUpperCase(Locale.ROOT);
        if (!List.of("EMPLOYEE", "ENGINEER").contains(normalized)) {
            throw new ServiceException("Invalid user role filter.");
        }
        return normalized;
    }

    private String required(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new ServiceException(field + " is required.");
        }
        return value.trim();
    }
}
