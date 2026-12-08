package com.technova.helpdesk.service;

import com.technova.helpdesk.dao.UserDAO;
import com.technova.helpdesk.dao.UserDAOImpl;
import com.technova.helpdesk.exception.AuthenticationException;
import com.technova.helpdesk.exception.ServiceException;
import com.technova.helpdesk.model.Customer;
import com.technova.helpdesk.model.User;
import com.technova.helpdesk.util.PasswordUtil;

import java.util.regex.Pattern;

/**
 * Implementation of {@link AuthenticationService} handling secure credential validation,
 * password hashing, and public customer registration.
 */
public class AuthenticationServiceImpl implements AuthenticationService {

    private static final Pattern EMAIL_REGEX =
            Pattern.compile("^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$");

    private final UserService userService;
    private final UserDAO userDAO;

    /**
     * Constructor injection for UserService and UserDAO.
     *
     * @param userService User management service
     * @param userDAO     User data access object
     */
    public AuthenticationServiceImpl(UserService userService, UserDAO userDAO) {
        this.userService = userService;
        this.userDAO = userDAO;
    }

    /**
     * Default constructor for standard Servlet lifecycle usage.
     */
    public AuthenticationServiceImpl() {
        this.userDAO = new UserDAOImpl();
        this.userService = new UserServiceImpl(this.userDAO);
    }

    @Override
    public User authenticate(String email, String password) {
        if (email == null || email.trim().isEmpty() || password == null || password.isEmpty()) {
            throw new AuthenticationException("Invalid email or password.");
        }

        String normalizedEmail = email.trim().toLowerCase();
        User user = userDAO.findByEmail(normalizedEmail);

        if (user == null) {
            // Generic error message to prevent account enumeration
            throw new AuthenticationException("Invalid email or password.");
        }

        String storedPasswordHash = user.getPassword();
        boolean passwordMatches = PasswordUtil.verifyPassword(password, storedPasswordHash);

        if (!passwordMatches) {
            throw new AuthenticationException("Invalid email or password.");
        }

        if (!user.isActive()) {
            throw new AuthenticationException("This account is deactivated. Contact an administrator.");
        }

        // Return the authenticated user (polymorphic subtype: Customer, SupportEngineer, Admin)
        return user;
    }

    @Override
    public Customer registerCustomer(String name, String email, String password, String phone) {
        if (name == null || name.trim().isEmpty()) {
            throw new ServiceException("Name is required.");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new ServiceException("Email is required.");
        }

        String normalizedEmail = email.trim().toLowerCase();
        if (!EMAIL_REGEX.matcher(normalizedEmail).matches()) {
            throw new ServiceException("Invalid email format.");
        }

        if (isEmailRegistered(normalizedEmail)) {
            throw new ServiceException("Email is already registered.");
        }

        if (password == null || password.trim().isEmpty()) {
            throw new ServiceException("Password cannot be empty.");
        }

        // Secure password hashing with unique salt
        String hashedPassword = PasswordUtil.hashPassword(password);

        // Public registration strictly creates a Customer entity (enforces role="EMPLOYEE")
        Customer customer = new Customer();
        customer.setName(name.trim());
        customer.setEmail(normalizedEmail);
        customer.setPassword(hashedPassword);
        customer.setRole("EMPLOYEE");
        if (phone != null && !phone.trim().isEmpty()) {
            customer.setPhone(phone.trim());
        }

        User registered = userService.registerUser(customer);
        if (registered instanceof Customer c) {
            return c;
        }
        return customer;
    }

    @Override
    public boolean isEmailRegistered(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return userDAO.findByEmail(email.trim().toLowerCase()) != null;
    }
}
