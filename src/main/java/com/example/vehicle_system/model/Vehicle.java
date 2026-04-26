package com.example.vehicle_system.model;

public class Vehicle {
    private String registration;
    private String make;
    private String model;

    public Vehicle(String registration, String make, String model) {
        this.registration = registration;
        this.make = make;
        this.model = model;
    }

    // These getters must match the PropertyValueFactory in the Controller
    public String getRegistration() { return registration; }
    public String getMake() { return make; }
    public String getModel() { return model; }

}