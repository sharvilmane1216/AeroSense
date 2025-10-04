package com.aerosense.view;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.aerosense.dao.OrderManagementData;
import com.aerosense.dao.PaymentQRData;
import com.aerosense.model.FireBaseModel;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.scene.text.Text;
import javafx.scene.Parent;

// QR Code display imports
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Line;
import com.google.cloud.firestore.QueryDocumentSnapshot;

public class CheckOut{
    Stage checkOutStage;
    Scene checkOutScene, homScene, orderSuccessfulScene;
    
    // Cart data fields
    private Map<String, Integer> itemQuantities = new HashMap<>();
    private double subtotal = 0.0;
    private double deliveryCost = 0.0;
    private double tax = 0.0;
    
    // Method to set cart data from CartPage
    public void setCartData(Map<String, Integer> itemQuantities) {
        this.itemQuantities = new HashMap<>(itemQuantities);
        calculateTotals();
    }
    
    // Method to calculate totals based on cart items
    private void calculateTotals() {
        subtotal = 0.0;
        
        // Check if cart has items
        if (FireBaseModel.quantityList == null || FireBaseModel.quantityList.isEmpty()) {
            deliveryCost = 0.0;
            tax = 0.0;
            return;
        }
        
        List<QueryDocumentSnapshot> documents = FireBaseModel.documentsFirebase;
        
        for (String cartProductIndex : FireBaseModel.quantityList) {
            for (int i = 0; i < FireBaseModel.productCount; i++) {
                QueryDocumentSnapshot document = documents.get(i);
                String productIndex = document.getString("index");
                
                if (cartProductIndex.equals(productIndex)) {
                    String productPriceStr = document.getString("productPrice");
                    if (productPriceStr != null) {
                        try {
                            // Remove currency symbol and parse price
                            String cleanPrice = productPriceStr.replaceAll("[₹\\s,]", "");
                            double price = Double.parseDouble(cleanPrice);
                            
                            // Get quantity for this item (default to 1 if not found)
                            int quantity = itemQuantities.getOrDefault(cartProductIndex, 1);
                            subtotal += price * quantity;
                        } catch (NumberFormatException e) {
                            System.err.println("Error parsing price: " + productPriceStr);
                        }
                    }
                    break;
                }
            }
        }
        
        deliveryCost = 0.0; // Standard delivery is free
        tax = subtotal * 0.08; // 8% tax
    }
    
    void initilizeHomePage() {
        HomePage homePage = new HomePage();
        ScrollPane scrollPane = new ScrollPane(homePage.createHomePage(this::handleBack));
        scrollPane.setFitToWidth(true);
        homScene = new Scene(scrollPane,1440,830);
        checkOutStage.setScene(homScene);;
        homePage.sethomeStage(checkOutStage);
        homePage.sethomeScene(homScene);
    }


    void handleBack() {
        checkOutStage.setScene(checkOutScene);
    }

    public void setHomScene(Scene homScene) {
        this.homScene = homScene;
    }

    public void setCheckOutStage(Stage checkOutStage) {
        this.checkOutStage = checkOutStage;
    }

    public void setCheckOutScene(Scene checkOutScene) {
        this.checkOutScene = checkOutScene;
    }

    public void setOrderSuccessfulScene(Scene orderSuccessfulScene) {
        this.orderSuccessfulScene = orderSuccessfulScene;
    }

    public  VBox createCheckoutUI(Runnable back) {

        VBox mainContainer = new VBox(10);
        mainContainer.setStyle("-fx-background-color:-fx-background-color:linear-gradient(to bottom right, #75aaf0ff, #ced6f1ff, #75aaf0ff);"); 
        mainContainer.setAlignment(Pos.TOP_CENTER);
        mainContainer.setPadding(new Insets(20));

        HBox header = createHeader(back);
        
        VBox scrollableContent = new VBox(10);
        scrollableContent.setAlignment(Pos.TOP_CENTER);
        scrollableContent.setPadding(new Insets(0, 40, 40, 40));
        
        HBox contentArea = new HBox(20);
        contentArea.setAlignment(Pos.TOP_CENTER);
    
        
        // Left side - Forms
        VBox leftSide = createLeftSide();
        
        // Right side - Order Summary
        VBox rightSide = createOrderSummary(this::initilizeHomePage);
        
        contentArea.getChildren().addAll(leftSide, rightSide);
        
        
        // Add all scrollable content
        scrollableContent.getChildren().addAll(contentArea);
        
        // Create and configure ScrollPane
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setContent(scrollableContent);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        
        // Add header and scrollPane to main container
        mainContainer.getChildren().addAll(header, scrollPane);
        
        return mainContainer;
    }
    
    private static HBox createHeader(Runnable back) {
        HBox header = new HBox();
        header.setStyle("-fx-background-color: linear-gradient(to right, #226AF5, #923DDB);");
        header.setPadding(new Insets(20,30,20,30));
        header.setAlignment(Pos.CENTER_LEFT);
        

        // Back to Cart button
        Button backButton = new Button("←  Back to Cart");
        backButton.setTextFill(Color.WHITE);
        backButton.setStyle(
        "-fx-background-color: transparent; -fx-border-color: transparent; -fx-cursor: hand; -fx-padding: 8 12 8 12; "
    );
    
   
    backButton.setOnMouseEntered(e -> {
        // iconLabel.setTextFill(Color.BLACK);
        //  textLabel.setTextFill(Color.BLACK);
        backButton.setStyle(
            "-fx-background-color: rgba(255, 255, 255, 0.32); -fx-border-color: transparent; -fx-cursor: hand; -fx-padding: 8 12 8 12; -fx-background-radius: 6; "
        );
    });
    
    backButton.setOnMouseExited(e -> {
        
        backButton.setStyle(
            "-fx-background-color: transparent; -fx-border-color: transparent; -fx-cursor: hand; -fx-padding: 8 12 8 12;"
        );
    });
        backButton.setOnAction(event -> {
            back.run();
        });


        // Center - Secure Checkout
        Region spacer1 = new Region();
        HBox.setHgrow(spacer1, Priority.ALWAYS);
        
        HBox secureCheckout = new HBox(8);
        secureCheckout.setAlignment(Pos.CENTER);
        Label creditCardIcon = new Label("💳");
        Label secureLabel = new Label("Secure Checkout");
        secureLabel.setStyle("-fx-font-size: 18; -fx-font-weight: bold;");
        secureLabel.setTextFill(Color.WHITE);
        secureCheckout.getChildren().addAll(creditCardIcon, secureLabel);
        
        Region spacer2 = new Region();
        HBox.setHgrow(spacer2, Priority.ALWAYS);
        
        // SSL Secured
        HBox sslSecured = new HBox(5);
        sslSecured.setAlignment(Pos.CENTER_RIGHT);
        Label lockIcon = new Label("🔒");
        Label sslLabel = new Label("SSL Secured");
        sslLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold;");
        sslLabel.setTextFill(Color.WHITE);
        sslSecured.getChildren().addAll(lockIcon, sslLabel);
        
        header.getChildren().addAll(backButton, spacer1, secureCheckout, spacer2, sslSecured);
        
        return header;
    }
    
    private static VBox createLeftSide() {
        VBox leftSide = new VBox(20);
        leftSide.setPrefWidth(800);
        
        // Shipping Address Section
        VBox shippingSection = createShippingAddressSection();
    
        VBox deliverySection = createDeliveryOptionsSection();
        // Delivery Options Section
        VBox paymentSection = createPaymentMethodSection();
        
        leftSide.getChildren().addAll(shippingSection, deliverySection, paymentSection);
        
        return leftSide;
    }
    
    private static VBox createShippingAddressSection() {
        VBox section = new VBox(15);
        section.setPrefWidth(700);
        section.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-padding: 25;");
        
        // Title with required indicator
        HBox titleBox = new HBox(10);
        titleBox.setAlignment(Pos.CENTER_LEFT);
        Label title = new Label("Shipping Address *");
        title.setStyle("-fx-font-size: 22; -fx-font-weight: bold;");
        title.setTextFill(Color.web("#2D3748"));
        
        Label requiredLabel = new Label("(Required)");
        requiredLabel.setStyle("-fx-font-size: 14; -fx-text-fill: #E53E3E;");
        titleBox.getChildren().addAll(title, requiredLabel);
        
        // Phone Number
        VBox phoneBox = createFormField("Phone Number", "Enter your phone number (optional)");
        
        // Street Address
        VBox streetBox = createFormField("Street Address *", "Enter your street address");
        
        // City and ZIP
        HBox cityZipRow = new HBox(15);
        VBox cityBox = createFormField("City *", "Enter your city");
        VBox zipBox = createFormField("PIN Code *", "Enter PIN code");
        HBox.setHgrow(cityBox, Priority.ALWAYS);
        HBox.setHgrow(zipBox, Priority.ALWAYS);
        cityZipRow.getChildren().addAll(cityBox, zipBox);
        
        // State
        VBox stateBox = createFormField("State *", "Enter your state");
        
        section.getChildren().addAll(titleBox, phoneBox, streetBox, cityZipRow, stateBox);
        
        return section;
    }
    
    // Static references to form fields for easy access
    private static TextField phoneNumberField;
    private static TextField streetAddressField;
    private static TextField cityField;
    private static TextField stateField;
    private static TextField zipCodeField;
    
    private static VBox createFormField(String labelText, String promptText) {
        VBox fieldBox = new VBox(8);
        fieldBox.setPrefWidth(700);
        
        Label label = new Label(labelText);
        label.setFont(Font.font("System", FontWeight.MEDIUM, 14));
        label.setTextFill(Color.web("#2D3748"));
        
        TextField textField = new TextField();
        textField.setPromptText(promptText);
        textField.setPrefHeight(45);
        textField.setStyle(
            "-fx-background-color: #F7FAFC; " +
            "-fx-border-color: #E2E8F0; " +
            "-fx-border-radius: 8; " +
            "-fx-background-radius: 8; " +
            "-fx-padding: 12; " +
            "-fx-font-size: 14; " +
            "-fx-text-fill: #2D3748;"
        );
        
        // Store references to form fields for easy access
        if (labelText.contains("Phone Number")) {
            phoneNumberField = textField;
        } else if (labelText.contains("Street Address")) {
            streetAddressField = textField;
        } else if (labelText.contains("City")) {
            cityField = textField;
        } else if (labelText.contains("State")) {
            stateField = textField;
        } else if (labelText.contains("ZIP Code")) {
            zipCodeField = textField;
        }
        
        fieldBox.getChildren().addAll(label, textField);
        
        return fieldBox;
    }
    
    private  VBox createOrderSummary(Runnable navigateToHome) {
        VBox orderSummary = new VBox(20);
        orderSummary.setPrefWidth(350);
        orderSummary.setMaxHeight(500);
        orderSummary.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-padding: 25;");
        
        // Title
        Label title = new Label("Order Summary");
        title.setAlignment(Pos.CENTER);
        title.setStyle("-fx-font-size: 22; -fx-font-weight: bold;");
        title.setTextFill(Color.web("#2D3748"));
        
        // Items
        VBox itemsBox = new VBox(15);
        
        // Add actual cart items
        List<QueryDocumentSnapshot> documents = FireBaseModel.documentsFirebase;
        
        // Check if cart is empty
        if (FireBaseModel.quantityList == null || FireBaseModel.quantityList.isEmpty()) {
            Label emptyCartLabel = new Label("Your cart is empty");
            emptyCartLabel.setStyle("-fx-font-size: 14; -fx-text-fill: #718096; -fx-font-style: italic;");
            itemsBox.getChildren().add(emptyCartLabel);
        } else {
            for (String cartProductIndex : FireBaseModel.quantityList) {
                for (int i = 0; i < FireBaseModel.productCount; i++) {
                    QueryDocumentSnapshot document = documents.get(i);
                    String productIndex = document.getString("index");
                    
                    if (cartProductIndex.equals(productIndex)) {
                        String productName = document.getString("productName");
                        String productPriceStr = document.getString("productPrice");
                        int quantity = itemQuantities.getOrDefault(cartProductIndex, 1);
                        
                        // Calculate total price for this item
                        double itemTotal = 0.0;
                        if (productPriceStr != null) {
                            try {
                                String cleanPrice = productPriceStr.replaceAll("[₹\\s,]", "");
                                double price = Double.parseDouble(cleanPrice);
                                itemTotal = price * quantity;
                            } catch (NumberFormatException e) {
                                System.err.println("Error parsing price: " + productPriceStr);
                            }
                        }
                        
                        HBox item = createOrderItem("📦", productName, "Qty: " + quantity, String.format("₹%.2f", itemTotal));
                        itemsBox.getChildren().add(item);
                        break;
                    }
                }
            }
        }
        
        // Separator
        Region separator = new Region();
        separator.setPrefHeight(1);
        separator.setStyle("-fx-background-color: #E2E8F0;");
        
        // Summary totals
        VBox totalsBox = new VBox(10);
        
        HBox subtotalRow = createSummaryRow("Subtotal", String.format("₹%.2f", subtotal), false);
        HBox deliveryRow = createSummaryRow("Delivery", String.format("₹%.2f", deliveryCost), false);
        HBox taxRow = createSummaryRow("Tax", String.format("₹%.2f", tax), false);

        Region separator2 = new Region();
        separator2.setPrefHeight(1);
        separator2.setStyle("-fx-background-color: #E2E8F0;");
        
        // Total
        double total = subtotal + deliveryCost + tax;
        HBox totalRow = createSummaryRow("Total", String.format("₹%.2f", total), true);
        
        totalsBox.getChildren().addAll(subtotalRow, deliveryRow, taxRow, separator2, totalRow);
        
        // Place Order Button
        Button placeOrderButton = new Button("🔒 Place Order");
        placeOrderButton.setPrefWidth(300);
        placeOrderButton.setPrefHeight(50);
        placeOrderButton.setStyle(
            "-fx-background-color: linear-gradient(to right, #388AFB, #9B32F8); " +
            "-fx-text-fill: white; " +
            "-fx-font-size: 16; " +
            "-fx-font-weight: bold; " +
            "-fx-background-radius: 10; " +
            "-fx-cursor: hand;"
        );
        placeOrderButton.setOnAction(event -> {
            // Check if cart is empty
            if (FireBaseModel.quantityList == null || FireBaseModel.quantityList.isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Empty Cart");
                alert.setHeaderText("Your cart is empty");
                alert.setContentText("Please add items to your cart before placing an order.");
                alert.showAndWait();
                return;
            }
            
            // Find the UPI payment form and terms checkbox from the current scene
            VBox upiPaymentForm = null;
            CheckBox termsCheckbox = null;
            
            // Look for the UPI payment form in the current scene
            // This is a simplified approach - we need to find the actual form
            try {
                // Get the current scene and find the UPI form
                Scene currentScene = placeOrderButton.getScene();
                if (currentScene != null) {
                    // Look for the UPI payment form in the scene
                    upiPaymentForm = findUPIPaymentForm(currentScene.getRoot());
                    termsCheckbox = findTermsCheckbox(currentScene.getRoot());
                }
            } catch (Exception e) {
                System.err.println("Error finding UPI form: " + e.getMessage());
            }
            
            if (upiPaymentForm != null && termsCheckbox != null) {
                // Use the UPI payment flow
                handlePlaceOrder(upiPaymentForm, termsCheckbox);
            } else {
                // Fallback to the old processOrder method
                System.out.println("UPI form not found, using fallback processOrder");
                processOrder(navigateToHome);
            }
        });
        placeOrderButton.setOnMouseEntered(event->{
            placeOrderButton.setScaleX(1.1);
            placeOrderButton.setScaleY(1.1);
        });
        placeOrderButton.setOnMouseExited(event->{
            placeOrderButton.setScaleX(1.0);
            placeOrderButton.setScaleY(1.0);
        });
        
        // Security badges
        HBox securityBadges = new HBox(15);
        securityBadges.setAlignment(Pos.CENTER);
        
        Label secured = new Label("🔒 SSL Secured");
        secured.setStyle("-fx-text-fill: #48BB78; -fx-font-size: 12; -fx-font-weight: bold;");
    

        
        Label paymentBadge = new Label("💳 Safe Payment");
        paymentBadge.setStyle("-fx-text-fill: #4299E1; -fx-font-size: 12; -fx-font-weight: bold;");
        
        securityBadges.getChildren().addAll(secured, paymentBadge);
        
        orderSummary.getChildren().addAll(
            title, itemsBox, separator, totalsBox, 
            placeOrderButton, securityBadges
        );
        
        return orderSummary;
    }
    
    private static HBox createOrderItem(String icon, String name, String quantity, String price) {
        HBox item = new HBox(12);
        item.setAlignment(Pos.CENTER_LEFT);
        
        Label itemIcon = new Label(icon);
        itemIcon.setFont(Font.font(20));
        
        VBox itemDetails = new VBox(2);
        Label itemName = new Label(name);
        itemName.setFont(Font.font("System", FontWeight.MEDIUM, 14));
        itemName.setTextFill(Color.web("#2D3748"));
        
        Label itemQuantity = new Label(quantity);
        itemQuantity.setFont(Font.font("System", FontWeight.NORMAL, 12));
        itemQuantity.setTextFill(Color.web("#718096"));
        
        itemDetails.getChildren().addAll(itemName, itemQuantity);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Label itemPrice = new Label(price);
        itemPrice.setFont(Font.font("System", FontWeight.MEDIUM, 14));
        itemPrice.setTextFill(Color.web("#2D3748"));
        
        item.getChildren().addAll(itemIcon, itemDetails, spacer, itemPrice);
        
        return item;
    }
    
    private static HBox createSummaryRow(String label, String amount, boolean isTotal) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        
        Label labelText = new Label(label);
        if (isTotal) {
            labelText.setFont(Font.font("System", FontWeight.BOLD, 16));
            labelText.setTextFill(Color.web("#2D3748"));
        } else {
            labelText.setFont(Font.font("System", FontWeight.NORMAL, 14));
            labelText.setTextFill(Color.web("#4A5568"));
        }
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Label amountText = new Label(amount);
        if (isTotal) {
            amountText.setFont(Font.font("System", FontWeight.BOLD, 18));
            amountText.setTextFill(Color.web("#38A169"));
        } else {
            amountText.setFont(Font.font("System", FontWeight.MEDIUM, 14));
            amountText.setTextFill(Color.web("#2D3748"));
        }
        
        row.getChildren().addAll(labelText, spacer, amountText);
        
        return row;
    }
    
    private static VBox createDeliveryOptionsSection() {
        VBox section = new VBox(15);
        section.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-padding: 25;");
        
        // Title
        Label title = new Label("Delivery Options");
        title.setStyle("-fx-font-size: 22; -fx-font-weight: bold;");
        title.setTextFill(Color.web("#2D3748"));
        
        // Standard Delivery Option
        HBox standardOption = new HBox(15);
        standardOption.setAlignment(Pos.CENTER_LEFT);
        standardOption.setStyle("-fx-padding: 10; -fx-background-color: #F0FFF4; -fx-background-radius: 8; -fx-border-color: #68D391; -fx-border-radius: 8;");
        
        RadioButton standardRadio = new RadioButton();
        standardRadio.setSelected(true);
        standardRadio.setStyle("-fx-text-fill: #38A169;");
        
        VBox standardDetails = new VBox(2);
        Label standardLabel = new Label("Standard Delivery");
        standardLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        standardLabel.setTextFill(Color.web("#38A169"));
        Label standardTime = new Label("1-2 business days");
        standardTime.setFont(Font.font("System", FontWeight.NORMAL, 12));
        standardTime.setTextFill(Color.web("#718096"));
        standardDetails.getChildren().addAll(standardLabel, standardTime);
        
        Region spacer1 = new Region();
        HBox.setHgrow(spacer1, Priority.ALWAYS);
        
        Label freeLabel = new Label("Free");
        freeLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        freeLabel.setTextFill(Color.web("#38A169"));
        freeLabel.setStyle("-fx-background-color: #C6F6D5; -fx-padding: 5 10; -fx-background-radius: 5;");
        
        standardOption.getChildren().addAll(standardRadio, standardDetails, spacer1, freeLabel);
        
        // Fast Delivery Option
        HBox fastOption = new HBox(15);
        fastOption.setAlignment(Pos.CENTER_LEFT);
        fastOption.setStyle("-fx-padding: 10; -fx-background-color: #FFF5F5; -fx-background-radius: 8; -fx-border-color: #FEB2B2; -fx-border-radius: 8;");
        
        RadioButton fastRadio = new RadioButton();
        fastRadio.setStyle("-fx-text-fill: #E53E3E;");
        
        VBox fastDetails = new VBox(2);
        Label fastLabel = new Label("Fast Delivery");
        fastLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        fastLabel.setTextFill(Color.web("#E53E3E"));
        Label fastTime = new Label("2-4 hours");
        fastTime.setFont(Font.font("System", FontWeight.NORMAL, 12));
        fastTime.setTextFill(Color.web("#718096"));
        fastDetails.getChildren().addAll(fastLabel, fastTime);
        
        Region spacer2 = new Region();
        HBox.setHgrow(spacer2, Priority.ALWAYS);
        
        Label priceLabel = new Label("₹40.00");
        priceLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        priceLabel.setTextFill(Color.web("#E53E3E"));
        priceLabel.setStyle("-fx-background-color: #FED7D7; -fx-padding: 5; -fx-background-radius: 5;");
        
        fastOption.getChildren().addAll(fastRadio, fastDetails, spacer2, priceLabel);
        
        // Make radio buttons mutually exclusive
        ToggleGroup deliveryGroup = new ToggleGroup();
        standardRadio.setToggleGroup(deliveryGroup);
        fastRadio.setToggleGroup(deliveryGroup);
        
        section.getChildren().addAll(title, standardOption, fastOption);
        
        return section;
    }
    
    private static VBox createPaymentMethodSection() {
        VBox section = new VBox(15);
        section.setPrefWidth(800);
        section.setMaxHeight(600);
        section.setAlignment(Pos.CENTER_LEFT);
        section.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-padding: 25;");
        
        // Title with icon
        HBox titleBox = new HBox(10);
        titleBox.setAlignment(Pos.CENTER_LEFT);
        Label paymentIcon = new Label("📱");
        paymentIcon.setFont(Font.font(16));
        Label title = new Label("UPI Payment Method");
        title.setStyle("-fx-font-size: 22; -fx-font-weight: bold;");
        title.setTextFill(Color.web("#2D3748"));
        titleBox.getChildren().addAll(paymentIcon, title);
        
        // UPI Payment Option (only option now)
        HBox upiOption = new HBox(10);
        upiOption.setAlignment(Pos.CENTER_LEFT);
        upiOption.setStyle("-fx-padding: 15; -fx-background-color: #F0FFF4; -fx-background-radius: 8; -fx-border-color: #C6F6D5; -fx-border-radius: 8;");
        
        Label upiIcon = new Label("📱");
        upiIcon.setFont(Font.font(16));
        
        Label upiLabel = new Label("UPI/QR Code Payment");
        upiLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        upiLabel.setTextFill(Color.web("#2D3748"));
        
        Label instantIcon = new Label("⚡");
        instantIcon.setFont(Font.font(12));
        Label instantText = new Label("Instant");
        instantText.setFont(Font.font("System", FontWeight.NORMAL, 10));
        instantText.setTextFill(Color.web("#38A169"));
        
        Label secureIcon = new Label("🔒");
        secureIcon.setFont(Font.font(12));
        Label secureText = new Label("Secure");
        secureText.setFont(Font.font("System", FontWeight.NORMAL, 10));
        secureText.setTextFill(Color.web("#38A169"));
        
        upiOption.getChildren().addAll(upiIcon, upiLabel, instantIcon, instantText, secureIcon, secureText);
        
        // QR Code payment form (always visible now)
        VBox upiPaymentForm = createQRPaymentForm();
        upiPaymentForm.setStyle("-fx-padding: 15 0 0 0;");
        
        // Terms checkbox
        CheckBox termsCheckbox = new CheckBox("I agree to the Terms of Service and Privacy Policy");
        termsCheckbox.setFont(Font.font("System", FontWeight.NORMAL, 12));
        termsCheckbox.setTextFill(Color.web("#4A5568"));
        
        section.getChildren().addAll(titleBox, upiOption, upiPaymentForm, termsCheckbox);
        
        return section;
    }
    
    /**
     * Creates QR code payment form section
     */
    private static VBox createQRPaymentForm() {
        VBox qrForm = new VBox(15);
        
        // Get QR URL from database
        String qrUrl = PaymentQRData.getPrimaryPaymentQRUrl();
        
        if (qrUrl != null && !qrUrl.trim().isEmpty()) {
            // QR Code display section
            VBox qrDisplaySection = new VBox(10);
            qrDisplaySection.setAlignment(Pos.CENTER);
            qrDisplaySection.setStyle("-fx-padding: 20; -fx-background-color: #FFFFFF; -fx-background-radius: 10; -fx-border-color: #E2E8F0; -fx-border-radius: 10;");
            
            Label qrTitle = new Label("Scan QR Code to Pay");
            qrTitle.setFont(Font.font("System", FontWeight.BOLD, 16));
            qrTitle.setTextFill(Color.web("#2D3748"));
            
            // Enhanced QR Code display with actual image
            VBox qrCodeBox = new VBox(10);
            qrCodeBox.setAlignment(Pos.CENTER);
            qrCodeBox.setPrefSize(200, 200);
            qrCodeBox.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #E2E8F0; -fx-border-width: 2; -fx-border-style: solid; -fx-background-radius: 10; -fx-border-radius: 10;");
            
            // If QR URL is provided, try to load the actual QR image
            if (qrUrl.length() > 0) {
                System.out.println("Attempting to load QR image from URL: " + qrUrl);
                try {
                    // Create ImageView to display the QR code image
                    ImageView qrImageView = new ImageView();
                    qrImageView.setFitWidth(150);
                    qrImageView.setFitHeight(150);
                    qrImageView.setPreserveRatio(true);
                    qrImageView.setSmooth(true);
                    
                    // Load the image from URL
                    Image qrImage = new Image(qrUrl, true); // true for background loading
                    
                    // Set up image loading handlers
                    qrImage.errorProperty().addListener((obs, wasError, isError) -> {
                        if (isError) {
                            System.out.println("❌ Failed to load QR image from URL: " + qrUrl);
                            System.out.println("   This could be due to:");
                            System.out.println("   - Invalid URL format");
                            System.out.println("   - Network connectivity issues");
                            System.out.println("   - Image not accessible");
                            // Fallback to placeholder if image fails to load
                            createQRPlaceholder(qrCodeBox, qrUrl);
                        }
                    });
                    
                    qrImage.progressProperty().addListener((obs, oldProgress, newProgress) -> {
                        if (newProgress.doubleValue() == 1.0) {
                            System.out.println("✅ QR image loaded successfully from: " + qrUrl);
                        }
                    });
                    
                    qrImageView.setImage(qrImage);
                    
                    Label qrInstructions = new Label("Scan to Pay");
                    qrInstructions.setFont(Font.font("System", FontWeight.BOLD, 12));
                    qrInstructions.setTextFill(Color.web("#2D3748"));
                    
                    String displayUrl = qrUrl.length() > 40 ? qrUrl.substring(0, 40) + "..." : qrUrl;
                    Label qrUrlLabel = new Label("Payment Link: " + displayUrl);
                    qrUrlLabel.setFont(Font.font("System", FontWeight.NORMAL, 10));
                    qrUrlLabel.setTextFill(Color.web("#4A5568"));
                    qrUrlLabel.setWrapText(true);
                    qrUrlLabel.setMaxWidth(180);
                    
                    qrCodeBox.getChildren().addAll(qrImageView, qrInstructions, qrUrlLabel);
                    
                } catch (Exception e) {
                    System.out.println("❌ Error loading QR image: " + e.getMessage());
                    System.out.println("   URL provided: " + qrUrl);
                    System.out.println("   Make sure the URL is a valid image URL (e.g., https://example.com/qr.png)");
                    // Fallback to placeholder
                    createQRPlaceholder(qrCodeBox, qrUrl);
                }
            } else {
                // No QR URL provided, show placeholder
                createQRPlaceholder(qrCodeBox, "");
            }
            
            qrDisplaySection.getChildren().addAll(qrTitle, qrCodeBox);
            
            // Payment instructions
            VBox instructionsSection = new VBox(8);
            instructionsSection.setStyle("-fx-padding: 15; -fx-background-color: #EDF2F7; -fx-background-radius: 8;");
            
            Label instructionsTitle = new Label("Payment Instructions:");
            instructionsTitle.setFont(Font.font("System", FontWeight.BOLD, 14));
            instructionsTitle.setTextFill(Color.web("#2D3748"));
            
            Label step1 = new Label("1. Open your UPI app (Paytm, PhonePe, GPay, etc.)");
            Label step2 = new Label("2. Scan the QR code above");
            Label step3 = new Label("3. Enter the payment amount");
            Label step4 = new Label("4. Complete the payment");
            Label step5 = new Label("5. Take a screenshot of payment confirmation");
            
            step1.setFont(Font.font("System", FontWeight.NORMAL, 12));
            step2.setFont(Font.font("System", FontWeight.NORMAL, 12));
            step3.setFont(Font.font("System", FontWeight.NORMAL, 12));
            step4.setFont(Font.font("System", FontWeight.NORMAL, 12));
            step5.setFont(Font.font("System", FontWeight.NORMAL, 12));
            
            step1.setTextFill(Color.web("#4A5568"));
            step2.setTextFill(Color.web("#4A5568"));
            step3.setTextFill(Color.web("#4A5568"));
            step4.setTextFill(Color.web("#4A5568"));
            step5.setTextFill(Color.web("#4A5568"));
            
            instructionsSection.getChildren().addAll(instructionsTitle, step1, step2, step3, step4, step5);
            
            // Payment confirmation section
            VBox confirmationSection = new VBox(10);
            confirmationSection.setStyle("-fx-padding: 15; -fx-background-color: #F0FFF4; -fx-background-radius: 8;");
            
            Label confirmationTitle = new Label("After Payment:");
            confirmationTitle.setFont(Font.font("System", FontWeight.BOLD, 14));
            confirmationTitle.setTextFill(Color.web("#2D3748"));
            
            TextField transactionIdField = new TextField();
            transactionIdField.setPromptText("Enter Transaction ID/Reference Number");
            transactionIdField.setStyle("-fx-background-color: white; -fx-background-radius: 5; -fx-padding: 10;");
            
            confirmationSection.getChildren().addAll(confirmationTitle, transactionIdField);
            
            qrForm.getChildren().addAll(qrDisplaySection, instructionsSection, confirmationSection);
        } else {
            // No QR URL configured
            VBox noQRSection = new VBox(10);
            noQRSection.setAlignment(Pos.CENTER);
            noQRSection.setStyle("-fx-padding: 30; -fx-background-color: #FED7D7; -fx-background-radius: 10;");
            
            Label noQRIcon = new Label("⚠️");
            noQRIcon.setFont(Font.font(24));
            
            Label noQRMessage = new Label("QR Payment not available");
            noQRMessage.setFont(Font.font("System", FontWeight.BOLD, 16));
            noQRMessage.setTextFill(Color.web("#E53E3E"));
            
            Label noQRSub = new Label("Please contact administrator or use card payment");
            noQRSub.setFont(Font.font("System", FontWeight.NORMAL, 12));
            noQRSub.setTextFill(Color.web("#718096"));
            
            noQRSection.getChildren().addAll(noQRIcon, noQRMessage, noQRSub);
            qrForm.getChildren().add(noQRSection);
        }
        
        return qrForm;
    }
    
    /**
     * Handle place order button click
     */
    private static void handlePlaceOrder(VBox upiPaymentForm, CheckBox termsCheckbox) {
        // Validate terms agreement
        if (!termsCheckbox.isSelected()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Terms Agreement Required");
            alert.setHeaderText("Please accept terms");
            alert.setContentText("You must agree to the Terms of Service and Privacy Policy to proceed.");
            alert.showAndWait();
            return;
        }
        
        // Validate shipping address
        String streetAddress = "";
        String city = "";
        String state = "";
        String zipCode = "";
        String fullName = "";
        String phoneNumber = "";
        
        // Find address fields in the form
        for (javafx.scene.Node node : upiPaymentForm.getParent().getParent().getChildrenUnmodifiable()) {
            if (node instanceof VBox) {
                VBox section = (VBox) node;
                for (javafx.scene.Node child : section.getChildren()) {
                    if (child instanceof VBox) {
                        VBox fieldBox = (VBox) child;
                        for (javafx.scene.Node field : fieldBox.getChildren()) {
                            if (field instanceof TextField) {
                                TextField textField = (TextField) field;
                                String label = "";
                                // Find the label for this field
                                for (javafx.scene.Node labelNode : fieldBox.getChildren()) {
                                    if (labelNode instanceof Label) {
                                        label = ((Label) labelNode).getText();
                                        break;
                                    }
                                }
                                
                                if (label.contains("Full Name")) {
                                    fullName = textField.getText().trim();
                                } else if (label.contains("Phone Number")) {
                                    phoneNumber = textField.getText().trim();
                                } else if (label.contains("Street Address")) {
                                    streetAddress = textField.getText().trim();
                                } else if (label.contains("City")) {
                                    city = textField.getText().trim();
                                } else if (label.contains("State")) {
                                    state = textField.getText().trim();
                                } else if (label.contains("ZIP Code")) {
                                    zipCode = textField.getText().trim();
                                }
                            }
                        }
                    }
                }
            }
        }
        
        // Validate required address fields
        if (fullName.isEmpty() || streetAddress.isEmpty() || city.isEmpty() || state.isEmpty() || zipCode.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Shipping Address Required");
            alert.setHeaderText("Please complete your shipping address");
            alert.setContentText("All address fields are required to proceed with your order.");
            alert.showAndWait();
            return;
        }
        
        // Get transaction ID from UPI form
        String transactionId = extractTransactionId(upiPaymentForm);
        
        if (transactionId == null || transactionId.trim().isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Transaction ID Required");
            alert.setHeaderText("Payment verification needed");
            alert.setContentText("Please enter the transaction ID from your UPI payment.");
            alert.showAndWait();
            return;
        }
        
        // Create order data with comprehensive information
        OrderManagementData.OrderData orderData = new OrderManagementData.OrderData();
        
        // Set user information
        orderData.setUserEmail(FireBaseModel.email != null ? FireBaseModel.email : "guest@aerosense.com");
        orderData.setUserName(fullName.isEmpty() ? (FireBaseModel.name != null ? FireBaseModel.name : "Guest User") : fullName);
        orderData.setUserPhone(phoneNumber.isEmpty() ? "Not provided" : phoneNumber);
        
        // Set shipping address from validated form data
        OrderManagementData.ShippingAddress shippingAddress = createShippingAddressFromForm(fullName, streetAddress, city, state, zipCode);
        orderData.setShippingAddress(shippingAddress);
        
        // Set order items from cart with proper quantities
        List<OrderManagementData.OrderItem> orderItems = createOrderItemsFromCart();
        orderData.setItems(orderItems);
        
        // Calculate totals
        double subtotal = calculateOrderSubtotal();
        double deliveryCharge = 0.0; // Standard delivery is free
        double tax = subtotal * 0.08; // 8% tax
        double totalAmount = subtotal + deliveryCharge + tax;
        
        orderData.setSubtotal(subtotal);
        orderData.setDeliveryCharge(deliveryCharge);
        orderData.setTax(tax);
        orderData.setTotalAmount(totalAmount);
        
        // Set payment information
        orderData.setPaymentMethod("upi");
        orderData.setTransactionId(transactionId);
        
        // Create order in database
        String orderId = OrderManagementData.createOrder(orderData);
        
        if (orderId != null) {
            // Store user address in Firebase for future orders
            storeUserAddressInFirebase(fullName, streetAddress, city, state, zipCode);
            
            // Clear cart after successful order
            FireBaseModel.clearCart();
            
            // Show success message with order details
            Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
            successAlert.setTitle("Order Placed Successfully!");
            successAlert.setHeaderText("Thank you for your order");
            successAlert.setContentText("Your order " + orderId + " has been placed successfully.\n\n" +
                "Order Details:\n" +
                "• Total Amount: ₹" + String.format("%.2f", totalAmount) + "\n" +
                "• Items: " + orderItems.size() + " products\n" +
                "• Status: Processing\n\n" +
                "You will receive a confirmation email shortly.");
            successAlert.showAndWait();
            
            // Navigate to order success page or back to home
            // You might want to implement this navigation
            
        } else {
            Alert errorAlert = new Alert(Alert.AlertType.ERROR);
            errorAlert.setTitle("Order Failed");
            errorAlert.setHeaderText("Could not place order");
            errorAlert.setContentText("There was an error processing your order. Please try again.");
            errorAlert.showAndWait();
        }
    }
    
    /**
     * Extract transaction ID from UPI payment form
     */
    private static String extractTransactionId(VBox upiPaymentForm) {
        // Find the transaction ID text field in the UPI form
        for (javafx.scene.Node node : upiPaymentForm.getChildren()) {
            if (node instanceof VBox) {
                VBox section = (VBox) node;
                for (javafx.scene.Node child : section.getChildren()) {
                    if (child instanceof TextField) {
                        TextField field = (TextField) child;
                        if (field.getPromptText() != null && 
                            (field.getPromptText().contains("Transaction ID") || 
                             field.getPromptText().contains("Reference Number"))) {
                            String transactionId = field.getText().trim();
                            System.out.println("Extracted transaction ID: " + transactionId);
                            return transactionId;
                        }
                    }
                }
            }
        }
        System.out.println("No transaction ID field found in UPI form");
        return null;
    }
    
    /**
     * Create shipping address from form (placeholder - you'll need to implement form capture)
     */
    private static OrderManagementData.ShippingAddress createShippingAddressFromForm(String fullName, String streetAddress, String city, String state, String zipCode) {
        OrderManagementData.ShippingAddress address = new OrderManagementData.ShippingAddress();
        
        address.setFullName(fullName);
        address.setAddressLine1(streetAddress);
        address.setAddressLine2("");
        address.setCity(city);
        address.setState(state);
        address.setZipCode(zipCode);
        address.setCountry("India");
        
        // Store address in Firebase for the user
        storeUserAddressInFirebase(fullName, streetAddress, city, state, zipCode);
        
        return address;
    }
    
    /**
     * Stores user address in Firebase
     */
    private static void storeUserAddressInFirebase(String fullName, String addressLine1, String city, String state, String zipCode) {
        try {
            // Get current user's email
            String userEmail = FireBaseModel.email;
            if (userEmail != null) {
                // Create address string
                String fullAddress = addressLine1 + ", " + city + ", " + state + " " + zipCode;
                
                // Store in Firebase users collection
                com.google.cloud.firestore.Firestore db = com.aerosense.dao.Firebaseinit.db;
                if (db != null) {
                    try {
                        db.collection("users").document(userEmail).update("address", fullAddress).get();
                        System.out.println("Address stored successfully for user: " + userEmail);
                    } catch (Exception e) {
                        System.out.println("Error storing address: " + e.getMessage());
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error storing address in Firebase: " + e.getMessage());
        }
    }
    
    /**
     * Create order items from current cart
     */
    private static List<OrderManagementData.OrderItem> createOrderItemsFromCart() {
        List<OrderManagementData.OrderItem> orderItems = new ArrayList<>();
        
        if (FireBaseModel.quantityList != null && !FireBaseModel.quantityList.isEmpty()) {
            List<QueryDocumentSnapshot> documents = FireBaseModel.documentsFirebase;
            
            // Count quantities for each product
            Map<String, Integer> productQuantities = new HashMap<>();
            for (String cartProductIndex : FireBaseModel.quantityList) {
                productQuantities.put(cartProductIndex, productQuantities.getOrDefault(cartProductIndex, 0) + 1);
            }
            
            // Create order items with proper quantities
            for (Map.Entry<String, Integer> entry : productQuantities.entrySet()) {
                String productIndex = entry.getKey();
                int quantity = entry.getValue();
                
                for (int i = 0; i < FireBaseModel.productCount; i++) {
                    QueryDocumentSnapshot document = documents.get(i);
                    String docProductIndex = document.getString("index");
                    
                    if (productIndex.equals(docProductIndex)) {
                        OrderManagementData.OrderItem item = new OrderManagementData.OrderItem();
                        item.setProductId(productIndex);
                        item.setProductName(document.getString("productName") != null ? document.getString("productName") : "Unknown Product");
                        item.setProductDescription(document.getString("productDescription") != null ? document.getString("productDescription") : "No description available");
                        item.setQuantity(quantity);
                        
                        String priceStr = document.getString("productPrice");
                        double price = 0.0;
                        try {
                            if (priceStr != null) {
                                // Remove currency symbol and parse price
                                String cleanPrice = priceStr.replaceAll("[₹\\s,]", "");
                                price = Double.parseDouble(cleanPrice);
                            }
                        } catch (NumberFormatException e) {
                            System.err.println("Error parsing price: " + priceStr);
                            price = 0.0;
                        }
                        
                        item.setUnitPrice(price);
                        item.setTotalPrice(price * quantity);
                        
                        orderItems.add(item);
                        break;
                    }
                }
            }
        }
        
        return orderItems;
    }
    
    /**
     * Calculate order subtotal from cart items
     */
    private static double calculateOrderSubtotal() {
        double subtotal = 0.0;
        
        if (FireBaseModel.quantityList != null && !FireBaseModel.quantityList.isEmpty()) {
            List<QueryDocumentSnapshot> documents = FireBaseModel.documentsFirebase;
            
            // Count quantities for each product
            Map<String, Integer> productQuantities = new HashMap<>();
            for (String cartProductIndex : FireBaseModel.quantityList) {
                productQuantities.put(cartProductIndex, productQuantities.getOrDefault(cartProductIndex, 0) + 1);
            }
            
            // Calculate subtotal with quantities
            for (Map.Entry<String, Integer> entry : productQuantities.entrySet()) {
                String productIndex = entry.getKey();
                int quantity = entry.getValue();
                
                for (int i = 0; i < FireBaseModel.productCount; i++) {
                    QueryDocumentSnapshot document = documents.get(i);
                    String docProductIndex = document.getString("index");
                    
                    if (productIndex.equals(docProductIndex)) {
                        String priceStr = document.getString("productPrice");
                        try {
                            if (priceStr != null) {
                                // Remove currency symbol and parse price
                                String cleanPrice = priceStr.replaceAll("[₹\\s,]", "");
                                double price = Double.parseDouble(cleanPrice);
                                subtotal += price * quantity;
                            }
                        } catch (NumberFormatException e) {
                            System.err.println("Error parsing price: " + priceStr);
                        }
                        break;
                    }
                }
            }
        }
        
        return subtotal;
    }
    
    /**
     * Creates a QR code placeholder when image loading fails
     */
    private static void createQRPlaceholder(VBox qrCodeBox, String qrUrl) {
        // Clear existing children
        qrCodeBox.getChildren().clear();
        
        // Create a placeholder QR code representation
        VBox qrCodeDisplay = new VBox(2);
        qrCodeDisplay.setAlignment(Pos.CENTER);
        qrCodeDisplay.setPrefSize(150, 150);
        qrCodeDisplay.setStyle("-fx-background-color: #FFFFFF; -fx-border-color: #000000; -fx-border-width: 1;");
        
        // Create QR code pattern (simplified representation)
        for (int i = 0; i < 25; i++) {
            HBox row = new HBox(1);
            row.setAlignment(Pos.CENTER);
            for (int j = 0; j < 25; j++) {
                Rectangle pixel = new Rectangle(5, 5);
                // Create a pattern that looks like a QR code
                if ((i < 3 && j < 3) || (i < 3 && j >= 22) || (i >= 22 && j < 3) || 
                    (i % 2 == 0 && j % 2 == 0) || (i == 12 && j > 8 && j < 17) || 
                    (j == 12 && i > 8 && i < 17)) {
                    pixel.setFill(Color.BLACK);
                } else {
                    pixel.setFill(Color.WHITE);
                }
                row.getChildren().add(pixel);
            }
            qrCodeDisplay.getChildren().add(row);
        }
        
        Label qrInstructions = new Label("Scan to Pay");
        qrInstructions.setFont(Font.font("System", FontWeight.BOLD, 12));
        qrInstructions.setTextFill(Color.web("#2D3748"));
        
        // If QR URL is provided, show it
        if (qrUrl.length() > 0) {
            String displayUrl = qrUrl.length() > 40 ? qrUrl.substring(0, 40) + "..." : qrUrl;
            Label qrUrlLabel = new Label("Payment Link: " + displayUrl);
            qrUrlLabel.setFont(Font.font("System", FontWeight.NORMAL, 10));
            qrUrlLabel.setTextFill(Color.web("#4A5568"));
            qrUrlLabel.setWrapText(true);
            qrUrlLabel.setMaxWidth(180);
            qrCodeBox.getChildren().addAll(qrCodeDisplay, qrInstructions, qrUrlLabel);
        } else {
            qrCodeBox.getChildren().addAll(qrCodeDisplay, qrInstructions);
        }
    }

    /**
     * Validates that all required address fields are filled
     */
    private static boolean validateAddressFields() {
        try {
            // Get values directly from form fields
            String streetAddress = streetAddressField != null ? streetAddressField.getText().trim() : "";
            String city = cityField != null ? cityField.getText().trim() : "";
            String state = stateField != null ? stateField.getText().trim() : "";
            String zipCode = zipCodeField != null ? zipCodeField.getText().trim() : "";
            
            // Validate required fields
            if (streetAddress.isEmpty() || city.isEmpty() || state.isEmpty() || zipCode.isEmpty()) {
                System.out.println("Address validation failed:");
                System.out.println("Street Address: '" + streetAddress + "'");
                System.out.println("City: '" + city + "'");
                System.out.println("State: '" + state + "'");
                System.out.println("ZIP Code: '" + zipCode + "'");
                return false;
            }
            
            System.out.println("Address validation passed");
            return true;
        } catch (Exception e) {
            System.err.println("Error validating address fields: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Extracts form data from the shipping address section
     */
    private static Map<String, String> extractAddressFormData() {
        Map<String, String> formData = new HashMap<>();
        
        try {
            // Get values directly from form fields
            String streetAddress = streetAddressField != null ? streetAddressField.getText().trim() : "";
            String city = cityField != null ? cityField.getText().trim() : "";
            String state = stateField != null ? stateField.getText().trim() : "";
            String zipCode = zipCodeField != null ? zipCodeField.getText().trim() : "";
            String phoneNumber = phoneNumberField != null ? phoneNumberField.getText().trim() : "";
            
            formData.put("streetAddress", streetAddress);
            formData.put("city", city);
            formData.put("state", state);
            formData.put("zipCode", zipCode);
            formData.put("phoneNumber", phoneNumber);
            
            System.out.println("Form data extracted:");
            System.out.println("Street Address: '" + streetAddress + "'");
            System.out.println("City: '" + city + "'");
            System.out.println("State: '" + state + "'");
            System.out.println("ZIP Code: '" + zipCode + "'");
            System.out.println("Phone Number: '" + phoneNumber + "'");
            
        } catch (Exception e) {
            System.err.println("Error extracting form data: " + e.getMessage());
        }
        
        return formData;
    }
    
    /**
     * Processes the order and saves it to Firebase
     */
    private static void processOrder(Runnable navigateToHome) {
        try {
            System.out.println("=== STARTING ORDER PROCESSING ===");
            
            // Extract form data
            Map<String, String> formData = extractAddressFormData();
            System.out.println("Form data extracted: " + formData);
            
            // Create order data with comprehensive information
            OrderManagementData.OrderData orderData = new OrderManagementData.OrderData();
            
            // Set user information from Firebase model
            String userEmail = FireBaseModel.email != null ? FireBaseModel.email : "guest@aerosense.com";
            String userName = FireBaseModel.name != null ? FireBaseModel.name : "Guest User";
            String userPhone = formData.get("phoneNumber").isEmpty() ? "Not provided" : formData.get("phoneNumber");
            
            orderData.setUserEmail(userEmail);
            orderData.setUserName(userName);
            orderData.setUserPhone(userPhone);
            
            System.out.println("User info set - Email: " + userEmail + ", Name: " + userName + ", Phone: " + userPhone);
            
            // Set shipping address from form data
            OrderManagementData.ShippingAddress shippingAddress = createShippingAddressFromForm(
                userName,
                formData.get("streetAddress"),
                formData.get("city"),
                formData.get("state"),
                formData.get("zipCode")
            );
            orderData.setShippingAddress(shippingAddress);
            System.out.println("Shipping address set: " + formData.get("streetAddress") + ", " + formData.get("city"));
            
            // Set order items from cart
            List<OrderManagementData.OrderItem> orderItems = createOrderItemsFromCart();
            orderData.setItems(orderItems);
            System.out.println("Order items set: " + orderItems.size() + " items");
            
            // Calculate totals
            double subtotal = calculateOrderSubtotal();
            double deliveryCharge = 0.0; // Standard delivery is free
            double tax = subtotal * 0.08; // 8% tax
            double totalAmount = subtotal + deliveryCharge + tax;
            
            orderData.setSubtotal(subtotal);
            orderData.setDeliveryCharge(deliveryCharge);
            orderData.setTax(tax);
            orderData.setTotalAmount(totalAmount);
            
            System.out.println("Order totals calculated - Subtotal: " + subtotal + ", Tax: " + tax + ", Total: " + totalAmount);
            
            // Set payment information - Extract transaction ID from UPI form
            orderData.setPaymentMethod("upi");
            
            // Try to find the UPI payment form in the current scene
            // This is a simplified approach - in a real implementation, you'd need to pass the form reference
            // For now, we'll set it to PENDING and let the user enter it in the UPI form
            String transactionId = "PENDING"; // Default value
            try {
                // Look for the UPI payment form in the current scene
                // This is a simplified approach - in a real implementation, you'd need to pass the form reference
                // For now, we'll set it to PENDING and let the user enter it in the UPI form
                transactionId = "PENDING - Enter in UPI form";
            } catch (Exception e) {
                System.err.println("Could not extract transaction ID: " + e.getMessage());
                transactionId = "PENDING";
            }
            
            orderData.setTransactionId(transactionId);
            System.out.println("Payment info set - Method: UPI, Transaction ID: " + transactionId);
            
            // Create order in database
            String orderId = OrderManagementData.createOrder(orderData);
            
            if (orderId != null) {
                System.out.println("Order created successfully with ID: " + orderId);
                
                // Clear cart after successful order
                FireBaseModel.clearCart();
                
                // Show success message
                Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
                successAlert.setTitle("Order Placed Successfully!");
                successAlert.setHeaderText("Thank you for your order");
                successAlert.setContentText("Your order " + orderId + " has been placed successfully.\n\n" +
                    "Order Details:\n" +
                    "• Total Amount: ₹" + String.format("%.2f", totalAmount) + "\n" +
                    "• Items: " + orderItems.size() + " products\n" +
                    "• Status: Processing\n\n" +
                    "You will receive a confirmation email shortly.");
                successAlert.showAndWait();
                
                // Navigate to home page
                navigateToHome.run();
                
            } else {
                System.err.println("Failed to create order");
                Alert errorAlert = new Alert(Alert.AlertType.ERROR);
                errorAlert.setTitle("Order Failed");
                errorAlert.setHeaderText("Could not place order");
                errorAlert.setContentText("There was an error processing your order. Please try again.");
                errorAlert.showAndWait();
            }
            
        } catch (Exception e) {
            System.err.println("Error processing order: " + e.getMessage());
            e.printStackTrace();
            Alert errorAlert = new Alert(Alert.AlertType.ERROR);
            errorAlert.setTitle("Order Failed");
            errorAlert.setHeaderText("Error processing order");
            errorAlert.setContentText("An unexpected error occurred. Please try again.");
            errorAlert.showAndWait();
        }
    }

    /**
     * Find UPI payment form in the scene
     */
    private static VBox findUPIPaymentForm(Parent root) {
        if (root instanceof VBox) {
            VBox vbox = (VBox) root;
            for (javafx.scene.Node child : vbox.getChildren()) {
                if (child instanceof VBox) {
                    VBox childVBox = (VBox) child;
                    // Check if this VBox contains the QR payment form
                    for (javafx.scene.Node grandChild : childVBox.getChildren()) {
                        if (grandChild instanceof VBox) {
                            VBox grandChildVBox = (VBox) grandChild;
                            // Look for the QR code box or transaction ID field
                            for (javafx.scene.Node greatGrandChild : grandChildVBox.getChildren()) {
                                if (greatGrandChild instanceof TextField) {
                                    TextField field = (TextField) greatGrandChild;
                                    if (field.getPromptText() != null && 
                                        (field.getPromptText().contains("Transaction ID") || 
                                         field.getPromptText().contains("Reference Number"))) {
                                        return grandChildVBox; // This is the UPI payment form
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        return null;
    }
    
    /**
     * Find terms checkbox in the scene
     */
    private static CheckBox findTermsCheckbox(Parent root) {
        if (root instanceof VBox) {
            VBox vbox = (VBox) root;
            for (javafx.scene.Node child : vbox.getChildren()) {
                if (child instanceof CheckBox) {
                    CheckBox checkbox = (CheckBox) child;
                    if (checkbox.getText() != null && 
                        checkbox.getText().contains("Terms of Service")) {
                        return checkbox;
                    }
                } else if (child instanceof VBox) {
                    CheckBox found = findTermsCheckbox((VBox) child);
                    if (found != null) {
                        return found;
                    }
                }
            }
        }
        return null;
    }
}