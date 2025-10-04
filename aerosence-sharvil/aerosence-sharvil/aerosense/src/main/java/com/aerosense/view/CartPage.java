package com.aerosense.view;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.aerosense.dao.CartData;
import com.aerosense.model.FireBaseModel;
import com.aerosense.model.ShopPageModel;
import com.google.cloud.firestore.QueryDocumentSnapshot;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.ToggleGroup;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class CartPage {
    Stage cartStage;
    Scene checkoutScene, homePageScene,cartScene;
    
    // Add fields to track pricing
    private double subtotal = 0.0;
    private double deliveryCost = 0.0;
    private boolean isFastDelivery = false;
    private Label subtotalValueLabel;
    private Label deliveryCostLabel;
    private Label totalCostLabel;
    private Text cartItemCountText; // Reference to cart item count text for dynamic updates
    private Map<String, Integer> itemQuantities = new HashMap<>(); // Track quantities for each item

    public void setHomePageScene(Scene homePageScene) {
        this.homePageScene = homePageScene;
    }
    void initilizeCheckOut(){
        CheckOut checkOut = new CheckOut();
        checkOut.setCheckOutStage(cartStage);
        
        // Pass cart data to checkout
        checkOut.setCartData(itemQuantities);
        
        VBox vBox=checkOut.createCheckoutUI(this::handleBack);
        checkoutScene=new Scene(vBox,1440,830);
        cartStage.setScene(checkoutScene);
        checkOut.setHomScene(homePageScene);

    }
    void handleBack(){
        cartStage.setScene(cartScene);
    }
    public void setcartStage(Stage cartStage) {
         this.cartStage = cartStage;
        // this.cartStage.setScene(cartScene);
        // this.cartStage.show();
    }

    public void setCartScene(Scene cartScene) {
         this.cartScene = cartScene;
        // this.cartStage.setScene(cartScene);
        // this.cartStage.show();
    }

    // Method to calculate subtotal from cart items
    private double calculateSubtotal() {
        double total = 0.0;
        
        // Get cart items and calculate total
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
                            total += price * quantity;
                        } catch (NumberFormatException e) {
                            System.err.println("Error parsing price: " + productPriceStr);
                        }
                    }
                    break;
                }
            }
        }
        
        return total;
    }
    
    // Method to update all price displays
    private void updatePriceDisplay() {
        subtotal = calculateSubtotal();
        deliveryCost = isFastDelivery ? 40.0 : 0.0;
        double total = subtotal + deliveryCost;
        
        if (subtotalValueLabel != null) {
            subtotalValueLabel.setText(String.format("₹ %.2f", subtotal));
        }
        if (deliveryCostLabel != null) {
            deliveryCostLabel.setText(String.format("₹ %.2f", deliveryCost));
        }
        if (totalCostLabel != null) {
            totalCostLabel.setText(String.format("₹ %.2f", total));
        }
    }
    
    // Public method to refresh cart totals (can be called when items are added/removed)
    public void refreshCartTotals() {
        updatePriceDisplay();
    }
    
    // Method to update checkout button state based on cart status
    private void updateCheckoutButtonState(Button checkoutButton) {
        boolean isEmpty = FireBaseModel.quantityList.isEmpty();
        
        if (isEmpty) {
            checkoutButton.setStyle("-fx-background-color: #6b7280;" +
                "-fx-text-fill: white; -fx-background-radius: 8; -fx-opacity: 0.6;");
            checkoutButton.setText("Cart Empty - Add Items");
        } else {
            checkoutButton.setStyle("-fx-background-color: linear-gradient(to right,#3e5ad6ff, #8e48d3ff);" +
                "-fx-text-fill: white; -fx-background-radius: 8; -fx-opacity: 1.0;");
            checkoutButton.setText("Proceed to Checkout");
        }
    }
    
    // Method to update cart item count text
    private void updateCartItemCount() {
        if (cartItemCountText != null) {
            cartItemCountText.setText("Cart Items (" + FireBaseModel.quantityList.size() + "):");
        }
        System.out.println("Cart item count updated: " + FireBaseModel.quantityList.size() + " items");
    }
    
    // Enhanced method to add save for later functionality
    public void saveForLater(String productIndex, String productName) {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Save for Later");
        confirmAlert.setHeaderText("Move to wishlist?");
        confirmAlert.setContentText("Move " + productName + " to your wishlist for later purchase?");
        
        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                // Remove from cart
                FireBaseModel.quantityList.remove(productIndex);
                itemQuantities.remove(productIndex);
                
                // Here you would implement wishlist functionality
                // For now, just show a message
                Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
                successAlert.setTitle("Saved for Later");
                successAlert.setHeaderText("Item moved to wishlist");
                successAlert.setContentText(productName + " has been moved to your wishlist.");
                successAlert.showAndWait();
                
                updatePriceDisplay();
                updateCartItemCount();
            }
        });
    }


    VBox orderSummaryBox() {

        VBox orderSummaryBox = new VBox(20);
        orderSummaryBox.setPadding(new Insets(20, 20, 20, 20));
        // orderSummaryBox.setStyle("-fx-max-width:300; -fx-max-height:500;");
        orderSummaryBox.setPrefWidth(350);
        orderSummaryBox.setPrefHeight(450);
        orderSummaryBox.setMaxHeight(Region.USE_PREF_SIZE);
        orderSummaryBox.setMinHeight(Region.USE_PREF_SIZE);
        orderSummaryBox.setStyle("-fx-background-color: white; -fx-background-radius: 10;");
        orderSummaryBox.setAlignment(Pos.TOP_LEFT);

        DropShadow shadow = new DropShadow();
        shadow.setRadius(8);
        shadow.setColor(Color.rgb(0, 0, 0, 0.15));
        orderSummaryBox.setEffect(shadow);

        Label title = new Label("Order Summary");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        // title.setPadding(new Insets(0, 0, 10, 0));

        HBox subtotalBox = new HBox();

        Label subtotalLabel = new Label("Subtotal");
        subtotalValueLabel = new Label("₹ 0.00");
        subtotalLabel.setMaxWidth(Double.MAX_VALUE);

        subtotalValueLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        HBox.setHgrow(subtotalLabel, Priority.ALWAYS);
        subtotalBox.getChildren().addAll(subtotalLabel, subtotalValueLabel);

        Label deliveryOption = new Label("Delivery Options");
        deliveryOption.setFont(Font.font("Arial", FontWeight.NORMAL, 13));

        RadioButton normalDelivery = new RadioButton("Standard (1-2 days) - Free");
        normalDelivery.setTextFill(Color.GREEN);
        normalDelivery.setFont(Font.font("Arial", FontWeight.MEDIUM, 11));
        normalDelivery.setSelected(true); // Default selection

        RadioButton fastDelivery = new RadioButton("Fast (10 mins) - ₹ 40");
        fastDelivery.setTextFill(Color.RED);
        fastDelivery.setFont(Font.font("Arial", FontWeight.MEDIUM, 11));

        ToggleGroup deliveryGroup = new ToggleGroup();
        normalDelivery.setToggleGroup(deliveryGroup);
        fastDelivery.setToggleGroup(deliveryGroup);
        
        // Add listeners to update pricing when delivery option changes
        normalDelivery.setOnAction(e -> {
            isFastDelivery = false;
            updatePriceDisplay();
        });
        
        fastDelivery.setOnAction(e -> {
            isFastDelivery = true;
            updatePriceDisplay();
        });

        HBox hb = new HBox();
        Label delivery = new Label("Delivery");
        // delivery.setStyle("-fx-font-weight:bold");
        delivery.setMaxWidth(Double.MAX_VALUE);
        deliveryCostLabel = new Label("₹ 0.00");
        deliveryCostLabel.setStyle("-fx-font-weight:bold");
        HBox.setHgrow(delivery, Priority.ALWAYS);
        hb.getChildren().addAll(delivery, deliveryCostLabel);

        HBox hbox = new HBox();
        Label total = new Label("Total");
        total.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        total.setMaxWidth(Double.MAX_VALUE);
        totalCostLabel = new Label("₹ 0.00");
        totalCostLabel.setFont(Font.font("Arial", FontWeight.BOLD, 15));
        totalCostLabel.setStyle("-fx-font-weight:bold ; -fx-text-fill: green ; -fx-text-size: 20");
        HBox.setHgrow(total, Priority.ALWAYS);
        hbox.getChildren().addAll(total, totalCostLabel);

        Button checkoutButton = new Button("Proceed to Checkout");
        // Initial button styling - will be updated based on cart status
        updateCheckoutButtonState(checkoutButton);
        checkoutButton.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 14));
        checkoutButton.setPrefWidth(Double.MAX_VALUE);
        checkoutButton.setPrefHeight(40);
        checkoutButton.setAlignment(Pos.CENTER);
        checkoutButton.setOnAction(event -> {
            if (FireBaseModel.quantityList.isEmpty()) {
                // Show error message for empty cart
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Empty Cart");
                alert.setHeaderText("Cannot proceed to checkout");
                alert.setContentText("Your cart is empty. Please add items to your cart before proceeding to checkout.");
                alert.showAndWait();
            } else {
                initilizeCheckOut();
            }
        });

        orderSummaryBox.getChildren().addAll(title, subtotalBox, deliveryOption,
                normalDelivery, fastDelivery, hb,
                new Separator(), hbox, checkoutButton);
                
        // Initialize price display
        updatePriceDisplay();
        
        return orderSummaryBox;
    }

    
    public VBox createCartPage(Runnable backtoshop) {
        
        System.out.println("Cart view is starting...");
        System.out.println("DEBUG: Cart items in quantityList: " + FireBaseModel.quantityList);
        System.out.println("DEBUG: Number of items in cart: " + FireBaseModel.quantityList.size());
        
        Text cartItemsText = new Text("Cart Items (" + FireBaseModel.quantityList.size() + "):");
        cartItemsText.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        cartItemsText.setStyle("-fx-padding: 10 10 10 10;");
        cartItemsText.setWrappingWidth(300);
        
        // Store reference for updating
        this.cartItemCountText = cartItemsText;
        
        HBox.setHgrow(orderSummaryBox(), Priority.NEVER);
        
        VBox cartItems = new VBox(20, cartItemsText);
        cartItems.setStyle("-fx-background-color: transparent; -fx-padding: 10;");
        
        // Check if cart is empty
        if (FireBaseModel.quantityList.isEmpty()) {
            Label emptyCartLabel = new Label("Your cart is empty");
            emptyCartLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 16));
            emptyCartLabel.setTextFill(Color.GRAY);
            emptyCartLabel.setStyle("-fx-padding: 20;");
            cartItems.getChildren().add(emptyCartLabel);
        } else {
            // Only show items that are in the cart
            List<QueryDocumentSnapshot> documents = FireBaseModel.documentsFirebase;

            for (String cartProductIndex : FireBaseModel.quantityList) {
                for (int i = 0; i < FireBaseModel.productCount; i++) {
                    QueryDocumentSnapshot document = documents.get(i);
                    String productIndex = document.getString("index");
                    
                    // Only process if this product is in the cart
                    if (cartProductIndex.equals(productIndex)) {
                        String productName = document.getString("productName");
                        String productPrice = document.getString("productPrice");
                        String productDescription = document.getString("productDescription");

                        for (Map<String, Image> map : FireBaseModel.imageList) {
                            if (map.containsKey(productIndex)) {
                                System.out.println("Product found in cart: " + productName);
                                Image image = map.get(productIndex);
                                cartItems.getChildren().add(createCartItem(image, productDescription, productName, productPrice, productIndex));
                                break; // Found the image, no need to continue searching
                            }
                        }
                        break; // Found the product, no need to continue searching
                    }
                }
            }
        }
        
        cartItems.setStyle("-fx-background-color: transparent; -fx-padding: 10; -fx-spacing: 10;");
        
        ScrollPane scrollPane = new ScrollPane(cartItems);
        scrollPane.setFitToWidth(true);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.styleProperty().set("-fx-background-color: transparent;");
        
        scrollPane.setMaxHeight(Region.USE_PREF_SIZE);
        HBox root1 = new HBox(70, scrollPane, orderSummaryBox());
        root1.setStyle("-fx-padding: 50 50 50 50;-fx-background-color: transparent;");

        VBox root = new VBox();
        
        
         
        
        root.getChildren().addAll( ChatPage.createChatBotDashboard(backtoshop,"Cart"),root1);
        root.setAlignment(Pos.TOP_CENTER);
        root.setStyle(" -fx-background-color: transparent; ");
        return root;
        
    }

    // String title, String description, String currentPrice, String oldPrice,

    // quantity, String imageString

    private HBox createCartItem(Image nimage, String productDescription, String productName, String productPrice, String productIndex) {

        HBox card = new HBox(20);
        card.setPadding(new Insets(15));
        card.setStyle("-fx-background-color: transparent; -fx-border-radius: 10;-fx-background-radius: 10;");
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPrefWidth(650);
        card.setPrefHeight(130);

        DropShadow shadow = new DropShadow();
        shadow.setRadius(8);
        shadow.setColor(Color.rgb(0, 0, 0, 0.50));
        card.setEffect(shadow);

        Image image = nimage;
        ImageView imageView = new ImageView(image);
        imageView.setFitHeight(90);
        imageView.setFitWidth(90);
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);
        imageView.setStyle("-fx-background-color: transparent; -fx-border-radius: 10;-fx-background-radius: 10;");

        VBox infoBox = new VBox(5);
        Label titleLabel = new Label(productName);
        System.out.println("Product Name: " + ShopPageModel.mapList.get(0).get("productName"));
        titleLabel.setFont(Font.font("Arial", 16));
        Label descLabel = new Label(productDescription);
        descLabel.setFont(Font.font("Arial", 12));
        descLabel.setTextFill(Color.GRAY);

        HBox priceBox = new HBox(10);
        Label newPriceLabel = new Label("₹ " + productPrice);
        newPriceLabel.setTextFill(Color.web("#28a745"));
        newPriceLabel.setFont(Font.font(14));
       
        priceBox.getChildren().addAll(newPriceLabel);

        infoBox.getChildren().addAll(titleLabel, descLabel, priceBox);

       // Quantity Box
        HBox quantityBox = new HBox(5);
        
        // Initialize quantity from map or default to 1
        int initialQuantity = itemQuantities.getOrDefault(productIndex, 1);
        itemQuantities.put(productIndex, initialQuantity);
        
        int[] quantity = { initialQuantity };
        Button minusButton = new Button("-");
        Button plusButton = new Button("+");
        Label quantityLabel = new Label(String.valueOf(quantity[0]));

        // Parse the product price for calculations
        double itemPrice = 0.0;
        try {
            String cleanPrice = productPrice.replaceAll("[₹\\s,]", "");
            itemPrice = Double.parseDouble(cleanPrice);
        } catch (NumberFormatException e) {
            System.err.println("Error parsing price: " + productPrice);
            itemPrice = 0.0;
        }
        
        final double finalItemPrice = itemPrice;
        
        // Total label for this item
        Label totalLabel = new Label(String.format("₹ %.2f", finalItemPrice * quantity[0]));
        totalLabel.setFont(Font.font(14));
        totalLabel.setTextFill(Color.GREEN);

        minusButton.setOnAction(event -> {
            if (quantity[0] > 1) {
                quantity[0]--;
                quantityLabel.setText(String.valueOf(quantity[0]));
                totalLabel.setText(String.format("₹ %.2f", finalItemPrice * quantity[0]));
                itemQuantities.put(productIndex, quantity[0]); // Update quantity map
                
                // Update quantity in database
                String userEmail = FireBaseModel.email != null ? FireBaseModel.email : "guest@aerosense.com";
                CartData.updateCartItemQuantity(userEmail, productIndex, quantity[0]);
                
                updatePriceDisplay(); // Update cart totals
            }
        });

        plusButton.setOnAction(event -> {
            // Add maximum quantity validation
            if (quantity[0] < 10) { // Maximum 10 items per product
                quantity[0]++;
                quantityLabel.setText(String.valueOf(quantity[0]));
                totalLabel.setText(String.format("₹ %.2f", finalItemPrice * quantity[0]));
                itemQuantities.put(productIndex, quantity[0]); // Update quantity map
                
                // Update quantity in database
                String userEmail = FireBaseModel.email != null ? FireBaseModel.email : "guest@aerosense.com";
                CartData.updateCartItemQuantity(userEmail, productIndex, quantity[0]);
                
                updatePriceDisplay(); // Update cart totals
            } else {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Maximum Quantity");
                alert.setHeaderText("Quantity Limit Reached");
                alert.setContentText("Maximum 10 items allowed per product.");
                alert.showAndWait();
            }
        });

        minusButton.setPrefWidth(30);
        plusButton.setPrefWidth(30);

        quantityLabel.setFont(Font.font(14));
        quantityLabel.setMinWidth(20);
        quantityLabel.setAlignment(Pos.CENTER);
        quantityBox.getChildren().addAll(minusButton, quantityLabel, plusButton);

        Button removeButton = new Button("Remove");
        removeButton.setStyle("-fx-background-color: transparent; -fx-text-fill: red;");
        removeButton.setOnAction(event -> {
            // Show confirmation dialog
            Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
            confirmAlert.setTitle("Remove Item");
            confirmAlert.setHeaderText("Remove from cart?");
            confirmAlert.setContentText("Are you sure you want to remove " + productName + " from your cart?");
            
            confirmAlert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    // Remove from local cart
                    FireBaseModel.quantityList.remove(productIndex);
                    itemQuantities.remove(productIndex);
                    
                    // Remove from Firestore database
                    String userEmail = FireBaseModel.email != null ? FireBaseModel.email : "guest@aerosense.com";
                    boolean removed = CartData.removeCartItem(userEmail, productIndex);
                    
                    if (removed) {
                        System.out.println("Item removed from cart and database. Remaining items: " + FireBaseModel.quantityList.size());
                    } else {
                        System.err.println("Item removed from local cart but failed to remove from database");
                    }
                    
                    // Remove this card from the parent container
                    if (card.getParent() instanceof VBox) {
                        ((VBox) card.getParent()).getChildren().remove(card);
                        updatePriceDisplay(); // Update cart totals
                        
                        // Update cart item count text
                        updateCartItemCount();
                    }
                }
            });
        });
        
        // Save for Later button
        Button saveForLaterButton = new Button("Save for Later");
        saveForLaterButton.setStyle("-fx-background-color: transparent; -fx-text-fill: #3b82f6; -fx-underline: true;");
        saveForLaterButton.setOnAction(event -> {
            saveForLater(productIndex, productName);
            // Remove this card from the parent container after saving for later
            if (card.getParent() instanceof VBox) {
                ((VBox) card.getParent()).getChildren().remove(card);
                updatePriceDisplay();
                updateCartItemCount();
            }
        });
        
        VBox controlBox = new VBox(8, quantityBox, totalLabel, removeButton, saveForLaterButton);
        controlBox.setAlignment(Pos.CENTER_RIGHT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        card.getChildren().addAll( imageView,infoBox, spacer, controlBox);

        return card;
    }
}
