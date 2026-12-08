package com.technova.helpdesk.model;

import java.time.LocalDateTime;

/**
 * Base domain model representing a User in the TechNova HelpDesk Management System.
 * <p>
 * Demonstrates OOP Encapsulation with private fields and public getters/setters,
 * and acts as the parent class for Customer, SupportEngineer, and Admin.
 * </p>
 */
public class User {

    private Long id;
    private String name;
    private String email;
    private String password;
    private String role;
    private String preferredLanguage = "en";
    private String phone;
    private Integer departmentId;
    private LocalDateTime createdAt;
    private boolean active = true;

    /**
     * Default no-argument constructor.
     */
    public User() {
    }

    /**
     * Constructor for creating a new user without an ID or timestamp (pre-persistence).
     *
     * @param name         User's full name
     * @param email        Unique email address
     * @param password     Password / hash
     * @param role         User role (e.g. EMPLOYEE, ENGINEER, ADMIN)
     * @param phone        Contact phone number
     * @param departmentId Associated department identifier
     */
    public User(String name, String email, String password, String role, String phone, Integer departmentId) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
        this.phone = phone;
        this.departmentId = departmentId;
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Full-field constructor for existing database records.
     */
    public User(Long id, String name, String email, String password, String role, String phone, Integer departmentId, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
        this.phone = phone;
        this.departmentId = departmentId;
        this.createdAt = createdAt;
    }

    // =========================================================================
    // Polymorphic Methods (Overridden in Subclasses)
    // =========================================================================

    /**
     * Returns a human-friendly description of the user's role and capabilities.
     * Subclasses override this method to provide role-specific descriptions.
     *
     * @return description string
     */
    public String getRoleDescription() {
        return "Base User Account";
    }

    /**
     * Indicates whether this user has permission to manage and resolve support tickets.
     * Subclasses override this based on their authority.
     *
     * @return true if permitted, false otherwise
     */
    public boolean canManageTickets() {
        return false;
    }

    // =========================================================================
    // Getters and Setters (Encapsulation)
    // =========================================================================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getPreferredLanguage() {
        return preferredLanguage;
    }

    public void setPreferredLanguage(String preferredLanguage) {
        this.preferredLanguage = preferredLanguage;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Integer getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Integer departmentId) {
        this.departmentId = departmentId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", role='" + role + '\'' +
                ", phone='" + phone + '\'' +
                ", departmentId=" + departmentId +
                ", createdAt=" + createdAt +
                '}';
    }
}
