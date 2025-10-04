package com.aerosense.view;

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
import javafx.scene.shape.Polygon;
import javafx.scene.Node;
import javafx.application.Platform;
import com.aerosense.dao.OrderManagementData;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.text.SimpleDateFormat;
import java.util.Date;

public class OrdersPage {
    
    private HBox statsContainer;
    private VBox ordersContainer;
    private List<Map<String, Object>> allOrders;
    private String currentFilter = "All"; // Track current filter
    private List<Button> filterButtons = new ArrayList<>(); // Track filter buttons
    
    /**
     * Creates the order management page with order statistics and order list
     * @return VBox containing the complete order management interface
     */
    public VBox createOrderManagementPage(Runnable back, Runnable profile) {
        VBox mainContainer = new VBox(20);
        mainContainer.setPadding(new Insets(40));
        mainContainer.setStyle("-fx-background-color: linear-gradient(to bottom right, #0f172a, #1e293b);");
        
        // Top Navigation Section (back button and profile button)
        HBox topNavSection = createTopNavigationSection(back, profile);
        
        // Header Section
        VBox headerSection = createHeaderSection();
        
        // Statistics Cards Section
        HBox statsSection = createStatsSection();
        
        // Filter Tabs Section
        HBox filterSection = createFilterSection();
        
        // Orders List Section
        ScrollPane ordersScrollPane = createOrdersListSection();
        VBox.setVgrow(ordersScrollPane, Priority.ALWAYS);
        
        mainContainer.getChildren().addAll(
            topNavSection,
            headerSection,
            statsSection,
            filterSection,
            ordersScrollPane
        );
        
        // Load real data from Firebase
        loadOrdersFromFirebase();
        
        return mainContainer;
    }
    
    /**
     * Loads orders from Firebase and updates the UI
     */
    private void loadOrdersFromFirebase() {
        try {
            System.out.println("=== LOADING ORDERS FROM FIREBASE ===");
            
            // First, update any existing orders with "placed" status to "processing"
            System.out.println("Checking for orders with 'placed' status...");
            OrderManagementData.updatePlacedOrdersToProcessing();
            
            System.out.println("Calling OrderManagementData.getAllOrders()...");
            
            // Get all orders from Firebase
            allOrders = OrderManagementData.getAllOrders();
            System.out.println("OrderManagementData.getAllOrders() completed");
            System.out.println("Retrieved " + (allOrders != null ? allOrders.size() : "null") + " orders from Firebase");
            
            if (allOrders == null) {
                System.err.println("ERROR: getAllOrders() returned null");
                allOrders = new ArrayList<>();
            }
            
            System.out.println("Orders list size: " + allOrders.size());
            if (!allOrders.isEmpty()) {
                System.out.println("First order sample: " + allOrders.get(0));
            }
            
            // Update UI on JavaFX thread
            System.out.println("Scheduling UI updates on JavaFX thread...");
            Platform.runLater(() -> {
                System.out.println("Updating statistics cards...");
                updateStatisticsCards();
                System.out.println("Updating orders list...");
                updateOrdersList();
                System.out.println("UI updates completed");
            });
            
            System.out.println("=== FIREBASE ORDERS LOADED SUCCESSFULLY ===");
            
        } catch (Exception e) {
            System.err.println("ERROR loading orders from Firebase: " + e.getMessage());
            e.printStackTrace();
            System.out.println("=== FIREBASE ORDERS LOADING FAILED ===");
        }
    }
    
    /**
     * Updates the statistics cards with real data
     */
    private void updateStatisticsCards() {
        if (statsContainer == null) return;
        
        try {
            // Calculate statistics from real data
            int totalOrders = allOrders.size();
            int processingOrders = 0;
            int deliveredOrders = 0;
            int cancelledOrders = 0;
            
            for (Map<String, Object> order : allOrders) {
                String status = (String) order.get("orderStatus");
                if (status != null) {
                    switch (status.toLowerCase()) {
                        case "processing":
                            processingOrders++;
                            break;
                        case "delivered":
                            deliveredOrders++;
                            break;
                        case "cancelled":
                            cancelledOrders++;
                            break;
                    }
                }
            }
            
            // Update the stats cards
            statsContainer.getChildren().clear();
            
            VBox totalOrdersCard = createStatsCard(
                String.valueOf(totalOrders), "Total Orders", 
                createShoppingCartIcon(), "#3b82f6"
            );
            
            VBox processingCard = createStatsCard(
                String.valueOf(processingOrders), "Processing", 
                createClockIcon(), "#f59e0b"
            );
            
            VBox deliveredCard = createStatsCard(
                String.valueOf(deliveredOrders), "Delivered", 
                createCheckCircleIcon(), "#10b981"
            );
            
            VBox cancelledCard = createStatsCard(
                String.valueOf(cancelledOrders), "Cancelled", 
                createCrossCircleIcon(), "#ef4444"
            );
            
            statsContainer.getChildren().addAll(
                totalOrdersCard, processingCard, deliveredCard, cancelledCard
            );
            
            System.out.println("Statistics updated - Total: " + totalOrders + 
                             ", Processing: " + processingOrders + 
                             ", Delivered: " + deliveredOrders + 
                             ", Cancelled: " + cancelledOrders);
            
        } catch (Exception e) {
            System.err.println("Error updating statistics: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Updates the orders list with real data
     */
    private void updateOrdersList() {
        if (ordersContainer == null) return;
        
        try {
            ordersContainer.getChildren().clear();
            
            // Orders header
            Label ordersHeader = new Label("Orders (" + allOrders.size() + ")");
            ordersHeader.setFont(Font.font("System", FontWeight.BOLD, 18));
            ordersHeader.setTextFill(Color.WHITE);
            ordersHeader.setPadding(new Insets(0, 0, 20, 0));
            
            ordersContainer.getChildren().add(ordersHeader);
            
            // Create order cards from real data
            for (Map<String, Object> order : allOrders) {
                VBox orderCard = createOrderCardFromData(order);
                ordersContainer.getChildren().add(orderCard);
            }
            
            System.out.println("Orders list updated with " + allOrders.size() + " orders");
            
        } catch (Exception e) {
            System.err.println("Error updating orders list: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Creates an order card with order details
     */
    private VBox createOrderCard(String orderId, String customer, String product, 
                                int quantity, String location, String price, 
                                String date, String status, String statusColor,
                                String userPhone, String fullAddress, String pinCode, String transactionId) {
        VBox orderCard = new VBox(15);
        orderCard.setPadding(new Insets(20));
        orderCard.setStyle(
            "-fx-background-color: rgba(30, 41, 59, 0.8);" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: rgba(51, 65, 85, 0.4);" +
            "-fx-border-radius: 12;" +
            "-fx-border-width: 1;"
        );
        
        // Header with Order ID and Status
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        
        // Order ID
        Label orderIdLabel = new Label(orderId);
        orderIdLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        orderIdLabel.setTextFill(Color.WHITE);
        
        // Spacer
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        // Status badge
        Label statusLabel = new Label(status);
        statusLabel.setFont(Font.font("System", FontWeight.BOLD, 10));
        statusLabel.setTextFill(Color.WHITE);
        statusLabel.setStyle(
            "-fx-background-color: " + statusColor + ";" +
            "-fx-background-radius: 12;" +
            "-fx-padding: 4 8 4 8;"
        );
        
        header.getChildren().addAll(orderIdLabel, spacer, statusLabel);
        
        // Action buttons below status
        HBox actionButtons = createActionButtons(orderCard, orderId);
        
        // Order details
        HBox orderDetails = createOrderDetails(customer, product, quantity, location, price, date, userPhone, fullAddress, pinCode, transactionId);
        
        orderCard.getChildren().addAll(header, actionButtons, orderDetails);
        
        return orderCard;
    }
    
    /**
     * Creates an order card from real Firebase data
     */
    private VBox createOrderCardFromData(Map<String, Object> order) {
        try {
            String orderId = (String) order.get("orderId");
            String userName = (String) order.get("userName");
            String userEmail = (String) order.get("userEmail");
            String userPhone = (String) order.get("userPhone");
            String status = (String) order.get("orderStatus");
            Double totalAmount = (Double) order.get("totalAmount");
            Long createdAt = (Long) order.get("createdAt");
            
            // Default to "processing" if status is null or empty
            if (status == null || status.trim().isEmpty()) {
                status = "processing";
            }
            
            // Get shipping address
            Map<String, Object> shippingAddress = (Map<String, Object>) order.get("shippingAddress");
            String location = "Unknown";
            String fullAddress = "Address not available";
            String pinCode = "N/A";
            
            if (shippingAddress != null) {
                String city = (String) shippingAddress.get("city");
                String state = (String) shippingAddress.get("state");
                String addressLine1 = (String) shippingAddress.get("addressLine1");
                String addressLine2 = (String) shippingAddress.get("addressLine2");
                String zipCode = (String) shippingAddress.get("zipCode");
                
                if (city != null && state != null) {
                    location = city + ", " + state;
                }
                
                // Build full address
                StringBuilder addressBuilder = new StringBuilder();
                if (addressLine1 != null && !addressLine1.trim().isEmpty()) {
                    addressBuilder.append(addressLine1);
                }
                if (addressLine2 != null && !addressLine2.trim().isEmpty()) {
                    if (addressBuilder.length() > 0) addressBuilder.append(", ");
                    addressBuilder.append(addressLine2);
                }
                if (city != null && !city.trim().isEmpty()) {
                    if (addressBuilder.length() > 0) addressBuilder.append(", ");
                    addressBuilder.append(city);
                }
                if (state != null && !state.trim().isEmpty()) {
                    if (addressBuilder.length() > 0) addressBuilder.append(", ");
                    addressBuilder.append(state);
                }
                
                fullAddress = addressBuilder.toString();
                pinCode = (zipCode != null && !zipCode.trim().isEmpty()) ? zipCode : "N/A";
            }
            
            // Get payment information
            Map<String, Object> payment = (Map<String, Object>) order.get("payment");
            String transactionId = "N/A";
            if (payment != null) {
                String txId = (String) payment.get("transactionId");
                if (txId != null && !txId.trim().isEmpty()) {
                    transactionId = txId;
                }
            }
            
            // Get order items
            List<Map<String, Object>> items = (List<Map<String, Object>>) order.get("items");
            String productName = "Multiple Products";
            int totalQuantity = 0;
            
            if (items != null && !items.isEmpty()) {
                if (items.size() == 1) {
                    Map<String, Object> item = items.get(0);
                    productName = (String) item.get("productName");
                    
                    // Handle quantity properly - Firebase stores numbers as Long
                    Object quantityObj = item.get("quantity");
                    if (quantityObj instanceof Long) {
                        totalQuantity = ((Long) quantityObj).intValue();
                    } else if (quantityObj instanceof Integer) {
                        totalQuantity = (Integer) quantityObj;
                    } else {
                        totalQuantity = 1; // default value
                    }
                } else {
                    totalQuantity = items.size();
                    productName = items.size() + " Products";
                }
            }
            
            // Format date
            String dateStr = "Unknown";
            if (createdAt != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                dateStr = sdf.format(new Date(createdAt));
            }
            
            // Format price
            String priceStr = "₹0.00";
            if (totalAmount != null) {
                priceStr = String.format("₹%.2f", totalAmount);
            }
            
            // Determine status color
            String statusColor = "#6b7280"; // default gray
            if (status != null) {
                switch (status.toLowerCase()) {
                    case "processing":
                        statusColor = "#f59e0b";
                        break;
                    case "delivered":
                        statusColor = "#10b981";
                        break;
                    case "cancelled":
                        statusColor = "#ef4444";
                        break;
                }
            }
            
            return createOrderCard(orderId, userName, productName, totalQuantity, location, priceStr, dateStr, status, statusColor, userPhone, fullAddress, pinCode, transactionId);
            
        } catch (Exception e) {
            System.err.println("Error creating order card from data: " + e.getMessage());
            e.printStackTrace();
            return createOrderCard("ERROR", "Error", "Error loading order", 0, "Unknown", "₹0.00", "Unknown", "processing", "#f59e0b", "N/A", "Address not available", "N/A", "N/A");
        }
    }
    
    /**
     * Creates the top navigation section with back and profile buttons
     */
    private HBox createTopNavigationSection(Runnable back, Runnable profile) {
        HBox topNavSection = new HBox();
        topNavSection.setAlignment(Pos.CENTER);
        topNavSection.setPadding(new Insets(0, 0, 10, 0));
        
        // Back button (left side)
        Button backButton = new Button("← Back");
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
        
        // Center spacer
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        // Profile button (right side)
        Button profileButton = new Button();
        profileButton.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-border-color: #334155;" +
            "-fx-border-radius: 50;" +
            "-fx-border-width: 2;" +
            "-fx-padding: 12;" +
            "-fx-cursor: hand;" +
            "-fx-min-width: 48;" +
            "-fx-min-height: 48;" +
            "-fx-max-width: 48;" +
            "-fx-max-height: 48;"
        );
        
        // Create profile icon
        Polygon profileIcon = createProfileIcon();
        profileIcon.setFill(Color.web("#94a3b8"));
        profileButton.setGraphic(profileIcon);
        
        profileButton.setOnMouseEntered(e -> {
            profileButton.setStyle(
                "-fx-background-color: rgba(51, 65, 85, 0.3);" +
                "-fx-border-color: #475569;" +
                "-fx-border-radius: 50;" +
                "-fx-border-width: 2;" +
                "-fx-padding: 12;" +
                "-fx-cursor: hand;" +
                "-fx-min-width: 48;" +
                "-fx-min-height: 48;" +
                "-fx-max-width: 48;" +
                "-fx-max-height: 48;"
            );
            profileIcon.setFill(Color.WHITE);
            profileButton.setScaleX(1.1);
            profileButton.setScaleY(1.1);
        });
        
        profileButton.setOnMouseExited(e -> {
            profileButton.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-border-color: #334155;" +
                "-fx-border-radius: 50;" +
                "-fx-border-width: 2;" +
                "-fx-padding: 12;" +
                "-fx-cursor: hand;" +
                "-fx-min-width: 48;" +
                "-fx-min-height: 48;" +
                "-fx-max-width: 48;" +
                "-fx-max-height: 48;"
            );
            profileIcon.setFill(Color.web("#94a3b8"));
            profileButton.setScaleX(1.0);
            profileButton.setScaleY(1.0);
        });
        
        profileButton.setOnAction(e -> {
            if (profile != null) {
                profile.run();
            }
        });
        
        topNavSection.getChildren().addAll(backButton, spacer, profileButton);
        return topNavSection;
    }
    
    /**
     * Creates the header section with title and subtitle
     */
    private VBox createHeaderSection() {
        VBox header = new VBox(5);
        header.setAlignment(Pos.CENTER);
        
        Label titleLabel = new Label("Order Management");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 36));
        titleLabel.setTextFill(Color.WHITE);
        
        Label subtitleLabel = new Label("Track and manage all AeroSense product orders");
        subtitleLabel.setFont(Font.font("System", FontWeight.NORMAL, 16));
        subtitleLabel.setTextFill(Color.web("#94a3b8"));
        
        header.getChildren().addAll(titleLabel, subtitleLabel);
        return header;
    }
    
    /**
     * Creates the statistics section with real-time data
     */
    private HBox createStatsSection() {
        HBox statsContainer = new HBox(20);
        statsContainer.setAlignment(Pos.CENTER);
        statsContainer.setPadding(new Insets(20, 0, 20, 0));
        
        // Store reference for dynamic updates
        this.statsContainer = statsContainer;
        
        // Initial placeholder cards (will be updated with real data)
        VBox totalOrdersCard = createStatsCard(
            "0", "Total Orders", 
            createShoppingCartIcon(), "#3b82f6"
        );
        
        VBox processingCard = createStatsCard(
            "0", "Processing", 
            createClockIcon(), "#f59e0b"
        );
        
        VBox deliveredCard = createStatsCard(
            "0", "Delivered", 
            createCheckCircleIcon(), "#10b981"
        );
        
        VBox cancelledCard = createStatsCard(
            "0", "Cancelled", 
            createCrossCircleIcon(), "#ef4444"
        );
        
        statsContainer.getChildren().addAll(
            totalOrdersCard, processingCard, deliveredCard, cancelledCard
        );
        
        return statsContainer;
    }
    
    /**
     * Creates individual statistics cards
     */
    private VBox createStatsCard(String value, String label, Polygon icon, String iconColor) {
        VBox card = new VBox(15);
        card.setAlignment(Pos.TOP_LEFT);
        card.setPadding(new Insets(25));
        card.setPrefSize(280, 120);
        card.setStyle(
            "-fx-background-color: rgba(30, 41, 59, 0.8);" +
            "-fx-background-radius: 16;" +
            "-fx-border-color: rgba(51, 65, 85, 0.6);" +
            "-fx-border-radius: 16;" +
            "-fx-border-width: 1;" +
            "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.3), 20, 0, 0, 8);"
        );
        
        // Header with icon
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        icon.setFill(Color.web(iconColor));
        icon.setScaleX(1.5);
        icon.setScaleY(1.5);
        
        header.getChildren().addAll(spacer, icon);
        
        // Value label
        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("System", FontWeight.BOLD, 32));
        valueLabel.setTextFill(Color.WHITE);
        
        // Description label
        Label descLabel = new Label(label);
        descLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));
        descLabel.setTextFill(Color.web("#94a3b8"));
        
        card.getChildren().addAll(header, valueLabel, descLabel);
        
        // Add hover effect
        card.setOnMouseEntered(e -> {
            card.setStyle(
                "-fx-background-color: rgba(30, 41, 59, 1.0);" +
                "-fx-background-radius: 16;" +
                "-fx-border-color: rgba(51, 65, 85, 0.8);" +
                "-fx-border-radius: 16;" +
                "-fx-border-width: 1;" +
                "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.5), 25, 0, 0, 12);" +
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
                "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.3), 20, 0, 0, 8);"
            );
            card.setScaleX(1.0);
            card.setScaleY(1.0);
        });
        
        return card;
    }
    
    /**
     * Creates the filter section with status filter buttons
     */
    private HBox createFilterSection() {
        HBox filterContainer = new HBox(0);
        filterContainer.setAlignment(Pos.CENTER_LEFT);
        filterContainer.setPadding(new Insets(20, 40, 10, 40));
        filterContainer.setStyle(
            "-fx-background-color: rgba(30, 41, 59, 0.6);" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: rgba(51, 65, 85, 0.4);" +
            "-fx-border-radius: 12;" +
            "-fx-border-width: 1;"
        );
        
        // Clear previous filter buttons
        filterButtons.clear();
        
        // Filter buttons
        Button allButton = createFilterButton("All", true);
        Button processingButton = createFilterButton("Processing", false);
        Button deliveredButton = createFilterButton("Delivered", false);
        Button cancelledButton = createFilterButton("Cancelled", false);
        
        // Add buttons to tracking list
        filterButtons.add(allButton);
        filterButtons.add(processingButton);
        filterButtons.add(deliveredButton);
        filterButtons.add(cancelledButton);
        
        filterContainer.getChildren().addAll(
            allButton, processingButton, deliveredButton, cancelledButton
        );
        
        return filterContainer;
    }
    
    /**
     * Creates filter buttons for order status
     */
    private Button createFilterButton(String text, boolean isActive) {
        Button button = new Button(text);
        button.setFont(Font.font("System", FontWeight.NORMAL, 14));
        button.setPrefHeight(40);
        button.setPrefWidth(120);
        
        if (isActive) {
            button.setStyle(
                "-fx-background-color: #1f2937;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 8;" +
                "-fx-border-color: transparent;" +
                "-fx-cursor: hand;"
            );
        } else {
            button.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: #94a3b8;" +
                "-fx-background-radius: 8;" +
                "-fx-border-color: transparent;" +
                "-fx-cursor: hand;"
            );
        }
        
        button.setOnMouseEntered(e -> {
            if (!text.equals(currentFilter)) {
                button.setStyle(
                    "-fx-background-color: rgba(31, 41, 55, 0.5);" +
                    "-fx-text-fill: white;" +
                    "-fx-background-radius: 8;" +
                    "-fx-border-color: transparent;" +
                    "-fx-cursor: hand;"
                );
            }
        });
        
        button.setOnMouseExited(e -> {
            if (!text.equals(currentFilter)) {
                button.setStyle(
                    "-fx-background-color: transparent;" +
                    "-fx-text-fill: #94a3b8;" +
                    "-fx-background-radius: 8;" +
                    "-fx-border-color: transparent;" +
                    "-fx-cursor: hand;"
                );
            }
        });
        
        button.setOnAction(e -> {
            System.out.println("Filter by: " + text);
            currentFilter = text;
            updateFilterButtonStyles();
            filterOrdersByStatus(text);
        });
        
        return button;
    }
    
    /**
     * Updates the styles of filter buttons to reflect the current filter
     */
    private void updateFilterButtonStyles() {
        for (Button button : filterButtons) {
            if (button.getText().equals(currentFilter)) {
                button.setStyle(
                    "-fx-background-color: #1f2937;" +
                    "-fx-text-fill: white;" +
                    "-fx-background-radius: 8;" +
                    "-fx-border-color: transparent;" +
                    "-fx-cursor: hand;"
                );
            } else {
                button.setStyle(
                    "-fx-background-color: transparent;" +
                    "-fx-text-fill: #94a3b8;" +
                    "-fx-background-radius: 8;" +
                    "-fx-border-color: transparent;" +
                    "-fx-cursor: hand;"
                );
            }
        }
    }
    
    /**
     * Filters the orders list based on the current filter
     */
    private void filterOrdersByStatus(String status) {
        System.out.println("Filtering orders by status: " + status);
        
        List<Map<String, Object>> filteredOrders = new ArrayList<>();
        
        if (status.equals("All")) {
            // Show all orders
            filteredOrders.addAll(allOrders);
        } else {
            // Filter by specific status
            for (Map<String, Object> order : allOrders) {
                String orderStatus = (String) order.get("orderStatus");
                if (orderStatus != null && orderStatus.equalsIgnoreCase(status)) {
                    filteredOrders.add(order);
                }
            }
        }
        
        // Update UI on JavaFX thread
        Platform.runLater(() -> {
            ordersContainer.getChildren().clear();
            
            // Orders header
            Label ordersHeader = new Label("Orders (" + filteredOrders.size() + ")");
            ordersHeader.setFont(Font.font("System", FontWeight.BOLD, 18));
            ordersHeader.setTextFill(Color.WHITE);
            ordersHeader.setPadding(new Insets(0, 0, 20, 0));
            
            ordersContainer.getChildren().add(ordersHeader);
            
            // Create order cards from filtered data
            for (Map<String, Object> order : filteredOrders) {
                VBox orderCard = createOrderCardFromData(order);
                ordersContainer.getChildren().add(orderCard);
            }
            
            System.out.println("Orders list updated with " + filteredOrders.size() + " orders after filtering");
        });
    }
    
    /**
     * Creates the orders list section in a scrollable container
     */
    private ScrollPane createOrdersListSection() {
        VBox ordersContainer = new VBox(0);
        ordersContainer.setPadding(new Insets(20, 40, 20, 40));
        ordersContainer.setStyle(
            "-fx-background-color: rgba(30, 41, 59, 0.6);" +
            "-fx-background-radius: 16;" +
            "-fx-border-color: rgba(51, 65, 85, 0.4);" +
            "-fx-border-radius: 16;" +
            "-fx-border-width: 1;"
        );
        
        // Store reference for dynamic updates
        this.ordersContainer = ordersContainer;
        
        // Initial placeholder header
        Label ordersHeader = new Label("Orders (0)");
        ordersHeader.setFont(Font.font("System", FontWeight.BOLD, 18));
        ordersHeader.setTextFill(Color.WHITE);
        ordersHeader.setPadding(new Insets(0, 0, 20, 0));
        
        ordersContainer.getChildren().add(ordersHeader);
        
        ScrollPane scrollPane = new ScrollPane(ordersContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setStyle(
            "-fx-background: transparent;" +
            "-fx-background-color: transparent;"
        );
        scrollPane.setPadding(new Insets(0));
        
        return scrollPane;
    }
    
    /**
     * Creates action buttons for each order
     */
    private HBox createActionButtons(VBox orderCard, String orderId) {
        HBox buttons = new HBox(10);
        buttons.setAlignment(Pos.CENTER_RIGHT);
        
        // Cancel button
        Button cancelButton = new Button("Cancel");
        cancelButton.setStyle(
            "-fx-background-color: #ef4444;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 6;" +
            "-fx-padding: 8 16;" +
            "-fx-cursor: hand;"
        );
        
        cancelButton.setOnMouseEntered(e -> {
            cancelButton.setStyle(
                "-fx-background-color: #dc2626;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 6;" +
                "-fx-padding: 8 16;" +
                "-fx-cursor: hand;"
            );
        });
        
        cancelButton.setOnMouseExited(e -> {
            cancelButton.setStyle(
                "-fx-background-color: #ef4444;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 6;" +
                "-fx-padding: 8 16;" +
                "-fx-cursor: hand;"
            );
        });
        
        cancelButton.setOnAction(e -> {
            updateOrderStatus(orderId, "cancelled", orderCard);
        });
        
        // Delivered button
        Button deliveredButton = new Button("Delivered");
        deliveredButton.setStyle(
            "-fx-background-color: #10b981;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 6;" +
            "-fx-padding: 8 16;" +
            "-fx-cursor: hand;"
        );
        
        deliveredButton.setOnMouseEntered(e -> {
            deliveredButton.setStyle(
                "-fx-background-color: #059669;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 6;" +
                "-fx-padding: 8 16;" +
                "-fx-cursor: hand;"
            );
        });
        
        deliveredButton.setOnMouseExited(e -> {
            deliveredButton.setStyle(
                "-fx-background-color: #10b981;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 6;" +
                "-fx-padding: 8 16;" +
                "-fx-cursor: hand;"
            );
        });
        
        deliveredButton.setOnAction(e -> {
            updateOrderStatus(orderId, "delivered", orderCard);
        });
        
        buttons.getChildren().addAll(cancelButton, deliveredButton);
        return buttons;
    }
    
    /**
     * Deletes an order card from the UI with animation
     */
    private void deleteOrderCard(VBox orderCard, String orderId) {
        System.out.println("Deleting order: " + orderId);
        
        // Get the parent container (should be the VBox containing all orders)
        VBox parentContainer = (VBox) orderCard.getParent();
        
        if (parentContainer != null) {
            // Add fade out animation before removing
            javafx.animation.FadeTransition fadeOut = new javafx.animation.FadeTransition(
                javafx.util.Duration.millis(300), orderCard
            );
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0.0);
            
            // Scale down animation
            javafx.animation.ScaleTransition scaleDown = new javafx.animation.ScaleTransition(
                javafx.util.Duration.millis(300), orderCard
            );
            scaleDown.setFromX(1.0);
            scaleDown.setToX(0.8);
            scaleDown.setFromY(1.0);
            scaleDown.setToY(0.8);
            
            // Play animations simultaneously
            javafx.animation.ParallelTransition parallelTransition = 
                new javafx.animation.ParallelTransition(fadeOut, scaleDown);
            
            parallelTransition.setOnFinished(event -> {
                // Remove the order card from its parent after animation completes
                parentContainer.getChildren().remove(orderCard);
                
                // Update the orders count in the header
                updateOrdersCount(parentContainer);
            });
            
            parallelTransition.play();
        }
    }
    
    /**
     * Updates the orders count in the header after deletion
     */
    private void updateOrdersCount(VBox ordersContainer) {
        // Find the orders header label and update the count
        // The first child should be the header label
        if (!ordersContainer.getChildren().isEmpty() && 
            ordersContainer.getChildren().get(0) instanceof Label) {
            
            Label headerLabel = (Label) ordersContainer.getChildren().get(0);
            int currentCount = ordersContainer.getChildren().size() - 1; // Subtract 1 for the header
            headerLabel.setText("Orders (" + currentCount + ")");
        }
    }
    
    /**
     * Updates the status of an order in Firebase
     */
    private void updateOrderStatus(String orderId, String newStatus, VBox orderCard) {
        System.out.println("Updating status for order: " + orderId + " to " + newStatus);
        
        // Get the order data from the card
        Map<String, Object> orderData = null;
        for (Map<String, Object> order : allOrders) {
            if (order.get("orderId").equals(orderId)) {
                orderData = order;
                break;
            }
        }
        
        if (orderData == null) {
            System.err.println("Order with ID " + orderId + " not found.");
            return;
        }
        
        // Update the status in the list
        orderData.put("orderStatus", newStatus);
        
        // Update the UI on JavaFX thread
        Platform.runLater(() -> {
            // Update the statistics cards
            updateStatisticsCards();
            
            // Refresh the filtered view
            filterOrdersByStatus(currentFilter);
            
            System.out.println("Order status updated successfully.");
        });
        
        // Save to Firebase
        try {
            OrderManagementData.updateOrderStatus(orderId, newStatus);
            System.out.println("Order status updated in Firebase.");
        } catch (Exception e) {
            System.err.println("Error updating order status in Firebase: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Gets the color for a given order status
     */
    private String getStatusColor(String status) {
        switch (status.toLowerCase()) {
            case "processing":
                return "#f59e0b"; // Orange
            case "delivered":
                return "#10b981"; // Green
            case "cancelled":
                return "#ef4444"; // Red
            default:
                return "#6b7280"; // Gray
        }
    }
    
    /**
     * Creates order details section
     */
    private HBox createOrderDetails(String customer, String product, int quantity, 
                                   String location, String price, String date,
                                   String userPhone, String fullAddress, String pinCode, String transactionId) {
        VBox details = new VBox(10);
        details.setAlignment(Pos.CENTER_LEFT);
        
        // Customer and Contact Info
        VBox customerInfo = new VBox(3);
        Label customerLabel = new Label("Customer: " + customer);
        customerLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        customerLabel.setTextFill(Color.WHITE);
        
        Label phoneLabel = new Label("Phone: " + userPhone);
        phoneLabel.setFont(Font.font("System", FontWeight.NORMAL, 11));
        phoneLabel.setTextFill(Color.web("#94a3b8"));
        
        customerInfo.getChildren().addAll(customerLabel, phoneLabel);
        
        // Product Info
        VBox productInfo = new VBox(3);
        Label productLabel = new Label("Product: " + product);
        productLabel.setFont(Font.font("System", FontWeight.NORMAL, 12));
        productLabel.setTextFill(Color.web("#94a3b8"));
        
        Label quantityLabel = new Label("Quantity: " + quantity);
        quantityLabel.setFont(Font.font("System", FontWeight.NORMAL, 11));
        quantityLabel.setTextFill(Color.web("#94a3b8"));
        
        productInfo.getChildren().addAll(productLabel, quantityLabel);
        
        // Address Info
        VBox addressInfo = new VBox(3);
        Label addressLabel = new Label("Address: " + fullAddress);
        addressLabel.setFont(Font.font("System", FontWeight.NORMAL, 11));
        addressLabel.setTextFill(Color.web("#94a3b8"));
        addressLabel.setWrapText(true);
        addressLabel.setMaxWidth(300);
        
        Label pinCodeLabel = new Label("Pin Code: " + pinCode);
        pinCodeLabel.setFont(Font.font("System", FontWeight.NORMAL, 11));
        pinCodeLabel.setTextFill(Color.web("#94a3b8"));
        
        addressInfo.getChildren().addAll(addressLabel, pinCodeLabel);
        
        // Payment Info
        VBox paymentInfo = new VBox(3);
        Label transactionLabel = new Label("Transaction ID: " + transactionId);
        transactionLabel.setFont(Font.font("System", FontWeight.NORMAL, 11));
        transactionLabel.setTextFill(Color.web("#94a3b8"));
        
        Label locationLabel = new Label("Location: " + location);
        locationLabel.setFont(Font.font("System", FontWeight.NORMAL, 11));
        locationLabel.setTextFill(Color.web("#94a3b8"));
        
        paymentInfo.getChildren().addAll(transactionLabel, locationLabel);
        
        // Spacer
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        // Right side - Price and Date
        VBox rightInfo = new VBox(5);
        rightInfo.setAlignment(Pos.TOP_RIGHT);
        
        Label priceLabel = new Label(price);
        priceLabel.setFont(Font.font("System", FontWeight.BOLD, 18));
        priceLabel.setTextFill(Color.WHITE);
        
        Label dateLabel = new Label(date);
        dateLabel.setFont(Font.font("System", FontWeight.NORMAL, 12));
        dateLabel.setTextFill(Color.web("#64748b"));
        
        rightInfo.getChildren().addAll(priceLabel, dateLabel);
        
        // Create horizontal layout
        HBox horizontalLayout = new HBox(20);
        horizontalLayout.setAlignment(Pos.CENTER_LEFT);
        horizontalLayout.getChildren().addAll(customerInfo, productInfo, addressInfo, paymentInfo, spacer, rightInfo);
        
        return horizontalLayout;
    }
    
    // Icon creation methods
    private Polygon createShoppingCartIcon() {
        Polygon icon = new Polygon();
        icon.getPoints().addAll(new Double[]{
            2.0, 2.0, 4.0, 2.0, 4.5, 8.0, 12.5, 8.0, 13.0, 2.0, 15.0, 2.0, 
            14.0, 10.0, 3.0, 10.0, 2.0, 2.0
        });
        return icon;
    }
    
    private Polygon createClockIcon() {
        Polygon icon = new Polygon();
        icon.getPoints().addAll(new Double[]{
            8.0, 1.0, 15.0, 8.0, 8.0, 15.0, 1.0, 8.0
        });
        return icon;
    }
    
    private Polygon createCheckCircleIcon() {
        Polygon icon = new Polygon();
        icon.getPoints().addAll(new Double[]{
            3.0, 8.0, 7.0, 12.0, 13.0, 6.0, 15.0, 8.0, 7.0, 16.0, 1.0, 10.0
        });
        return icon;
    }
    
    private Polygon createCrossCircleIcon() {
        Polygon icon = new Polygon();
        icon.getPoints().addAll(new Double[]{
            4.0, 4.0, 8.0, 8.0, 12.0, 4.0, 14.0, 6.0, 10.0, 10.0, 14.0, 14.0, 
            12.0, 16.0, 8.0, 12.0, 4.0, 16.0, 2.0, 14.0, 6.0, 10.0, 2.0, 6.0
        });
        return icon;
    }
    
    private Polygon createEditIcon() {
        Polygon icon = new Polygon();
        icon.getPoints().addAll(new Double[]{
            2.0, 12.0, 2.0, 14.0, 4.0, 14.0, 12.0, 6.0, 10.0, 4.0
        });
        return icon;
    }
    
    private Polygon createDeleteIcon() {
        Polygon icon = new Polygon();
        icon.getPoints().addAll(new Double[]{
            4.0, 2.0, 12.0, 2.0, 12.0, 4.0, 14.0, 4.0, 14.0, 14.0, 2.0, 14.0, 2.0, 4.0, 4.0, 4.0
        });
        return icon;
    }
    
    private Polygon createProfileIcon() {
        Polygon icon = new Polygon();
        icon.getPoints().addAll(new Double[]{
            8.0, 2.0, 10.0, 4.0, 10.0, 6.0, 8.0, 8.0, 6.0, 6.0, 6.0, 4.0,
            4.0, 10.0, 4.0, 12.0, 12.0, 12.0, 12.0, 10.0
        });
        return icon;
    }
}
