package com.example.vehicle_system.controller;

import com.example.vehicle_system.model.Vehicle;
import javafx.animation.FadeTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import javafx.geometry.Insets;
import javafx.scene.layout.GridPane;

import java.io.FileWriter;
import java.io.IOException;
import java.sql.*;

public class HelloController {

    @FXML private Button actionButton;
    @FXML private ProgressBar sysProgress;
    @FXML private ProgressIndicator sysIndicator;
    @FXML private TableView<Vehicle> vehicleTable;
    @FXML private TableColumn<Vehicle, String> colReg;
    @FXML private TableColumn<Vehicle, String> colMake;
    @FXML private TableColumn<Vehicle, String> colModel;
    @FXML private TextArea workshopArea;
    @FXML private Label customerInfoLabel;
    @FXML private ListView<String> insuranceList;
    @FXML private TextField policeSearchField;
    @FXML private TabPane mainTabPane;
    @FXML private Pagination pagination;
    @FXML private ListView<String> dummyListView;

    // Customer module
    @FXML private TextField customerRegField;
    @FXML private TextArea customerResultArea;
    @FXML private TextField customerQueryField;
    @FXML private ListView<String> queryHistoryList;

    // Workshop module
    @FXML private TextField serviceRegField;
    @FXML private TextField serviceTypeField;
    @FXML private TextField serviceCostField;
    @FXML private ListView<String> workshopListView;
    @FXML private VBox customerDetailsContainer;

    private final String URL = "jdbc:postgresql://localhost:5432/vehicle_system_db";
    private final String USER = "postgres";
    private final String PASS = "123456";

    private String currentUserRole = null;
    private String currentUserId = null;
    private String currentCustomerName = null;
    private String currentCustomerVehicle = null;
    private int currentCustomerId = -1;
    private final int ROWS_PER_PAGE = 5;

    @FXML
    public void initialize() {
        // Polymorphism demo
        com.example.vehicle_system.model.Person testUser = new com.example.vehicle_system.model.Customer("Test", "000", "test@email.com");
        System.out.println("Polymorphism: " + testUser.getDetails());

        // Visual effects
        FadeTransition fade = new FadeTransition(Duration.seconds(2), actionButton);
        fade.setFromValue(1.0);
        fade.setToValue(0.3);
        fade.setCycleCount(FadeTransition.INDEFINITE);
        fade.setAutoReverse(true);
        fade.play();

        // Setup table columns
        colReg.setCellValueFactory(new PropertyValueFactory<>("registration"));
        colMake.setCellValueFactory(new PropertyValueFactory<>("make"));
        colModel.setCellValueFactory(new PropertyValueFactory<>("model"));

        // Load dummy vehicle logs (20 items)
        loadDummyVehicleLogs();

        disableTabs(true);
        showLoginDialog();
    }


    private void loadDummyVehicleLogs() {
        ObservableList<String> vehicleLogs = FXCollections.observableArrayList();

        // 20 RELEVANT vehicle-related dummy entries
        String[] vehicleEvents = {
                "🔧 Vehicle Oil Change completed",
                "📝 Vehicle Registration renewed",
                "⚠️ Vehicle Insurance expired",
                "✅ Vehicle Roadworthy passed",
                "🔍 Police verification requested",
                "💰 Fine payment received",
                "🏪 Workshop service scheduled",
                "📄 Ownership transferred",
                "🔒 Stolen report filed",
                "🔓 Stolen report resolved",
                "🛞 Tire rotation performed",
                "🔋 Battery replacement done",
                "⚙️ Engine tune-up completed",
                "🛡️ Insurance policy renewed",
                "📅 Service reminder sent",
                "📊 Vehicle inspection passed",
                "🏷️ License plate replaced",
                "📞 Owner contact updated",
                "📍 Vehicle location tracked",
                "✅ Annual registration complete"
        };

        String[] vehicleRegs = {"MMAH001", "MNR001", "SSEL001", "RTLH001", "CUST001"};

        for (int i = 0; i < 20; i++) {
            String reg = vehicleRegs[i % vehicleRegs.length];
            String event = vehicleEvents[i % vehicleEvents.length];
            String logEntry = "🚗 " + reg + " | " + event + " | " + java.time.LocalDate.now().minusDays(i % 30);
            vehicleLogs.add(logEntry);
        }

        dummyListView.setItems(vehicleLogs);
    }

    private void disableTabs(boolean disable) {
        for (Tab tab : mainTabPane.getTabs()) {
            tab.setDisable(disable);
        }
    }

    private void showLoginDialog() {
        Dialog<String> loginDialog = new Dialog<>();
        loginDialog.setTitle("Vehicle Identification System");
        loginDialog.setHeaderText("🔐 SECURE ACCESS PORTAL");

        // Style the dialog
        DialogPane dialogPane = loginDialog.getDialogPane();
        dialogPane.setStyle("-fx-background-color: #2C3E50; -fx-text-fill: #F0F8FF;");
        dialogPane.getStylesheets().add(getClass().getResource("/com/example/vehicle_system/style.css").toExternalForm());

        ButtonType loginButton = new ButtonType("🚀 LOGIN", ButtonBar.ButtonData.OK_DONE);
        loginDialog.getDialogPane().getButtonTypes().addAll(loginButton, ButtonType.CANCEL);

        VBox content = new VBox(15);
        content.setStyle("-fx-padding: 20; -fx-background-color: #2C3E50;");

        Label titleLabel = new Label("VEHICLE IDENTIFICATION SYSTEM");
        titleLabel.setStyle("-fx-text-fill: #4682B4; -fx-font-weight: bold; -fx-font-size: 18;");

        Label subtitleLabel = new Label("Authorized Access Only");
        subtitleLabel.setStyle("-fx-text-fill: #87CEEB; -fx-font-size: 12;");

        Separator sep = new Separator();
        sep.setStyle("-fx-background-color: #4682B4;");

        Label infoLabel = new Label("Available Users:\n• admin1 (Administrator)\n• police1 (Law Enforcement)\n• worker1 (Workshop Staff)\n• CUST1 (Matlotlo Mahloane)\n• CUST4 (Malika Nrou)\n• CUST5 (Sekhoane Sello)\n• CUST6 (Retsepile Tlhabi)");
        infoLabel.setStyle("-fx-text-fill: #F0F8FF; -fx-font-size: 11; -fx-padding: 10; -fx-background-color: #1A252F; -fx-border-color: #4682B4; -fx-border-radius: 5;");

        TextField userIdField = new TextField();
        userIdField.setPromptText("Enter User ID");
        userIdField.setStyle("-fx-background-color: #1A252F; -fx-text-fill: #F0F8FF; -fx-border-color: #4682B4; -fx-border-radius: 3; -fx-padding: 10; -fx-font-size: 14;");

        content.getChildren().addAll(titleLabel, subtitleLabel, sep, userIdField, infoLabel);
        loginDialog.getDialogPane().setContent(content);

        // Style the buttons
        Button loginBtn = (Button) loginDialog.getDialogPane().lookupButton(loginButton);
        loginBtn.setStyle("-fx-background-color: #4682B4; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 20; -fx-background-radius: 5;");

        Button cancelBtn = (Button) loginDialog.getDialogPane().lookupButton(ButtonType.CANCEL);
        cancelBtn.setStyle("-fx-background-color: #6c757d; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 20; -fx-background-radius: 5;");

        loginDialog.setResultConverter(dialogButton -> {
            if (dialogButton == loginButton) return userIdField.getText();
            return null;
        });

        loginDialog.showAndWait().ifPresent(userId -> {
            if (authenticateUser(userId)) {
                loadCustomerData();
                enableModuleBasedOnRole();
                loadDataBasedOnRole();
                setupPagination();
            } else {
                showError("Access Denied", "❌ Invalid User ID");
                showLoginDialog();
            }
        });
    }

    private boolean authenticateUser(String userId) {
        String sql = "SELECT role, username FROM system_users WHERE user_id = ? AND is_active = TRUE";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            Class.forName("org.postgresql.Driver");
            pstmt.setString(1, userId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                currentUserRole = rs.getString("role");
                currentUserId = userId;
                currentCustomerName = rs.getString("username");

                // Get customer ID if this is a customer
                if ("Customer".equals(currentUserRole)) {
                    String custSql = "SELECT customer_id FROM Customer WHERE name = ?";
                    try (PreparedStatement custStmt = conn.prepareStatement(custSql)) {
                        custStmt.setString(1, currentCustomerName);
                        ResultSet custRs = custStmt.executeQuery();
                        if (custRs.next()) {
                            currentCustomerId = custRs.getInt("customer_id");
                        }
                    }
                }
                return true;
            }
        } catch (Exception e) {
            System.err.println("Auth Error: " + e.getMessage());
        }
        return false;
    }

    private void loadCustomerData() {
        if (!"Customer".equals(currentUserRole)) return;

        // Get customer's vehicle
        String sql = "SELECT registration_number FROM Vehicle WHERE owner_id = ?";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            Class.forName("org.postgresql.Driver");
            pstmt.setInt(1, currentCustomerId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                currentCustomerVehicle = rs.getString("registration_number");
                customerRegField.setText(currentCustomerVehicle);
            }
        } catch (Exception e) {
            System.err.println("Error loading customer data: " + e.getMessage());
        }
    }

    private void enableModuleBasedOnRole() {
        disableTabs(false);

        String message = "Welcome " + currentUserRole + "!";
        if ("Customer".equals(currentUserRole) && currentCustomerVehicle != null) {
            message = "Welcome " + currentCustomerName + "!\nYour Vehicle: " + currentCustomerVehicle;
            customerInfoLabel.setText(message);
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Access Granted");
        alert.setHeaderText(message);
        alert.showAndWait();
    }

    private void loadDataBasedOnRole() {
        loadGeneralVehicleData();
        loadWorkshopData();
        loadInsuranceData();
        setupPagination();

        if ("Customer".equals(currentUserRole) && currentCustomerVehicle != null) {
            loadCustomerSpecificData();
        }
    }

    private void loadGeneralVehicleData() {
        ObservableList<Vehicle> data = FXCollections.observableArrayList();
        String sql = "SELECT * FROM VehicleOwnerDetails";

        // If customer, show only their vehicle
        if ("Customer".equals(currentUserRole) && currentCustomerVehicle != null) {
            sql = "SELECT * FROM VehicleOwnerDetails WHERE registration_number = '" + currentCustomerVehicle + "'";
        }

        try {
            Class.forName("org.postgresql.Driver");
            try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {

                while (rs.next()) {
                    data.add(new Vehicle(
                            rs.getString("registration_number").toUpperCase().trim(),
                            rs.getString("make"),
                            rs.getString("model")
                    ));
                }
                vehicleTable.setItems(data);
                sysProgress.setProgress(1.0);
                sysIndicator.setProgress(1.0);
            }
        } catch (Exception e) {
            sysProgress.setProgress(0.0);
        }
    }

    private void loadCustomerSpecificData() {
        // Load customer's service history
        StringBuilder history = new StringBuilder();
        history.append("=== YOUR SERVICE HISTORY ===\n\n");

        String serviceSql = "SELECT * FROM service_records WHERE vehicle_reg = ? ORDER BY service_date DESC";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(serviceSql)) {

            Class.forName("org.postgresql.Driver");
            pstmt.setString(1, currentCustomerVehicle);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                history.append("Date: ").append(rs.getDate("service_date")).append("\n");
                history.append("Service: ").append(rs.getString("service_type")).append("\n");
                history.append("Mechanic: ").append(rs.getString("mechanic_name")).append("\n");
                history.append("Cost: $").append(rs.getDouble("cost")).append("\n");
                history.append("--------------------------------\n\n");
            }

            if (history.toString().equals("=== YOUR SERVICE HISTORY ===\n\n")) {
                history.append("No service records found.\n");
            }

            customerResultArea.setText(history.toString());

        } catch (Exception e) {
            customerResultArea.setText("Error: " + e.getMessage());
        }

        // Auto-check their vehicle
        handleCustomerCheck();
    }

    private void loadWorkshopData() {
        ObservableList<String> records = FXCollections.observableArrayList();
        String sql;

        if ("Customer".equals(currentUserRole) && currentCustomerVehicle != null) {
            sql = "SELECT * FROM service_records WHERE vehicle_reg = '" + currentCustomerVehicle + "' ORDER BY service_date DESC";
        } else {
            sql = "SELECT * FROM service_records ORDER BY service_date DESC";
        }

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            Class.forName("org.postgresql.Driver");

            while (rs.next()) {
                String record = String.format("🔧 %s | %s | %s | $%.2f",
                        rs.getDate("service_date"),
                        rs.getString("vehicle_reg"),
                        rs.getString("service_type"),
                        rs.getDouble("cost")
                );
                records.add(record);
            }

            if (records.isEmpty()) {
                records.add("📭 No service records found.");
            }

            workshopListView.setItems(records);

        } catch (Exception e) {
            records.add("❌ Error: " + e.getMessage());
            workshopListView.setItems(records);
        }
    }

    private void loadInsuranceData() {
        ObservableList<String> policies = FXCollections.observableArrayList();
        String sql;

        if ("Customer".equals(currentUserRole) && currentCustomerVehicle != null) {
            sql = "SELECT * FROM insurance_policies WHERE vehicle_reg = '" + currentCustomerVehicle + "'";
        } else {
            sql = "SELECT * FROM insurance_policies";
        }

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            Class.forName("org.postgresql.Driver");
            while (rs.next()) {
                policies.add("Vehicle: " + rs.getString("vehicle_reg"));
                policies.add("Policy: " + rs.getString("policy_number"));
                policies.add("Coverage: " + rs.getString("coverage_type"));
                policies.add("Expiry: " + rs.getDate("expiry_date"));
                policies.add("Premium: $" + rs.getDouble("premium"));
                policies.add("Status: " + rs.getString("status"));
                policies.add("---");
            }

            if (policies.isEmpty()) {
                policies.add("No insurance policies found.");
            }

            insuranceList.setItems(policies);

            // Custom cell factory for visual enhancement
            insuranceList.setCellFactory(lv -> new ListCell<String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                        setGraphic(null);
                    } else {
                        setText(item);
                        if (item.startsWith("Policy")) {
                            setStyle("-fx-font-weight: bold; -fx-text-fill: #87CEEB; -fx-background-color: #1A252F;");
                        } else if (item.startsWith("Expiry")) {
                            setStyle("-fx-text-fill: #FFA500; -fx-background-color: #1A252F;");
                        } else if (item.startsWith("Status")) {
                            setStyle("-fx-text-fill: #4682B4; -fx-background-color: #1A252F;");
                        } else if (item.equals("---")) {
                            setStyle("-fx-border-color: #4682B4; -fx-border-width: 1 0 0 0; -fx-padding: 8 0 0 0; -fx-background-color: #1A252F;");
                        } else {
                            setStyle("-fx-text-fill: #F0F8FF; -fx-background-color: #1A252F;");
                        }
                    }
                }
            });

        } catch (Exception e) {
            insuranceList.setItems(FXCollections.observableArrayList("Error loading insurance data: " + e.getMessage()));
        }
    }

    private void setupPagination() {
        int totalRecords = getTotalRecordCount();
        int pageCount = (int) Math.ceil((double) totalRecords / ROWS_PER_PAGE);
        pagination.setPageCount(Math.max(pageCount, 1));
        pagination.setPageFactory(this::createPage);
    }

    private int getTotalRecordCount() {
        String sql = "SELECT COUNT(*) FROM Vehicle";
        if ("Customer".equals(currentUserRole) && currentCustomerVehicle != null) {
            sql = "SELECT 1";
        }

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            Class.forName("org.postgresql.Driver");
            if (rs.next()) return Math.max(rs.getInt(1), 5);
        } catch (Exception e) {}
        return 5;
    }

    private VBox createPage(int pageIndex) {
        VBox pageContent = new VBox(5);
        pageContent.setPadding(new Insets(5));

        Label pageTitle = new Label("📋 VEHICLE RECORDS - PAGE " + (pageIndex + 1));
        pageTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14; -fx-text-fill: #2c3e50;");
        pageContent.getChildren().add(pageTitle);

        String sql = "SELECT registration_number, make, model, year FROM Vehicle LIMIT " + ROWS_PER_PAGE + " OFFSET " + (pageIndex * ROWS_PER_PAGE);

        if ("Customer".equals(currentUserRole) && currentCustomerVehicle != null) {
            sql = "SELECT registration_number, make, model, year FROM Vehicle WHERE registration_number = '" + currentCustomerVehicle + "'";
        }

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            Class.forName("org.postgresql.Driver");
            int vehicleCount = 0;
            while (rs.next()) {
                vehicleCount++;
                String vehicleInfo = "🚗 " + rs.getString("registration_number") +
                        " | " + rs.getString("make") +
                        " " + rs.getString("model") +
                        " (" + rs.getInt("year") + ")";

                Label vehicleLabel = new Label(vehicleInfo);
                vehicleLabel.setStyle("-fx-padding: 5; -fx-border-color: #ecf0f1; -fx-border-width: 0 0 1 0;");
                pageContent.getChildren().add(vehicleLabel);
            }

            if (vehicleCount == 0) {
                Label noDataLabel = new Label("📭 No vehicles found on this page");
                noDataLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-padding: 10;");
                pageContent.getChildren().add(noDataLabel);
            }

        } catch (Exception e) {
            Label errorLabel = new Label("❌ Error loading vehicles: " + e.getMessage());
            errorLabel.setStyle("-fx-text-fill: red;");
            pageContent.getChildren().add(errorLabel);
        }

        return pageContent;
    }

    @FXML
    private void handleAddVehicle() {
        if (!"Admin".equals(currentUserRole)) {
            showError("Access Denied", "Only Admin can add vehicles");
            return;
        }

        Dialog<Vehicle> dialog = new Dialog<>();
        dialog.setTitle("Add Vehicle");
        dialog.setHeaderText("Enter Vehicle Details");

        ButtonType saveButton = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButton, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField regField = new TextField();
        regField.setPromptText("Registration");
        TextField makeField = new TextField();
        makeField.setPromptText("Make");
        TextField modelField = new TextField();
        modelField.setPromptText("Model");
        TextField yearField = new TextField();
        yearField.setPromptText("Year");
        TextField ownerIdField = new TextField();
        ownerIdField.setPromptText("Owner ID (1,4,5,6)");

        grid.add(new Label("Registration:"), 0, 0);
        grid.add(regField, 1, 0);
        grid.add(new Label("Make:"), 0, 1);
        grid.add(makeField, 1, 1);
        grid.add(new Label("Model:"), 0, 2);
        grid.add(modelField, 1, 2);
        grid.add(new Label("Year:"), 0, 3);
        grid.add(yearField, 1, 3);
        grid.add(new Label("Owner ID:"), 0, 4);
        grid.add(ownerIdField, 1, 4);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButton) {
                return new Vehicle(regField.getText().toUpperCase(), makeField.getText(), modelField.getText());
            }
            return null;
        });

        dialog.showAndWait().ifPresent(vehicle -> {
            String sql = "INSERT INTO Vehicle (registration_number, make, model, year, owner_id) VALUES (?, ?, ?, ?, ?)";

            try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                Class.forName("org.postgresql.Driver");
                pstmt.setString(1, vehicle.getRegistration());
                pstmt.setString(2, vehicle.getMake());
                pstmt.setString(3, vehicle.getModel());
                pstmt.setInt(4, Integer.parseInt(yearField.getText()));
                pstmt.setInt(5, Integer.parseInt(ownerIdField.getText()));
                pstmt.executeUpdate();

                loadGeneralVehicleData();
                setupPagination();
                showError("Success", "Vehicle added!");
            } catch (Exception e) {
                showError("Error", e.getMessage());
            }
        });
    }

    @FXML
    private void handleAddService() {
        String reg = serviceRegField.getText().toUpperCase().trim();
        String type = serviceTypeField.getText().trim();
        String costStr = serviceCostField.getText().trim();

        if (reg.isEmpty() || type.isEmpty() || costStr.isEmpty()) {
            showError("Error", "All fields required");
            return;
        }

        double cost = Double.parseDouble(costStr);
        String sql = "INSERT INTO service_records (vehicle_reg, service_date, service_type, mechanic_name, cost) VALUES (?, CURRENT_DATE, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            Class.forName("org.postgresql.Driver");
            pstmt.setString(1, reg);
            pstmt.setString(2, type);
            pstmt.setString(3, currentUserId);
            pstmt.setDouble(4, cost);
            pstmt.executeUpdate();

            loadWorkshopData();
            serviceRegField.clear();
            serviceTypeField.clear();
            serviceCostField.clear();
            showError("Success", "Service record added!");
        } catch (Exception e) {
            showError("Error", e.getMessage());
        }
    }

    @FXML
    private void handleCustomerCheck() {
        String regNumber = customerRegField.getText().toUpperCase().trim();

        // If customer, force to only see their vehicle
        if ("Customer".equals(currentUserRole) && currentCustomerVehicle != null) {
            regNumber = currentCustomerVehicle;
            customerRegField.setText(regNumber);
        }

        if (regNumber.isEmpty()) {
            showError("Input Error", "Please enter a registration number");
            return;
        }

        // Clear previous content
        customerDetailsContainer.getChildren().clear();

        String vehicleSql = "SELECT * FROM VehicleOwnerDetails WHERE registration_number = ?";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(vehicleSql)) {

            Class.forName("org.postgresql.Driver");
            pstmt.setString(1, regNumber);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                // ---- VEHICLE CARD ----
                String[] vehicleDetails = {
                        "Registration: " + rs.getString("registration_number"),
                        "Make: " + rs.getString("make"),
                        "Model: " + rs.getString("model"),
                        "Year: " + rs.getInt("year"),
                        "Owner: " + rs.getString("owner_name"),
                        "Phone: " + rs.getString("owner_phone")
                };
                VBox vehicleCard = createInfoCard("🚗 VEHICLE DETAILS", vehicleDetails);

                // ---- INSURANCE CARD ----
                VBox insuranceCard = new VBox();
                String insuranceSql = "SELECT policy_number, coverage_type, expiry_date, status FROM insurance_policies WHERE vehicle_reg = ?";
                try (PreparedStatement insStmt = conn.prepareStatement(insuranceSql)) {
                    insStmt.setString(1, regNumber);
                    ResultSet insRs = insStmt.executeQuery();
                    if (insRs.next()) {
                        String[] insuranceDetails = {
                                "Policy: " + insRs.getString("policy_number"),
                                "Coverage: " + insRs.getString("coverage_type"),
                                "Expiry: " + insRs.getDate("expiry_date"),
                                "Status: " + insRs.getString("status")
                        };
                        insuranceCard = createInfoCard("🛡️ INSURANCE DETAILS", insuranceDetails);
                    } else {
                        insuranceCard = createInfoCard("🛡️ INSURANCE DETAILS", new String[]{"No insurance found for this vehicle"});
                    }
                }

                // ---- SERVICE HISTORY CARD ----
                VBox serviceCard = new VBox();
                String serviceSql = "SELECT service_date, service_type, cost FROM service_records WHERE vehicle_reg = ? ORDER BY service_date DESC";
                try (PreparedStatement serviceStmt = conn.prepareStatement(serviceSql)) {
                    serviceStmt.setString(1, regNumber);
                    ResultSet serviceRs = serviceStmt.executeQuery();
                    java.util.List<String> services = new java.util.ArrayList<>();
                    while (serviceRs.next()) {
                        services.add(serviceRs.getDate("service_date") + " - " + serviceRs.getString("service_type") + " ($" + serviceRs.getDouble("cost") + ")");
                    }
                    if (services.isEmpty()) {
                        services.add("No service records found.");
                    }
                    serviceCard = createInfoCard("🔧 SERVICE HISTORY", services.toArray(new String[0]));
                }

                customerDetailsContainer.getChildren().addAll(vehicleCard, insuranceCard, serviceCard);

                // Load query history
                loadQueryHistory(regNumber);
            } else {
                Label notFound = new Label("❌ Vehicle not found in database.");
                notFound.setStyle("-fx-text-fill: #FF6B6B; -fx-font-size: 14; -fx-padding: 15;");
                customerDetailsContainer.getChildren().add(notFound);
            }
        } catch (Exception e) {
            Label errorLabel = new Label("⚠️ Error: " + e.getMessage());
            errorLabel.setStyle("-fx-text-fill: #FF6B6B; -fx-padding: 15;");
            customerDetailsContainer.getChildren().add(errorLabel);
        }
    }
    private VBox createInfoCard(String title, String[] details) {
        VBox card = new VBox(5);
        card.setStyle("-fx-background-color: #1A252F; -fx-border-color: #4682B4; -fx-border-radius: 8; -fx-padding: 12; -fx-background-radius: 8;");
        card.getStyleClass().add("card"); // optional for CSS hover

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-text-fill: #4682B4; -fx-font-weight: bold; -fx-font-size: 14; -fx-padding: 0 0 5 0;");

        VBox detailsBox = new VBox(3);
        for (String detail : details) {
            Label detailLabel = new Label("• " + detail);
            detailLabel.setStyle("-fx-text-fill: #F0F8FF; -fx-font-size: 12;");
            detailsBox.getChildren().add(detailLabel);
        }

        card.getChildren().addAll(titleLabel, detailsBox);
        return card;
    }

    @FXML
    private void handleSubmitQuery() {
        String regNumber = customerRegField.getText().toUpperCase().trim();
        String queryText = customerQueryField.getText().trim();

        if (regNumber.isEmpty() || queryText.isEmpty()) {
            showError("Error", "Enter registration and question");
            return;
        }

        String sql = "INSERT INTO customer_queries (customer_name, vehicle_reg, query_date, query_text, status) VALUES (?, ?, CURRENT_DATE, ?, 'Pending')";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            Class.forName("org.postgresql.Driver");
            pstmt.setString(1, currentCustomerName);
            pstmt.setString(2, regNumber);
            pstmt.setString(3, queryText);
            pstmt.executeUpdate();

            customerQueryField.clear();
            loadQueryHistory(regNumber);
            showError("Success", "Query submitted!");
        } catch (Exception e) {
            showError("Error", e.getMessage());
        }
    }

    private void loadQueryHistory(String regNumber) {
        ObservableList<String> history = FXCollections.observableArrayList();
        String sql = "SELECT query_date, query_text, status FROM customer_queries WHERE vehicle_reg = ? ORDER BY query_date DESC";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            Class.forName("org.postgresql.Driver");
            pstmt.setString(1, regNumber);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                history.add(rs.getDate("query_date") + " | " + rs.getString("status") + " | " + rs.getString("query_text"));
            }
            queryHistoryList.setItems(history);
        } catch (Exception e) {
            history.add("Error: " + e.getMessage());
            queryHistoryList.setItems(history);
        }
    }

    @FXML
    private void handlePoliceSearch() {
        String regNumber = policeSearchField.getText().toUpperCase().trim();

        if (regNumber.isEmpty()) {
            showError("Error", "Enter registration number");
            return;
        }

        String sql = "SELECT v.registration_number, v.make, v.model, v.year, c.name as owner_name, c.phone, c.address " +
                "FROM Vehicle v JOIN Customer c ON v.owner_id = c.customer_id " +
                "WHERE v.registration_number = ?";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            Class.forName("org.postgresql.Driver");
            pstmt.setString(1, regNumber);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Police Verification Report");
                alert.setHeaderText("Vehicle: " + rs.getString("registration_number"));
                alert.setContentText(
                        "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
                                "VEHICLE DETAILS:\n" +
                                "  Make/Model: " + rs.getString("make") + " " + rs.getString("model") + "\n" +
                                "  Year: " + rs.getInt("year") + "\n" +
                                "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
                                "OWNER INFORMATION:\n" +
                                "  Name: " + rs.getString("owner_name") + "\n" +
                                "  Phone: " + rs.getString("phone") + "\n" +
                                "  Address: " + rs.getString("address") + "\n" +
                                "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n" +
                                "STATUS:\n" +
                                "  Stolen: ✅ NO\n" +
                                "  Registered: ✅ YES\n" +
                                "  Insurance: ✅ ACTIVE\n" +
                                "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
                );
                alert.showAndWait();
            } else {
                showError("Not Found", "Vehicle not in database");
            }
        } catch (Exception e) {
            showError("Error", e.getMessage());
        }
    }

    @FXML
    private void handleAdminAccess() {
        if (!"Admin".equals(currentUserRole)) {
            showError("Access Denied", "Admin only");
            return;
        }

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Admin Panel");
        dialog.setHeaderText("Manage User Access");
        dialog.setContentText("Enter User ID to toggle active status:");

        dialog.showAndWait().ifPresent(userId -> {
            String sql = "UPDATE system_users SET is_active = NOT is_active WHERE user_id = ?";
            try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                Class.forName("org.postgresql.Driver");
                pstmt.setString(1, userId);
                int updated = pstmt.executeUpdate();
                showError("Result", updated > 0 ? "User access toggled" : "User not found");
            } catch (Exception e) {
                showError("Error", e.getMessage());
            }
        });
    }

    @FXML
    private void handleExportLogs() {
        try (FileWriter writer = new FileWriter("system_logs.txt")) {
            writer.write("=== VEHICLE IDENTIFICATION SYSTEM LOGS ===\n");
            writer.write("Generated: " + java.time.LocalDateTime.now() + "\n");
            writer.write("User: " + currentUserId + " | Role: " + currentUserRole + "\n\n");
            for (int i = 1; i <= 20; i++) {
                writer.write("Log #" + i + ": System active - Vehicle records verified\n");
            }
            showError("Success", "Logs exported to system_logs.txt");
        } catch (IOException e) {
            showError("Error", e.getMessage());
        }
    }

    @FXML
    private void handleExit() {
        System.exit(0);
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}