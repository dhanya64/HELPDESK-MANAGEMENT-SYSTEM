package com.technova.helpdesk.model;

public record CustomerContactView(Long id, String name, String email, String phone) {
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
}
