package com.aerosense.view;

import java.util.concurrent.ExecutionException;

import com.aerosense.dao.Firebaseinit;
import com.google.cloud.firestore.QueryDocumentSnapshot;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class AdminCartView {
    
    /**
     * Creates the admin cart management page
     */
    public VBox createCartManagementPage(Runnable back) {
        VBox mainContainer = new VBox(20);
        mainContainer.setPadding(new Insets(40));
        mainContainer.setStyle("-fx-background-color: linear-gradient(to bottom right, #0f172a, #1e293b);");
        
        // Header Section
        VBox headerSection = createHeaderSection(back);
        
        // Statistics Section
        HBox statsSection = createStatsSection();
        
        // Cart Items Section
        ScrollPane cartItemsSection = createCartItemsSection();
        VBox.setVgrow(cartItemsSection, Priority.ALWAYS);
        
        mainContainer.getChildren().addAll(
            headerSection,
            statsSection,
            cartItemsSection
        );
        
        return mainContainer;
    }
    
    /**
     * Creates the header section with title and back button
     */
    private VBox createHeaderSection(Runnable back) {
        VBox headerContainer = new VBox(15);
        
        // Top navigation with back button
        HBox topNav = new HBox();
        topNav.setAlignment(Pos.CENTER_LEFT);
        
        Button backButton = new Button("← Back to Dashboard");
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
        });
        
        backButton.setOnAction(e -> {
            if (back != null) {
                back.run();
            }
        });
        
        topNav.getChildren().add(backButton);
        
        // Title section
        Label titleLabel = new Label("🛒 Cart Management");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 32));
        titleLabel.setTextFill(Color.WHITE);
        
        Label subtitleLabel = new Label("Monitor user cart activities and manage shopping data");
        subtitleLabel.setFont(Font.font("System", FontWeight.NORMAL, 16));
        subtitleLabel.setTextFill(Color.web("#94a3b8"));
        
        headerContainer.getChildren().addAll(topNav, titleLabel, subtitleLabel);
        return headerContainer;
    }
    
    /**
     * Creates the statistics section
     */
    private HBox createStatsSection() {
        HBox statsContainer = new HBox(30);
        statsContainer.setAlignment(Pos.CENTER);
        
        // Active Carts Card
        VBox activeCartsCard = createStatCard("Active Carts", getActiveCartsCount(), "#3b82f6", "🛒");
        
        // Total Items Card
        VBox totalItemsCard = createStatCard("Total Items", getTotalItemsCount(), "#10b981", "📦");
        
        // Revenue Card
        VBox revenueCard = createStatCard("Potential Revenue", getPotentialRevenue(), "#8b5cf6", "💰");
        
        // Abandoned Carts Card
        VBox abandonedCard = createStatCard("Abandoned Carts", getAbandonedCartsCount(), "#f59e0b", "⚠️");
        
        statsContainer.getChildren().addAll(activeCartsCard, totalItemsCard, revenueCard, abandonedCard);
        return statsContainer;
    }
    
    /**
     * Creates a statistics card
     */
    private VBox createStatCard(String title, String value, String color, String icon) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(25));
        card.setAlignment(Pos.CENTER);
        card.setStyle(
            "-fx-background-color: rgba(30, 41, 59, 0.8);" +
            "-fx-background-radius: 16;" +
            "-fx-border-color: rgba(51, 65, 85, 0.6);" +
            "-fx-border-radius: 16;" +
            "-fx-border-width: 1;" +
            "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.3), 20, 0, 0, 8);"
        );
        card.setPrefWidth(200);
        
        // Icon
        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font("System", FontWeight.NORMAL, 24));
        
        // Value
        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("System", FontWeight.BOLD, 28));
        valueLabel.setTextFill(Color.web(color));
        
        // Title
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));
        titleLabel.setTextFill(Color.web("#94a3b8"));
        titleLabel.setAlignment(Pos.CENTER);
        titleLabel.setWrapText(true);
        
        card.getChildren().addAll(iconLabel, valueLabel, titleLabel);
        
        // Hover effect
        card.setOnMouseEntered(e -> {
            card.setStyle(
                "-fx-background-color: rgba(30, 41, 59, 0.9);" +
                "-fx-background-radius: 16;" +
                "-fx-border-color: " + color + ";" +
                "-fx-border-radius: 16;" +
                "-fx-border-width: 2;" +
                "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.4), 25, 0, 0, 10);"
            );
            card.setScaleX(1.05);
            card.setScaleY(1.05);
        });
        
        card.setOnMouseExited(e -> {
            card.setStyle(
                "-fx-background-color: rgba(30, 41, 59, 0.8);" +
                "-fx-background-radius: 16;" +
                "-fx-border-color: rgba(51, 65, 85, 0.6);" +
                "-fx-border-radius: 16;" +
                "-fx-border-width: 1;" +
                "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.3), 20, 0, 0, 8);"
            );
            card.setScaleX(1.0);
            card.setScaleY(1.0);
        });
        
        return card;
    }
    
    /**
     * Creates the cart items section
     */
    private ScrollPane createCartItemsSection() {
        VBox cartContainer = new VBox(0);
        cartContainer.setPadding(new Insets(20, 40, 20, 40));
        cartContainer.setStyle(
            "-fx-background-color: rgba(30, 41, 59, 0.6);" +
            "-fx-background-radius: 16;" +
            "-fx-border-color: rgba(51, 65, 85, 0.4);" +
            "-fx-border-radius: 16;" +
            "-fx-border-width: 1;"
        );
        
        // Section header
        Label cartHeader = new Label("🛍️ User Cart Items");
        cartHeader.setFont(Font.font("System", FontWeight.BOLD, 20));
        cartHeader.setTextFill(Color.WHITE);
        cartHeader.setPadding(new Insets(0, 0, 20, 0));
        
        // Load cart items from Firestore
        VBox cartItemsList = loadCartItemsFromFirestore();
        
        cartContainer.getChildren().addAll(cartHeader, cartItemsList);
        
        ScrollPane scrollPane = new ScrollPane(cartContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");
        
        return scrollPane;
    }
    
    /**
     * Loads cart items from Firestore database
     */
    private VBox loadCartItemsFromFirestore() {
        VBox itemsList = new VBox(15);
        
        try {
            if (Firebaseinit.db != null) {
                // Query all active cart items
                Firebaseinit.db.collection("cart_items")
                    .whereEqualTo("status", "active")
                    .orderBy("timestamp", com.google.cloud.firestore.Query.Direction.DESCENDING)
                    .get()
                    .get()
                    .getDocuments()
                    .forEach(document -> {
                        VBox cartItemCard = createCartItemCard(document);
                        itemsList.getChildren().add(cartItemCard);
                    });
                
                if (itemsList.getChildren().isEmpty()) {
                    Label emptyLabel = new Label("No active cart items found");
                    emptyLabel.setFont(Font.font("System", FontWeight.NORMAL, 16));
                    emptyLabel.setTextFill(Color.web("#6b7280"));
                    emptyLabel.setPadding(new Insets(20));
                    itemsList.getChildren().add(emptyLabel);
                }
            } else {
                Label errorLabel = new Label("Database connection not available");
                errorLabel.setFont(Font.font("System", FontWeight.NORMAL, 16));
                errorLabel.setTextFill(Color.web("#ef4444"));
                errorLabel.setPadding(new Insets(20));
                itemsList.getChildren().add(errorLabel);
            }
        } catch (InterruptedException | ExecutionException e) {
            Label errorLabel = new Label("Error loading cart items: " + e.getMessage());
            errorLabel.setFont(Font.font("System", FontWeight.NORMAL, 16));
            errorLabel.setTextFill(Color.web("#ef4444"));
            errorLabel.setPadding(new Insets(20));
            itemsList.getChildren().add(errorLabel);
            e.printStackTrace();
        }
        
        return itemsList;
    }
    
    /**
     * Creates a cart item card for display
     */
    private VBox createCartItemCard(QueryDocumentSnapshot document) {
        VBox itemCard = new VBox(10);
        itemCard.setPadding(new Insets(20));
        itemCard.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-border-color: rgba(51, 65, 85, 0.3);" +
            "-fx-border-width: 0 0 1 0;"
        );
        
        // User info and item header
        HBox itemHeader = new HBox();
        itemHeader.setAlignment(Pos.CENTER_LEFT);
        
        Label userLabel = new Label("👤 " + (document.getString("userEmail") != null ? document.getString("userEmail") : "No data loaded"));
        userLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        userLabel.setTextFill(Color.web("#3b82f6"));
        
        Region spacer1 = new Region();
        HBox.setHgrow(spacer1, Priority.ALWAYS);
        
        Label timestampLabel = new Label(formatTimestamp(document.getLong("timestamp")));
        timestampLabel.setFont(Font.font("System", FontWeight.NORMAL, 12));
        timestampLabel.setTextFill(Color.web("#6b7280"));
        
        itemHeader.getChildren().addAll(userLabel, spacer1, timestampLabel);
        
        // Product details
        HBox productDetails = new HBox(20);
        productDetails.setAlignment(Pos.CENTER_LEFT);
        
        VBox productInfo = new VBox(5);
        
        Label productNameLabel = new Label("📦 " + (document.getString("productName") != null ? document.getString("productName") : "No data loaded"));
        productNameLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        productNameLabel.setTextFill(Color.WHITE);
        
        Label productDescLabel = new Label(document.getString("productDescription") != null ? document.getString("productDescription") : "No data loaded");
        productDescLabel.setFont(Font.font("System", FontWeight.NORMAL, 12));
        productDescLabel.setTextFill(Color.web("#94a3b8"));
        productDescLabel.setWrapText(true);
        productDescLabel.setMaxWidth(400);
        
        productInfo.getChildren().addAll(productNameLabel, productDescLabel);
        
        Region spacer2 = new Region();
        HBox.setHgrow(spacer2, Priority.ALWAYS);
        
        // Price and quantity info
        VBox priceInfo = new VBox(5);
        priceInfo.setAlignment(Pos.CENTER_RIGHT);
        
        Label priceLabel = new Label("₹ " + (document.getString("productPrice") != null ? document.getString("productPrice") : "No data loaded"));
        priceLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        priceLabel.setTextFill(Color.web("#10b981"));
        
        Label quantityLabel = new Label("Qty: " + (document.getLong("quantity") != null ? document.getLong("quantity").toString() : "No data loaded"));
        quantityLabel.setFont(Font.font("System", FontWeight.NORMAL, 12));
        quantityLabel.setTextFill(Color.web("#94a3b8"));
        
        priceInfo.getChildren().addAll(priceLabel, quantityLabel);
        
        productDetails.getChildren().addAll(productInfo, spacer2, priceInfo);
        
        itemCard.getChildren().addAll(itemHeader, productDetails);
        
        // Hover effect
        itemCard.setOnMouseEntered(e -> {
            itemCard.setStyle(
                "-fx-background-color: rgba(51, 65, 85, 0.2);" +
                "-fx-border-color: rgba(51, 65, 85, 0.3);" +
                "-fx-border-width: 0 0 1 0;" +
                "-fx-cursor: hand;"
            );
        });
        
        itemCard.setOnMouseExited(e -> {
            itemCard.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-border-color: rgba(51, 65, 85, 0.3);" +
                "-fx-border-width: 0 0 1 0;"
            );
        });
        
        return itemCard;
    }
    
    // Helper methods for statistics
    private String getActiveCartsCount() {
        try {
            if (Firebaseinit.db != null) {
                int count = Firebaseinit.db.collection("cart_items")
                    .whereEqualTo("status", "active")
                    .get()
                    .get()
                    .getDocuments()
                    .size();
                return String.valueOf(count);
            }
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        }
        return "0";
    }
    
    private String getTotalItemsCount() {
        try {
            if (Firebaseinit.db != null) {
                long totalItems = Firebaseinit.db.collection("cart_items")
                    .whereEqualTo("status", "active")
                    .get()
                    .get()
                    .getDocuments()
                    .stream()
                    .mapToLong(doc -> doc.getLong("quantity"))
                    .sum();
                return String.valueOf(totalItems);
            }
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        }
        return "0";
    }
    
    private String getPotentialRevenue() {
        try {
            if (Firebaseinit.db != null) {
                double totalRevenue = Firebaseinit.db.collection("cart_items")
                    .whereEqualTo("status", "active")
                    .get()
                    .get()
                    .getDocuments()
                    .stream()
                    .mapToDouble(doc -> {
                        String priceStr = doc.getString("productPrice");
                        Long quantity = doc.getLong("quantity");
                        try {
                            if (priceStr != null) {
                                double price = Double.parseDouble(priceStr.replaceAll("[₹\\s,]", ""));
                                return price * (quantity != null ? quantity : 1);
                            }
                            return 0.0;
                        } catch (NumberFormatException e) {
                            return 0.0;
                        }
                    })
                    .sum();
                return String.format("₹ %.2f", totalRevenue);
            }
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        }
        return "₹ 0.00";
    }
    
    private String getAbandonedCartsCount() {
        // For now, return a placeholder
        // You could implement logic to count carts not accessed for X days
        return "5";
    }
    
    private String formatTimestamp(Long timestamp) {
        if (timestamp == null) return "Unknown";
        
        long now = System.currentTimeMillis();
        long diff = now - timestamp;
        
        if (diff < 60000) { // Less than 1 minute
            return "Just now";
        } else if (diff < 3600000) { // Less than 1 hour
            return (diff / 60000) + " min ago";
        } else if (diff < 86400000) { // Less than 1 day
            return (diff / 3600000) + " hours ago";
        } else {
            return (diff / 86400000) + " days ago";
        }
    }
}