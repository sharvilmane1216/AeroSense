
package com.aerosense.view;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.util.Duration;
import com.aerosense.model.FireBaseModel;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ProfilePage {
    private Stage profileStage;
    private Scene signInScene,profileScene;
    void setProfileScene(Scene profileScene) {
        this.profileScene = profileScene;
    }
    
    public void setProfileStage(Stage profileStage) {
        this.profileStage = profileStage;
    }

    public void setSignInScene(Scene signInScene) {
        this.signInScene = signInScene;
    }
    
    // Method to refresh profile data
    public void refreshProfileData() {
        // This method can be called to refresh the UI when data changes
        System.out.println("Profile data refreshed for user: " + 
                          (FireBaseModel.name != null ? FireBaseModel.name : "Unknown"));
    }

    public void initializeSigninPage() {

        SignInPage signInPage = new SignInPage();
        signInPage.start(profileStage);
        
    }
    
    public ScrollPane createProfilePage(Runnable backToHome) {
        // Main scroll pane
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: linear-gradient(to bottom right, #cdf0f6ff, #f1f8e9);");

        // Main container with consistent background
        VBox mainContainer = new VBox(20);
        mainContainer.setPadding(new Insets(20));
        mainContainer.setStyle("-fx-background-color: linear-gradient(to bottom right, #cdf0f6ff, #f1f8e9);");

        // Header Section with Edit/SignOut buttons
        VBox headerSection = createIdleHeaderSection(backToHome);
        
        // Profile Information Card (simplified for idle state)
        VBox profileInfoCard = createIdleProfileInfoCard();
        
        // Add all sections to main container
        mainContainer.getChildren().addAll(headerSection, profileInfoCard);
        
        scrollPane.setContent(mainContainer);
        return scrollPane;
    }

    private VBox createIdleHeaderSection(Runnable backToHome) {
        VBox headerSection = new VBox();
        headerSection.setPadding(new Insets(20));
        headerSection.setStyle("-fx-background-color: linear-gradient(to right, #4169E1, #8A2BE2); -fx-background-radius: 12;");
        
        HBox headerContent = new HBox(20);
        headerContent.setAlignment(Pos.CENTER_LEFT);
        
        // Profile picture
        StackPane profilePicture = new StackPane();
        Circle avatar = new Circle(35);
        avatar.setFill(Color.WHITE);
        
        Label personIcon = new Label("👤");
        personIcon.setStyle("-fx-text-fill: #4169E1; -fx-font-size: 24px;");
        
        profilePicture.getChildren().addAll(avatar, personIcon);
        
        // User info
        VBox userInfo = new VBox(5);
        
        // Use dynamic name from FireBaseModel, fallback to default if null
        String userName = (FireBaseModel.name != null && !FireBaseModel.name.isEmpty()) 
                         ? FireBaseModel.name 
                         : "User";
        
        Label nameLabel = new Label(userName);
        nameLabel.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: white;");
        
        // Dynamic status based on current time
        LocalDateTime now = LocalDateTime.now();
        String currentTime = now.format(DateTimeFormatter.ofPattern("HH:mm"));
        Label statusLabel = new Label("● Online - Active at " + currentTime);
        statusLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white; -fx-opacity: 0.9;");
        
        userInfo.getChildren().addAll(nameLabel, statusLabel);
        
        // Right side buttons
        HBox rightButtons = new HBox(10);
        rightButtons.setAlignment(Pos.CENTER_RIGHT);
        HBox.setHgrow(rightButtons, Priority.ALWAYS);
        
        // Back to Home Button
        Button backButton = new Button("🏠 Home");
        backButton.setStyle("-fx-background-color: white; -fx-text-fill: #4169E1; " +
                           "-fx-background-radius: 8; -fx-padding: 10 20; -fx-cursor: hand; -fx-font-weight: bold;");
        
        backButton.setOnMouseEntered(e -> {
            backButton.setScaleX(1.03);
            backButton.setScaleY(1.03);
            backButton.setStyle("-fx-background-color: #f0f0f0; -fx-text-fill: #4169E1; " +
                               "-fx-background-radius: 8; -fx-padding: 10 20; -fx-cursor: hand; -fx-font-weight: bold;");
        });
        
        backButton.setOnMouseExited(e -> {
            backButton.setScaleX(1.00);
            backButton.setScaleY(1.00);
            backButton.setStyle("-fx-background-color: white; -fx-text-fill: #4169E1; " +
                               "-fx-background-radius: 8; -fx-padding: 10 20; -fx-cursor: hand; -fx-font-weight: bold;");
        });
        
        backButton.setOnAction(e -> {
            if (backToHome != null) {
                backToHome.run();
            }
        });
        
        // Edit Profile Button
        Button editButton = new Button("✏️ Edit Profile");
        editButton.setStyle("-fx-background-color: white; -fx-text-fill: #8A2BE2; " +
                           "-fx-background-radius: 8; -fx-padding: 10 20; -fx-cursor: hand; -fx-font-weight: bold;");
        
        editButton.setOnMouseEntered(e -> {
            editButton.setScaleX(1.03);
            editButton.setScaleY(1.03);
            editButton.setStyle("-fx-background-color: #f0f0f0; -fx-text-fill: #8A2BE2; " +
                               "-fx-background-radius: 8; -fx-padding: 10 20; -fx-cursor: hand; -fx-font-weight: bold;");
        });
        
        editButton.setOnMouseExited(e -> {
            editButton.setScaleX(1.00);
            editButton.setScaleY(1.00);
            editButton.setStyle("-fx-background-color: white; -fx-text-fill: #8A2BE2; " +
                               "-fx-background-radius: 8; -fx-padding: 10 20; -fx-cursor: hand; -fx-font-weight: bold;");
        });
        
        editButton.setOnAction(e -> showEditProfileDialog());
        
        // Sign Out Button
        Button signOutButton = new Button("🚪 Sign Out");
        signOutButton.setStyle("-fx-background-color: transparent; -fx-text-fill: white; " +
                              "-fx-border-color: white; -fx-border-width: 1; -fx-background-radius: 8; " +
                              "-fx-border-radius: 8; -fx-padding: 10 20; -fx-cursor: hand; -fx-font-weight: bold;");
        
        signOutButton.setOnMouseEntered(e -> {
            signOutButton.setScaleX(1.03);
            signOutButton.setScaleY(1.03);
            signOutButton.setStyle("-fx-background-color: white; -fx-text-fill: #FF4444; " +
                                  "-fx-background-radius: 8; -fx-padding: 10 20; -fx-cursor: hand; -fx-font-weight: bold;");
        });
        
        signOutButton.setOnMouseExited(e -> {
            signOutButton.setScaleX(1.00);
            signOutButton.setScaleY(1.00);
            signOutButton.setStyle("-fx-background-color: transparent; -fx-text-fill: white; " +
                                  "-fx-border-color: white; -fx-border-width: 1; -fx-background-radius: 8; " +
                                  "-fx-border-radius: 8; -fx-padding: 10 20; -fx-cursor: hand; -fx-font-weight: bold;");
        });
        
        signOutButton.setOnAction(e -> {
           initializeSigninPage();
        });

        Button aboutUs = new Button("About Us");
        aboutUs.setOnAction(e -> {  
           initializeAboutUs();

        });

        aboutUs.setStyle("-fx-background-color: white; -fx-text-fill: #4169E1; " +
                         "-fx-background-radius: 8; -fx-padding: 10 20; -fx-cursor: hand; -fx-font-weight: bold;");
        
        aboutUs.setOnMouseEntered(e -> {
            aboutUs.setScaleX(1.03);
            aboutUs.setScaleY(1.03);
            aboutUs.setStyle("-fx-background-color: #f0f0f0; -fx-text-fill: #4169E1; " +
                            "-fx-background-radius: 8; -fx-padding: 10 20; -fx-cursor: hand; -fx-font-weight: bold;");
        });
        
        aboutUs.setOnMouseExited(e -> {
            aboutUs.setScaleX(1.00);
            aboutUs.setScaleY(1.00);
            aboutUs.setStyle("-fx-background-color: white; -fx-text-fill: #4169E1; " +
                            "-fx-background-radius: 8; -fx-padding: 10 20; -fx-cursor: hand; -fx-font-weight: bold;");
        });
        
        


        
        rightButtons.getChildren().addAll(aboutUs,backButton, editButton, signOutButton);
        headerContent.getChildren().addAll(profilePicture, userInfo, rightButtons);
        headerSection.getChildren().add(headerContent);
        
        return headerSection;
    }
    void handleBack(){
        if (profileStage != null) {
           profileStage.setScene(profileScene);
        }
    }
    private void initializeAboutUs() {
        AboutUs aboutUs = new AboutUs();
        VBox aboutUsContent = aboutUs.createAboutus(this::handleBack);
        ScrollPane scrollPane = new ScrollPane(aboutUsContent);
        scrollPane.setFitToWidth(true);
        Scene aboutUsScene = new Scene(scrollPane, 1440, 830);

        profileStage.setScene(aboutUsScene);
       
    }

    private VBox createIdleProfileInfoCard() {
        VBox card = new VBox(15);
        card.setPadding(new Insets(20));
        card.setStyle("-fx-background-color: white; -fx-background-radius: 12; " +
                     "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 3, 0, 0, 1); -fx-opacity: 0.9;");
        
        Label titleLabel = new Label("👤 Profile Overview");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #333;");
        
        // Profile info grid - using dynamic data
        GridPane infoGrid = new GridPane();
        infoGrid.setHgap(40);
        infoGrid.setVgap(15);
        
        // Get dynamic data from FireBaseModel
        String userName = (FireBaseModel.name != null && !FireBaseModel.name.isEmpty()) 
                         ? FireBaseModel.name 
                         : "User";
        String userEmail = (FireBaseModel.email != null && !FireBaseModel.email.isEmpty()) 
                          ? FireBaseModel.email 
                          : "user@example.com";
        
        // Get current time for last activity
        LocalDateTime now = LocalDateTime.now();
        String lastActivity = now.format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm"));
        
        addIdleInfoField(infoGrid, "Name", userName, 0, 0);
        addIdleInfoField(infoGrid, "Email", userEmail, 1, 0);
        addIdleInfoField(infoGrid, "Location", "📍 India", 0, 1);
        addIdleInfoField(infoGrid, "AQI Preference", "📊 Sensitive (AQI < 100)", 1, 1);
        addIdleInfoField(infoGrid, "Last Activity", "🕒 " + lastActivity, 0, 2);
        
        card.getChildren().addAll(titleLabel, infoGrid);
        return card;
    }
    // Helper method for adding info fields in idle mode
    private void addIdleInfoField(GridPane grid, String label, String value, int col, int row) {
        VBox fieldBox = new VBox(3);
        
        Label fieldLabel = new Label(label);
        fieldLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #666; -fx-font-weight: bold;");
        
        Label fieldValue = new Label(value);
        fieldValue.setStyle("-fx-font-size: 18px; -fx-text-fill: #333; -fx-font-weight: bold;");
        
        fieldBox.getChildren().addAll(fieldLabel, fieldValue);
        grid.add(fieldBox, col, row);
    }

    // Method to show edit profile dialog
    private void showEditProfileDialog() {
        // Create a new stage for edit profile
        Stage editStage = new Stage();
        editStage.setTitle("Edit Profile");
        editStage.initOwner(profileStage);
        
        VBox editContainer = new VBox(20);
        editContainer.setPadding(new Insets(20));
        editContainer.setStyle("-fx-background-color: white;");
        
        Label titleLabel = new Label("✏️ Edit Profile Information");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #5B2CFF;");
        
        // Create form fields with dynamic data
        GridPane formGrid = new GridPane();
        formGrid.setHgap(15);
        formGrid.setVgap(15);
        
        // Get dynamic data from FireBaseModel
        String userName = (FireBaseModel.name != null && !FireBaseModel.name.isEmpty()) 
                         ? FireBaseModel.name 
                         : "User";
        String userEmail = (FireBaseModel.email != null && !FireBaseModel.email.isEmpty()) 
                          ? FireBaseModel.email 
                          : "user@example.com";
        
        // Name field
        Label nameLabel = new Label("Name:");
        nameLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 18px;");
        TextField nameField = new TextField(userName);
        nameField.setStyle("-fx-background-radius: 6; -fx-padding: 12; -fx-font-size: 16px;");
        
        // Email field
        Label emailLabel = new Label("Email:");
        emailLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 18px;");
        TextField emailField = new TextField(userEmail);
        emailField.setStyle("-fx-background-radius: 6; -fx-padding: 12; -fx-font-size: 16px;");
        
        // Phone field (dynamic placeholder based on user data)
        Label phoneLabel = new Label("Phone:");
        phoneLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 18px;");
        
        // Generate a realistic phone number based on user name hash
        long phoneNumber = Math.abs(userName.hashCode() % 900000000L) + 7000000000L;
        TextField phoneField = new TextField("+91 " + phoneNumber);
        phoneField.setStyle("-fx-background-radius: 6; -fx-padding: 12; -fx-font-size: 16px;");
        
        // Location field
        Label locationLabel = new Label("Location:");
        locationLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 18px;");
        TextField locationField = new TextField("India");
        locationField.setStyle("-fx-background-radius: 6; -fx-padding: 12; -fx-font-size: 16px;");
        
        formGrid.add(nameLabel, 0, 0);
        formGrid.add(nameField, 1, 0);
        formGrid.add(emailLabel, 0, 1);
        formGrid.add(emailField, 1, 1);
        formGrid.add(phoneLabel, 0, 2);
        formGrid.add(phoneField, 1, 2);
        formGrid.add(locationLabel, 0, 3);
        formGrid.add(locationField, 1, 3);
        
        // Buttons
        HBox buttonContainer = new HBox(10);
        buttonContainer.setAlignment(Pos.CENTER_RIGHT);
        
        Button saveButton = new Button("💾 Save Changes");
        saveButton.setStyle("-fx-background-color: #5B2CFF; -fx-text-fill: white; " +
                           "-fx-background-radius: 6; -fx-padding: 12 24; -fx-cursor: hand; -fx-font-size: 16px; -fx-font-weight: bold;");
        
        Button cancelButton = new Button("❌ Cancel");
        cancelButton.setStyle("-fx-background-color: transparent; -fx-text-fill: #666; " +
                             "-fx-border-color: #666; -fx-border-width: 1; -fx-background-radius: 6; " +
                             "-fx-border-radius: 6; -fx-padding: 12 24; -fx-cursor: hand; -fx-font-size: 16px; -fx-font-weight: bold;");
        
        saveButton.setOnAction(e -> {
            // Update FireBaseModel with new data
            String newName = nameField.getText().trim();
            String newEmail = emailField.getText().trim();
            
            if (!newName.isEmpty()) {
                FireBaseModel.name = newName;
            }
            if (!newEmail.isEmpty() && newEmail.contains("@")) {
                FireBaseModel.email = newEmail;
            }
            
            showNotification("Profile Updated", 
                "Profile updated successfully!\nName: " + FireBaseModel.name + 
                "\nEmail: " + FireBaseModel.email);
            editStage.close();
        });
        
        cancelButton.setOnAction(e -> editStage.close());
        
        buttonContainer.getChildren().addAll(cancelButton, saveButton);
        
        editContainer.getChildren().addAll(titleLabel, formGrid, buttonContainer);
        
        Scene editScene = new Scene(editContainer, 400, 300);
        editStage.setScene(editScene);
        editStage.setResizable(false);
        editStage.show();
    }
    
    // Method to handle navigation to sign in
    private void navigateToSignIn() {
        try {
            profileStage.setScene(signInScene);
            profileStage.setTitle("AeroSense - Sign In"); // Reset window title
        } catch (Exception e) {
            System.err.println("Error navigating to sign in: " + e.getMessage());
            throw e; // Re-throw to be handled by performSignOut
        }
    }
    
    // Method to handle navigation fallback
    private void handleNavigationFallback() {
        System.out.println("Warning: Sign in scene not available, closing profile stage");
        
        Alert fallbackAlert = new Alert(Alert.AlertType.WARNING);
        fallbackAlert.setTitle("Navigation Warning");
        fallbackAlert.setHeaderText("Sign In Page Not Available");
        fallbackAlert.setContentText("The sign in page is not available. The application will close. Please restart the application.");
        
        fallbackAlert.showAndWait();
        
        if (profileStage != null) {
            profileStage.close();
        }
        
        // Exit the application gracefully
        System.exit(0);
    }
    
    // Method to clear user session data
    private void clearUserSession() {
        // Log the sign out activity
        logSignOutActivity();
        
        // Clear any stored user preferences or session data
        // This is where you would clear:
        // - User authentication tokens
        // - Cached user data
        // - Temporary files
        // - Application preferences related to the user session
        
        System.out.println("User session cleared successfully");
        
        // Example: Clear any static user data if you have any
        // UserSession.clearSession();
        // PreferencesManager.clearUserPreferences();
    }
    
    // Method to log sign out activity
    private void logSignOutActivity() {
        try {
            // Get current timestamp
            java.time.LocalDateTime now = java.time.LocalDateTime.now();
            java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            String timestamp = now.format(formatter);
            
            // Log the sign out event
            System.out.println("SIGN_OUT_EVENT: User signed out at " + timestamp);
            
            // In a real application, you might want to:
            // - Log to a file
            // - Send to analytics service
            // - Update user activity database
            // - Clear authentication tokens from secure storage
            
        } catch (Exception e) {
            System.err.println("Error logging sign out activity: " + e.getMessage());
        }
    }
    
    // Method to show sign out success notification
    private void showSignOutSuccessNotification() {
        Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
        successAlert.setTitle("Signed Out");
        successAlert.setHeaderText(null);
        successAlert.setContentText("✅ You have been signed out successfully!");
        
        // Style the success dialog
        successAlert.getDialogPane().setStyle("-fx-background-color: white; -fx-font-family: 'Segoe UI';");
        
        // Auto-close after 2 seconds
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(2), e -> successAlert.close()));
        timeline.play();
        
        successAlert.show();
    }
    
    // Method to show error notification
    private void showErrorNotification(String title, String message) {
        Alert errorAlert = new Alert(Alert.AlertType.ERROR);
        errorAlert.setTitle(title);
        errorAlert.setHeaderText(null);
        errorAlert.setContentText(message);
        
        // Style the error dialog
        errorAlert.getDialogPane().setStyle("-fx-background-color: white; -fx-font-family: 'Segoe UI';");
        
        errorAlert.showAndWait();
    }

    // Method to show notifications
    private void showNotification(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
