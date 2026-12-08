package com.technova.helpdesk.model;

/**
 * Domain model representing a Department in TechNova Solutions.
 * <p>
 * Departments group support functions such as Technical Support, Network Operations,
 * Billing & Accounts, and Customer Success.
 * </p>
 */
public class Department {

    private Integer id;
    private String name;
    private String description;

    /**
     * Default no-argument constructor.
     */
    public Department() {
    }

    /**
     * Constructor for creating a new Department without an ID.
     */
    public Department(String name, String description) {
        this.name = name;
        this.description = description;
    }

    /**
     * Full-field constructor for existing database records.
     */
    public Department(Integer id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    // =========================================================================
    // Getters and Setters
    // =========================================================================

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "Department{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}
