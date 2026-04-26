package com.example.vehicle_system.model;

public class ServiceRecord {
    private String vehicleReg;
    private String serviceDate;
    private String serviceType;
    private String mechanicName;
    private double cost;

    public ServiceRecord(String vehicleReg, String serviceDate, String serviceType, String mechanicName, double cost) {
        this.vehicleReg = vehicleReg;
        this.serviceDate = serviceDate;
        this.serviceType = serviceType;
        this.mechanicName = mechanicName;
        this.cost = cost;
    }

    public String getVehicleReg() { return vehicleReg; }
    public String getServiceDate() { return serviceDate; }
    public String getServiceType() { return serviceType; }
    public String getMechanicName() { return mechanicName; }
    public double getCost() { return cost; }

    @Override
    public String toString() {
        return serviceDate + " | " + serviceType + " | " + mechanicName + " | $" + cost;
    }
}