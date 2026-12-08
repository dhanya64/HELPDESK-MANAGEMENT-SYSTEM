package com.technova.helpdesk.model;

public class EngineerProfileView {
    private final String name;
    private final String email;
    private final String phone;
    private final String role;

    public EngineerProfileView(String name, String email, String phone, String role) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.role = role;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getRole() {
        return role;
    }
}
