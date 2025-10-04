package com.aerosense.view;

import com.aerosense.dao.OrderManagementData;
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

public class AdminOrderManagement {
    
    private Stage currentStage;
    
    public VBox createOrderManagementPage(Runnable backCallback) {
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
        
        // Statistics Section
        VBox statsSection = createStatsSection();
        
        // Filter Section
        HBox filterSection = createFilterSection();
        
        // Orders Section
        VBox ordersSection = createOrdersSection();
        VBox.setVgrow(ordersSection, Priority.ALWAYS);
        
        mainContainer.getChildren().addAll(headerSection, statsSection, filterSection, ordersSection);
        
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
        Label title = new Label("📦 Order Management");
        title.setFont(Font.font("System", FontWeight.BOLD, 28));
        title.setTextFill(Color.WHITE);
        
        header.getChildren().addAll(backButton, spacer, title);
        
        return header;
    }
    
    private VBox createStatsSection() {
        VBox statsContainer = new VBox(15);
        statsContainer.setStyle("-fx-background-color: rgba(255, 255, 255, 0.05); -fx-background-radius: 15; -fx-padding: 20;");
        
        Label statsTitle = new Label("📊 Order Statistics");
        statsTitle.setFont(Font.font("System", FontWeight.BOLD, 18));
        statsTitle.setTextFill(Color.WHITE);
        
        HBox statsRow = new HBox(15);
        statsRow.setAlignment(Pos.CENTER);
        
        // Get statistics
        Map<String, Integer> stats = OrderManagementData.getOrderStatistics();
        
        // Create stat cards
        VBox totalCard = createStatCard("Total Orders", String.valueOf(stats.get("total")), "#3B82F6", "📦");
        VBox pendingCard = createStatCard("Pending", String.valueOf(stats.get("pending")), "#F59E0B", "⏳");
        VBox confirmedCard = createStatCard("Confirmed", String.valueOf(stats.get("confirmed")), "#10B981", "✅");
        VBox shippedCard = createStatCard("Shipped", String.valueOf(stats.get("shipped")), "#8B5CF6", "🚚");
        VBox deliveredCard = createStatCard("Delivered", String.valueOf(stats.get("delivered")), "#059669", "🎉");
        
        statsRow.getChildren().addAll(totalCard, pendingCard, confirmedCard, shippedCard, deliveredCard);
        
        statsContainer.getChildren().addAll(statsTitle, statsRow);
        
        return statsContainer;
    }
    
    private VBox createStatCard(String title, String value, String color, String icon) {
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
    
    private HBox createFilterSection() {
        HBox filterContainer = new HBox(15);
        filterContainer.setAlignment(Pos.CENTER_LEFT);
        filterContainer.setStyle("-fx-background-color: rgba(255, 255, 255, 0.05); -fx-background-radius: 10; -fx-padding: 15;");
        
        Label filterLabel = new Label("Filter by Status:");
        filterLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        filterLabel.setTextFill(Color.WHITE);
        
        ComboBox<String> statusFilter = new ComboBox<>();
        statusFilter.getItems().addAll("All Orders", "Pending", "Confirmed", "Shipped", "Delivered", "Cancelled");
        statusFilter.setValue("All Orders");
        statusFilter.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 8 12;" +
            "-fx-font-size: 14;"
        );
        
        Button refreshButton = new Button("🔄 Refresh");
        refreshButton.setFont(Font.font("System", FontWeight.BOLD, 14));
        refreshButton.setStyle(
            "-fx-background-color: #10B981;" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 8 16;"
        );
        refreshButton.setOnAction(e -> refreshOrdersList());
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        filterContainer.getChildren().addAll(filterLabel, statusFilter, spacer, refreshButton);
        
        return filterContainer;
    }
    
    private VBox createOrdersSection() {
        VBox ordersContainer = new VBox(15);
        ordersContainer.setStyle("-fx-background-color: rgba(255, 255, 255, 0.05); -fx-background-radius: 15; -fx-padding: 20;");
        
        Label ordersTitle = new Label("📋 Recent Orders");
        ordersTitle.setFont(Font.font("System", FontWeight.BOLD, 18));
        ordersTitle.setTextFill(Color.WHITE);
        
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        
        VBox ordersList = new VBox(15);
        ordersList.setPadding(new Insets(10));
        
        // Load orders from database
        loadOrdersFromDatabase(ordersList);
        
        scrollPane.setContent(ordersList);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        
        ordersContainer.getChildren().addAll(ordersTitle, scrollPane);
        
        return ordersContainer;
    }
    
    private void loadOrdersFromDatabase(VBox ordersList) {
        List<Map<String, Object>> orders = OrderManagementData.getAllOrders();
        
        if (orders.isEmpty()) {
            VBox noOrdersCard = new VBox(10);
            noOrdersCard.setAlignment(Pos.CENTER);
            noOrdersCard.setStyle("-fx-background-color: rgba(255, 255, 255, 0.1); -fx-background-radius: 10; -fx-padding: 40;");
            
            Label noOrdersIcon = new Label("📭");
            noOrdersIcon.setFont(Font.font(48));
            noOrdersIcon.setTextFill(Color.WHITE);
            
            Label noOrdersText = new Label("No Orders Found");
            noOrdersText.setFont(Font.font("System", FontWeight.BOLD, 18));
            noOrdersText.setTextFill(Color.WHITE);
            
            Label noOrdersSub = new Label("Orders will appear here once customers place them");
            noOrdersSub.setFont(Font.font("System", FontWeight.NORMAL, 14));
            noOrdersSub.setTextFill(Color.web("#94a3b8"));
            
            noOrdersCard.getChildren().addAll(noOrdersIcon, noOrdersText, noOrdersSub);
            ordersList.getChildren().add(noOrdersCard);
        } else {
            for (Map<String, Object> order : orders) {
                VBox orderCard = createOrderCard(order);
                ordersList.getChildren().add(orderCard);
            }
        }
    }
    
    @SuppressWarnings("unchecked")
    private VBox createOrderCard(Map<String, Object> order) {
        VBox card = new VBox(15);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-padding: 20;");
        card.setMaxWidth(Double.MAX_VALUE);
        
        // Header with order ID and status
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        
        VBox orderInfo = new VBox(5);
        String orderId = (String) order.get("orderId");
        Label orderIdLabel = new Label("Order #" + orderId);
        orderIdLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        orderIdLabel.setTextFill(Color.web("#1F2937"));
        
        Long createdAt = (Long) order.get("createdAt");
        Label orderDate = new Label("Placed: " + formatTimestamp(createdAt != null ? createdAt.toString() : "N/A"));
        orderDate.setFont(Font.font("System", FontWeight.NORMAL, 12));
        orderDate.setTextFill(Color.web("#6B7280"));
        
        orderInfo.getChildren().addAll(orderIdLabel, orderDate);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        String orderStatus = (String) order.get("orderStatus");
        Label statusLabel = createStatusLabel(orderStatus != null ? orderStatus : "pending");
        
        Map<String, Object> payment = (Map<String, Object>) order.get("payment");
        String paymentStatus = payment != null ? (String) payment.get("paymentStatus") : "pending";
        Label paymentStatusLabel = createPaymentStatusLabel(paymentStatus);
        
        header.getChildren().addAll(orderInfo, spacer, statusLabel, paymentStatusLabel);
        
        // Customer Information
        VBox customerInfo = new VBox(8);
        customerInfo.setStyle("-fx-background-color: #F9FAFB; -fx-background-radius: 8; -fx-padding: 12;");
        
        Label customerTitle = new Label("👤 Customer Information");
        customerTitle.setFont(Font.font("System", FontWeight.BOLD, 14));
        customerTitle.setTextFill(Color.web("#374151"));
        
        String userName = (String) order.get("userName");
        String userEmail = (String) order.get("userEmail");
        String userPhone = (String) order.get("userPhone");
        
        Label customerName = new Label("Name: " + (userName != null ? userName : "N/A"));
        Label customerEmail = new Label("Email: " + (userEmail != null ? userEmail : "N/A"));
        Label customerPhone = new Label("Phone: " + (userPhone != null ? userPhone : "N/A"));
        
        customerName.setFont(Font.font("System", FontWeight.NORMAL, 12));
        customerEmail.setFont(Font.font("System", FontWeight.NORMAL, 12));
        customerPhone.setFont(Font.font("System", FontWeight.NORMAL, 12));
        
        customerName.setTextFill(Color.web("#6B7280"));
        customerEmail.setTextFill(Color.web("#6B7280"));
        customerPhone.setTextFill(Color.web("#6B7280"));
        
        customerInfo.getChildren().addAll(customerTitle, customerName, customerEmail, customerPhone);
        
        // Shipping Address
        VBox shippingInfo = new VBox(8);
        shippingInfo.setStyle("-fx-background-color: #F0F9FF; -fx-background-radius: 8; -fx-padding: 12;");
        
        Label shippingTitle = new Label("📍 Shipping Address");
        shippingTitle.setFont(Font.font("System", FontWeight.BOLD, 14));
        shippingTitle.setTextFill(Color.web("#374151"));
        
        Map<String, Object> shippingAddress = (Map<String, Object>) order.get("shippingAddress");
        String addressText = "N/A";
        if (shippingAddress != null) {
            String addressLine1 = (String) shippingAddress.get("addressLine1");
            String city = (String) shippingAddress.get("city");
            String zipCode = (String) shippingAddress.get("zipCode");
            addressText = (addressLine1 != null ? addressLine1 : "") + ", " + 
                         (city != null ? city : "") + " " + 
                         (zipCode != null ? zipCode : "");
        }
        
        Label shippingAddressLabel = new Label(addressText);
        shippingAddressLabel.setFont(Font.font("System", FontWeight.NORMAL, 12));
        shippingAddressLabel.setTextFill(Color.web("#6B7280"));
        shippingAddressLabel.setWrapText(true);
        
        shippingInfo.getChildren().addAll(shippingTitle, shippingAddressLabel);
        
        // Order Items
        VBox itemsInfo = new VBox(8);
        itemsInfo.setStyle("-fx-background-color: #FEF3C7; -fx-background-radius: 8; -fx-padding: 12;");
        
        List<Map<String, Object>> items = (List<Map<String, Object>>) order.get("items");
        int itemCount = items != null ? items.size() : 0;
        Label itemsTitle = new Label("🛍️ Order Items (" + itemCount + " items)");
        itemsTitle.setFont(Font.font("System", FontWeight.BOLD, 14));
        itemsTitle.setTextFill(Color.web("#374151"));
        
        VBox itemsList = new VBox(5);
        if (items != null) {
            for (Map<String, Object> item : items) {
                VBox itemBox = new VBox(3);
                itemBox.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 4; -fx-padding: 8;");
                
                HBox itemRow = new HBox();
                itemRow.setAlignment(Pos.CENTER_LEFT);
                
                String productName = (String) item.get("productName");
                String productDescription = (String) item.get("productDescription");
                Integer quantity = (Integer) item.get("quantity");
                Double unitPrice = (Double) item.get("unitPrice");
                Double totalPrice = (Double) item.get("totalPrice");
                
                VBox itemDetails = new VBox(2);
                Label itemName = new Label(productName != null ? productName : "Unknown Product");
                itemName.setFont(Font.font("System", FontWeight.BOLD, 12));
                itemName.setTextFill(Color.web("#374151"));
                
                if (productDescription != null && !productDescription.isEmpty()) {
                    Label itemDesc = new Label(productDescription);
                    itemDesc.setFont(Font.font("System", FontWeight.NORMAL, 10));
                    itemDesc.setTextFill(Color.web("#6B7280"));
                    itemDesc.setWrapText(true);
                    itemDetails.getChildren().add(itemDesc);
                }
                
                Label itemQuantity = new Label("Quantity: " + (quantity != null ? quantity : 0));
                itemQuantity.setFont(Font.font("System", FontWeight.NORMAL, 10));
                itemQuantity.setTextFill(Color.web("#6B7280"));
                
                itemDetails.getChildren().addAll(itemName, itemQuantity);
                
                Region itemSpacer = new Region();
                HBox.setHgrow(itemSpacer, Priority.ALWAYS);
                
                VBox priceDetails = new VBox(2);
                Label itemUnitPrice = new Label("₹" + (unitPrice != null ? unitPrice : 0.0) + " each");
                itemUnitPrice.setFont(Font.font("System", FontWeight.NORMAL, 10));
                itemUnitPrice.setTextFill(Color.web("#6B7280"));
                
                Label itemTotalPrice = new Label("₹" + (totalPrice != null ? totalPrice : 0.0) + " total");
                itemTotalPrice.setFont(Font.font("System", FontWeight.BOLD, 12));
                itemTotalPrice.setTextFill(Color.web("#059669"));
                
                priceDetails.getChildren().addAll(itemUnitPrice, itemTotalPrice);
                
                itemRow.getChildren().addAll(itemDetails, itemSpacer, priceDetails);
                itemBox.getChildren().add(itemRow);
                itemsList.getChildren().add(itemBox);
            }
        }
        
        itemsInfo.getChildren().addAll(itemsTitle, itemsList);
        
        // Payment Information
        VBox paymentInfo = new VBox(8);
        paymentInfo.setStyle("-fx-background-color: #ECFDF5; -fx-background-radius: 8; -fx-padding: 12;");
        
        Label paymentTitle = new Label("💳 Payment Details");
        paymentTitle.setFont(Font.font("System", FontWeight.BOLD, 14));
        paymentTitle.setTextFill(Color.web("#374151"));
        
        String paymentMethod = payment != null ? (String) payment.get("paymentMethod") : "N/A";
        String transactionId = payment != null ? (String) payment.get("transactionId") : "N/A";
        Double totalAmount = (Double) order.get("totalAmount");
        Double subtotal = (Double) order.get("subtotal");
        Double tax = (Double) order.get("tax");
        Double deliveryCharge = (Double) order.get("deliveryCharge");
        
        Label paymentMethodLabel = new Label("Method: " + paymentMethod.toUpperCase());
        Label transactionIdLabel = new Label("Transaction ID: " + transactionId);
        
        paymentMethodLabel.setFont(Font.font("System", FontWeight.NORMAL, 12));
        transactionIdLabel.setFont(Font.font("System", FontWeight.NORMAL, 12));
        
        paymentMethodLabel.setTextFill(Color.web("#6B7280"));
        transactionIdLabel.setTextFill(Color.web("#6B7280"));
        
        VBox priceBreakdown = new VBox(2);
        if (subtotal != null) {
            Label subtotalLabel = new Label("Subtotal: ₹" + subtotal);
            subtotalLabel.setFont(Font.font("System", FontWeight.NORMAL, 11));
            subtotalLabel.setTextFill(Color.web("#6B7280"));
            priceBreakdown.getChildren().add(subtotalLabel);
        }
        
        if (deliveryCharge != null) {
            Label deliveryLabel = new Label("Delivery: ₹" + deliveryCharge);
            deliveryLabel.setFont(Font.font("System", FontWeight.NORMAL, 11));
            deliveryLabel.setTextFill(Color.web("#6B7280"));
            priceBreakdown.getChildren().add(deliveryLabel);
        }
        
        if (tax != null) {
            Label taxLabel = new Label("Tax: ₹" + tax);
            taxLabel.setFont(Font.font("System", FontWeight.NORMAL, 11));
            taxLabel.setTextFill(Color.web("#6B7280"));
            priceBreakdown.getChildren().add(taxLabel);
        }
        
        Label amountLabel = new Label("Total: ₹" + (totalAmount != null ? totalAmount : 0.0));
        amountLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        amountLabel.setTextFill(Color.web("#059669"));
        
        paymentInfo.getChildren().addAll(paymentTitle, paymentMethodLabel, transactionIdLabel, priceBreakdown, amountLabel);
        
        // Action Buttons
        HBox actionButtons = createActionButtons(order);
        
        card.getChildren().addAll(header, customerInfo, shippingInfo, itemsInfo, paymentInfo, actionButtons);
        
        return card;
    }
    
    private Label createStatusLabel(String status) {
        Label label = new Label(status.toUpperCase());
        label.setFont(Font.font("System", FontWeight.BOLD, 12));
        label.setPadding(new Insets(4, 12, 4, 12));
        label.setStyle("-fx-background-radius: 20;");
        
        switch (status.toLowerCase()) {
            case "pending":
                label.setStyle(label.getStyle() + "-fx-background-color: #FEF3C7; -fx-text-fill: #92400E;");
                break;
            case "confirmed":
                label.setStyle(label.getStyle() + "-fx-background-color: #DBEAFE; -fx-text-fill: #1E40AF;");
                break;
            case "shipped":
                label.setStyle(label.getStyle() + "-fx-background-color: #E0E7FF; -fx-text-fill: #3730A3;");
                break;
            case "delivered":
                label.setStyle(label.getStyle() + "-fx-background-color: #D1FAE5; -fx-text-fill: #065F46;");
                break;
            case "cancelled":
                label.setStyle(label.getStyle() + "-fx-background-color: #FEE2E2; -fx-text-fill: #991B1B;");
                break;
            default:
                label.setStyle(label.getStyle() + "-fx-background-color: #F3F4F6; -fx-text-fill: #374151;");
        }
        
        return label;
    }
    
    private Label createPaymentStatusLabel(String status) {
        Label label = new Label(status.toUpperCase());
        label.setFont(Font.font("System", FontWeight.BOLD, 12));
        label.setPadding(new Insets(4, 12, 4, 12));
        label.setStyle("-fx-background-radius: 20;");
        
        switch (status.toLowerCase()) {
            case "pending":
                label.setStyle(label.getStyle() + "-fx-background-color: #FEF3C7; -fx-text-fill: #92400E;");
                break;
            case "verified":
                label.setStyle(label.getStyle() + "-fx-background-color: #D1FAE5; -fx-text-fill: #065F46;");
                break;
            case "failed":
                label.setStyle(label.getStyle() + "-fx-background-color: #FEE2E2; -fx-text-fill: #991B1B;");
                break;
            default:
                label.setStyle(label.getStyle() + "-fx-background-color: #F3F4F6; -fx-text-fill: #374151;");
        }
        
        return label;
    }
    
    private HBox createActionButtons(Map<String, Object> order) {
        HBox buttonContainer = new HBox(10);
        buttonContainer.setAlignment(Pos.CENTER_RIGHT);
        
        String orderId = (String) order.get("orderId");
        Boolean adminApproved = (Boolean) order.get("adminApproved");
        Map<String, Object> payment = (Map<String, Object>) order.get("payment");
        Boolean paymentApproved = payment != null ? (Boolean) payment.get("paymentApproved") : false;
        String orderStatus = (String) order.get("orderStatus");
        
        // Approve Order Button
        if (adminApproved == null || !adminApproved) {
            Button approveOrderBtn = new Button("✅ Approve Order");
            approveOrderBtn.setFont(Font.font("System", FontWeight.BOLD, 12));
            approveOrderBtn.setStyle(
                "-fx-background-color: #10B981;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 8;" +
                "-fx-padding: 8 16;"
            );
            approveOrderBtn.setOnAction(e -> approveOrder(orderId));
            buttonContainer.getChildren().add(approveOrderBtn);
        }
        
        // Approve Payment Button
        if (paymentApproved == null || !paymentApproved) {
            Button approvePaymentBtn = new Button("💳 Approve Payment");
            approvePaymentBtn.setFont(Font.font("System", FontWeight.BOLD, 12));
            approvePaymentBtn.setStyle(
                "-fx-background-color: #3B82F6;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 8;" +
                "-fx-padding: 8 16;"
            );
            approvePaymentBtn.setOnAction(e -> approvePayment(orderId));
            buttonContainer.getChildren().add(approvePaymentBtn);
        }
        
        // Update Status Button
        ComboBox<String> statusUpdate = new ComboBox<>();
        statusUpdate.getItems().addAll("Confirmed", "Shipped", "Delivered", "Cancelled");
        statusUpdate.setValue(orderStatus != null ? orderStatus : "placed");
        statusUpdate.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 8 12;" +
            "-fx-font-size: 12;"
        );
        
        Button updateStatusBtn = new Button("🔄 Update Status");
        updateStatusBtn.setFont(Font.font("System", FontWeight.BOLD, 12));
        updateStatusBtn.setStyle(
            "-fx-background-color: #8B5CF6;" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 8 16;"
        );
        updateStatusBtn.setOnAction(e -> {
            String newStatus = statusUpdate.getValue();
            if (newStatus != null && !newStatus.equals(orderStatus)) {
                updateOrderStatus(orderId, newStatus);
            }
        });
        
        buttonContainer.getChildren().addAll(statusUpdate, updateStatusBtn);
        
        return buttonContainer;
    }
    
    private void approveOrder(String orderId) {
        boolean success = OrderManagementData.approveOrder(orderId);
        if (success) {
            showAlert("Success", "Order approved successfully!", Alert.AlertType.INFORMATION);
            refreshOrdersList();
        } else {
            showAlert("Error", "Failed to approve order", Alert.AlertType.ERROR);
        }
    }
    
    private void approvePayment(String orderId) {
        boolean success = OrderManagementData.approvePayment(orderId);
        if (success) {
            showAlert("Success", "Payment approved successfully!", Alert.AlertType.INFORMATION);
            refreshOrdersList();
        } else {
            showAlert("Error", "Failed to approve payment", Alert.AlertType.ERROR);
        }
    }
    
    private void updateOrderStatus(String orderId, String newStatus) {
        boolean success = OrderManagementData.updateOrderStatus(orderId, newStatus);
        if (success) {
            showAlert("Success", "Order status updated to " + newStatus, Alert.AlertType.INFORMATION);
            refreshOrdersList();
        } else {
            showAlert("Error", "Failed to update order status", Alert.AlertType.ERROR);
        }
    }
    
    private void refreshOrdersList() {
        // This would refresh the orders list
        System.out.println("Refreshing orders list...");
        // In a real implementation, you would reload the orders from the database
    }
    
    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
    
    private String formatTimestamp(String timestamp) {
        if (timestamp == null || timestamp.isEmpty()) {
            return "N/A";
        }
        // Simple formatting - in a real app you'd use proper date formatting
        return timestamp.length() > 20 ? timestamp.substring(0, 20) + "..." : timestamp;
    }
}