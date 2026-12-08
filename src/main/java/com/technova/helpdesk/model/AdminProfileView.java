package com.technova.helpdesk.model;

public record AdminProfileView(
        Long id,
        String name,
        String email,
        String role,
        String phone,
        Integer departmentId,
        boolean active) {
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public String getPhone() { return phone; }
    public Integer getDepartmentId() { return departmentId; }
    public boolean isActive() { return active; }
}
