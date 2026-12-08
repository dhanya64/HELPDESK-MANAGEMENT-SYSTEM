package com.technova.helpdesk.model;

import java.time.LocalDateTime;

/**
 * Domain model representing a Customer in the HelpDesk system.
 * <p>
 * Inherits common fields and behavior from {@link User}.
 * Customers can raise support tickets, view updates, add comments, and submit feedback.
 * </p>
 */
public class Customer extends User {

    public static final String ROLE_EMPLOYEE = "EMPLOYEE";

    /**
     * Default no-argument constructor.
     */
    public Customer() {
        super();
        setRole(ROLE_EMPLOYEE);
    }

    /**
     * Constructor for creating a new Customer account.
     */
    public Customer(String name, String email, String password, String phone, Integer departmentId) {
        super(name, email, password, ROLE_EMPLOYEE, phone, departmentId);
    }

    /**
     * Full-field constructor for instantiating Customer from database records.
     */
    public Customer(Long id, String name, String email, String password, String phone, Integer departmentId, LocalDateTime createdAt) {
        super(id, name, email, password, ROLE_EMPLOYEE, phone, departmentId, createdAt);
    }

    @Override
    public String getRoleDescription() {
        return "Employee / Internal Support Requester";
    }

    @Override
    public boolean canManageTickets() {
        return false;
    }

    @Override
    public String toString() {
        return "Customer{" +
                "id=" + getId() +
                ", name='" + getName() + '\'' +
                ", email='" + getEmail() + '\'' +
                ", phone='" + getPhone() + '\'' +
                ", departmentId=" + getDepartmentId() +
                ", createdAt=" + getCreatedAt() +
                '}';
    }
}
