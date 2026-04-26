package com.example.vehicle_system.controller;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBController {
    // Database credentials
    private String url = "jdbc:postgresql://localhost:5432/vehicle_system_db";
    private String user = "postgres";
    private String password = "your_password";

    public Connection getConnection() {
        try {
            // Establishing connection via JDBC
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            // Exception Handling requirement
            System.out.println("Connection Error: " + e.getMessage());
            return null;
        }
    }
}