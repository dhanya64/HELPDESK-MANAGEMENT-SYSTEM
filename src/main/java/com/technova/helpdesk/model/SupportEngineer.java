package com.technova.helpdesk.model;

import java.time.LocalDateTime;

/**
 * Domain model representing a Support Engineer in the HelpDesk system.
 * <p>
 * Inherits common fields and behavior from {@link User}.
 * Support Engineers can be assigned to tickets, post technical comments,
 * and update ticket status to IN_PROGRESS or RESOLVED.
 * </p>
 */
public class SupportEngineer extends User {

    public static final String ROLE_ENGINEER = "ENGINEER";

    /**
     * Default no-argument constructor.
     */
    public SupportEngineer() {
        super();
        setRole(ROLE_ENGINEER);
    }

    /**
     * Constructor for creating a new Support Engineer account.
     */
    public SupportEngineer(String name, String email, String password, String phone, Integer departmentId) {
        super(name, email, password, ROLE_ENGINEER, phone, departmentId);
    }

    /**
     * Full-field constructor for instantiating SupportEngineer from database records.
     */
    public SupportEngineer(Long id, String name, String email, String password, String phone, Integer departmentId, LocalDateTime createdAt) {
        super(id, name, email, password, ROLE_ENGINEER, phone, departmentId, createdAt);
    }

    @Override
    public String getRoleDescription() {
        return "Technical Support Engineer (Resolves and updates tickets)";
    }

    @Override
    public boolean canManageTickets() {
        return true;
    }

    @Override
    public String toString() {
        return "SupportEngineer{" +
                "id=" + getId() +
                ", name='" + getName() + '\'' +
                ", email='" + getEmail() + '\'' +
                ", phone='" + getPhone() + '\'' +
                ", departmentId=" + getDepartmentId() +
                ", createdAt=" + getCreatedAt() +
                '}';
    }
}
