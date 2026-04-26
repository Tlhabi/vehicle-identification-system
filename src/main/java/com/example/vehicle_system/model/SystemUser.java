package com.example.vehicle_system.model;

public class SystemUser {
    private String userId;
    private String username;
    private String role;
    private boolean isActive;

    public SystemUser(String userId, String username, String role, boolean isActive) {
        this.userId = userId;
        this.username = username;
        this.role = role;
        this.isActive = isActive;
    }

    public String getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public boolean isActive() { return isActive; }
}