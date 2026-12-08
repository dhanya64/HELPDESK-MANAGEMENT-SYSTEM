package com.technova.helpdesk.service;

import com.technova.helpdesk.model.Admin;
import com.technova.helpdesk.model.Customer;
import com.technova.helpdesk.model.SupportEngineer;
import com.technova.helpdesk.model.User;

import java.util.List;

/**
 * Service interface defining business logic operations for User management.
 */
public interface UserService {

    /**
     * Registers or creates a new user after validating business rules:
     * (non-empty fields, valid email format, unique email, allowed roles).
     *
     * @param user user entity to register
     * @return the registered User entity with generated ID
     */
    User registerUser(User user);

    /**
     * Retrieves a user by ID.
     *
     * @param id user ID
     * @return User entity or null if not found
     */
    User getUserById(Long id);

    /**
     * Retrieves a user by unique email address.
     *
     * @param email user email
     * @return User entity or null if not found
     */
    User getUserByEmail(String email);

    /**
     * Retrieves all system users.
     *
     * @return list of User entities
     */
    List<User> getAllUsers();

    /**
     * Retrieves all Customer accounts.
     *
     * @return list of Customer entities
     */
    List<Customer> getAllCustomers();

    /**
     * Retrieves all Support Engineer accounts.
     *
     * @return list of SupportEngineer entities
     */
    List<SupportEngineer> getAllEngineers();

    /**
     * Retrieves all Administrator accounts.
     *
     * @return list of Admin entities
     */
    List<Admin> getAllAdmins();

    /**
     * Updates an existing user's information after validating business constraints.
     *
     * @param user user entity with updated information
     * @return true if updated successfully, false otherwise
     */
    boolean updateUser(User user);

    boolean updatePreferredLanguage(Long userId, String language);

    /**
     * Deletes a user account by primary key ID.
     *
     * @param id user ID
     * @return true if deleted successfully, false otherwise
     */
    boolean deleteUser(Long id);
}
