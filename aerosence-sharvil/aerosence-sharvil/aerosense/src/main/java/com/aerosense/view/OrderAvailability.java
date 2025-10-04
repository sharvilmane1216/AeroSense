package com.aerosense.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.stage.Modality;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Circle;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.aerosense.dao.AddProductData;
import com.aerosense.dao.Pro;
import com.aerosense.model.ProductModel;


public class OrderAvailability {

    Stage orderAvailabilityStage;
    Scene orderAvailabilityScene;
    private List<ProductData> products;
    private VBox productsContainer;
    private String currentFilter = "all"; // Track current filter: "all", "inStock", "outOfStock", "lowStock"
    
    // Product data class
    public static class ProductData {
        private String name;
        private String description;
        private String category;
        private String price;
        private String totalStock;
        private String imagePath;

        public ProductData(String name, String description, String category, String price, String totalStock) {
            this(name, description, category, price, totalStock, null);
        }
        
        public ProductData(String name, String description, String category, String price, String totalStock, String imagePath) {
            this.name = name;
            this.description = description;
            this.category = category;
            this.price = price;
            this.totalStock = totalStock;
            this.imagePath = imagePath;
        }
        
        // Getters
        public String getName() { return name; }
        public String getDescription() { return description; }
        public String getCategory() { return category; }
        public String getPrice() { return price; }
        public String getTotalStock() { return totalStock; }
        public String getImagePath() { return imagePath; }
    }
    
    public OrderAvailability() {
        initializeProducts();
    }
    
    public void setorderAvailabilityStage(Stage orderAvailabilityStage) {
        this.orderAvailabilityStage = orderAvailabilityStage;
    }

    public void orderAvailabilityScene(Scene orderAvailabilityScene) {
        this.orderAvailabilityScene = orderAvailabilityScene;
    }

    void handleBack() {
        orderAvailabilityStage.setScene(orderAvailabilityScene);
    }
    
    void initializeProfilePage() {
        AdminProfilePage profilePage = new AdminProfilePage();
        profilePage.setCurrentStage(orderAvailabilityStage); // Set stage for navigation
        VBox profileVBox = profilePage.createProfilePage(this::handleBackFromProfile, this::handleSignOut);
        profileVBox.setMinHeight(830);
        VBox.setVgrow(profileVBox, Priority.ALWAYS);
        ScrollPane profileScrollPane = new ScrollPane(profileVBox);
        profileScrollPane.setFitToWidth(true);
        
        Scene profileScene = new Scene(profileScrollPane, 1440, 830);
        orderAvailabilityStage.setScene(profileScene);
    }
    
    void handleBackFromProfile() {
        // Navigate back to orders page from profile
        initilizeOrdersPage();
    }
    
    void initializeProfilePageFromInventory() {
        AdminProfilePage profilePage = new AdminProfilePage();
        profilePage.setCurrentStage(orderAvailabilityStage); // Set stage for navigation
        VBox profileVBox = profilePage.createProfilePage(this::handleBackFromProfileToInventory, this::handleSignOut);
        profileVBox.setMinHeight(830);
        VBox.setVgrow(profileVBox, Priority.ALWAYS);
        ScrollPane profileScrollPane = new ScrollPane(profileVBox);
        profileScrollPane.setFitToWidth(true);
        
        Scene profileScene = new Scene(profileScrollPane, 1440, 830);
        orderAvailabilityStage.setScene(profileScene);
    }
    
    void handleBackFromProfileToInventory() {
        // Navigate back to inventory page from profile
        orderAvailabilityStage.setScene(orderAvailabilityScene);
    }
    
    
    void handleSignOut() {
        // Create a new SignInPage and navigate to it
        try {
            SignInPage signInPage = new SignInPage();
            signInPage.start(orderAvailabilityStage);
        } catch (Exception e) {
            // If there's an error, just close the application
            System.out.println("Error during sign out: " + e.getMessage());
            orderAvailabilityStage.close();
        }
    }
    
    private void initializeProducts() {
        products = new ArrayList<>();
        Pro data = new Pro();
        List<Map<String, String>> dataList = data.getList();
        for(int i = 0; i < Pro.mapSize; i++) {
            Map<String, String> productData = dataList.get(i);
            
            // Debug: Print the data being fetched
            System.out.println("Product " + i + " Data:");
            System.out.println("  Name: " + productData.get("productName"));
            System.out.println("  Description: " + productData.get("productDescription"));
            System.out.println("  Category: " + productData.get("productCategory"));
            System.out.println("  Price: " + productData.get("productPrice"));
            System.out.println("  Stock: " + productData.get("totalStock"));
            System.out.println("  All keys: " + productData.keySet());
            System.out.println("-----------------------------");
            
            products.add(new ProductData(
                productData.get("productName"),
                productData.get("productDescription"), 
                productData.get("productCategory"), 
                ("\u20B9"+productData.get("productPrice")),
                productData.get("totalStock")
            ));
        }
    }
    
    private void showAddProductDialog() {
        Stage dialogStage = new Stage();
        dialogStage.initModality(Modality.APPLICATION_MODAL);
        dialogStage.initOwner(orderAvailabilityStage);
        dialogStage.setTitle("Add New Product");
        dialogStage.setResizable(false);
        
        VBox dialogContent = new VBox(20);
        dialogContent.setPadding(new Insets(30));
        dialogContent.setStyle("-fx-background-color: linear-gradient(to bottom right, #0f172a, #1e293b);");
        
        // Title
        Label titleLabel = new Label("Add New Product");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 24));
        titleLabel.setTextFill(Color.WHITE);
        titleLabel.setAlignment(Pos.CENTER);
        
        // Form fields
        GridPane formGrid = new GridPane();
        formGrid.setHgap(15);
        formGrid.setVgap(15);
        formGrid.setAlignment(Pos.CENTER);
        
        // Product Name
        Label nameLabel = new Label("Product Name:");
        nameLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));
        nameLabel.setTextFill(Color.web("#94a3b8"));
        TextField nameField = createStyledTextField("Enter product name");
        
        // Product Description
        Label descriptionLabel = new Label("Description:");
        descriptionLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));
        descriptionLabel.setTextFill(Color.web("#94a3b8"));
        TextField descriptionField = createStyledTextField("Enter product description");
        
        // Product Category
        Label categoryLabel = new Label("Category:");
        categoryLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));
        categoryLabel.setTextFill(Color.web("#94a3b8"));
        
        ComboBox<String> categoryComboBox = new ComboBox<>();
        categoryComboBox.getItems().addAll("Good", "Normal", "Hazardous");
        categoryComboBox.setPromptText("Select category");
        categoryComboBox.setPrefWidth(200);
        categoryComboBox.setStyle(
            "-fx-background-color: #1e293b;" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 6;" +
            "-fx-border-color: #334155;" +
            "-fx-border-radius: 6;" +
            "-fx-border-width: 1;" +
            "-fx-padding: 8 12 8 12;"
        );
        
        // Style the dropdown list
        categoryComboBox.setButtonCell(new javafx.scene.control.ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("Select category");
                    setStyle("-fx-text-fill: #94a3b8;");
                } else {
                    setText(item);
                    setStyle("-fx-text-fill: white;");
                }
            }
        });
        
        categoryComboBox.setCellFactory(param -> new javafx.scene.control.ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setStyle("-fx-background-color: #1e293b; -fx-text-fill: white;");
                }
            }
        });
        
        // Price
        Label priceLabel = new Label("Price (\u20B9):");
        priceLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));
        priceLabel.setTextFill(Color.web("#94a3b8"));
        TextField priceField = createStyledTextField("0.00");
        
        // Total Stock
        Label stockLabel = new Label("Total Stock:");
        stockLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));
        stockLabel.setTextFill(Color.web("#94a3b8"));
        TextField stockField = createStyledTextField("0");
        
        // Product Image
        Label imageLabel = new Label("Product Image:");
        imageLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));
        imageLabel.setTextFill(Color.web("#94a3b8"));
        
        HBox imageSection = new HBox(10);
        imageSection.setAlignment(Pos.CENTER_LEFT);
        
        
        ImageView imagePreview = new ImageView();
        imagePreview.setFitWidth(60);
        imagePreview.setFitHeight(60);
        imagePreview.setPreserveRatio(true);
        imagePreview.setStyle(
            "-fx-background-color: #334155;" +
            "-fx-background-radius: 8;"
        );
        
        // Default placeholder image (you can replace with actual placeholder)
        try {
            
            imagePreview.setStyle(
                "-fx-background-color: #475569;" +
                "-fx-border-color: #64748b;" +
                "-fx-border-width: 2;" +
                "-fx-border-style: dashed;" +
                "-fx-border-radius: 8;"
            );
        } catch (Exception e) {
            // Handle if no default image available
        }
        
        // Image selection button
        Button selectImageButton = new Button("Choose Image");
        selectImageButton.setFont(Font.font("System", FontWeight.NORMAL, 12));
        selectImageButton.setStyle(
            "-fx-background-color: #475569;" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 6;" +
            "-fx-padding: 8 16 8 16;" +
            "-fx-cursor: hand;"
        );
        
        // Store selected image path
        final String[] selectedImagePath = {null};
        
        selectImageButton.setOnAction(imageEvent -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Select Product Image");
            fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp")
            );
            
            File selectedFile = fileChooser.showOpenDialog(dialogStage);
            if (selectedFile != null) {
                // String url = Pro.uploadImage(selectedFile);
                Pro.selectedFile = selectedFile;
               System.out.println("Selected Image Path: " + selectedFile.getAbsolutePath());
                selectedImagePath[0] = selectedFile.getAbsolutePath();
                try {
                    Image image = new Image(selectedFile.toURI().toString());
                    imagePreview.setImage(image);
                    selectImageButton.setText("Change Image");
                } catch (Exception e) {
                    showAlert("Error", "Could not load the selected image.");
                }
            }
        });
        
        selectImageButton.setOnMouseEntered(e -> {
            selectImageButton.setStyle(
                "-fx-background-color: #64748b;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 6;" +
                "-fx-padding: 8 16 8 16;" +
                "-fx-cursor: hand;"
            );
        });
        
        selectImageButton.setOnMouseExited(e -> {
            selectImageButton.setStyle(
                "-fx-background-color: #475569;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 6;" +
                "-fx-padding: 8 16 8 16;" +
                "-fx-cursor: hand;"
            );
        });
        
        imageSection.getChildren().addAll(imagePreview, selectImageButton);
        
        // Add to grid
        formGrid.add(nameLabel, 0, 0);
        formGrid.add(nameField, 1, 0);
        formGrid.add(descriptionLabel, 0, 1);
        formGrid.add(descriptionField, 1, 1);
        formGrid.add(categoryLabel, 0, 2);
        formGrid.add(categoryComboBox, 1, 2);
        formGrid.add(priceLabel, 0, 3);
        formGrid.add(priceField, 1, 3);
        formGrid.add(stockLabel, 0, 4);
        formGrid.add(stockField, 1, 4);
        formGrid.add(imageLabel, 0, 5);
        formGrid.add(imageSection, 1, 5);
        
        // Buttons
        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);
        
        Button addButton = new Button("Add Product");
        addButton.setFont(Font.font("System", FontWeight.BOLD, 14));
        addButton.setStyle(
            "-fx-background-color: #10b981;" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 12 24 12 24;" +
            "-fx-cursor: hand;"
        );
        
        Button cancelButton = new Button("Cancel");
        cancelButton.setFont(Font.font("System", FontWeight.BOLD, 14));
        cancelButton.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: #94a3b8;" +
            "-fx-background-radius: 8;" +
            "-fx-border-color: #334155;" +
            "-fx-border-radius: 8;" +
            "-fx-border-width: 1;" +
            "-fx-padding: 12 24 12 24;" +
            "-fx-cursor: hand;"
        );
        
        
        addButton.setOnAction(e -> {
            if (validateForm(nameField, descriptionField, categoryComboBox, priceField, stockField)) {
                ProductModel productModel = new ProductModel(
                        nameField.getText(), descriptionField.getText(), categoryComboBox.getValue(),
                        priceField.getText(), stockField.getText()
                );
                if(Pro.selectedFile != null){
                    String url = Pro.uploadImage(Pro.selectedFile);
                    Pro.selectedImagePath = url;
                } else {
                    System.out.println("Image not selected, using default image path.");

                }
            
                Map<String, String> data = productModel.getProductMap();
                
                AddProductData.addData(data);
                addNewProduct(nameField.getText(), descriptionField.getText(), categoryComboBox.getValue(),
                        priceField.getText(), stockField.getText(), selectedImagePath[0]);
                        
                dialogStage.close();
            }
        });
        
        cancelButton.setOnAction(e -> dialogStage.close());
        
        // Hover effects
        addButton.setOnMouseEntered(e -> {
            addButton.setStyle(
                "-fx-background-color: #059669;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 8;" +
                "-fx-padding: 12 24 12 24;" +
                "-fx-cursor: hand;"
            );
        });
        
        addButton.setOnMouseExited(e -> {
            addButton.setStyle(
                "-fx-background-color: #10b981;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 8;" +
                "-fx-padding: 12 24 12 24;" +
                "-fx-cursor: hand;"
            );
        });
        
        cancelButton.setOnMouseEntered(e -> {
            cancelButton.setStyle(
                "-fx-background-color: rgba(51, 65, 85, 0.3);" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 8;" +
                "-fx-border-color: #475569;" +
                "-fx-border-radius: 8;" +
                "-fx-border-width: 1;" +
                "-fx-padding: 12 24 12 24;" +
                "-fx-cursor: hand;"
            );
        });
        
        cancelButton.setOnMouseExited(e -> {
            cancelButton.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: #94a3b8;" +
                "-fx-background-radius: 8;" +
                "-fx-border-color: #334155;" +
                "-fx-border-radius: 8;" +
                "-fx-border-width: 1;" +
                "-fx-padding: 12 24 12 24;" +
                "-fx-cursor: hand;"
            );
        });
        
        buttonBox.getChildren().addAll(cancelButton, addButton);
        
        dialogContent.getChildren().addAll(titleLabel, formGrid, buttonBox);
        
        Scene dialogScene = new Scene(dialogContent, 500, 600);
        dialogStage.setScene(dialogScene);
        dialogStage.showAndWait();
    }
    
    private TextField createStyledTextField(String promptText) {
        TextField textField = new TextField();
        textField.setPromptText(promptText);
        textField.setFont(Font.font("System", FontWeight.NORMAL, 14));
        textField.setStyle(
            "-fx-background-color: #1e293b;" +
            "-fx-text-fill: white;" +
            "-fx-prompt-text-fill: #64748b;" +
            "-fx-background-radius: 6;" +
            "-fx-border-color: #334155;" +
            "-fx-border-radius: 6;" +
            "-fx-border-width: 1;" +
            "-fx-padding: 8 12 8 12;"
        );
        textField.setPrefWidth(200);
        
        // Focus effects
        textField.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                textField.setStyle(
                    "-fx-background-color: #1e293b;" +
                    "-fx-text-fill: white;" +
                    "-fx-prompt-text-fill: #64748b;" +
                    "-fx-background-radius: 6;" +
                    "-fx-border-color: #3b82f6;" +
                    "-fx-border-radius: 6;" +
                    "-fx-border-width: 2;" +
                    "-fx-padding: 8 12 8 12;"
                );
            } else {
                textField.setStyle(
                    "-fx-background-color: #1e293b;" +
                    "-fx-text-fill: white;" +
                    "-fx-prompt-text-fill: #64748b;" +
                    "-fx-background-radius: 6;" +
                    "-fx-border-color: #334155;" +
                    "-fx-border-radius: 6;" +
                    "-fx-border-width: 1;" +
                    "-fx-padding: 8 12 8 12;"
                );
            }
        });
        
        return textField;
    }
    
    
    private boolean validateForm(TextField nameField, TextField descriptionField, ComboBox<String> categoryComboBox, 
                               TextField priceField, TextField stockField) {
        if (nameField.getText().trim().isEmpty()) {
            showAlert("Validation Error", "Product name is required.");
            return false;
        }
        
        if (descriptionField.getText().trim().isEmpty()) {
            showAlert("Validation Error", "Product description is required.");
            return false;
        }
        
        if (categoryComboBox.getValue() == null || categoryComboBox.getValue().trim().isEmpty()) {
            showAlert("Validation Error", "Product category is required.");
            return false;
        }
        
        try {
            double price = Double.parseDouble(priceField.getText());
            if (price < 0) {
                showAlert("Validation Error", "Price must be a positive number.");
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert("Validation Error", "Please enter a valid price.");
            return false;
        }
        
        try {
            int totalStock = Integer.parseInt(stockField.getText());
            if (totalStock < 0) {
                showAlert("Validation Error", "Stock value must be a positive number.");
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert("Validation Error", "Please enter a valid stock number.");
            return false;
        }
        
        return true;
    }
    
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
   
    private void addNewProduct(String name, String description, String category, String price, 
                             String totalStock, String imagePath) {
        try {
            // Save to Firebase
            Pro.addProductData(name, description, category, price, totalStock, imagePath);
            
            // Refresh data from Firebase
            initializeProducts();
            refreshProductDisplay();
            
            showSuccessAlert("Product Added", "Product '" + name + "' has been added successfully!");
            
        } catch (Exception e) {
            showAlert("Error", "Failed to add product: " + e.getMessage());
        }
    }
    
    
    private void showSuccessAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    
    private void refreshProductDisplay() {
        applyFilterAndRefresh();
    }
    
    /**
     * Applies the current filter and refreshes the product display
     */
    private void applyFilterAndRefresh() {
        productsContainer.getChildren().clear();
        
        for (ProductData product : products) {
            // Check if product matches the current filter
            if (shouldShowProduct(product)) {
                VBox productCard = createProductCard(product);
                productsContainer.getChildren().add(productCard);
            }
        }
    }
    
    /**
     * Determines if a product should be shown based on the current filter
     */
    private boolean shouldShowProduct(ProductData product) {
        if (currentFilter.equals("all")) {
            return true; // Show all products
        }
        
        // Get stock level
        String stockValue = product.getTotalStock();
        int stockLevel = 0;
        
        if (stockValue != null && !stockValue.isEmpty()) {
            try {
                stockLevel = Integer.parseInt(stockValue);
            } catch (NumberFormatException e) {
                stockLevel = 0;
            }
        }
        
        // Apply filter based on stock level
        switch (currentFilter) {
            case "inStock":
                return stockLevel > 100; // In Stock: >100 units
            case "lowStock":
                return stockLevel > 0 && stockLevel <= 100; // Low Stock: 1-100 units
            case "outOfStock":
                return stockLevel == 0; // Out of Stock: 0 units
            default:
                return true;
        }
    }
    
    /**
     * Creates a product card for a given ProductData
     */
    private VBox createProductCard(ProductData product) {
        VBox productCard = new VBox(12);
        productCard.setPadding(new Insets(20));
        productCard.setStyle(
            "-fx-background-color: #1e293b;" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: #334155;" +
            "-fx-border-radius: 12;" +
            "-fx-border-width: 1;" +
            "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 8, 0, 0, 2);"
        );
        
        // Product image section
        HBox imageHeaderBox = new HBox(12);
        imageHeaderBox.setAlignment(Pos.CENTER_LEFT);
        
        // Product image
        ImageView productImage = new ImageView();
        productImage.setFitWidth(60);
        productImage.setFitHeight(60);
        productImage.setPreserveRatio(true);
        productImage.setStyle(
            "-fx-background-color: #334155;" +
            "-fx-background-radius: 8;"
        );
        
        if (product.getImagePath() != null && !product.getImagePath().isEmpty()) {
            try {
                File imageFile = new File(product.getImagePath());
                if (imageFile.exists()) {
                    Image image = new Image(product.getImagePath());
                    productImage.setImage(image);
                } else {
                    // Set default placeholder styling
                    productImage.setStyle(
                        "-fx-background-color: #475569;" +
                        "-fx-border-color: #64748b;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 8;"
                    );
                }
            } catch (Exception e) {
                // Set default placeholder styling
                productImage.setStyle(
                    "-fx-background-color: #475569;" +
                    "-fx-border-color: #64748b;" +
                    "-fx-border-width: 1;" +
                    "-fx-border-radius: 8;"
                );
            }
        } else {
            // Set default placeholder styling
            productImage.setStyle(
                "-fx-background-color: #475569;" +
                "-fx-border-color: #64748b;" +
                "-fx-border-width: 1;" +
                "-fx-border-radius: 8;"
            );
        }
        
        // Product header with name and description
        VBox headerContent = new VBox(8);
        headerContent.setAlignment(Pos.TOP_LEFT);
        
        HBox headerBox = new HBox();
        headerBox.setAlignment(Pos.TOP_LEFT);
        
        VBox nameBox = new VBox(4);
        nameBox.setAlignment(Pos.CENTER_LEFT);
        Label nameLabel = new Label(product.getName() != null ? product.getName() : "No data loaded");
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        nameLabel.setTextFill(Color.WHITE);
        nameLabel.setAlignment(Pos.CENTER_LEFT);
        
        Label descriptionLabel = new Label(product.getDescription() != null ? product.getDescription() : "No data loaded");
        descriptionLabel.setFont(Font.font("System", FontWeight.NORMAL, 12));
        descriptionLabel.setTextFill(Color.web("#94a3b8"));
        descriptionLabel.setAlignment(Pos.CENTER_LEFT);
        descriptionLabel.setWrapText(true);
        descriptionLabel.setMaxWidth(300);
        
        Label categoryLabel = new Label("Category: " + (product.getCategory() != null ? product.getCategory() : "No data loaded"));
        categoryLabel.setFont(Font.font("System", FontWeight.NORMAL, 10));
        categoryLabel.setTextFill(Color.web("#64748b"));
        categoryLabel.setAlignment(Pos.CENTER_LEFT);
        
        nameBox.getChildren().addAll(nameLabel, descriptionLabel, categoryLabel);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        // Stock status indicator based on stock level
        HBox statusBox = new HBox(6);
        statusBox.setAlignment(Pos.CENTER);
        statusBox.setPadding(new Insets(4, 8, 4, 8));
        
        String status;
        String statusColor;
        
        // Get stock value and handle null
        String stockValue = product.getTotalStock();
        int stockLevel = 0;
        
        if (stockValue != null && !stockValue.isEmpty()) {
            try {
                stockLevel = Integer.parseInt(stockValue);
            } catch (NumberFormatException e) {
                stockLevel = 0; // Default to 0 if parsing fails
            }
        }
        
        if (stockLevel == 0) {
            status = "Out Of Stock";
            statusColor = "#ef4444";
        } else if (stockLevel <= 100) {
            status = "Low Stock";
            statusColor = "#f59e0b";
        } else {
            status = "In Stock";
            statusColor = "#10b981";
        }
        
        statusBox.setStyle(
            "-fx-background-color: " + statusColor + "20;" +
            "-fx-background-radius: 12;"
        );
        
        Circle statusDot = new Circle(4);
        statusDot.setFill(Color.web(statusColor));
        
        Label statusLabel = new Label(status);
        statusLabel.setFont(Font.font("System", FontWeight.BOLD, 10));
        statusLabel.setTextFill(Color.web(statusColor));
        statusLabel.setAlignment(Pos.CENTER);
        
        statusBox.getChildren().addAll(statusDot, statusLabel);
        
        headerBox.getChildren().addAll(nameBox, spacer, statusBox);
        headerContent.getChildren().add(headerBox);
        
        imageHeaderBox.getChildren().addAll(productImage, headerContent);
        
        // Price
        Label priceLabel = new Label(product.getPrice() != null ? product.getPrice() : "No data loaded");
        priceLabel.setFont(Font.font("System", FontWeight.BOLD, 20));
        priceLabel.setTextFill(Color.web("#10b981"));
        priceLabel.setAlignment(Pos.CENTER_LEFT);
        
        // Stock information
        HBox stockBox = new HBox(20);
        stockBox.setAlignment(Pos.CENTER);
        
        VBox totalStockBox = new VBox(2);
        totalStockBox.setAlignment(Pos.CENTER);
        Label totalStockValue = new Label(product.getTotalStock() != null ? product.getTotalStock() : "No data loaded");
        totalStockValue.setFont(Font.font("System", FontWeight.BOLD, 24));
        totalStockValue.setTextFill(Color.WHITE);
        totalStockValue.setAlignment(Pos.CENTER);
        Label totalStockLabel = new Label("Units in Stock");
        totalStockLabel.setFont(Font.font("System", FontWeight.NORMAL, 12));
        totalStockLabel.setTextFill(Color.web("#94a3b8"));
        totalStockLabel.setAlignment(Pos.CENTER);
        totalStockBox.getChildren().addAll(totalStockValue, totalStockLabel);
        
        stockBox.getChildren().add(totalStockBox);
        
        productCard.getChildren().addAll(imageHeaderBox, priceLabel, stockBox);
        
        // Hover effect
        productCard.setOnMouseEntered(e -> {
            productCard.setStyle(
                "-fx-background-color: #334155;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: #475569;" +
                "-fx-border-radius: 12;" +
                "-fx-border-width: 1;" +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 12, 0, 0, 4);" +
                "-fx-cursor: hand;"
            );
        });
        
        productCard.setOnMouseExited(e -> {
            productCard.setStyle(
                "-fx-background-color: #1e293b;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: #334155;" +
                "-fx-border-radius: 12;" +
                "-fx-border-width: 1;" +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 8, 0, 0, 2);"
            );
        });
        
        return productCard;
    }

    void initilizeOrdersPage() {
        OrdersPage ordersPage = new OrdersPage();
        VBox vBox = ordersPage.createOrderManagementPage(this::handleBack, this::initializeProfilePage);
        vBox.setMinHeight(830);
        VBox.setVgrow(vBox, Priority.ALWAYS);
        ScrollPane scrollPane = new ScrollPane(vBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToWidth(true);

        Scene sceneBox = new Scene(scrollPane, 1300, 830);

        orderAvailabilityStage.setScene(sceneBox);

    }
    
    
    public VBox createInventoryManagementPage(Runnable back, Runnable profile) {
        VBox mainContainer = new VBox(20);
        mainContainer.setPadding(new Insets(40));
        mainContainer.setStyle("-fx-background-color: linear-gradient(to bottom right, #0f172a, #1e293b);");
        
        // Top Navigation Section (back button and profile button)
        HBox topNavSection = createTopNavigationSection(back, profile);
        
        // Header Section
        VBox headerSection = createHeaderSection();
        
        // Statistics Cards Section
        HBox statsSection = createStatsSection();
        
        // Add Product Button Section
        HBox addProductSection = createAddProductSection();
        
        // Product Cards Grid Section
        ScrollPane productScrollPane = createProductCardsSection();
        VBox.setVgrow(productScrollPane, Priority.ALWAYS);
        
        mainContainer.getChildren().addAll(
            topNavSection,
            headerSection,
            statsSection,
            addProductSection,
            productScrollPane
        );
        
        return mainContainer;
    }
    
    /**
     * Creates the header section with title and subtitle
     */
    private VBox createHeaderSection() {
        VBox header = new VBox(5);
        header.setAlignment(Pos.CENTER);
        
        Label titleLabel = new Label("Inventory Management");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 36));
        titleLabel.setTextFill(Color.WHITE);
        
        Label subtitleLabel = new Label("Monitor product availability and stock levels");
        subtitleLabel.setFont(Font.font("System", FontWeight.NORMAL, 16));
        subtitleLabel.setTextFill(Color.web("#94a3b8"));
        
        header.getChildren().addAll(titleLabel, subtitleLabel);
        return header;
    }
    
    /**
     * Creates the top navigation section with back button and profile button
     */
    private HBox createTopNavigationSection(Runnable back, Runnable profile) {
        HBox topNavSection = new HBox();
        topNavSection.setAlignment(Pos.CENTER);
        topNavSection.setPadding(new Insets(0, 0, 10, 0));
        
        // Back button (left side)
        if (back != null) {
            Button backButton = createBackButton(back);
            topNavSection.getChildren().add(backButton);
        }
        
        // Center spacer
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        topNavSection.getChildren().add(spacer);
        
        // Profile button (right side) if callback is provided
        if (profile != null) {
            Button profileButton = createProfileButton(profile);
            topNavSection.getChildren().add(profileButton);
        }
        
        return topNavSection;
    }
    
    /**
     * Creates a back button with proper styling and event handling
     */
    private Button createBackButton(Runnable back) {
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
        
        return backButton;
    }
    
    /**
     * Creates a profile button with proper styling and event handling
     */
    private Button createProfileButton(Runnable profile) {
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
        
        profileButton.setOnAction(e -> profile.run());
        
        return profileButton;
    }
    
    /**
     * Creates the statistics cards section showing overview metrics
     */
    private HBox createStatsSection() {
        HBox statsContainer = new HBox(20);
        statsContainer.setAlignment(Pos.CENTER);
        statsContainer.setPadding(new Insets(20, 0, 20, 0));
        
        // Calculate real statistics from products
        int totalProducts = products.size();
        int inStock = 0;
        int lowStock = 0;
        int outOfStock = 0;
        
        for (ProductData product : products) {
            try {
                int stock = Integer.parseInt(product.getTotalStock());
                if (stock > 100) {
                    inStock++;
                } else if (stock > 0) {
                    lowStock++;
                } else {
                    outOfStock++;
                }
            } catch (NumberFormatException e) {
                // If stock is not a number, count as out of stock
                outOfStock++;
            }
        }
        
        // Total Products Card
        VBox totalProductsCard = createStatsCard(
            String.valueOf(totalProducts), "Total Products", 
            createBoxIcon(), "#3b82f6"
        );
        
        // In Stock Card (> 100 units)
        VBox inStockCard = createStatsCard(
            String.valueOf(inStock), "In Stock", 
            createCheckIcon(), "#10b981"
        );
        
        // Low Stock Card (1-100 units)
        VBox lowStockCard = createStatsCard(
            String.valueOf(lowStock), "Low Stock", 
            createWarningIcon(), "#f59e0b"
        );
        
        // Out of Stock Card (0 units)
        VBox outOfStockCard = createStatsCard(
            String.valueOf(outOfStock), "Out of Stock", 
            createCrossIcon(), "#ef4444"
        );
        
        statsContainer.getChildren().addAll(
            totalProductsCard, inStockCard, lowStockCard, outOfStockCard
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
     * Creates the add product section with sorting buttons, Orders and Add Product buttons
     */
    private HBox createAddProductSection() {
        HBox addSection = new HBox(15);
        addSection.setAlignment(Pos.CENTER_LEFT);
        addSection.setPadding(new Insets(0, 20, 20, 20));
        
        // Sorting buttons section (left side)
        HBox sortingSection = new HBox(10);
        sortingSection.setAlignment(Pos.CENTER_LEFT);
        
        Button showAllButton = createSortButton("Show All", "#6b7280", true);
        Button inStockButton = createSortButton("In Stock", "#10b981", false);
        Button outOfStockButton = createSortButton("Out of Stock", "#ef4444", false);
        Button lowStockButton = createSortButton("Low Stock", "#f59e0b", false);
        
        sortingSection.getChildren().addAll(showAllButton, inStockButton, outOfStockButton, lowStockButton);
        
        // Spacer to push action buttons to the right
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        // Action buttons section (right side)
        HBox actionSection = new HBox(15);
        actionSection.setAlignment(Pos.CENTER_RIGHT);
        
        // Add Product button
        Button addButton = new Button("+ Add Product");
        addButton.setFont(Font.font("System", FontWeight.BOLD, 14));
        addButton.setStyle(
            "-fx-background-color: #3b82f6;" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 12 24 12 24;" +
            "-fx-cursor: hand;" +
            "-fx-effect: dropshadow(gaussian, rgba(59, 130, 246, 0.4), 15, 0, 0, 4);"
        );
        
        addButton.setOnMouseEntered(e -> {
            addButton.setStyle(
                "-fx-background-color: #2563eb;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 8;" +
                "-fx-padding: 12 24 12 24;" +
                "-fx-cursor: hand;" +
                "-fx-effect: dropshadow(gaussian, rgba(59, 130, 246, 0.6), 20, 0, 0, 6);"
            );
            addButton.setScaleX(1.05);
            addButton.setScaleY(1.05);
        });
        
        addButton.setOnMouseExited(e -> {
            addButton.setStyle(
                "-fx-background-color: #3b82f6;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 8;" +
                "-fx-padding: 12 24 12 24;" +
                "-fx-cursor: hand;" +
                "-fx-effect: dropshadow(gaussian, rgba(59, 130, 246, 0.4), 15, 0, 0, 4);"
            );
            addButton.setScaleX(1.0);
            addButton.setScaleY(1.0);
        });
        
        addButton.setOnAction(e -> {
           
            showAddProductDialog();
        });
        
        actionSection.getChildren().addAll(addButton);
        
        addSection.getChildren().addAll(sortingSection, spacer, actionSection);
        return addSection;
    }
    
    /**
     * Creates sorting buttons for filtering products
     */
    private Button createSortButton(String text, String color, boolean isActive) {
        Button button = new Button(text);
        button.setFont(Font.font("System", FontWeight.NORMAL, 12));
        button.setPrefHeight(32);
        button.setPrefWidth(100);
        
        if (isActive) {
            button.setStyle(
                "-fx-background-color: #10b981;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 6;" +
                "-fx-border-color: transparent;" +
                "-fx-cursor: hand;" +
                "-fx-font-size: 11;"
            );
        } else {
            button.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: #94a3b8;" +
                "-fx-background-radius: 6;" +
                "-fx-border-color: #334155;" +
                "-fx-border-radius: 6;" +
                "-fx-border-width: 1;" +
                "-fx-cursor: hand;" +
                "-fx-font-size: 11;"
            );
        }
        
        button.setOnMouseEntered(e -> {
            if (!isActive) {
                button.setStyle(
                    "-fx-background-color: rgba(51, 65, 85, 0.3);" +
                    "-fx-text-fill: white;" +
                    "-fx-background-radius: 6;" +
                    "-fx-border-color: #475569;" +
                    "-fx-border-radius: 6;" +
                    "-fx-border-width: 1;" +
                    "-fx-cursor: hand;" +
                    "-fx-font-size: 11;"
                );
            }
            button.setScaleX(1.05);
            button.setScaleY(1.05);
        });
        
        button.setOnMouseExited(e -> {
            // if (!isActive) {
            //     button.setStyle(
            //         "-fx-background-color: transparent;" +
            //         "-fx-text-fill: #94a3b8;" +
            //         "-fx-background-radius: 6;" +
            //         "-fx-border-color: #334155;" +
            //         "-fx-border-radius: 6;" +
            //         "-fx-border-width: 1;" +
            //         "-fx-cursor: hand;" +
            //         "-fx-font-size: 11;"
            //     );
            // }
            button.setScaleX(1.0);
            button.setScaleY(1.0);
        });
        
        button.setOnAction(e -> {
            // Set this button to active (green) state
            button.setStyle(
                "-fx-background-color: #10b981;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 6;" +
                "-fx-border-color: transparent;" +
                "-fx-cursor: hand;" +
                "-fx-font-size: 11;"
            );
            
            // Reset all other sorting buttons to inactive state
            resetOtherSortButtons(button);
            
            // Set the current filter based on button text
            if (text.equals("Show All")) {
                currentFilter = "all";
            } else if (text.equals("In Stock")) {
                currentFilter = "inStock";
            } else if (text.equals("Out of Stock")) {
                currentFilter = "outOfStock";
            } else if (text.equals("Low Stock")) {
                currentFilter = "lowStock";
            } else {
                currentFilter = "all";
            }
            
            System.out.println("Filter by: " + text + " (Filter: " + currentFilter + ")");
            
            // Apply the filter and refresh the display
            applyFilterAndRefresh();
        });
        
        return button;
    }
    
    /**
     * Resets all other sorting buttons to inactive state when one is pressed
     */
    private void resetOtherSortButtons(Button activeButton) {
        // Find the parent container of the sorting buttons
        if (activeButton.getParent() instanceof HBox) {
            HBox sortingSection = (HBox) activeButton.getParent();
            
            // Reset all other buttons in the sorting section
            for (javafx.scene.Node node : sortingSection.getChildren()) {
                if (node instanceof Button && node != activeButton) {
                    Button otherButton = (Button) node;
                    otherButton.setStyle(
                        "-fx-background-color: transparent;" +
                        "-fx-text-fill: #94a3b8;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: #334155;" +
                        "-fx-border-radius: 6;" +
                        "-fx-border-width: 1;" +
                        "-fx-cursor: hand;" +
                        "-fx-font-size: 11;"
                    );
                }
            }
        }
    }
    
    /**
     * Creates the product cards section in a scrollable container
     */
    private ScrollPane createProductCardsSection() {
        productsContainer = new VBox(20);
        productsContainer.setPadding(new Insets(20));
        
        refreshProductDisplay();
        
        ScrollPane scrollPane = new ScrollPane(productsContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setStyle(
            "-fx-background: transparent;" +
            "-fx-background-color: transparent;"
        );
        scrollPane.setPadding(new Insets(0));
        
        return scrollPane;
    }
    
    // Icon creation methods
    private Polygon createBoxIcon() {
        Polygon icon = new Polygon();
        icon.getPoints().addAll(new Double[]{
            2.0, 2.0, 14.0, 2.0, 14.0, 14.0, 2.0, 14.0
        });
        return icon;
    }
    
    private Polygon createCheckIcon() {
        Polygon icon = new Polygon();
        icon.getPoints().addAll(new Double[]{
            2.0, 8.0, 6.0, 12.0, 14.0, 4.0, 12.0, 2.0, 6.0, 8.0, 4.0, 6.0
        });
        return icon;
    }
    
    private Polygon createWarningIcon() {
        Polygon icon = new Polygon();
        icon.getPoints().addAll(new Double[]{
            8.0, 2.0, 14.0, 14.0, 2.0, 14.0
        });
        return icon;
    }
    
    private Polygon createCrossIcon() {
        Polygon icon = new Polygon();
        icon.getPoints().addAll(new Double[]{
            4.0, 2.0, 8.0, 6.0, 12.0, 2.0, 14.0, 4.0, 10.0, 8.0, 14.0, 12.0, 12.0, 14.0, 8.0, 10.0, 4.0, 14.0, 2.0, 12.0, 6.0, 8.0, 2.0, 4.0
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
