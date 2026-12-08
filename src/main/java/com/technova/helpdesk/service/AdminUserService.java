package com.technova.helpdesk.service;

import com.technova.helpdesk.model.AdminUserSummary;
import com.technova.helpdesk.model.SupportEngineer;

import java.util.List;

public interface AdminUserService {
    List<AdminUserSummary> searchUsers(String role, String accountStatus, String searchTerm);

    AdminUserSummary getUser(Long userId);

    boolean setActive(Long userId, boolean active);

    boolean updateDetails(Long userId, String name, String email, String phone, Integer departmentId);

    SupportEngineer createEngineer(String name, String email, String password, String phone, Integer departmentId);
}
