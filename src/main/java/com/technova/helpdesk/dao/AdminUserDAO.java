package com.technova.helpdesk.dao;

import com.technova.helpdesk.model.AdminUserSummary;

import java.util.List;

public interface AdminUserDAO {
    List<AdminUserSummary> searchUsers(String role, String accountStatus, String searchTerm);

    AdminUserSummary findUserSummary(Long userId);

    boolean emailInUse(String email, Long excludingUserId);

    boolean setUserActive(Long userId, boolean active);

    boolean updatePermittedDetails(Long userId, String name, String email, String phone, Integer departmentId);
}
