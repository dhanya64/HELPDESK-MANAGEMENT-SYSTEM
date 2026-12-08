package com.technova.helpdesk.dao;

import com.technova.helpdesk.model.Admin;
import com.technova.helpdesk.model.Customer;
import com.technova.helpdesk.model.SupportEngineer;
import com.technova.helpdesk.model.User;

import java.util.List;

/**
 * Data Access Object interface for {@link User} entities and their role subtypes.
 */
public interface UserDAO {

    /**
     * Finds a user by primary key ID.
     *
     * @param id user ID
     * @return User subclass instance (Customer, SupportEngineer, Admin) or null if not found
     */
    User findById(Long id);

    /**
     * Finds a user by unique email address.
     *
     * @param email unique email address
     * @return User subclass instance or null if not found
     */
    User findByEmail(String email);

    /**
     * Retrieves all users registered in the system.
     *
     * @return list of User entities
     */
    List<User> findAll();

    /**
     * Retrieves users matching a specific role (e.g., EMPLOYEE, ENGINEER, ADMIN).
     *
     * @param role user role name
     * @return list of matching User entities
     */
    List<User> findByRole(String role);

    /**
     * Persists a new user record into the database.
     * Generates and assigns the auto-increment ID to the user object.
     *
     * @param user user entity to save
     * @return true if inserted successfully, false otherwise
     */
    boolean save(User user);

    /**
     * Updates an existing user's details.
     *
     * @param user user entity containing updated fields
     * @return true if updated successfully, false otherwise
     */
    boolean update(User user);

    boolean updatePreferredLanguage(Long userId, String language);

    /**
     * Deletes a user by primary key ID.
     *
     * @param id user ID
     * @return true if deleted successfully, false otherwise
     */
    boolean delete(Long id);

    /**
     * Retrieves all Customer accounts.
     *
     * @return list of Customer entities
     */
    List<Customer> findAllCustomers();

    /**
     * Retrieves all Support Engineer accounts.
     *
     * @return list of SupportEngineer entities
     */
    List<SupportEngineer> findAllEngineers();

    /**
     * Retrieves all Administrator accounts.
     *
     * @return list of Admin entities
     */
    List<Admin> findAllAdmins();
}
