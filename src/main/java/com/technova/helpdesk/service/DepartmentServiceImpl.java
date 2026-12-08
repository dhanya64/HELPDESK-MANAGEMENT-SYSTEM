package com.technova.helpdesk.service;

import com.technova.helpdesk.dao.DepartmentDAO;
import com.technova.helpdesk.dao.DepartmentDAOImpl;
import com.technova.helpdesk.exception.ServiceException;
import com.technova.helpdesk.model.Department;

import java.util.List;

/**
 * Business logic implementation of {@link DepartmentService}.
 */
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentDAO departmentDAO;

    /**
     * Constructor injection for DepartmentDAO.
     *
     * @param departmentDAO Data access object for department operations
     */
    public DepartmentServiceImpl(DepartmentDAO departmentDAO) {
        this.departmentDAO = departmentDAO;
    }

    /**
     * Default constructor for standard Servlet lifecycle usage.
     */
    public DepartmentServiceImpl() {
        this(new DepartmentDAOImpl());
    }

    @Override
    public boolean createDepartment(Department department) {
        if (department == null) {
            throw new ServiceException("Department details cannot be null.");
        }
        if (department.getName() == null || department.getName().trim().isEmpty()) {
            throw new ServiceException("Department name cannot be empty.");
        }
        department.setName(department.getName().trim());
        if (department.getDescription() != null) {
            department.setDescription(department.getDescription().trim());
        }
        return departmentDAO.save(department);
    }

    @Override
    public Department getDepartmentById(Integer id) {
        if (id == null) {
            return null;
        }
        return departmentDAO.findById(id);
    }

    @Override
    public List<Department> getAllDepartments() {
        return departmentDAO.findAll();
    }

    @Override
    public boolean updateDepartment(Department department) {
        if (department == null || department.getId() == null) {
            throw new ServiceException("Cannot update department without an ID.");
        }
        if (department.getName() == null || department.getName().trim().isEmpty()) {
            throw new ServiceException("Department name cannot be empty.");
        }
        department.setName(department.getName().trim());
        if (department.getDescription() != null) {
            department.setDescription(department.getDescription().trim());
        }
        return departmentDAO.update(department);
    }

    @Override
    public boolean deleteDepartment(Integer id) {
        if (id == null) {
            throw new ServiceException("Cannot delete department without an ID.");
        }
        return departmentDAO.delete(id);
    }
}
