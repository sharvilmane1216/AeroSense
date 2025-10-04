package com.aerosense.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;
import javafx.scene.control.Label;
import javafx.application.Platform;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import com.aerosense.view.AdminQRManagement;
import com.aerosense.view.AdminCartView;
import com.aerosense.view.AdminOrderManagement;
import com.aerosense.view.OrdersPage;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;
import java.util.concurrent.CompletableFuture;
import java.util.List;
import java.util.Optional;

public class AdminProfilePage {
    
    private Stage currentStage; // Reference to current stage for navigation
    
    /**
     * Creates the profile page with system administrator dashboard
     * @param back Callback for back button navigation
     * @return VBox containing the complete profile interface
     */
    public VBox createProfilePage(Runnable back) {
        return createProfilePage(back, null);
    }
    
    /**
     * Creates the profile page with system administrator dashboard
     * @param back Callback for back button navigation
     * @param signOut Callback for sign out functionality
     * @return VBox containing the complete profile interface
     */
    public VBox createProfilePage(Runnable back, Runnable signOut) {
        VBox mainContainer = new VBox(20);
        mainContainer.setPadding(new Insets(40));
        mainContainer.setStyle("-fx-background-color: linear-gradient(to bottom right, #0f172a, #1e293b);");
        
        // Top Navigation Section with back and sign out buttons
        HBox topNavSection = createTopNavigationSection(back, signOut);
        
        // Profile Header Section
        VBox profileHeaderSection = createProfileHeaderSection();
        
        // Main Content Area
        HBox mainContentArea = createMainContentArea();
        VBox.setVgrow(mainContentArea, Priority.ALWAYS);
        
        mainContainer.getChildren().addAll(
            topNavSection,
            profileHeaderSection,
            mainContentArea
        );
        
        return mainContainer;
    }
    
    /**
     * Creates the top navigation section with sign out button only
     */
    private HBox createTopNavigationSection(Runnable back, Runnable signOut) {
        HBox topNavSection = new HBox();
        topNavSection.setAlignment(Pos.CENTER);
        topNavSection.setPadding(new Insets(0, 0, 10, 0));
        
        // Center spacer
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        topNavSection.getChildren().add(spacer);
        
        // Sign Out button (right side) - always show, use default if no callback provided
        Button signOutButton = createSignOutButton(signOut != null ? signOut : this::handleDefaultSignOut);
        topNavSection.getChildren().add(signOutButton);
        
        return topNavSection;
    }
    
    /**
     * Creates the back button
     */
    private Button createBackButton(Runnable back) {
        Button backButton = new Button("<- Back");
        backButton.setFont(Font.font("System", FontWeight.BOLD, 14));
        backButton.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: #94a3b8;" +
            "-fx-background-radius: 8;" +
            "-fx-border-color: #334155;" +
            "-fx-border-radius: 8;" +
            "-fx-border-width: 1;" +
            "-fx-padding: 10 20 10 20;" +
            "-fx-cursor: hand;"
        );
        
        backButton.setOnMouseEntered(e -> {
            backButton.setStyle(
                "-fx-background-color: rgba(51, 65, 85, 0.3);" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 8;" +
                "-fx-border-color: #475569;" +
                "-fx-border-radius: 8;" +
                "-fx-border-width: 1;" +
                "-fx-padding: 10 20 10 20;" +
                "-fx-cursor: hand;"
            );
            backButton.setScaleX(1.05);
            backButton.setScaleY(1.05);
        });
        
        backButton.setOnMouseExited(e -> {
            backButton.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: #94a3b8;" +
                "-fx-background-radius: 8;" +
                "-fx-border-color: #334155;" +
                "-fx-border-radius: 8;" +
                "-fx-border-width: 1;" +
                "-fx-padding: 10 20 10 20;" +
                "-fx-cursor: hand;"
            );
            backButton.setScaleX(1.0);
            backButton.setScaleY(1.0);
        });
        
        backButton.setOnAction(e -> {
            if (back != null) {
                back.run();
            }
        });
        
        return backButton;
    }
    
    /**
     * Creates a sign out button with navigation functionality
     */
    private Button createSignOutButton(Runnable signOut) {
        Button signOutButton = new Button("Sign Out");
        signOutButton.setFont(Font.font("System", FontWeight.BOLD, 14));
        signOutButton.setStyle(
            "-fx-background-color: #dc2626;" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 8;" +
            "-fx-border-radius: 8;" +
            "-fx-padding: 10 20 10 20;" +
            "-fx-cursor: hand;"
        );
        
        signOutButton.setOnMouseEntered(e -> {
            signOutButton.setStyle(
                "-fx-background-color: #b91c1c;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 8;" +
                "-fx-border-radius: 8;" +
                "-fx-padding: 10 20 10 20;" +
                "-fx-cursor: hand;"
            );
            signOutButton.setScaleX(1.05);
            signOutButton.setScaleY(1.05);
        });
        
        signOutButton.setOnMouseExited(e -> {
            signOutButton.setStyle(
                "-fx-background-color: #dc2626;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 8;" +
                "-fx-border-radius: 8;" +
                "-fx-padding: 10 20 10 20;" +
                "-fx-cursor: hand;"
            );
            signOutButton.setScaleX(1.0);
            signOutButton.setScaleY(1.0);
        });
        
        signOutButton.setOnAction(e -> {
            if (signOut != null) {
                signOut.run();
            } else {
                // Default sign out behavior
                System.out.println("Sign out clicked - executing default sign out");
                handleDefaultSignOut();
            }
        });
        
        return signOutButton;
    }
    
    /**
     * Handles default sign out functionality when no callback is provided
     */
    private void handleDefaultSignOut() {
        try {
            // Reset admin authentication state
            com.aerosense.controller.SignInController.admin = false;
            com.aerosense.controller.SignInController.signIn = false;
            com.aerosense.controller.SignInController.errorMessege = "";
            
            System.out.println("Admin authentication state reset");
            
            // Show confirmation dialog
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Sign Out");
            alert.setHeaderText("Confirm Sign Out");
            alert.setContentText("Are you sure you want to sign out?");
            
            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                // Navigate back to sign in page
                if (currentStage != null) {
                    System.out.println("Closing admin dashboard and returning to sign in");
                    
                    // Create new SignInPage and start it
                    SignInPage signInPage = new SignInPage();
                    signInPage.start(currentStage);
                    
                    System.out.println("Successfully navigated to sign-in page");
                } else {
                    System.err.println("ERROR: Current stage is null, cannot navigate");
                }
            }
        } catch (Exception e) {
            System.err.println("Error during sign out: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Creates the profile header section with user info and admin settings
     */
    private VBox createProfileHeaderSection() {
        VBox headerContainer = new VBox(20);
        headerContainer.setPadding(new Insets(30));
        headerContainer.setStyle(
            "-fx-background-color: rgba(30, 41, 59, 0.8);" +
            "-fx-background-radius: 20;" +
            "-fx-border-color: rgba(51, 65, 85, 0.6);" +
            "-fx-border-radius: 20;" +
            "-fx-border-width: 1;" +
            "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.3), 20, 0, 0, 8);"
        );
        
        HBox profileInfo = new HBox(30);
        profileInfo.setAlignment(Pos.CENTER_LEFT);
        
        // Profile Avatar Section
        VBox avatarSection = createAvatarSection();
        
        // Profile Details Section
        VBox detailsSection = createProfileDetailsSection();
        
        // Spacer
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        profileInfo.getChildren().addAll(avatarSection, detailsSection, spacer);
        
        headerContainer.getChildren().addAll(profileInfo);
        return headerContainer;
    }
    
    /**
     * Creates the avatar section with profile picture
     */
    private VBox createAvatarSection() {
        VBox avatarContainer = new VBox(10);
        avatarContainer.setAlignment(Pos.CENTER);
        
        // Profile circle with shield icon
        Circle profileCircle = new Circle(40);
        profileCircle.setFill(Color.web("#3b82f6"));
        profileCircle.setStroke(Color.web("#1d4ed8"));
        profileCircle.setStrokeWidth(3);
        
        // Create shield icon
        VBox shieldContainer = new VBox();
        shieldContainer.setAlignment(Pos.CENTER);
        shieldContainer.setPrefSize(80, 80);
        shieldContainer.setMaxSize(80, 80);
        shieldContainer.setStyle(
            "-fx-background-color: #3b82f6;" +
            "-fx-background-radius: 50;" +
            "-fx-border-color: #1d4ed8;" +
            "-fx-border-radius: 50;" +
            "-fx-border-width: 3;"
        );
        
        Polygon shieldIcon = createShieldIcon();
        shieldIcon.setFill(Color.WHITE);
        shieldIcon.setScaleX(1.5);
        shieldIcon.setScaleY(1.5);
        
        shieldContainer.getChildren().add(shieldIcon);
        
        // Online indicator
        Circle onlineIndicator = new Circle(8);
        onlineIndicator.setFill(Color.web("#10b981"));
        onlineIndicator.setStroke(Color.web("#0f172a"));
        onlineIndicator.setStrokeWidth(2);
        onlineIndicator.setTranslateX(25);
        onlineIndicator.setTranslateY(-25);
        
        avatarContainer.getChildren().addAll(shieldContainer, onlineIndicator);
        return avatarContainer;
    }
    
    /**
     * Creates the profile details section
     */
    private VBox createProfileDetailsSection() {
        VBox detailsContainer = new VBox(8);
        detailsContainer.setAlignment(Pos.CENTER_LEFT);
        
        // Title
        Label titleLabel = new Label("System Administrator");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 24));
        titleLabel.setTextFill(Color.WHITE);
        
        // Subtitle
        Label subtitleLabel = new Label("AeroSense Platform Control");
        subtitleLabel.setFont(Font.font("System", FontWeight.NORMAL, 16));
        subtitleLabel.setTextFill(Color.web("#94a3b8"));
        
        // Access badges
        HBox badgesContainer = new HBox(10);
        badgesContainer.setAlignment(Pos.CENTER_LEFT);
        
        Label superAdminBadge = createAccessBadge("Super Admin", "#3b82f6");
        Label allAccessBadge = createAccessBadge("All Access", "#10b981");
        
        badgesContainer.getChildren().addAll(superAdminBadge, allAccessBadge);
        
        detailsContainer.getChildren().addAll(titleLabel, subtitleLabel, badgesContainer);
        return detailsContainer;
    }
    
    /**
     * Creates access badges
     */
    private Label createAccessBadge(String text, String color) {
        Label badge = new Label(text);
        badge.setFont(Font.font("System", FontWeight.BOLD, 10));
        badge.setTextFill(Color.WHITE);
        badge.setStyle(
            "-fx-background-color: " + color + ";" +
            "-fx-background-radius: 12;" +
            "-fx-padding: 4 8 4 8;"
        );
        return badge;
    }
    
    /**
     * Creates the admin settings button
     */
    private Button createAdminSettingsButton() {
        Button adminButton = new Button("Admin Settings");
        adminButton.setFont(Font.font("System", FontWeight.BOLD, 14));
        adminButton.setStyle(
            "-fx-background-color: #3b82f6;" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 8;" +
            "-fx-border-color: transparent;" +
            "-fx-padding: 12 24 12 24;" +
            "-fx-cursor: hand;"
        );
        
        adminButton.setOnMouseEntered(e -> {
            adminButton.setStyle(
                "-fx-background-color: #2563eb;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 8;" +
                "-fx-border-color: transparent;" +
                "-fx-padding: 12 24 12 24;" +
                "-fx-cursor: hand;"
            );
            adminButton.setScaleX(1.05);
            adminButton.setScaleY(1.05);
        });
        
        adminButton.setOnMouseExited(e -> {
            adminButton.setStyle(
                "-fx-background-color: #3b82f6;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 8;" +
                "-fx-border-color: transparent;" +
                "-fx-padding: 12 24 12 24;" +
                "-fx-cursor: hand;"
            );
            adminButton.setScaleX(1.0);
            adminButton.setScaleY(1.0);
        });
        
        adminButton.setOnAction(e -> {
            System.out.println("Admin Settings clicked");
        });
        
        return adminButton;
    }
    
    /**
     * Creates the status section
     */
    private HBox createStatusSection() {
        HBox statusContainer = new HBox(40);
        statusContainer.setAlignment(Pos.CENTER_LEFT);
        statusContainer.setPadding(new Insets(15, 0, 0, 0));
        
        // System Status
        HBox systemStatus = new HBox(10);
        systemStatus.setAlignment(Pos.CENTER_LEFT);
        
        Polygon statusIcon = createStatusIcon();
        statusIcon.setFill(Color.web("#10b981"));
        
        Label statusLabel = new Label("System Status: Operational");
        statusLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));
        statusLabel.setTextFill(Color.web("#94a3b8"));
        
        systemStatus.getChildren().addAll(statusIcon, statusLabel);
        
        // Active Users
        HBox activeUsers = new HBox(10);
        activeUsers.setAlignment(Pos.CENTER_LEFT);
        
        Polygon usersIcon = createUsersIcon();
        usersIcon.setFill(Color.web("#3b82f6"));
        
        Label usersLabel = new Label("1,247 Active Users");
        usersLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));
        usersLabel.setTextFill(Color.web("#94a3b8"));
        
        activeUsers.getChildren().addAll(usersIcon, usersLabel);
        
        statusContainer.getChildren().addAll(systemStatus, activeUsers);
        return statusContainer;
    }
    
    /**
     * Creates the main content area with system alerts and quick actions
     */
    private HBox createMainContentArea() {
        HBox mainContent = new HBox(30);
        mainContent.setAlignment(Pos.TOP_CENTER);
        mainContent.setPadding(new Insets(20, 0, 0, 0));
        
        // Quick Actions Section
        VBox quickActionsSection = createQuickActionsSection();
        HBox.setHgrow(quickActionsSection, Priority.ALWAYS);
        
        mainContent.getChildren().addAll(quickActionsSection);
        return mainContent;
    }
    
    /**
     * Creates the system alerts section
     */
    private VBox createSystemAlertsSection() {
        VBox alertsContainer = new VBox(0);
        alertsContainer.setPadding(new Insets(25));
        alertsContainer.setStyle(
            "-fx-background-color: rgba(30, 41, 59, 0.8);" +
            "-fx-background-radius: 16;" +
            "-fx-border-color: rgba(51, 65, 85, 0.6);" +
            "-fx-border-radius: 16;" +
            "-fx-border-width: 1;" +
            "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.3), 20, 0, 0, 8);"
        );
        
        // Header
        HBox alertsHeader = new HBox(10);
        alertsHeader.setAlignment(Pos.CENTER_LEFT);
        alertsHeader.setPadding(new Insets(0, 0, 20, 0));
        
        Polygon alertIcon = createAlertIcon();
        alertIcon.setFill(Color.web("#f59e0b"));
        
        Label alertsHeaderLabel = new Label("System Alerts");
        alertsHeaderLabel.setFont(Font.font("System", FontWeight.BOLD, 18));
        alertsHeaderLabel.setTextFill(Color.WHITE);
        
        alertsHeader.getChildren().addAll(alertIcon, alertsHeaderLabel);
        
        // Alert items
        VBox alertItem1 = createAlertItem("High AQI detected in San Francisco Bay Area", "2 minutes ago", "active", "#f59e0b");
        VBox alertItem2 = createAlertItem("System maintenance scheduled for tonight", "1 hour ago", "scheduled", "#6b7280");
        VBox alertItem3 = createAlertItem("Database backup completed successfully", "3 hours ago", "completed", "#10b981");
        VBox alertItem4 = createAlertItem("Sensor offline in Los Angeles region", "5 hours ago", "resolved", "#6b7280");
        
        alertsContainer.getChildren().addAll(
            alertsHeader, alertItem1, alertItem2, alertItem3, alertItem4
        );
        
        return alertsContainer;
    }
    
    /**
     * Creates individual alert items
     */
    private VBox createAlertItem(String message, String time, String status, String statusColor) {
        VBox alertItem = new VBox(8);
        alertItem.setPadding(new Insets(15, 0, 15, 0));
        alertItem.setStyle(
            "-fx-border-color: rgba(51, 65, 85, 0.3);" +
            "-fx-border-width: 0 0 1 0;"
        );
        
        // Alert header with status
        HBox alertHeader = new HBox();
        alertHeader.setAlignment(Pos.CENTER_LEFT);
        
        Polygon warningIcon = createWarningIcon();
        warningIcon.setFill(Color.web(statusColor));
        warningIcon.setScaleX(0.8);
        warningIcon.setScaleY(0.8);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Label statusLabel = new Label(status);
        statusLabel.setFont(Font.font("System", FontWeight.BOLD, 10));
        statusLabel.setTextFill(Color.WHITE);
        statusLabel.setStyle(
            "-fx-background-color: " + statusColor + ";" +
            "-fx-background-radius: 10;" +
            "-fx-padding: 3 6 3 6;"
        );
        
        alertHeader.getChildren().addAll(warningIcon, spacer, statusLabel);
        
        // Alert message
        Label messageLabel = new Label(message);
        messageLabel.setFont(Font.font("System", FontWeight.NORMAL, 13));
        messageLabel.setTextFill(Color.WHITE);
        messageLabel.setWrapText(true);
        
        // Alert time
        Label timeLabel = new Label(time);
        timeLabel.setFont(Font.font("System", FontWeight.NORMAL, 11));
        timeLabel.setTextFill(Color.web("#64748b"));
        
        alertItem.getChildren().addAll(alertHeader, messageLabel, timeLabel);
        
        // Add hover effect
        alertItem.setOnMouseEntered(e -> {
            alertItem.setStyle(
                "-fx-background-color: rgba(51, 65, 85, 0.2);" +
                "-fx-border-color: rgba(51, 65, 85, 0.3);" +
                "-fx-border-width: 0 0 1 0;" +
                "-fx-cursor: hand;"
            );
        });
        
        alertItem.setOnMouseExited(e -> {
            alertItem.setStyle(
                "-fx-border-color: rgba(51, 65, 85, 0.3);" +
                "-fx-border-width: 0 0 1 0;"
            );
        });
        
        return alertItem;
    }
    
    /**
     * Creates the quick actions section
     */
    private VBox createQuickActionsSection() {
        VBox actionsContainer = new VBox(20);
        actionsContainer.setPadding(new Insets(25));
        actionsContainer.setStyle(
            "-fx-background-color: rgba(30, 41, 59, 0.8);" +
            "-fx-background-radius: 16;" +
            "-fx-border-color: rgba(51, 65, 85, 0.6);" +
            "-fx-border-radius: 16;" +
            "-fx-border-width: 1;" +
            "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.3), 20, 0, 0, 8);"
        );
        
        // Header
        HBox actionsHeader = new HBox(10);
        actionsHeader.setAlignment(Pos.CENTER_LEFT);
        actionsHeader.setPadding(new Insets(0, 0, 10, 0));
        
        Polygon actionsIcon = createActionsIcon();
        actionsIcon.setFill(Color.web("#3b82f6"));
        
        Label actionsHeaderLabel = new Label("Quick Actions");
        actionsHeaderLabel.setFont(Font.font("System", FontWeight.BOLD, 18));
        actionsHeaderLabel.setTextFill(Color.WHITE);
        
        actionsHeader.getChildren().addAll(actionsIcon, actionsHeaderLabel);
        
        // Action buttons
        VBox manageUsersAction = createActionButton("Users", createUsersIcon(), "#3b82f6");

        VBox cartManagementAction = createActionButton("Orders Management", createCartIcon(), "#10b981");
        VBox qrManagementAction = createActionButton("QR Payment Setup", createQRIcon(), "#8b5cf6");
        VBox inventoryManagementAction = createActionButton("Inventory Management", createInventoryIcon(), "#059669");
        
        actionsContainer.getChildren().addAll(
            actionsHeader, manageUsersAction,  cartManagementAction, qrManagementAction, inventoryManagementAction
        );
        
        return actionsContainer;
    }
    
    /**
     * Creates action buttons for quick actions
     */
    private VBox createActionButton(String text, Polygon icon, String iconColor) {
        VBox actionButton = new VBox();
        actionButton.setAlignment(Pos.CENTER_LEFT);
        actionButton.setPadding(new Insets(15));
        actionButton.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-background-radius: 10;" +
            "-fx-border-color: rgba(51, 65, 85, 0.4);" +
            "-fx-border-radius: 10;" +
            "-fx-border-width: 1;" +
            "-fx-cursor: hand;"
        );
        
        HBox buttonContent = new HBox(15);
        buttonContent.setAlignment(Pos.CENTER_LEFT);
        
        icon.setFill(Color.web(iconColor));
        icon.setScaleX(1.2);
        icon.setScaleY(1.2);
        
        Label buttonLabel = new Label(text);
        buttonLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));
        buttonLabel.setTextFill(Color.web("#94a3b8"));
        
        buttonContent.getChildren().addAll(icon, buttonLabel);
        actionButton.getChildren().add(buttonContent);
        
        actionButton.setOnMouseEntered(e -> {
            actionButton.setStyle(
                "-fx-background-color: rgba(51, 65, 85, 0.3);" +
                "-fx-background-radius: 10;" +
                "-fx-border-color: rgba(51, 65, 85, 0.6);" +
                "-fx-border-radius: 10;" +
                "-fx-border-width: 1;" +
                "-fx-cursor: hand;"
            );
            buttonLabel.setTextFill(Color.WHITE);
            actionButton.setScaleX(1.02);
            actionButton.setScaleY(1.02);
        });
        
        actionButton.setOnMouseExited(e -> {
            actionButton.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-background-radius: 10;" +
                "-fx-border-color: rgba(51, 65, 85, 0.4);" +
                "-fx-border-radius: 10;" +
                "-fx-border-width: 1;" +
                "-fx-cursor: hand;"
            );
            buttonLabel.setTextFill(Color.web("#94a3b8"));
            actionButton.setScaleX(1.0);
            actionButton.setScaleY(1.0);
        });
        
        actionButton.setOnMouseClicked(e -> {
            handleActionClick(text);
        });
        
        return actionButton;
    }
    
    /**
     * Set the current stage for navigation
     */
    public void setCurrentStage(Stage stage) {
        this.currentStage = stage;
    }
    
    /**
     * Handle action button clicks
     */
    private void handleActionClick(String actionText) {
        System.out.println("=== ADMIN ACTION CLICKED ===");
        System.out.println("Action: " + actionText);
        System.out.println("Current Stage: " + (currentStage != null ? "Set" : "NULL"));
        System.out.println("Action text length: " + actionText.length());
        System.out.println("Action text bytes: " + java.util.Arrays.toString(actionText.getBytes()));
        
        try {
            switch (actionText) {
                case "QR Payment Setup":
                    System.out.println("Opening QR Management...");
                    openQRManagement();
                    break;
                case "Cart Management":
                    System.out.println("Opening Orders Page...");
                    openOrdersPage();
                    break;
                case "Order Management":
                    System.out.println("Opening Orders Page...");
                    openOrdersPage();
                    break;
                case "Orders Management":
                    System.out.println("Opening Orders Page...");
                    openOrdersPage();
                    break;
                case "Inventory Management":
                    System.out.println("Opening Inventory Management...");
                    openInventoryManagement();
                    break;
                case "Manage Users":
                    System.out.println("Opening User Management...");
                    openUserManagement();
                    break;
                case "Users":
                    System.out.println("Opening User Management...");
                    openUserManagement();
                    break;
                case "Database Management":
                    System.out.println("Database Management not implemented yet");
                    break;
                case "Server Configuration":
                    System.out.println("Server Configuration not implemented yet");
                    break;
                case "System Monitoring":
                    System.out.println("System Monitoring not implemented yet");
                    break;
                case "Alert Configuration":
                    System.out.println("Alert Configuration not implemented yet");
                    break;
                default:
                    System.out.println("Action not implemented yet: " + actionText);
                    System.out.println("Available cases: QR Payment Setup, Cart Management, Order Management, Orders Management, Inventory Management, Manage Users, Users");
            }
        } catch (Exception e) {
            System.out.println("ERROR: Error in handleActionClick: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.println("=== END ADMIN ACTION ===");
    }
    
    /**
     * Open QR Management page
     */
    private void openQRManagement() {
        try {
            System.out.println("Opening QR Management...");
            if (currentStage != null) {
                AdminQRManagement qrManagement = new AdminQRManagement();
                VBox qrManagementPage = qrManagement.createQRManagementPage(() -> {
                    // Back button callback - return to admin profile
                    try {
                        AdminProfilePage adminProfile = new AdminProfilePage();
                        adminProfile.setCurrentStage(currentStage);
                        VBox profilePage = adminProfile.createProfilePage(() -> {
                            // Handle back from profile if needed
                        });
                        Scene profileScene = new Scene(profilePage, 1440, 830);
                        currentStage.setScene(profileScene);
                    } catch (Exception e) {
                        System.out.println("ERROR: Error in QR Management back callback: " + e.getMessage());
                    }
                });
                
                Scene qrScene = new Scene(qrManagementPage, 1440, 830);
                currentStage.setScene(qrScene);
                System.out.println("SUCCESS: QR Management opened successfully");
            } else {
                System.out.println("ERROR: Current stage is null in openQRManagement");
            }
        } catch (Exception e) {
            System.out.println("ERROR in openQRManagement: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Open Cart Management page
     */
    private void openCartManagement() {
        try {
            System.out.println("Opening Cart Management...");
            if (currentStage != null) {
                AdminCartView cartView = new AdminCartView();
                VBox cartManagementPage = cartView.createCartManagementPage(() -> {
                    // Back button callback - return to admin profile
                    try {
                        AdminProfilePage adminProfile = new AdminProfilePage();
                        adminProfile.setCurrentStage(currentStage);
                        VBox profilePage = adminProfile.createProfilePage(() -> {
                            // Handle back from profile if needed
                        });
                        Scene profileScene = new Scene(profilePage, 1440, 830);
                        currentStage.setScene(profileScene);
                    } catch (Exception e) {
                        System.out.println("ERROR: Error in Cart Management back callback: " + e.getMessage());
                    }
                });
                
                Scene cartScene = new Scene(cartManagementPage, 1440, 830);
                currentStage.setScene(cartScene);
                System.out.println("SUCCESS: Cart Management opened successfully");
            } else {
                System.out.println("ERROR: Current stage is null in openCartManagement");
            }
        } catch (Exception e) {
            System.out.println("ERROR in openCartManagement: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Open Order Management page
     */
    private void openOrderManagement() {
        try {
            if (currentStage != null) {
                System.out.println("Creating Order Management page...");
                AdminOrderManagement orderManagement = new AdminOrderManagement();
                VBox orderManagementPage = orderManagement.createOrderManagementPage(() -> {
                    // Back button callback - return to admin profile
                    System.out.println("Back button clicked in Order Management");
                    AdminProfilePage adminProfile = new AdminProfilePage();
                    adminProfile.setCurrentStage(currentStage);
                    VBox profilePage = adminProfile.createProfilePage(() -> {
                        // Handle back from profile if needed
                    });
                    Scene profileScene = new Scene(profilePage, 1440, 830);
                    currentStage.setScene(profileScene);
                });
                
                Scene orderScene = new Scene(orderManagementPage, 1440, 830);
                currentStage.setScene(orderScene);
                System.out.println("Order Management page loaded successfully");
            } else {
                System.out.println("ERROR: Current stage is null, cannot open Order Management");
            }
        } catch (Exception e) {
            System.out.println("ERROR: Error opening Order Management: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Open Inventory Management page
     */
    private void openInventoryManagement() {
        try {
            System.out.println("Opening Inventory Management...");
            if (currentStage != null) {
                OrderAvailability inventoryManagement = new OrderAvailability();
                VBox inventoryPage = inventoryManagement.createInventoryManagementPage(() -> {
                    // Back button callback - return to admin profile
                    try {
                        AdminProfilePage adminProfile = new AdminProfilePage();
                        adminProfile.setCurrentStage(currentStage);
                        VBox profilePage = adminProfile.createProfilePage(() -> {
                            // Handle back from profile if needed
                        });
                        Scene profileScene = new Scene(profilePage, 1440, 830);
                        currentStage.setScene(profileScene);
                    } catch (Exception e) {
                        System.out.println("ERROR: Error in Inventory Management back callback: " + e.getMessage());
                    }
                }, () -> {
                    // Profile button callback - return to admin profile
                    try {
                        AdminProfilePage adminProfile = new AdminProfilePage();
                        adminProfile.setCurrentStage(currentStage);
                        VBox profilePage = adminProfile.createProfilePage(() -> {
                            // Handle back from profile if needed
                        });
                        Scene profileScene = new Scene(profilePage, 1440, 830);
                        currentStage.setScene(profileScene);
                    } catch (Exception e) {
                        System.out.println("ERROR: Error in Inventory Management profile callback: " + e.getMessage());
                    }
                });
                
                Scene inventoryScene = new Scene(inventoryPage, 1440, 830);
                currentStage.setScene(inventoryScene);
                System.out.println("SUCCESS: Inventory Management opened successfully");
            } else {
                System.out.println("ERROR: Current stage is null in openInventoryManagement");
            }
        } catch (Exception e) {
            System.out.println("ERROR in openInventoryManagement: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Open Orders Page
     */
    private void openOrdersPage() {
        try {
            System.out.println("=== OPENING ORDERS PAGE ===");
            System.out.println("Current Stage: " + (currentStage != null ? "Set" : "NULL"));
            
            if (currentStage != null) {
                System.out.println("Creating OrdersPage instance...");
                OrdersPage ordersPage = new OrdersPage();
                System.out.println("OrdersPage instance created successfully");
                
                System.out.println("Creating order management page content...");
                VBox ordersPageContent = ordersPage.createOrderManagementPage(() -> {
                    // Back button callback - return to admin profile
                    System.out.println("Orders Page back button clicked");
                    try {
                        AdminProfilePage adminProfile = new AdminProfilePage();
                        adminProfile.setCurrentStage(currentStage);
                        VBox profilePage = adminProfile.createProfilePage(() -> {
                            // Handle back from profile if needed
                        });
                        Scene profileScene = new Scene(profilePage, 1440, 830);
                        currentStage.setScene(profileScene);
                        System.out.println("Successfully returned to admin profile");
                    } catch (Exception e) {
                        System.out.println("ERROR: Error in Orders Page back callback: " + e.getMessage());
                        e.printStackTrace();
                    }
                }, () -> {
                    // Profile button callback - return to admin profile
                    System.out.println("Orders Page profile button clicked");
                    try {
                        AdminProfilePage adminProfile = new AdminProfilePage();
                        adminProfile.setCurrentStage(currentStage);
                        VBox profilePage = adminProfile.createProfilePage(() -> {
                            // Handle back from profile if needed
                        });
                        Scene profileScene = new Scene(profilePage, 1440, 830);
                        currentStage.setScene(profileScene);
                        System.out.println("Successfully returned to admin profile");
                    } catch (Exception e) {
                        System.out.println("ERROR: Error in Orders Page profile callback: " + e.getMessage());
                        e.printStackTrace();
                    }
                });
                
                System.out.println("Order management page content created successfully");
                System.out.println("Creating scene...");
                Scene ordersScene = new Scene(ordersPageContent, 1440, 830);
                System.out.println("Scene created successfully");
                
                System.out.println("Setting scene to current stage...");
                currentStage.setScene(ordersScene);
                System.out.println("SUCCESS: Orders Page opened successfully");
                System.out.println("=== ORDERS PAGE OPENED ===");
            } else {
                System.out.println("ERROR: Current stage is null in openOrdersPage");
            }
        } catch (Exception e) {
            System.out.println("ERROR in openOrdersPage: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Open User Management page
     */
    private void openUserManagement() {
        try {
            System.out.println("Opening User Management...");
            if (currentStage != null) {
                VBox userManagementPage = createUserManagementPage(() -> {
                    // Back button callback - return to admin profile
                    try {
                        AdminProfilePage adminProfile = new AdminProfilePage();
                        adminProfile.setCurrentStage(currentStage);
                        VBox profilePage = adminProfile.createProfilePage(() -> {
                            // Handle back from profile if needed
                        });
                        Scene profileScene = new Scene(profilePage, 1440, 830);
                        currentStage.setScene(profileScene);
                    } catch (Exception e) {
                        System.out.println("ERROR: Error in User Management back callback: " + e.getMessage());
                    }
                });
                
                Scene userScene = new Scene(userManagementPage, 1440, 830);
                currentStage.setScene(userScene);
                System.out.println("SUCCESS: User Management opened successfully");
            } else {
                System.out.println("ERROR: Current stage is null in openUserManagement");
            }
        } catch (Exception e) {
            System.out.println("ERROR in openUserManagement: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Creates the user management page
     */
    private VBox createUserManagementPage(Runnable backCallback) {
        VBox mainContainer = new VBox(20);
        mainContainer.setPadding(new Insets(30));
        mainContainer.setStyle("-fx-background-color: linear-gradient(to bottom right, #0f172a, #1e293b);");
        
        // Header Section
        HBox headerSection = createUserManagementHeader(backCallback);
        
        // Statistics Section
        VBox statsSection = createUserStatsSection();
        
        // Users List Section
        VBox usersSection = createUsersListSection();
        VBox.setVgrow(usersSection, Priority.ALWAYS);
        
        mainContainer.getChildren().addAll(headerSection, statsSection, usersSection);
        
        return mainContainer;
    }
    
    private HBox createUserManagementHeader(Runnable backCallback) {
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(0, 0, 20, 0));
        
        // Back Button
        Button backButton = new Button("← Back");
        backButton.setFont(Font.font("System", FontWeight.BOLD, 14));
        backButton.setStyle(
            "-fx-background-color: #3b82f6;" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 8 16;" +
            "-fx-cursor: hand;"
        );
        
        // Hover effects for back button
        backButton.setOnMouseEntered(e -> {
            backButton.setStyle(
                "-fx-background-color: #2563eb;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 8;" +
                "-fx-padding: 8 16;" +
                "-fx-cursor: hand;"
            );
        });
        
        backButton.setOnMouseExited(e -> {
            backButton.setStyle(
                "-fx-background-color: #3b82f6;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 8;" +
                "-fx-padding: 8 16;" +
                "-fx-cursor: hand;"
            );
        });
        
        backButton.setOnAction(e -> backCallback.run());
        
        // Title
        Label title = new Label("User Management");
        title.setFont(Font.font("System", FontWeight.BOLD, 28));
        title.setTextFill(Color.WHITE);
        
        header.getChildren().addAll(backButton, title);
        
        return header;
    }
    
    private VBox createUserStatsSection() {
        VBox statsContainer = new VBox(15);
        statsContainer.setStyle("-fx-background-color: rgba(255, 255, 255, 0.05); -fx-background-radius: 15; -fx-padding: 20;");
        
        Label statsTitle = new Label("User Statistics");
        statsTitle.setFont(Font.font("System", FontWeight.BOLD, 18));
        statsTitle.setTextFill(Color.WHITE);
        
        HBox statsRow = new HBox(15);
        statsRow.setAlignment(Pos.CENTER);
        
        // Create stat cards with loading state
        VBox totalUsersCard = createUserStatCard("Total Users", "Loading...", "#3B82F6", "👥");
        VBox usersCard = createUserStatCard("Users", "Loading...", "#10B981", "👥");
        
        statsRow.getChildren().addAll(totalUsersCard, usersCard);
        
        statsContainer.getChildren().addAll(statsTitle, statsRow);
        
        // Load real data from Firebase
        loadUserStatistics(statsContainer);
        
        return statsContainer;
    }
    
    private VBox createUserStatCard(String title, String value, String color, String icon) {
        VBox card = new VBox(8);
        card.setAlignment(Pos.CENTER);
        card.setPrefWidth(120);
        card.setStyle(
            "-fx-background-color: " + color + ";" +
            "-fx-background-radius: 12;" +
            "-fx-padding: 15;"
        );
        
        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font(24));
        iconLabel.setTextFill(Color.WHITE);
        
        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("System", FontWeight.BOLD, 20));
        valueLabel.setTextFill(Color.WHITE);
        
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("System", FontWeight.NORMAL, 12));
        titleLabel.setTextFill(Color.WHITE);
        
        card.getChildren().addAll(iconLabel, valueLabel, titleLabel);
        
        return card;
    }
    
    private VBox createUsersListSection() {
        VBox usersContainer = new VBox(15);
        usersContainer.setStyle("-fx-background-color: rgba(255, 255, 255, 0.05); -fx-background-radius: 15; -fx-padding: 20;");
        
        Label usersTitle = new Label("All Users");
        usersTitle.setFont(Font.font("System", FontWeight.BOLD, 18));
        usersTitle.setTextFill(Color.WHITE);
        
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        
        VBox usersList = new VBox(15);
        usersList.setPadding(new Insets(10));
        
        // Load real user data from Firebase
        loadUsersFromFirebase(usersList);
        
        scrollPane.setContent(usersList);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        
        usersContainer.getChildren().addAll(usersTitle, scrollPane);
        
        return usersContainer;
    }
    
    private VBox createUserCard(String name, String email, String address, VBox usersList) {
        VBox card = new VBox(15);
        card.setStyle(
            "-fx-background-color: rgba(30, 41, 59, 0.8);" +
            "-fx-background-radius: 16;" +
            "-fx-border-color: rgba(51, 65, 85, 0.6);" +
            "-fx-border-radius: 16;" +
            "-fx-border-width: 1;" +
            "-fx-padding: 20;" +
            "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.3), 20, 0, 0, 8);"
        );
        card.setMaxWidth(Double.MAX_VALUE);
        
        // Header with user icon
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);
        
        // User icon
        Circle userIcon = new Circle(20);
        userIcon.setFill(Color.web("#3b82f6"));
        userIcon.setStroke(Color.web("#1d4ed8"));
        userIcon.setStrokeWidth(2);
        
        // User info section
        VBox userInfo = new VBox(8);
        
        Label nameLabel = new Label(name);
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        nameLabel.setTextFill(Color.WHITE);
        
        Label emailLabel = new Label(email);
        emailLabel.setFont(Font.font("System", FontWeight.NORMAL, 12));
        emailLabel.setTextFill(Color.web("#94a3b8"));
        
        userInfo.getChildren().addAll(nameLabel, emailLabel);
        
        // Add address if available
        if (address != null && !address.isEmpty()) {
            Label addressLabel = new Label("📍 " + address);
            addressLabel.setFont(Font.font("System", FontWeight.NORMAL, 12));
            addressLabel.setTextFill(Color.web("#94a3b8"));
            addressLabel.setWrapText(true);
            addressLabel.setMaxWidth(300);
            userInfo.getChildren().add(addressLabel);
        }
        
        // Simple layout without delete button
        header.getChildren().addAll(userIcon, userInfo);
        
        // Add hover effect
        card.setOnMouseEntered(e -> {
            card.setStyle(
                "-fx-background-color: rgba(51, 65, 85, 0.8);" +
                "-fx-background-radius: 16;" +
                "-fx-border-color: rgba(59, 130, 246, 0.6);" +
                "-fx-border-radius: 16;" +
                "-fx-border-width: 1;" +
                "-fx-padding: 20;" +
                "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.4), 25, 0, 0, 10);" +
                "-fx-cursor: hand;"
            );
            card.setScaleX(1.02);
            card.setScaleY(1.02);
        });
        
        card.setOnMouseExited(e -> {
            card.setStyle(
                "-fx-background-color: rgba(30, 41, 59, 0.8);" +
                "-fx-background-radius: 16;" +
                "-fx-border-color: rgba(51, 65, 85, 0.6);" +
                "-fx-border-radius: 16;" +
                "-fx-border-width: 1;" +
                "-fx-padding: 20;" +
                "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.3), 20, 0, 0, 8);"
            );
            card.setScaleX(1.0);
            card.setScaleY(1.0);
        });
        
        card.getChildren().add(header);
        
        return card;
    }
    
    /**
     * Loads users from Firebase and creates user cards
     */
    private void loadUsersFromFirebase(VBox usersList) {
        System.out.println("Loading users from Firebase...");
        
        try {
            // Get Firestore instance
            Firestore db = com.aerosense.dao.Firebaseinit.db;
            
            if (db == null) {
                System.out.println("Firestore not initialized");
                Label errorLabel = new Label("Firebase not initialized");
                errorLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
                errorLabel.setTextFill(Color.RED);
                errorLabel.setAlignment(Pos.CENTER);
                usersList.getChildren().add(errorLabel);
                return;
            }
            
            // Query users collection using synchronous API
            try {
                List<QueryDocumentSnapshot> documents = db.collection("users").get().get().getDocuments();
                int userCount = 0;
                
                usersList.getChildren().clear(); // Clear existing items
                
                if (documents.isEmpty()) {
                    // No users found
                    Label noUsersLabel = new Label("No users found");
                    noUsersLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
                    noUsersLabel.setTextFill(Color.WHITE);
                    noUsersLabel.setAlignment(Pos.CENTER);
                    usersList.getChildren().add(noUsersLabel);
                } else {
                    // Process each user document
                    for (QueryDocumentSnapshot document : documents) {
                        String email = document.getId(); // Document ID is the email
                        String name = document.getString("name");
                        String address = document.getString("address");
                        
                        if (name == null) name = "Unknown";
                        
                                                    VBox userCard = createUserCard(name, email, address, usersList);
                            usersList.getChildren().add(userCard);
                        userCount++;
                    }
                }
                
                updateUserCount(userCount);
                System.out.println("Loaded " + userCount + " users from Firebase");
                
            } catch (Exception e) {
                System.out.println("Error loading users: " + e.getMessage());
                Label errorLabel = new Label("Error loading users: " + e.getMessage());
                errorLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
                errorLabel.setTextFill(Color.RED);
                errorLabel.setAlignment(Pos.CENTER);
                usersList.getChildren().add(errorLabel);
            }
            
        } catch (Exception e) {
            System.out.println("Error accessing Firebase: " + e.getMessage());
            Label errorLabel = new Label("Error accessing Firebase");
            errorLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
            errorLabel.setTextFill(Color.RED);
            errorLabel.setAlignment(Pos.CENTER);
            usersList.getChildren().add(errorLabel);
        }
    }
    
    /**
     * Updates the user count in statistics
     */
    private void updateUserCount(int count) {
        // This would update the statistics cards with real count
        System.out.println("Total users loaded: " + count);
    }
    
    /**
     * Loads user statistics from Firebase and updates the stats cards
     */
    private void loadUserStatistics(VBox statsContainer) {
        try {
            Firestore db = com.aerosense.dao.Firebaseinit.db;
            
            if (db == null) {
                System.out.println("Firestore not initialized for statistics");
                return;
            }
            
            // Query users collection
            List<QueryDocumentSnapshot> documents = db.collection("users").get().get().getDocuments();
            int userCount = documents.size();
            
            // Update statistics cards
            Platform.runLater(() -> {
                for (javafx.scene.Node node : statsContainer.getChildren()) {
                    if (node instanceof HBox) {
                        HBox statsRow = (HBox) node;
                        for (javafx.scene.Node card : statsRow.getChildren()) {
                            if (card instanceof VBox) {
                                VBox statCard = (VBox) card;
                                for (javafx.scene.Node child : statCard.getChildren()) {
                                    if (child instanceof Label) {
                                        Label label = (Label) child;
                                        if (label.getText().equals("Loading...")) {
                                            label.setText(String.valueOf(userCount));
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            });
            
            System.out.println("Updated user statistics: " + userCount + " users");
            
        } catch (Exception e) {
            System.out.println("Error loading user statistics: " + e.getMessage());
        }
    }
    
    /**
     * Deletes a user from Firebase and removes the card from UI
     */
    private void deleteUser(String email, String name, VBox userCard, VBox usersList) {
        // Show confirmation dialog
        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Delete User");
        confirmDialog.setHeaderText("Are you sure you want to delete this user?");
        confirmDialog.setContentText("User: " + name + " (" + email + ")\n\nThis action cannot be undone.");
        
        confirmDialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    // Delete from Firebase
                    Firestore db = com.aerosense.dao.Firebaseinit.db;
                    if (db != null) {
                        db.collection("users").document(email).delete().get();
                        System.out.println("User deleted from Firebase: " + email);
                        
                        // Remove card from UI and update statistics
                        Platform.runLater(() -> {
                            usersList.getChildren().remove(userCard);
                            
                            // Update statistics with fresh count from Firebase
                            updateUserStatisticsAfterDelete();
                            
                            // Show success message
                            Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
                            successAlert.setTitle("User Deleted");
                            successAlert.setHeaderText("User deleted successfully");
                            successAlert.setContentText("User " + name + " has been deleted from the system.");
                            successAlert.showAndWait();
                        });
                        
                    } else {
                        System.out.println("Firestore not initialized");
                        showErrorAlert("Error", "Firebase not initialized", "Please try again later.");
                    }
                    
                } catch (Exception e) {
                    System.out.println("Error deleting user: " + e.getMessage());
                    showErrorAlert("Error", "Failed to delete user", "Error: " + e.getMessage());
                }
            }
        });
    }
    
    /**
     * Updates user statistics after deletion with fresh Firebase data
     */
    private void updateUserStatisticsAfterDelete() {
        try {
            System.out.println("🔄 Updating user statistics after delete...");
            
            Firestore db = com.aerosense.dao.Firebaseinit.db;
            if (db != null && currentStage != null && currentStage.getScene() != null) {
                // Get fresh user count from Firebase
                List<QueryDocumentSnapshot> documents = db.collection("users").get().get().getDocuments();
                int userCount = documents.size();
                System.out.println("📊 Fresh user count from Firebase: " + userCount);
                
                // Find and update the statistics cards
                javafx.scene.Node root = currentStage.getScene().getRoot();
                if (root instanceof ScrollPane) {
                    ScrollPane scrollPane = (ScrollPane) root;
                    if (scrollPane.getContent() instanceof VBox) {
                        VBox mainContainer = (VBox) scrollPane.getContent();
                        
                        for (javafx.scene.Node node : mainContainer.getChildren()) {
                            if (node instanceof VBox) {
                                VBox section = (VBox) node;
                                
                                // Look for User Statistics section
                                if (section.getChildren().size() > 0 && 
                                    section.getChildren().get(0) instanceof Label &&
                                    ((Label) section.getChildren().get(0)).getText().equals("User Statistics")) {
                                    
                                    System.out.println("✅ Found User Statistics section");
                                    
                                    // Find the HBox containing the statistics cards
                                    for (javafx.scene.Node statsNode : section.getChildren()) {
                                        if (statsNode instanceof HBox) {
                                            HBox statsRow = (HBox) statsNode;
                                            System.out.println("📊 Found statistics row with " + statsRow.getChildren().size() + " cards");
                                            
                                            // Update each statistics card
                                            for (javafx.scene.Node card : statsRow.getChildren()) {
                                                if (card instanceof VBox) {
                                                    VBox statCard = (VBox) card;
                                                    if (statCard.getChildren().size() >= 3) {
                                                        Label valueLabel = (Label) statCard.getChildren().get(1);
                                                        valueLabel.setText(String.valueOf(userCount));
                                                        System.out.println("✅ Updated statistics card value to: " + userCount);
                                                    }
                                                }
                                            }
                                            break;
                                        }
                                    }
                                    break;
                                }
                            }
                        }
                    }
                }
            } else {
                System.out.println("❌ Cannot update statistics: db=" + (db != null) + ", stage=" + (currentStage != null));
            }
        } catch (Exception e) {
            System.out.println("❌ Error updating statistics after delete: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Updates user statistics after deletion (legacy method)
     */
    private void updateUserStatistics(VBox usersList) {
        try {
            Firestore db = com.aerosense.dao.Firebaseinit.db;
            if (db != null && currentStage != null && currentStage.getScene() != null) {
                List<QueryDocumentSnapshot> documents = db.collection("users").get().get().getDocuments();
                int userCount = documents.size();
                // Find the user statistics section and update the value labels
                javafx.scene.Node root = currentStage.getScene().getRoot();
                if (root instanceof ScrollPane) {
                    ScrollPane scrollPane = (ScrollPane) root;
                    if (scrollPane.getContent() instanceof VBox) {
                        VBox mainContainer = (VBox) scrollPane.getContent();
                        for (javafx.scene.Node node : mainContainer.getChildren()) {
                            if (node instanceof VBox) {
                                VBox section = (VBox) node;
                                if (section.getChildren().size() > 0 && section.getChildren().get(0) instanceof Label && ((Label) section.getChildren().get(0)).getText().equals("User Statistics")) {
                                    // Update statistics cards with fresh data
                                    for (javafx.scene.Node statsNode : section.getChildren()) {
                                        if (statsNode instanceof HBox) {
                                            HBox statsRow = (HBox) statsNode;
                                            for (javafx.scene.Node card : statsRow.getChildren()) {
                                                if (card instanceof VBox) {
                                                    VBox statCard = (VBox) card;
                                                    if (statCard.getChildren().size() >= 3) {
                                                        Label valueLabel = (Label) statCard.getChildren().get(1);
                                                        valueLabel.setText(String.valueOf(userCount));
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    break;
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error updating statistics: " + e.getMessage());
        }
    }
    
    /**
     * Refreshes all user data from Firebase with real-time updates
     */
    private void refreshUserData() {
        try {
            System.out.println("🔄 Starting dynamic refresh of user data...");
            
            // Show loading state
            showLoadingState();
            
            // Get current timestamp for refresh tracking
            long refreshTimestamp = System.currentTimeMillis();
            System.out.println("Refresh timestamp: " + refreshTimestamp);
            
            // Perform real-time data fetch from Firebase
            Firestore db = com.aerosense.dao.Firebaseinit.db;
            
            if (db == null) {
                showErrorAlert("Refresh Error", "Database not available", "Firebase connection is not initialized.");
                return;
            }
            
            // Fetch fresh user data from Firebase
            List<QueryDocumentSnapshot> freshUserDocuments = db.collection("users").get().get().getDocuments();
            int freshUserCount = freshUserDocuments.size();
            
            System.out.println("📊 Fresh data fetched: " + freshUserCount + " users");
            
            // Update UI with fresh data on JavaFX thread
            Platform.runLater(() -> {
                try {
                    // Find and update user statistics section
                    updateUserStatisticsSection(freshUserCount, freshUserDocuments);
                    
                    // Find and update user list section
                    updateUserListSection(freshUserDocuments);
                    
                    // Show success message with refresh details
                    showSuccessAlert("Data Refreshed", 
                        "Successfully refreshed user data!\n" +
                        "• Total Users: " + freshUserCount + "\n" +
                        "• Refresh Time: " + new java.text.SimpleDateFormat("HH:mm:ss").format(new java.util.Date(refreshTimestamp)) + "\n" +
                        "• Data Source: Firebase (Real-time)");
                    
                    System.out.println("✅ Dynamic refresh completed successfully");
                    
                } catch (Exception e) {
                    System.out.println("❌ Error updating UI: " + e.getMessage());
                    showErrorAlert("UI Update Error", "Failed to update interface", e.getMessage());
                }
            });
            
        } catch (Exception e) {
            System.out.println("❌ Error during refresh: " + e.getMessage());
            showErrorAlert("Refresh Error", "Failed to refresh user data", e.getMessage());
        }
    }
    
    /**
     * Shows loading state during refresh
     */
    private void showLoadingState() {
        Platform.runLater(() -> {
            // You can add a loading indicator here if needed
            System.out.println("⏳ Loading fresh data from Firebase...");
        });
    }
    
    /**
     * Updates the user statistics section with fresh data
     */
    private void updateUserStatisticsSection(int userCount, List<QueryDocumentSnapshot> userDocuments) {
        if (currentStage != null && currentStage.getScene() != null) {
            javafx.scene.Node root = currentStage.getScene().getRoot();
            if (root instanceof ScrollPane) {
                ScrollPane scrollPane = (ScrollPane) root;
                if (scrollPane.getContent() instanceof VBox) {
                    VBox mainContainer = (VBox) scrollPane.getContent();
                    
                    for (javafx.scene.Node node : mainContainer.getChildren()) {
                        if (node instanceof VBox) {
                            VBox section = (VBox) node;
                            
                            // Find user statistics section
                            if (section.getChildren().size() > 0 && 
                                section.getChildren().get(0) instanceof Label &&
                                ((Label) section.getChildren().get(0)).getText().equals("User Statistics")) {
                                
                                // Update statistics cards with fresh data
                                updateStatisticsCards(section, userCount);
                                System.out.println("📈 User statistics updated with fresh data");
                                break;
                            }
                        }
                    }
                }
            }
        }
    }
    
    /**
     * Updates the user list section with fresh data
     */
    private void updateUserListSection(List<QueryDocumentSnapshot> userDocuments) {
        if (currentStage != null && currentStage.getScene() != null) {
            javafx.scene.Node root = currentStage.getScene().getRoot();
            if (root instanceof ScrollPane) {
                ScrollPane scrollPane = (ScrollPane) root;
                if (scrollPane.getContent() instanceof VBox) {
                    VBox mainContainer = (VBox) scrollPane.getContent();
                    
                    for (javafx.scene.Node node : mainContainer.getChildren()) {
                        if (node instanceof VBox) {
                            VBox section = (VBox) node;
                            
                            // Find users list section
                            if (section.getChildren().size() > 0 && 
                                section.getChildren().get(0) instanceof Label &&
                                ((Label) section.getChildren().get(0)).getText().equals("All Users")) {
                                
                                // Find ScrollPane containing user cards
                                for (javafx.scene.Node subNode : section.getChildren()) {
                                    if (subNode instanceof ScrollPane) {
                                        ScrollPane userScrollPane = (ScrollPane) subNode;
                                        if (userScrollPane.getContent() instanceof VBox) {
                                            VBox usersList = (VBox) userScrollPane.getContent();
                                            
                                            // Clear existing users
                                            usersList.getChildren().clear();
                                            
                                            // Add fresh user cards
                                            if (userDocuments.isEmpty()) {
                                                Label noUsersLabel = new Label("No users found");
                                                noUsersLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
                                                noUsersLabel.setTextFill(Color.WHITE);
                                                noUsersLabel.setAlignment(Pos.CENTER);
                                                usersList.getChildren().add(noUsersLabel);
                                            } else {
                                                for (QueryDocumentSnapshot document : userDocuments) {
                                                    String email = document.getId();
                                                    String name = document.getString("name");
                                                    String address = document.getString("address");
                                                    
                                                    if (name == null) name = "Unknown";
                                                    
                                                    VBox userCard = createUserCard(name, email, address, usersList);
                                                    usersList.getChildren().add(userCard);
                                                }
                                            }
                                            
                                            System.out.println("👥 User list updated with " + userDocuments.size() + " fresh users");
                                            break;
                                        }
                                    }
                                }
                                break;
                            }
                        }
                    }
                }
            }
        }
    }
    
    /**
     * Updates statistics cards with fresh user count
     */
    private void updateStatisticsCards(VBox statsSection, int userCount) {
        for (javafx.scene.Node node : statsSection.getChildren()) {
            if (node instanceof HBox) {
                HBox statsRow = (HBox) node;
                for (javafx.scene.Node card : statsRow.getChildren()) {
                    if (card instanceof VBox) {
                        VBox statCard = (VBox) card;
                        // The second child (index 1) is the value label
                        if (statCard.getChildren().size() >= 3) {
                            Label valueLabel = (Label) statCard.getChildren().get(1); // Value label is at index 1
                            valueLabel.setText(String.valueOf(userCount));
                            System.out.println("📊 Updated statistics card value: " + userCount + " users");
                        }
                    }
                }
            }
        }
    }
    
    /**
     * Shows a success alert
     */
    private void showSuccessAlert(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
    
    /**
     * Shows error alert
     */
    private void showErrorAlert(String title, String header, String content) {
        Platform.runLater(() -> {
            Alert errorAlert = new Alert(Alert.AlertType.ERROR);
            errorAlert.setTitle(title);
            errorAlert.setHeaderText(header);
            errorAlert.setContentText(content);
            errorAlert.showAndWait();
        });
    }
    
    // Icon creation methods
    private Polygon createShieldIcon() {
        Polygon icon = new Polygon();
        icon.getPoints().addAll(new Double[]{
            8.0, 1.0, 3.0, 4.0, 3.0, 10.0, 8.0, 15.0, 13.0, 10.0, 13.0, 4.0
        });
        return icon;
    }
    
    private Polygon createStatusIcon() {
        Polygon icon = new Polygon();
        icon.getPoints().addAll(new Double[]{
            2.0, 6.0, 6.0, 10.0, 14.0, 2.0
        });
        return icon;
    }
    
    private Polygon createUsersIcon() {
        Polygon icon = new Polygon();
        icon.getPoints().addAll(new Double[]{
            1.0, 6.0, 5.0, 6.0, 5.0, 4.0, 1.0, 4.0,
            8.0, 6.0, 12.0, 6.0, 12.0, 4.0, 8.0, 4.0,
            0.0, 8.0, 6.0, 8.0, 7.0, 8.0, 13.0, 8.0
        });
        return icon;
    }
    
    private Polygon createAlertIcon() {
        Polygon icon = new Polygon();
        icon.getPoints().addAll(new Double[]{
            1.0, 13.0, 8.0, 1.0, 15.0, 13.0
        });
        return icon;
    }
    
    private Polygon createWarningIcon() {
        Polygon icon = new Polygon();
        icon.getPoints().addAll(new Double[]{
            1.0, 13.0, 8.0, 1.0, 15.0, 13.0, 7.0, 10.0, 9.0, 10.0, 8.0, 7.0
        });
        return icon;
    }
    
    private Polygon createActionsIcon() {
        Polygon icon = new Polygon();
        icon.getPoints().addAll(new Double[]{
            2.0, 2.0, 6.0, 2.0, 6.0, 6.0, 2.0, 6.0,
            10.0, 2.0, 14.0, 2.0, 14.0, 6.0, 10.0, 6.0,
            2.0, 10.0, 6.0, 10.0, 6.0, 14.0, 2.0, 14.0,
            10.0, 10.0, 14.0, 10.0, 14.0, 14.0, 10.0, 14.0
        });
        return icon;
    }
    
    private Polygon createDatabaseIcon() {
        Polygon icon = new Polygon();
        icon.getPoints().addAll(new Double[]{
            8.0, 2.0, 12.0, 3.0, 12.0, 5.0, 8.0, 6.0, 4.0, 5.0, 4.0, 3.0,
            4.0, 7.0, 8.0, 8.0, 12.0, 7.0, 12.0, 9.0, 8.0, 10.0, 4.0, 9.0,
            4.0, 11.0, 8.0, 12.0, 12.0, 11.0, 12.0, 13.0, 8.0, 14.0, 4.0, 13.0
        });
        return icon;
    }
    
    private Polygon createServerIcon() {
        Polygon icon = new Polygon();
        icon.getPoints().addAll(new Double[]{
            2.0, 2.0, 14.0, 2.0, 14.0, 6.0, 2.0, 6.0,
            2.0, 8.0, 14.0, 8.0, 14.0, 12.0, 2.0, 12.0,
            4.0, 4.0, 6.0, 4.0, 4.0, 10.0, 6.0, 10.0
        });
        return icon;
    }
    
    private Polygon createMonitorIcon() {
        Polygon icon = new Polygon();
        icon.getPoints().addAll(new Double[]{
            1.0, 3.0, 15.0, 3.0, 15.0, 11.0, 1.0, 11.0,
            5.0, 11.0, 5.0, 13.0, 11.0, 13.0, 11.0, 11.0
        });
        return icon;
    }
    
    private Polygon createCartIcon() {
        Polygon icon = new Polygon();
        icon.getPoints().addAll(new Double[]{
            1.0, 1.0, 3.0, 1.0, 3.5, 3.0, 14.0, 3.0, 13.0, 9.0, 5.0, 9.0,
            5.5, 11.0, 12.5, 11.0, 13.0, 13.0, 4.0, 13.0,
            5.0, 14.0, 6.0, 14.0, 12.0, 14.0, 13.0, 14.0
        });
        return icon;
    }
    
    private Polygon createQRIcon() {
        Polygon icon = new Polygon();
        icon.getPoints().addAll(new Double[]{
            2.0, 2.0, 6.0, 2.0, 6.0, 6.0, 2.0, 6.0,
            10.0, 2.0, 14.0, 2.0, 14.0, 6.0, 10.0, 6.0,
            2.0, 10.0, 6.0, 10.0, 6.0, 14.0, 2.0, 14.0,
            8.0, 8.0, 9.0, 8.0, 9.0, 9.0, 8.0, 9.0,
            10.0, 8.0, 11.0, 8.0, 11.0, 9.0, 10.0, 9.0,
            12.0, 10.0, 14.0, 10.0, 14.0, 12.0, 12.0, 12.0
        });
        return icon;
    }
    
    private Polygon createOrderIcon() {
        Polygon icon = new Polygon();
        icon.getPoints().addAll(new Double[]{
            3.0, 1.0, 13.0, 1.0, 13.0, 3.0, 3.0, 3.0,
            2.0, 4.0, 2.0, 15.0, 14.0, 15.0, 14.0, 4.0,
            5.0, 6.0, 11.0, 6.0, 5.0, 8.0, 11.0, 8.0,
            5.0, 10.0, 11.0, 10.0, 5.0, 12.0, 9.0, 12.0
        });
        return icon;
    }
    
    private Polygon createInventoryIcon() {
        Polygon icon = new Polygon();
        icon.getPoints().addAll(new Double[]{
            1.0, 12.0, 3.0, 4.0, 7.0, 4.0, 9.0, 12.0, 1.0, 12.0,
            2.0, 10.0, 4.0, 6.0, 6.0, 6.0, 8.0, 10.0, 2.0, 10.0
        });
        return icon;
    }
    
    private Polygon createOrdersIcon() {
        Polygon icon = new Polygon();
        icon.getPoints().addAll(new Double[]{
            2.0, 2.0, 14.0, 2.0, 14.0, 14.0, 2.0, 14.0,
            4.0, 4.0, 12.0, 4.0, 12.0, 6.0, 4.0, 6.0,
            4.0, 8.0, 10.0, 8.0, 4.0, 10.0, 10.0, 10.0,
            4.0, 12.0, 8.0, 12.0
        });
        return icon;
    }
}
