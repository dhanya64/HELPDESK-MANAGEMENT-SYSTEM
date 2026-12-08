package com.technova.helpdesk.service;

import com.technova.helpdesk.dao.UserDAO;
import com.technova.helpdesk.dao.UserDAOImpl;
import com.technova.helpdesk.exception.ServiceException;
import com.technova.helpdesk.model.Admin;
import com.technova.helpdesk.model.Customer;
import com.technova.helpdesk.model.SupportEngineer;
import com.technova.helpdesk.model.User;
import com.technova.helpdesk.util.PasswordUtil;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Business logic implementation of {@link UserService}.
 */
public class UserServiceImpl implements UserService {

    private static final Pattern EMAIL_REGEX =
            Pattern.compile("^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$");

    private final UserDAO userDAO;

    /**
     * Constructor injection for UserDAO.
     *
     * @param userDAO Data access object for user operations
     */
    public UserServiceImpl(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    /**
     * Default constructor for standard Servlet lifecycle usage.
     */
    public UserServiceImpl() {
        this(new UserDAOImpl());
    }

    @Override
    public User registerUser(User user) {
        if (user == null) {
            throw new ServiceException("User details cannot be null.");
        }

        // Validate name
        if (user.getName() == null || user.getName().trim().isEmpty()) {
            throw new ServiceException("User name is required.");
        }

        // Validate email
        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            throw new ServiceException("Email address is required.");
        }
        String normalizedEmail = user.getEmail().trim().toLowerCase();
        if (!EMAIL_REGEX.matcher(normalizedEmail).matches()) {
            throw new ServiceException("Invalid email format: " + normalizedEmail);
        }
        user.setEmail(normalizedEmail);

        // Check email uniqueness
        if (userDAO.findByEmail(normalizedEmail) != null) {
            throw new ServiceException("An account with this email address already exists.");
        }

        // Validate password
        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            throw new ServiceException("Password cannot be empty.");
        }
        // Password preparation hook for future hashing integration
        user.setPassword(preparePassword(user.getPassword()));

        // Validate role
        if (user.getRole() == null || user.getRole().trim().isEmpty()) {
            user.setRole("EMPLOYEE"); // Default role
        } else {
            String roleUpper = user.getRole().trim().toUpperCase();
            if (!isValidRole(roleUpper)) {
                throw new ServiceException("Invalid user role: " + roleUpper + ". Allowed: EMPLOYEE, ENGINEER, ADMIN.");
            }
            user.setRole(roleUpper);
        }

        user.setName(user.getName().trim());
        if (user.getPhone() != null) {
            user.setPhone(user.getPhone().trim());
        }

        boolean saved = userDAO.save(user);
        if (!saved) {
            throw new ServiceException("Failed to persist user in database.");
        }
        return user;
    }

    @Override
    public User getUserById(Long id) {
        if (id == null) {
            return null;
        }
        return userDAO.findById(id);
    }

    @Override
    public User getUserByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }
        return userDAO.findByEmail(email.trim().toLowerCase());
    }

    @Override
    public List<User> getAllUsers() {
        return userDAO.findAll();
    }

    @Override
    public List<Customer> getAllCustomers() {
        return userDAO.findAllCustomers();
    }

    @Override
    public List<SupportEngineer> getAllEngineers() {
        return userDAO.findAllEngineers();
    }

    @Override
    public List<Admin> getAllAdmins() {
        return userDAO.findAllAdmins();
    }

    @Override
    public boolean updateUser(User user) {
        if (user == null || user.getId() == null) {
            throw new ServiceException("Cannot update user without an ID.");
        }

        if (user.getName() == null || user.getName().trim().isEmpty()) {
            throw new ServiceException("User name cannot be empty.");
        }

        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            throw new ServiceException("Email address cannot be empty.");
        }

        String normalizedEmail = user.getEmail().trim().toLowerCase();
        if (!EMAIL_REGEX.matcher(normalizedEmail).matches()) {
            throw new ServiceException("Invalid email format.");
        }

        // Ensure email uniqueness does not collide with another user
        User existingWithEmail = userDAO.findByEmail(normalizedEmail);
        if (existingWithEmail != null && !existingWithEmail.getId().equals(user.getId())) {
            throw new ServiceException("Email address is already in use by another account.");
        }
        user.setEmail(normalizedEmail);

        if (user.getPassword() != null && !user.getPassword().trim().isEmpty()) {
            user.setPassword(preparePassword(user.getPassword()));
        } else {
            // Preserve existing hashed password if password field was not supplied
            User existing = userDAO.findById(user.getId());
            if (existing != null) {
                user.setPassword(existing.getPassword());
            }
        }

        if (user.getRole() != null) {
            String roleUpper = user.getRole().trim().toUpperCase();
            if (!isValidRole(roleUpper)) {
                throw new ServiceException("Invalid user role: " + roleUpper);
            }
            user.setRole(roleUpper);
        }

        return userDAO.update(user);
    }

    @Override
    public boolean updatePreferredLanguage(Long userId, String language) {
        if (userId == null || userId <= 0) {
            throw new ServiceException("A valid user ID is required.");
        }
        if (!"en".equals(language) && !"ta".equals(language)) {
            throw new ServiceException("Unsupported language selection.");
        }
        return userDAO.updatePreferredLanguage(userId, language);
    }

    @Override
    public boolean deleteUser(Long id) {
        if (id == null) {
            throw new ServiceException("Cannot delete user without an ID.");
        }
        return userDAO.delete(id);
    }

    /**
     * Prepares user password for secure storage using salted SHA-256.
     * If the password is already hashed, preserves it; otherwise computes a fresh salted hash.
     *
     * @param rawPassword plain text or already hashed password
     * @return salted hash representation
     */
    protected String preparePassword(String rawPassword) {
        if (rawPassword == null || rawPassword.trim().isEmpty()) {
            return rawPassword;
        }
        String trimmed = rawPassword.trim();
        // If already hashed (contains salt:hash separator and matches expected length), preserve it
        if (trimmed.contains(":") && trimmed.length() > 30) {
            return trimmed;
        }
        return PasswordUtil.hashPassword(trimmed);
    }

    private boolean isValidRole(String role) {
        return "EMPLOYEE".equals(role) || "ENGINEER".equals(role) || "ADMIN".equals(role);
    }
}
