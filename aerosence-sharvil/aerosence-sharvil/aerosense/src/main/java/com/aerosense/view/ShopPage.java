package com.aerosense.view;

import java.util.List;
import java.util.Map;

import com.aerosense.dao.Pro;
import com.aerosense.dao.CartData;
import com.aerosense.model.FireBaseModel;

import com.google.cloud.firestore.QueryDocumentSnapshot;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.Border;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;

public class ShopPage {

     Stage shopPageStage;
     Scene shopPageScene,homePageScene, cartScene;
     private Label cartCountLabel; // Reference to cart count label for dynamic updates
    
    public void setHomePageScene(Scene homePageScene) {
        this.homePageScene = homePageScene;
    }

    // public Stage getShopPageStage() {
    //     return shopPageStage;
    // }
    public void setShopPageStage(Stage shopPageStage) {
        this.shopPageStage = shopPageStage;
    }
    // public Scene getShopPageScene() {
    //     return shopPageScene;
    // }

    public void setShopPageScene(Scene shopPageScene) {
        this.shopPageScene = shopPageScene;
    }

    
    public  VBox createShopPage(Runnable back) {
    
        //dashboard
        VBox dashboard = createShopDashboard(back);

        //Label
        HBox headerBox = new HBox();
        Label headerLabel = new Label("Smart Environmental Products");
        headerBox.getChildren().addAll(headerLabel);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        headerLabel.setFont(Font.font("System", FontWeight.BOLD, 28));

        //description
        HBox descriptionBox = new HBox();
        Label descriptionLabel = new Label("Products recommended based on current AQI: Moderate");
        descriptionBox.getChildren().addAll(descriptionLabel);
        descriptionBox.setAlignment(Pos.CENTER_LEFT);
        descriptionLabel.setFont(Font.font("System", FontWeight.NORMAL, 20));

        //header
        VBox headerVBox = new VBox();
        headerVBox.getChildren().addAll(headerBox, descriptionBox);
        headerVBox.setAlignment(Pos.CENTER_LEFT);
        headerVBox.setPadding(new Insets(20, 0, 30, 100));

        // Recommendation Card

        HBox recommedetionCard = createRecommendationCard();

        //product card
        GridPane productPane = new GridPane();
        productPane.setPadding(new Insets(0,20,0,20));
        productPane.setAlignment(Pos.CENTER);
        productPane.setHgap(20);
        productPane.setVgap(20);

         int column = 3; 
        int productCount;
          productCount = Pro.mapSize; 
        // Pro data = new Pro(); // Unused variable commented out
// List<Map<String,String>> dataList = data.getList(); // Unused variable commented out
List<QueryDocumentSnapshot> documents = FireBaseModel.documentsFirebase;

         for (int i = 0; i <productCount ; i++) {
            QueryDocumentSnapshot document = documents.get(i);
            String productName = document.getString("productName");
            String productPrice = document.getString("productPrice");
            String productDescription = document.getString("productDescription");
           
            String productIndex = document.getString("index");
            


            VBox productCard = ShopPage.createProductCard(productIndex,productName,productDescription,productPrice);
            
            int col = i % column;
            int row = i / column;
            productPane.add(productCard, col, row);
        }


        VBox finalBox = new VBox(dashboard, headerVBox, recommedetionCard,productPane);
        finalBox.setAlignment(Pos.TOP_CENTER);
        return finalBox;
    }
public static VBox createProductCard(String product, String productName, String productDescription, String productPrice) {
    
    VBox cardContainer = new VBox();
   
    cardContainer.setMaxSize(400, 600);
    cardContainer.setPadding(new Insets(24, 20, 24, 20));
    cardContainer.setSpacing(12);
    cardContainer.setAlignment(Pos.TOP_CENTER);
   
    BackgroundFill backgroundFill = new BackgroundFill(
        Color.WHITE, 
        new CornerRadii(12), 
        Insets.EMPTY
    );
    cardContainer.setBackground(new Background(backgroundFill));
    cardContainer.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 2);");
    
    // Create image container with loader
    VBox imageContainer = new VBox();
    imageContainer.setAlignment(Pos.CENTER);
    imageContainer.setPrefSize(50, 50);
    imageContainer.setMinSize(50, 50);
    imageContainer.setMaxSize(50, 50);
    
    // Create loader label
    Label loader = new Label("loading...");
    loader.setFont(Font.font("System", FontWeight.NORMAL, 24));
    loader.setTextFill(Color.rgb(107, 114, 128));
    loader.setAlignment(Pos.CENTER);
    
    // Initially show loader
    imageContainer.getChildren().add(loader);
    
    // Create ImageView
    ImageView productIcon = new ImageView();
    productIcon.setFitWidth(50);
    productIcon.preserveRatioProperty().set(true);
    
    // Load image asynchronously
    try {
        
        Image image = getmyImage(product);

        if(image != null) {
            productIcon.setImage(image);
            imageContainer.getChildren().clear();
            imageContainer.getChildren().add(productIcon);
            
            // Listen for image loading completion
            image.progressProperty().addListener((observable, oldValue, newValue) -> {
                if (newValue.doubleValue() >= 1.0) {
                    
                    javafx.application.Platform.runLater(() -> {
                        if (!image.isError()) {
                            productIcon.setImage(image);
                            imageContainer.getChildren().clear();
                            imageContainer.getChildren().add(productIcon);
                        } else {
                            // Image failed to load, show error placeholder
                            Label errorLabel = new Label("📦");
                            errorLabel.setFont(Font.font("System", FontWeight.NORMAL, 24));
                            errorLabel.setTextFill(Color.rgb(107, 114, 128));
                            errorLabel.setAlignment(Pos.CENTER);
                            imageContainer.getChildren().clear();
                            imageContainer.getChildren().add(errorLabel);
                        }
                    });
                }
            });
            
            // Handle immediate error case
            image.errorProperty().addListener((observable, oldValue, newValue) -> {
                if (newValue) {
                    javafx.application.Platform.runLater(() -> {
                        Label errorLabel = new Label("📦");
                        errorLabel.setFont(Font.font("System", FontWeight.NORMAL, 24));
                        errorLabel.setTextFill(Color.rgb(107, 114, 128));
                        errorLabel.setAlignment(Pos.CENTER);
                        imageContainer.getChildren().clear();
                        imageContainer.getChildren().add(errorLabel);
                    });
                }
            });
        } else {
            // Image is null, show error placeholder immediately
            Label errorLabel = new Label("📦");
            errorLabel.setFont(Font.font("System", FontWeight.NORMAL, 24));
            errorLabel.setTextFill(Color.rgb(107, 114, 128));
            errorLabel.setAlignment(Pos.CENTER);
            imageContainer.getChildren().clear();
            imageContainer.getChildren().add(errorLabel);
        }
        
    } catch (Exception e) {
        // Fallback for any exception during image creation
        Label errorLabel = new Label("📦");
        errorLabel.setFont(Font.font("System", FontWeight.NORMAL, 24));
        errorLabel.setTextFill(Color.rgb(107, 114, 128));
        errorLabel.setAlignment(Pos.CENTER);
        imageContainer.getChildren().clear();
        imageContainer.getChildren().add(errorLabel);
    }
    
    Label titleLabel = new Label(productName);
    titleLabel.setFont(Font.font("System", FontWeight.BOLD, 20));
    titleLabel.setTextFill(Color.rgb(17, 24, 39));
    titleLabel.setWrapText(false);
    titleLabel.setTextAlignment(TextAlignment.CENTER);
    titleLabel.setAlignment(Pos.CENTER);
    titleLabel.setPadding(new Insets(4, 0, 4, 0));
    
    Label descriptionLabel = new Label(productDescription);
    descriptionLabel.setFont(Font.font("System", FontWeight.NORMAL, 16));
    descriptionLabel.setTextFill(Color.rgb(107, 114, 128));
    descriptionLabel.setWrapText(true);
    descriptionLabel.setTextAlignment(TextAlignment.CENTER);
    descriptionLabel.setAlignment(Pos.CENTER);
    descriptionLabel.setMaxWidth(320);
    descriptionLabel.setLineSpacing(1);
    
    
    HBox priceContainer = new HBox();
    priceContainer.setAlignment(Pos.CENTER);
    priceContainer.setSpacing(0);
    priceContainer.setPadding(new Insets(0, 0, 0, 0));
    
    Label currentPrice = new Label("\u20B9 "+productPrice);
    currentPrice.setFont(Font.font("System", FontWeight.BOLD, 24));
    currentPrice.setTextFill(Color.rgb(34, 197, 94));
    
   
    
    priceContainer.getChildren().addAll(currentPrice);
    priceContainer.setAlignment(Pos.CENTER);
    
    
    Label recommendedBadge = new Label("Recommended");
    recommendedBadge.setFont(Font.font("System", FontWeight.BOLD, 13));
    recommendedBadge.setTextFill(Color.WHITE);
    recommendedBadge.setPadding(new Insets(4, 8, 4, 8));
    recommendedBadge.setAlignment(Pos.CENTER);
    
    BackgroundFill badgeBackground = new BackgroundFill(
        Color.rgb(251, 191, 36),
        new CornerRadii(12), 
        Insets.EMPTY
    );
    recommendedBadge.setBackground(new Background(badgeBackground));
    
   
    // Region spacer = new Region();
    // spacer.setPrefHeight(8);
    
    
    VBox deliveryOptions = new VBox();
    deliveryOptions.setAlignment(Pos.CENTER);
    deliveryOptions.setSpacing(3);
    deliveryOptions.setPadding(new Insets(4, 0, 12, 0));
    
    HBox fastDelivery = new HBox();
    fastDelivery.setAlignment(Pos.CENTER);
    fastDelivery.setSpacing(4);
    
    
    //Fast Delivery Text
    Label fastText = new Label("Fast Delivery: 2-4 hours "+"\u20B9 "+"40");
    fastText.setFont(Font.font("System", FontWeight.BOLD, 16));
    fastText.setTextFill(Color.rgb(239, 68, 68));
    
    fastDelivery.getChildren().addAll( fastText);
    fastDelivery.setAlignment(Pos.CENTER_LEFT);

    HBox standardDelivery = new HBox();
    
    standardDelivery.setSpacing(4);
    
    
    //Standard Delivery Text
    Label standardText = new Label("Standard: 1-2 days (Free)");
    standardText.setFont(Font.font("System", FontWeight.BOLD, 16));
    standardText.setTextFill(Color.rgb(34, 197, 94));
    
    standardDelivery.getChildren().addAll(standardText);
    standardDelivery.setAlignment(Pos.CENTER_LEFT);
    
    deliveryOptions.getChildren().addAll(fastDelivery, standardDelivery);
    
    // Add to cart button - exact dimensions and styling
    Button addToCartButton = new Button("+ Add to Cart");
    
    addToCartButton.setMinSize(350, 42);
    addToCartButton.setFont(Font.font("System", FontWeight.BOLD, 14));
    addToCartButton.setTextFill(Color.WHITE);
    
    
    LinearGradient buttonGradient = new LinearGradient(
        0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
        new Stop(0, Color.rgb(99, 102, 241)),
        new Stop(1, Color.rgb(147, 51, 234))
    );
    
    BackgroundFill buttonBackground = new BackgroundFill(
        buttonGradient, 
        new CornerRadii(8), 
        Insets.EMPTY
    );
    addToCartButton.setBackground(new Background(buttonBackground));
    addToCartButton.setBorder(Border.EMPTY);
    addToCartButton.setOpacity(0.9);
    
    
    addToCartButton.setOnMouseEntered(e -> {
        addToCartButton.setScaleY(1.05);
        addToCartButton.setScaleX(1.05);
        addToCartButton.setOpacity(1.0);
        
    });
    addToCartButton.setOnMouseExited(e -> {
        addToCartButton.setScaleY(1.0);
        addToCartButton.setScaleX(1.0);
          addToCartButton.setOpacity(0.9);
    });

 addToCartButton.setOnAction(event -> {
    if (FireBaseModel.quantityList.contains(product)) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Product Already in Cart");
        alert.setHeaderText("Duplicate Item");
        alert.setContentText("Product: " + productName + " is already in your cart.");
        alert.showAndWait();
        System.out.println("Product already in cart, skipping duplicate.");
    } else {
        // Add to local cart
        FireBaseModel.quantityList.add(product);
        
        // Save to Firestore database
        String userEmail = FireBaseModel.email != null ? FireBaseModel.email : "guest@aerosense.com";
        boolean saved = CartData.saveCartItem(
            userEmail, 
            product, 
            productName, 
            productPrice, 
            productDescription, 
            1 // default quantity
        );
        
        if (saved) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Product Added");
            alert.setHeaderText("Product added to cart");
            alert.setContentText("Product: " + productName + " has been added to your cart and saved.");
            alert.showAndWait();
            System.out.println("Product added to cart and saved to database. Total items: " + FireBaseModel.quantityList.size());
            
            // Update cart counter in UI
            ShopPage.updateCartCounterStatic();
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Save Error");
            alert.setHeaderText("Product added to cart but not saved");
            alert.setContentText("Product: " + productName + " was added to your cart but could not be saved to database.");
            alert.showAndWait();
            System.err.println("Product added to local cart but failed to save to database");
        }
    }
});

    
    cardContainer.getChildren().addAll(
        imageContainer,
        titleLabel,
        descriptionLabel,
        priceContainer,
        recommendedBadge,
        
        deliveryOptions,
        addToCartButton
    );
    cardContainer.setStyle("-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.15), 10, 0.3, 0, 4);");
    VBox main = new VBox(cardContainer);
    main.setPadding(new Insets(20,0,0,0));
    main.setOnMouseEntered(e->{
        main.setScaleX(1.05);
        main.setScaleY(1.05);
    });
    main.setOnMouseExited(e->{
        main.setScaleX(1.00);
        main.setScaleY(1.00);
    });

    return main;
}
    private static Image getmyImage(String product) {
        // Add null check for imageList
        if (FireBaseModel.imageList == null || FireBaseModel.imageList.isEmpty()) {
            System.out.println("Image list is null or empty");
            return null;
        }
        
        for (Map<String, Image> map : FireBaseModel.imageList) {
            if (map.containsKey(product)) {
                Image image = map.get(product);
                if (image != null) {
                    System.out.println("Found image for index " + product);
                    return image;
                } else {
                    System.out.println("Found null image for index " + product + " (no URL)");
                    return null;
                }
            }
        }
        
        System.out.println("Image not found for index " + product + ". Available indices: ");
        for (Map<String, Image> map : FireBaseModel.imageList) {
            for (String key : map.keySet()) {
                System.out.print(key + " ");
            }
        }
        System.out.println();
        return null;
    }

    public static HBox createRecommendationCard() {
    
    HBox mainContainer = new HBox();
    mainContainer.setPrefSize(1100, 120);
    mainContainer.setMaxSize(1100, 120);
    mainContainer.setMinHeight(100);
    mainContainer.setPadding(new Insets(10, 25, 20, 25));
    mainContainer.setSpacing(15);
   
    mainContainer.setAlignment(Pos.CENTER_LEFT);
    
//    LinearGradient gradient = new LinearGradient(
//         0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
//         new Stop(0, Color.rgb(99, 102, 241)),   
//         new Stop(1, Color.rgb(56, 189, 248))   
//    );
  LinearGradient gradient = new LinearGradient(
    0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
    new Stop(0, Color.web("#3B82F6")),  
    new Stop(1, Color.web("#22D3EE"))   
);
    
    BackgroundFill backgroundFill = new BackgroundFill(gradient,new CornerRadii(20),Insets.EMPTY
    );
    mainContainer.setBackground(new Background(backgroundFill));

     
    
    // content 
    VBox contentArea = new VBox();
    contentArea.setSpacing(8);
    contentArea.setAlignment(Pos.CENTER_LEFT);
    
    Label titleLabel = new Label("Recommended for Current Conditions");
    titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
    titleLabel.setTextFill(Color.WHITE);
    
    Label subtitleLabel = new Label("Based on moderate air quality, we recommend air purifiers and masks for sensitive individuals");
    subtitleLabel.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 14));
    subtitleLabel.setTextFill(Color.rgb(255, 255, 255, 0.8)); // Semi-transparent white
    subtitleLabel.setWrapText(true);
    subtitleLabel.setMaxWidth(650);
    
    contentArea.getChildren().addAll(titleLabel, subtitleLabel);
    
    mainContainer.getChildren().addAll( contentArea);
    
    return mainContainer;
}
    
public  VBox createShopDashboard(Runnable back) {
        VBox mainContainer = new VBox();

        HBox navBar = new HBox();
        navBar.setAlignment(Pos.CENTER_LEFT);
        navBar.setSpacing(300);
        
        navBar.setMinHeight(60);

        navBar.setStyle("-fx-background-color: linear-gradient(to right, #4169E1, #8A2BE2);");

        Button backCartButton = HomePage.createNavButton(0, "⟵", "Back to Dashboard");
        backCartButton.setOnAction(event -> {
            back.run();
        });
        

        Region spacer1Region = new Region();
        HBox.setHgrow(spacer1Region, Priority.ALWAYS);

        Label headLabel = new Label("🛒 AeroSense Shop");
        headLabel.setAlignment(Pos.CENTER);
        headLabel.setFont(Font.font("System", FontWeight.BOLD, 28));
        headLabel.setTextFill(Color.WHITE);
      
       

        //cart button
        //Button cartButton = HomePage.createNavButton(10, "🛒", "Cart(0)");

        Button button = new Button();
    
    HBox content = new HBox();
    content.setAlignment(Pos.CENTER);
    content.setSpacing(10);
    
    Label iconLabel = new Label("🛒");
    iconLabel.setTextFill(Color.WHITE);
    iconLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
    
    cartCountLabel = new Label("Cart(" + FireBaseModel.quantityList.size() + ")");
    cartCountLabel.setTextFill(Color.WHITE);
    cartCountLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
    
    content.getChildren().addAll(iconLabel, cartCountLabel);
    button.setGraphic(content);
    
    button.setStyle(
        "-fx-background-color: transparent; -fx-border-color: transparent; -fx-cursor: hand; -fx-padding: 8 12 8 12; "
    );
    
   
    button.setOnMouseEntered(e -> {
        iconLabel.setTextFill(Color.BLACK);
         cartCountLabel.setTextFill(Color.BLACK);
        button.setStyle(
            "-fx-background-color: rgba(255, 255, 255, 0.2); -fx-border-color: transparent; -fx-cursor: hand; -fx-padding: 8 12 8 12; -fx-background-radius: 6; "
        );
    });
    
    button.setOnMouseExited(e -> {
        iconLabel.setTextFill(Color.WHITE);
        cartCountLabel.setTextFill(Color.WHITE);
        button.setStyle(
            "-fx-background-color: transparent; -fx-border-color: transparent; -fx-cursor: hand; -fx-padding: 8 12 8 12;"
        );
    });

        
    button.setOnAction(event -> {
        initializeCartPage();
        shopPageStage.setScene(this.cartScene);

        });
        
        navBar.getChildren().addAll(backCartButton, headLabel, button);
        navBar.setAlignment(Pos.CENTER);

        mainContainer.getChildren().add(navBar);

        return mainContainer;
    }

    public  void initializeCartPage() {
        CartPage cartPage = new CartPage();
    
        cartPage.setcartStage(shopPageStage);
        VBox vBox = cartPage.createCartPage(this::handleBack);

        this.cartScene = new Scene(vBox, 1440, 830);
        cartPage.setCartScene(this.cartScene);
        cartPage.setHomePageScene(homePageScene);
    
    
    }


    void handleBack() {
        shopPageStage.setScene(shopPageScene);
    }
    
    // Method to update cart counter dynamically
    public void updateCartCounter() {
        if (cartCountLabel != null) {
            cartCountLabel.setText("Cart(" + FireBaseModel.quantityList.size() + ")");
            System.out.println("Cart counter updated: " + FireBaseModel.quantityList.size() + " items");
        }
    }
    
    // Static reference to the current ShopPage instance for updating cart counter
    private static ShopPage currentInstance;
    
    public static void updateCartCounterStatic() {
        if (currentInstance != null) {
            currentInstance.updateCartCounter();
        }
    }
    
    // Set current instance when creating shop page
    public void setAsCurrentInstance() {
        currentInstance = this;
    }
}
