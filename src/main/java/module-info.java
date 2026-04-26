module com.example.vehicle_system {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.vehicle_system to javafx.fxml;
    opens com.example.vehicle_system.controller to javafx.fxml;
    opens com.example.vehicle_system.model to javafx.base;

    exports com.example.vehicle_system;
}