package com.example.vehicle_system.model;

// Inherits from Person
public class Customer extends Person {
    private String email;

    public Customer(String name, String phone, String email) {
        super(name, phone); // Calls parent constructor
        this.email = email;
    }

    @Override
    public String getDetails() {
        // Polymorphism: Specific implementation for Customer
        return "Customer: " + name + " | Contact: " + phone;
    }
}