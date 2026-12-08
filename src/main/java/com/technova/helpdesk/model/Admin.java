package com.technova.helpdesk.model;

import java.time.LocalDateTime;

/**
 * Domain model representing an Administrator in the HelpDesk system.
 * <p>
 * Inherits common fields and behavior from {@link User}.
 * Administrators have full system privileges: user management, engineer assignments,
 * department administration, FAQ authoring, and analytics access.
 * </p>
 */
public class Admin extends User {

    public static final String ROLE_ADMIN = "ADMIN";

    /**
     * Default no-argument constructor.
     */
    public Admin() {
        super();
        setRole(ROLE_ADMIN);
    }

    /**
     * Constructor for creating a new Admin account.
     */
    public Admin(String name, String email, String password, String phone, Integer departmentId) {
        super(name, email, password, ROLE_ADMIN, phone, departmentId);
    }

    /**
     * Full-field constructor for instantiating Admin from database records.
     */
    public Admin(Long id, String name, String email, String password, String phone, Integer departmentId, LocalDateTime createdAt) {
        super(id, name, email, password, ROLE_ADMIN, phone, departmentId, createdAt);
    }

    @Override
    public String getRoleDescription() {
        return "System Administrator (Full administrative access)";
    }

    @Override
    public boolean canManageTickets() {
        return true;
    }

    @Override
    public String toString() {
        return "Admin{" +
                "id=" + getId() +
                ", name='" + getName() + '\'' +
                ", email='" + getEmail() + '\'' +
                ", phone='" + getPhone() + '\'' +
                ", departmentId=" + getDepartmentId() +
                ", createdAt=" + getCreatedAt() +
                '}';
    }
}
