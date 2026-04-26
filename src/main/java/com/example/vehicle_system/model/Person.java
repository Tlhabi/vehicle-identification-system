package com.example.vehicle_system.model;

// Base Class for Inheritance
public class Person {
    protected String name;
    protected String phone;

    public Person(String name, String phone) {
        this.name = name;
        this.phone = phone;
    }

    // This method will demonstrate Polymorphism
    public String getDetails() {
        return "Name: " + name;
    }
}