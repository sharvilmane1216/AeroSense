package com.aerosense.view;

import com.aerosense.dao.PaymentQRData;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;

import java.util.List;
import java.util.Map;

public class AdminQRManagement {
    
    private Stage currentStage;
    
    public VBox createQRManagementPage(Runnable backCallback) {
        // Simplified stage handling - we'll get it from the current scene
        try {
            this.currentStage = (Stage) ((Scene) ((VBox) ((ScrollPane) ((Scene) ((Stage) backCallback).getScene()).getRoot()).getContent()).getScene()).getWindow();
        } catch (Exception e) {
            System.out.println("Warning: Could not get current stage, using null");
            this.currentStage = null;
        }
        
        VBox mainContainer = new VBox(20);
        mainContainer.setPadding(new Insets(30));
        mainContainer.setStyle("-fx-background-color: linear-gradient(to bottom right, #0f172a, #1e293b);");
        
        // Header Section
        HBox headerSection = createHeaderSection(backCallback);
        
        // Main Content Area
        HBox mainContentArea = createMainContentArea();
        VBox.setVgrow(mainContentArea, Priority.ALWAYS);
        
        mainContainer.getChildren().addAll(headerSection, mainContentArea);
        
        return mainContainer;
    }
    
    private HBox createHeaderSection(Runnable backCallback) {
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(0, 0, 20, 0));
        
        // Back Button
        Button backButton = new Button("← Back to Dashboard");
        backButton.setFont(Font.font("System", FontWeight.BOLD, 14));
        backButton.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: #94a3b8;" +
            "-fx-background-radius: 8;" +
            "-fx-border-color: #334155;" +
            "-fx-border-radius: 8;" +
            "-fx-border-width: 1;" +
            "-fx-padding: 8 16;"
        );
        backButton.setOnAction(e -> backCallback.run());
        
        // Spacer
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        // Title
        Label title = new Label("📱 QR Payment Management");
        title.setFont(Font.font("System", FontWeight.BOLD, 28));
        title.setTextFill(Color.WHITE);
        
        header.getChildren().addAll(backButton, spacer, title);
        
        return header;
    }
    
    private HBox createMainContentArea() {
        HBox mainContent = new HBox(20);
        
        // Left side - QR Form
        VBox qrFormSection = createQRFormSection();
        HBox.setHgrow(qrFormSection, Priority.ALWAYS);
        
        // Right side - QR List
        VBox qrListSection = createQRListSection();
        HBox.setHgrow(qrListSection, Priority.ALWAYS);
        
        mainContent.getChildren().addAll(qrFormSection, qrListSection);
        
        return mainContent;
    }
    
    private VBox createQRFormSection() {
        VBox formContainer = new VBox(20);
        formContainer.setStyle("-fx-background-color: rgba(255, 255, 255, 0.05); -fx-background-radius: 15; -fx-padding: 25;");
        
        // Section Title
        Label sectionTitle = new Label("➕ Add New QR Code");
        sectionTitle.setFont(Font.font("System", FontWeight.BOLD, 20));
        sectionTitle.setTextFill(Color.WHITE);
        
        // QR Type Selection
        VBox qrTypeSection = new VBox(10);
        Label qrTypeLabel = new Label("QR Code Type:");
        qrTypeLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        qrTypeLabel.setTextFill(Color.WHITE);
        
        ComboBox<String> qrTypeCombo = new ComboBox<>();
        qrTypeCombo.getItems().addAll("UPI Payment", "Paytm", "PhonePe", "Google Pay", "Bank Transfer", "Custom");
        qrTypeCombo.setValue("UPI Payment");
        qrTypeCombo.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 10 12;" +
            "-fx-font-size: 14;"
        );
        
        qrTypeSection.getChildren().addAll(qrTypeLabel, qrTypeCombo);
        
        // QR URL Input
        VBox qrUrlSection = new VBox(10);
        Label qrUrlLabel = new Label("Payment URL:");
        qrUrlLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        qrUrlLabel.setTextFill(Color.WHITE);
        
        TextField qrUrlField = new TextField();
        qrUrlField.setPromptText("Enter payment URL (e.g., upi://pay?pa=merchant@upi&pn=Store&am=100)");
        qrUrlField.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 12;" +
            "-fx-font-size: 14;"
        );
        
        qrUrlSection.getChildren().addAll(qrUrlLabel, qrUrlField);
        
        // Description Input
        VBox descriptionSection = new VBox(10);
        Label descriptionLabel = new Label("Description:");
        descriptionLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        descriptionLabel.setTextFill(Color.WHITE);
        
        TextArea descriptionArea = new TextArea();
        descriptionArea.setPromptText("Enter description for this QR code (optional)");
        descriptionArea.setPrefRowCount(3);
        descriptionArea.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 12;" +
            "-fx-font-size: 14;"
        );
        
        descriptionSection.getChildren().addAll(descriptionLabel, descriptionArea);
        
        // Action Buttons
        HBox actionButtons = new HBox(15);
        actionButtons.setAlignment(Pos.CENTER);
        
        Button saveButton = new Button("💾 Save QR Code");
        saveButton.setFont(Font.font("System", FontWeight.BOLD, 14));
        saveButton.setStyle(
            "-fx-background-color: #10B981;" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 12 24;"
        );
        saveButton.setOnAction(e -> {
            String qrType = qrTypeCombo.getValue();
            String qrUrl = qrUrlField.getText().trim();
            String description = descriptionArea.getText().trim();
            
            if (qrUrl.isEmpty()) {
                showAlert("Error", "Please enter a valid payment URL", Alert.AlertType.ERROR);
                return;
            }
            
            boolean success = PaymentQRData.savePaymentQRUrl(qrType, qrUrl, description);
            if (success) {
                showAlert("Success", "QR code saved successfully!", Alert.AlertType.INFORMATION);
                qrUrlField.clear();
                descriptionArea.clear();
                // Refresh QR list
                refreshQRList();
            } else {
                showAlert("Error", "Failed to save QR code", Alert.AlertType.ERROR);
            }
        });
        
        Button clearButton = new Button("🗑️ Clear Form");
        clearButton.setFont(Font.font("System", FontWeight.BOLD, 14));
        clearButton.setStyle(
            "-fx-background-color: #EF4444;" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 12 24;"
        );
        clearButton.setOnAction(e -> {
            qrUrlField.clear();
            descriptionArea.clear();
            qrTypeCombo.setValue("UPI Payment");
        });
        
        actionButtons.getChildren().addAll(saveButton, clearButton);
        
        formContainer.getChildren().addAll(sectionTitle, qrTypeSection, qrUrlSection, descriptionSection, actionButtons);
        
        return formContainer;
    }
    
    private VBox createQRListSection() {
        VBox listContainer = new VBox(20);
        listContainer.setStyle("-fx-background-color: rgba(255, 255, 255, 0.05); -fx-background-radius: 15; -fx-padding: 25;");
        
        // Section Title
        Label sectionTitle = new Label("📋 Existing QR Codes");
        sectionTitle.setFont(Font.font("System", FontWeight.BOLD, 20));
        sectionTitle.setTextFill(Color.WHITE);
        
        // QR List Container
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        
        VBox qrList = new VBox(15);
        qrList.setPadding(new Insets(10));
        
        // Load existing QR codes
        loadExistingQRCodes(qrList);
        
        scrollPane.setContent(qrList);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        
        listContainer.getChildren().addAll(sectionTitle, scrollPane);
        
        return listContainer;
    }
    
    private void loadExistingQRCodes(VBox qrList) {
        Map<String, Map<String, Object>> qrCodes = PaymentQRData.getAllPaymentQRConfigs();
        
        if (qrCodes.isEmpty()) {
            VBox noQRCard = new VBox(10);
            noQRCard.setAlignment(Pos.CENTER);
            noQRCard.setStyle("-fx-background-color: rgba(255, 255, 255, 0.1); -fx-background-radius: 10; -fx-padding: 40;");
            
            Label noQRIcon = new Label("📱");
            noQRIcon.setFont(Font.font(48));
            noQRIcon.setTextFill(Color.WHITE);
            
            Label noQRText = new Label("No QR Codes Found");
            noQRText.setFont(Font.font("System", FontWeight.BOLD, 18));
            noQRText.setTextFill(Color.WHITE);
            
            Label noQRSub = new Label("Add your first QR code using the form on the left");
            noQRSub.setFont(Font.font("System", FontWeight.NORMAL, 14));
            noQRSub.setTextFill(Color.web("#94a3b8"));
            
            noQRCard.getChildren().addAll(noQRIcon, noQRText, noQRSub);
            qrList.getChildren().add(noQRCard);
        } else {
            for (Map.Entry<String, Map<String, Object>> entry : qrCodes.entrySet()) {
                Map<String, Object> qrCode = entry.getValue();
                qrCode.put("id", entry.getKey()); // Add the document ID
                VBox qrCard = createQRItemCard(qrCode);
                qrList.getChildren().add(qrCard);
            }
        }
    }
    
    @SuppressWarnings("unchecked")
    private VBox createQRItemCard(Map<String, Object> qrCode) {
        VBox card = new VBox(15);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-padding: 20;");
        card.setMaxWidth(Double.MAX_VALUE);
        
        // Header with QR type and status
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        
        VBox qrInfo = new VBox(5);
        String qrType = (String) qrCode.get("qrType");
        Label qrTypeLabel = new Label(qrType != null ? qrType : "Unknown Type");
        qrTypeLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        qrTypeLabel.setTextFill(Color.web("#1F2937"));
        
        Boolean isActive = (Boolean) qrCode.get("isActive");
        String statusText = (isActive != null && isActive) ? "Active" : "Inactive";
        Label statusLabel = new Label(statusText);
        statusLabel.setFont(Font.font("System", FontWeight.NORMAL, 12));
        statusLabel.setTextFill(Color.web("#6B7280"));
        
        qrInfo.getChildren().addAll(qrTypeLabel, statusLabel);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        // Status indicator
        Circle statusIndicator = new Circle(6);
        statusIndicator.setFill(isActive != null && isActive ? Color.GREEN : Color.GRAY);
        
        header.getChildren().addAll(qrInfo, spacer, statusIndicator);
        
        // QR URL
        VBox urlSection = new VBox(8);
        urlSection.setStyle("-fx-background-color: #F9FAFB; -fx-background-radius: 8; -fx-padding: 12;");
        
        Label urlTitle = new Label("🔗 Payment URL");
        urlTitle.setFont(Font.font("System", FontWeight.BOLD, 14));
        urlTitle.setTextFill(Color.web("#374151"));
        
        String qrUrl = (String) qrCode.get("qrUrl");
        Label urlLabel = new Label(qrUrl != null ? qrUrl : "N/A");
        urlLabel.setFont(Font.font("System", FontWeight.NORMAL, 12));
        urlLabel.setTextFill(Color.web("#6B7280"));
        urlLabel.setWrapText(true);
        
        urlSection.getChildren().addAll(urlTitle, urlLabel);
        
        // Description
        VBox descSection = new VBox(8);
        descSection.setStyle("-fx-background-color: #F0F9FF; -fx-background-radius: 8; -fx-padding: 12;");
        
        Label descTitle = new Label("📝 Description");
        descTitle.setFont(Font.font("System", FontWeight.BOLD, 14));
        descTitle.setTextFill(Color.web("#374151"));
        
        String description = (String) qrCode.get("description");
        Label descLabel = new Label(description != null && !description.isEmpty() ? description : "No description provided");
        descLabel.setFont(Font.font("System", FontWeight.NORMAL, 12));
        descLabel.setTextFill(Color.web("#6B7280"));
        descLabel.setWrapText(true);
        
        descSection.getChildren().addAll(descTitle, descLabel);
        
        // Action Buttons
        HBox actionButtons = new HBox(10);
        actionButtons.setAlignment(Pos.CENTER_RIGHT);
        
        // Toggle Active/Inactive
        Button toggleButton = new Button(isActive != null && isActive ? "🔴 Deactivate" : "🟢 Activate");
        toggleButton.setFont(Font.font("System", FontWeight.BOLD, 12));
        toggleButton.setStyle(
            "-fx-background-color: " + (isActive != null && isActive ? "#EF4444" : "#10B981") + ";" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 8 16;"
        );
        toggleButton.setOnAction(e -> {
            String qrId = (String) qrCode.get("id");
            if (qrId != null) {
                boolean success = PaymentQRData.deactivatePaymentQR(qrId);
                if (success) {
                    showAlert("Success", "QR code status updated!", Alert.AlertType.INFORMATION);
                    refreshQRList();
                } else {
                    showAlert("Error", "Failed to update QR code status", Alert.AlertType.ERROR);
                }
            }
        });
        
        // Delete Button
        Button deleteButton = new Button("🗑️ Delete");
        deleteButton.setFont(Font.font("System", FontWeight.BOLD, 12));
        deleteButton.setStyle(
            "-fx-background-color: #DC2626;" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 8 16;"
        );
        deleteButton.setOnAction(e -> {
            String qrId = (String) qrCode.get("id");
            if (qrId != null) {
                Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
                confirmAlert.setTitle("Delete QR Code");
                confirmAlert.setHeaderText("Confirm Deletion");
                confirmAlert.setContentText("Are you sure you want to delete this QR code? This action cannot be undone.");
                
                confirmAlert.showAndWait().ifPresent(response -> {
                    if (response == ButtonType.OK) {
                        boolean success = PaymentQRData.deletePaymentQR(qrId);
                        if (success) {
                            showAlert("Success", "QR code deleted successfully!", Alert.AlertType.INFORMATION);
                            refreshQRList();
                        } else {
                            showAlert("Error", "Failed to delete QR code", Alert.AlertType.ERROR);
                        }
                    }
                });
            }
        });
        
        actionButtons.getChildren().addAll(toggleButton, deleteButton);
        
        card.getChildren().addAll(header, urlSection, descSection, actionButtons);
        
        return card;
    }
    
    private void refreshQRList() {
        // This would refresh the QR list
        System.out.println("Refreshing QR list...");
        // In a real implementation, you would reload the QR codes from the database
    }
    
    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}