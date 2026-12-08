package com.technova.helpdesk.dao;

import com.technova.helpdesk.model.Department;

import java.util.List;

/**
 * Data Access Object interface for {@link Department} entities.
 */
public interface DepartmentDAO {

    /**
     * Finds a department by ID.
     *
     * @param id department ID
     * @return Department entity or null if not found
     */
    Department findById(Integer id);

    /**
     * Retrieves all departments.
     *
     * @return list of Department entities
     */
    List<Department> findAll();

    /**
     * Saves a new department.
     *
     * @param department entity to save
     * @return true if inserted, false otherwise
     */
    boolean save(Department department);

    /**
     * Updates an existing department.
     *
     * @param department entity with updated details
     * @return true if updated, false otherwise
     */
    boolean update(Department department);

    /**
     * Deletes a department by ID.
     *
     * @param id department ID
     * @return true if deleted, false otherwise
     */
    boolean delete(Integer id);
}
