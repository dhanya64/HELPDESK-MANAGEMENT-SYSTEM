package com.technova.helpdesk.service;

import com.technova.helpdesk.model.Department;

import java.util.List;

/**
 * Service interface defining business logic operations for Department management.
 */
public interface DepartmentService {

    /**
     * Creates a new department after validating that the department name is not empty.
     *
     * @param department entity to create
     * @return true if created successfully, false otherwise
     */
    boolean createDepartment(Department department);

    /**
     * Retrieves a department by ID.
     *
     * @param id department ID
     * @return Department entity or null if not found
     */
    Department getDepartmentById(Integer id);

    /**
     * Retrieves all departments.
     *
     * @return list of Department entities
     */
    List<Department> getAllDepartments();

    /**
     * Updates an existing department.
     *
     * @param department entity with updated details
     * @return true if updated successfully, false otherwise
     */
    boolean updateDepartment(Department department);

    /**
     * Deletes a department by ID.
     *
     * @param id department ID
     * @return true if deleted successfully, false otherwise
     */
    boolean deleteDepartment(Integer id);
}
