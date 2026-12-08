package com.technova.helpdesk.model;

import java.time.LocalDateTime;

public record AdminUserSummary(
        Long id,
        String name,
        String email,
        String role,
        String phone,
        Integer departmentId,
        String departmentName,
        boolean active,
        LocalDateTime createdAt) {
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public String getPhone() { return phone; }
    public Integer getDepartmentId() { return departmentId; }
    public String getDepartmentName() { return departmentName; }
    public boolean isActive() { return active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
