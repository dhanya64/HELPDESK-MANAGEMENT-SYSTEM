package com.technova.helpdesk.service;

import com.technova.helpdesk.exception.AuthenticationException;
import com.technova.helpdesk.model.Customer;
import com.technova.helpdesk.model.User;

/**
 * Service interface for user authentication, public customer registration, and credential security.
 */
public interface AuthenticationService {

    /**
     * Authenticates a user using email and password.
     *
     * @param email    user email
     * @param password user plain-text password
     * @return the authenticated User entity (polymorphic instance: Customer, SupportEngineer, or Admin)
     * @throws AuthenticationException if credentials are invalid or missing
     */
    User authenticate(String email, String password);

    /**
     * Public registration method specifically creating a Customer account.
     * Hashes the password and enforces Customer role constraint.
     *
     * @param name     customer full name
     * @param email    customer email
     * @param password customer plain-text password
     * @param phone    customer contact number
     * @return the persisted Customer entity with generated ID
     */
    Customer registerCustomer(String name, String email, String password, String phone);

    /**
     * Checks if an email address is already registered in the system.
     *
     * @param email email to check
     * @return true if registered, false otherwise
     */
    boolean isEmailRegistered(String email);
}
