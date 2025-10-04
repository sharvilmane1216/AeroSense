package com.aerosense.view;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import org.checkerframework.checker.units.qual.s;

import com.aerosense.controller.SignInController;
import com.aerosense.dao.Firebaseinit;
import com.aerosense.dao.Pro;
import com.aerosense.model.FireBaseModel;
import com.aerosense.view.AdminProfilePage;
import com.google.cloud.firestore.QueryDocumentSnapshot;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

public class SignInPage extends Application {
    private Stage mainStage;
    private Scene signUpScene, signInScene, homeScene;
    private Label errorMessageLabel;
    private Button signInButton;
    private TextField userTextField;
    private PasswordField passwordField;
    private CheckBox rememberMe;
    
    // Constants for better maintainability
    private static final String APP_TITLE = "AeroSense";
    private static final String APP_SUBTITLE = "Environmental Monitoring System";
    private static final Color PRIMARY_COLOR = Color.rgb(91, 44, 255);
    private static final String BUTTON_STYLE = "-fx-background-color: linear-gradient(to right, #3B82F6, #8B5CF6); " +
                                              "-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; " +
                                              "-fx-background-radius: 8px; -fx-border-color: transparent;";
    private static final String FIELD_STYLE = "-fx-background-color: white; -fx-border-color: #dadce0; " +
                                             "-fx-border-radius: 8; -fx-padding: 14; -fx-background-radius: 8; " +
                                             "-fx-font-size: 14;";

    public SignInPage() {
    }

    @Override
    public void start(Stage primaryStage) {
        this.mainStage = primaryStage;
        
        // Clear cart on application start
        FireBaseModel.clearCart();
        
        // Initialize Firebase images asynchronously
        initializeFirebaseImages();
        
        // Create and set up the main scene
        setupMainScene();
        
        primaryStage.setTitle(APP_TITLE);
        primaryStage.setScene(signInScene);
        primaryStage.show();
    }

    private void initializeFirebaseImages() {
        Task<Void> firebaseTask = new Task<Void>() {

            @Override
            protected Void call() throws Exception {
                System.out.println("Initializing Firebase images...");
                try {
                    FireBaseModel model = new FireBaseModel();
                    List<QueryDocumentSnapshot> documents = Firebaseinit.db
                        .collection("productcollection")
                        .get()
                        .get()
                        .getDocuments();
                        FireBaseModel.productCount = documents.size();
                        System.out.println("Product count: " + FireBaseModel.productCount);
                    
                    // Use synchronized list for thread safety
                    List<Map<String,Image>> imageList = Collections.synchronizedList(new ArrayList<>());
                    List<CompletableFuture<Void>> imageFutures = new ArrayList<>();
                    
                    System.out.println("Loading images from Firebase...");
                    
                    for (int i = 0; i < documents.size(); i++) {
                        System.out.println("Processing document: " + (i + 1));
                        QueryDocumentSnapshot document = documents.get(i);
                        String productUrl = document.getString("url");
                        String index = document.getString("index");
                        System.out.println("URL: " + productUrl + ", Index: " + index);
                        
                        if (productUrl != null && !productUrl.isEmpty()) {
                            CompletableFuture<Void> imageFuture = CompletableFuture.supplyAsync(() -> {
                                try {
                                    // Load image synchronously in background thread
                                    Image image = new Image(productUrl);
                                    
                                    // Wait for image to load completely
                                    while (image.getProgress() < 1.0 && !image.isError()) {
                                        Thread.sleep(10);
                                    }
                                    
                                    if (!image.isError()) {
                                        Map<String, Image> imageMap = new HashMap<>();
                                        imageMap.put(index, image);
                                        imageList.add(imageMap);
                                        System.out.println("Image loaded successfully: " + productUrl);
                                        return null;
                                    } else {
                                        System.err.println("Failed to load image: " + productUrl);
                                        // Add null entry for failed image
                                        Map<String, Image> imageMap = new HashMap<>();
                                        imageMap.put(index, null);
                                        imageList.add(imageMap);
                                        return null;
                                    }
                                } catch (Exception e) {
                                    System.err.println("Exception loading image: " + productUrl);
                                    e.printStackTrace();
                                    // Add null entry for exception
                                    Map<String, Image> imageMap = new HashMap<>();
                                    imageMap.put(index, null);
                                    imageList.add(imageMap);
                                    return null;
                                }
                            }).thenAccept(result -> {
                                // This runs after image is loaded
                            });
                            
                            imageFutures.add(imageFuture);
                        } else {
                            // Product has no URL, add null entry
                            System.out.println("No URL for product: " + index + ", adding null entry");
                            Map<String, Image> imageMap = new HashMap<>();
                            imageMap.put(index, null);
                            imageList.add(imageMap);
                        }
                    }
                    
                    // Wait for all images to load BEFORE setting the model
                    CompletableFuture.allOf(imageFutures.toArray(new CompletableFuture[0])).join();
                    
                    // Now set the complete image list
                    Platform.runLater(() -> {
                        model.setImage(imageList);
                        FireBaseModel.imageList = imageList; // Ensure static reference is also set
                        System.out.println("All images loaded. Total: " + imageList.size());
                        FireBaseModel.debugImageList(); // Debug output
                    });
                    
                } catch (Exception e) {
                    System.err.println("Failed to initialize Firebase images");
                    e.printStackTrace();
                }
                return null;
            }
        };
        
        Thread firebaseThread = new Thread(firebaseTask);
        firebaseThread.setDaemon(true);
        firebaseThread.start();
    }

    private void setupMainScene() {
        VBox loginCard = createLoginCard();
        
        // Create a StackPane to center the login card
        StackPane centerPane = new StackPane();
        centerPane.setPrefSize(1430, 830);
        centerPane.setAlignment(Pos.CENTER);
        centerPane.getChildren().add(loginCard);
        
        // Set background style for the entire scene
        centerPane.setStyle("-fx-background-color: linear-gradient(to bottom right, #cdf0f6ff, #f1f8e9);");
        
        signInScene = new Scene(centerPane, 1430, 830);
    }

    private VBox createLoginCard() {
        VBox header = createHeader();
        VBox form = createForm();
        HBox signUpRow = createSignUpRow();
        
        VBox card = new VBox(15, header, form, signUpRow);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(40));
        card.setMaxWidth(400);
        card.setMinWidth(350);
        card.setMaxHeight(600);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 15;");

        // Add animated glow effect
        addGlowAnimation(card);
        
        return card;
    }

    private void addGlowAnimation(VBox card) {
        DropShadow glowingShadow = new DropShadow();
        glowingShadow.setRadius(25);
        glowingShadow.setOffsetX(0);
        glowingShadow.setOffsetY(0);
        glowingShadow.setColor(Color.rgb(91, 44, 255, 0.2));
        card.setEffect(glowingShadow);
        
        Timeline glowAnimation = new Timeline(
            new KeyFrame(Duration.ZERO, e -> updateShadow(glowingShadow, 0.2, 25)),
            new KeyFrame(Duration.seconds(1.5), e -> updateShadow(glowingShadow, 0.35, 30)),
            new KeyFrame(Duration.seconds(3), e -> updateShadow(glowingShadow, 0.5, 35)),
            new KeyFrame(Duration.seconds(4.5), e -> updateShadow(glowingShadow, 0.35, 30)),
            new KeyFrame(Duration.seconds(6), e -> updateShadow(glowingShadow, 0.2, 25))
        );
        glowAnimation.setCycleCount(Timeline.INDEFINITE);
        glowAnimation.play();
    }

    private void updateShadow(DropShadow shadow, double opacity, double radius) {
        shadow.setColor(Color.rgb(91, 44, 255, opacity));
        shadow.setRadius(radius);
    }

    private VBox createHeader() {
        ImageView logo = createLogo();
        Text title = createTitle();
        Text subtitle = createSubtitle();

        VBox header = new VBox(12, logo, title, subtitle);
        header.setAlignment(Pos.CENTER);
        return header;
    }

    private ImageView createLogo() {
        try {
            Image logoImage = new Image(getClass().getResourceAsStream("/assets/images/logo.png"));
            ImageView imageView = new ImageView(logoImage);
            imageView.setFitWidth(120);
            imageView.setPreserveRatio(true);
            return imageView;
        } catch (Exception e) {
            System.err.println("Could not load logo image");
            return new ImageView(); // Return empty ImageView if logo fails to load
        }
    }

    private Text createTitle() {
        Text title = new Text(APP_TITLE);
        title.setStyle("-fx-font-weight: Bold; -fx-font-size: 40");
        title.setFill(PRIMARY_COLOR);
        return title;
    }

    private Text createSubtitle() {
        Text subtitle = new Text(APP_SUBTITLE);
        subtitle.setStyle("-fx-font-size: 14");
        subtitle.setFill(Color.GRAY);
        return subtitle;
    }

    private VBox createForm() {
        // Initialize form components
        errorMessageLabel = createErrorLabel();
        VBox emailBox = createEmailField();
        VBox passwordBox = createPasswordField();
        rememberMe = createRememberMeCheckbox();
        signInButton = createSignInButton();

        VBox form = new VBox(15, errorMessageLabel, emailBox, passwordBox, rememberMe, signInButton);
        form.setAlignment(Pos.CENTER_LEFT);
        return form;
    }

    private Label createErrorLabel() {
        Label label = new Label("");
        label.setStyle("-fx-text-fill: red; -fx-font-size: 12; -fx-font-weight: bold;");
        label.setVisible(false);
        return label;
    }

    private VBox createEmailField() {
        Label emailLabel = new Label("Email:");
        emailLabel.setStyle("-fx-font-weight: Bold; -fx-font-size: 14");
        
        userTextField = new TextField();
        userTextField.setPromptText("Enter your Email");
        userTextField.setMaxWidth(450);
        userTextField.setStyle(FIELD_STYLE);
        
        // Add Enter key support
        userTextField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                passwordField.requestFocus();
            }
        });

        VBox emailBox = new VBox(10, emailLabel, userTextField);
        emailBox.setAlignment(Pos.CENTER_LEFT);
        return emailBox;
    }

    private VBox createPasswordField() {
        Label passwordLabel = new Label("Password:");
        passwordLabel.setStyle("-fx-font-weight: Bold; -fx-font-size: 14");
        
        passwordField = new PasswordField();
        passwordField.setPromptText("Enter your Password");
        passwordField.setMaxWidth(450);
        passwordField.setStyle(FIELD_STYLE);
        
        // Add Enter key support for login
        passwordField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                handleSignIn();
            }
        });

        VBox passwordBox = new VBox(10, passwordLabel, passwordField);
        passwordBox.setAlignment(Pos.CENTER_LEFT);
        return passwordBox;
    }

    private CheckBox createRememberMeCheckbox() {
        CheckBox checkBox = new CheckBox("Remember me");
        checkBox.setStyle("-fx-font-size: 14");
        return checkBox;
    }

    private Button createSignInButton() {
        Button button = new Button("✨ Sign In");
        button.setMaxWidth(400);
        button.setStyle(BUTTON_STYLE);
        button.setOnAction(event -> handleSignIn());
        // Add hover effects
        addButtonHoverEffects(button);
        
        return button;
    }

    private void addButtonHoverEffects(Button button) {
        button.setOnMouseEntered(e -> {
            button.setStyle(BUTTON_STYLE.replace("16px", "18px"));
            button.setScaleX(1.05);
            button.setScaleY(1.05);
        });
        
        button.setOnMouseExited(e -> {
            button.setStyle(BUTTON_STYLE);
            button.setScaleX(1.0);
            button.setScaleY(1.0);
        });
    }

    private void handleSignIn() {
        String email = userTextField.getText().trim();
        String password = passwordField.getText().trim();
        
          try {

            Pro.getProductData();

        } catch (Exception e) {
            e.printStackTrace();
        }
        // Input validation
        if (email.isEmpty() || password.isEmpty()) {
            showErrorMessage("Please fill in all fields");
            return;
        }
        
        if (!isValidEmail(email)) {
            showErrorMessage("Please enter a valid email address");
            return;
        }
        
        // Disable button during processing
        signInButton.setDisable(true);
        signInButton.setText("Signing In...");
        
        // Process sign in
        Task<Void> signInTask = new Task<Void>() {
            @Override
            protected Void call() throws Exception {
                SignInController.handleSignIn(email, password);
                return null;
            }
            
            @Override
            protected void succeeded() {
                Platform.runLater(() -> {
                    signInButton.setDisable(false);
                    signInButton.setText("✨ Sign In");
                    
                    if (SignInController.admin) {
                        System.out.println("=== ADMIN LOGIN SUCCESSFUL ===");
                        showSuccessMessage("Admin Sign In Successful");
                        initializeAdmin();
                    } else if (SignInController.signIn) {
                        showSuccessMessage("Sign In Successful");
                        clearForm();
                        initializeHomePage();
                    } else {
                        showErrorMessage(SignInController.errorMessege);
                    }
                });
            }
            
            @Override
            protected void failed() {
                Platform.runLater(() -> {
                    signInButton.setDisable(false);
                    signInButton.setText("✨ Sign In");
                    showErrorMessage("Sign in failed. Please try again.");
                });
            }
        };
        
        Thread signInThread = new Thread(signInTask);
        signInThread.setDaemon(true);
        signInThread.start();
    }

    private boolean isValidEmail(String email) {
        return email.contains("@") && email.contains(".");
    }

    private void clearForm() {
        userTextField.clear();
        passwordField.clear();
        hideErrorMessage();
    }

    private HBox createSignUpRow() {
        Label signUpLabel = new Label("Don't have an account?");
        signUpLabel.setStyle("-fx-font-size: 14; -fx-text-fill: black;");
        
        Button signUpButton = new Button("Sign Up");
        signUpButton.setStyle("-fx-background-color: transparent; -fx-text-fill: rgb(91,44,255); " +
                             "-fx-font-weight: Bold; -fx-font-size: 14;");
        signUpButton.setOnAction(event -> initializeSignUpPage());

        HBox signUpRow = new HBox(8, signUpLabel, signUpButton);
        signUpRow.setAlignment(Pos.CENTER);
        return signUpRow;
    }

    // Navigation methods
    public void handleBack() {
        if (homeScene != null) {
            mainStage.setScene(homeScene);
        }
    }

    public void initializeSignUpPage() {
        SignUpPage signUpPage = new SignUpPage();
        ScrollPane scrollPane = signUpPage.createSignUP(this::backToSignIn);
        scrollPane.setFitToWidth(true);
        mainStage.setScene(new Scene(scrollPane, 1430, 830));
    }

    public void backToSignIn() {
        mainStage.setScene(signInScene);
    }

    public void initializeHomePage() {
        HomePage homePage = new HomePage();
        homePage.sethomeStage(mainStage);
        
        // Pass HostServices to HomePage for opening links
        homePage.setHostServices(getHostServices());
        
        StackPane stackPane = homePage.createHomePage(this::handleBack);
        ScrollPane scrollPane = new ScrollPane(stackPane);
        scrollPane.setFitToWidth(true);
        
        Scene sceneBox = new Scene(scrollPane, 1430, 830);
        this.homeScene = sceneBox;
        homePage.sethomeScene(sceneBox);
        homePage.setSignInScene(signInScene);
        mainStage.setScene(sceneBox);
    }

    private void initializeAdmin() {
        System.out.println("=== INITIALIZING ADMIN DASHBOARD ===");
        
        AdminProfilePage adminProfile = new AdminProfilePage();
        adminProfile.setCurrentStage(mainStage);
        
        VBox adminDashboard = adminProfile.createProfilePage(() -> {
            // Back to sign in page
            System.out.println("Admin back button clicked - returning to sign in");
            mainStage.setScene(signInScene);
        }, () -> {
            // Sign out functionality
            System.out.println("Admin signing out - returning to sign in page");
            // Reset admin authentication state
            com.aerosense.controller.SignInController.admin = false;
            com.aerosense.controller.SignInController.signIn = false;
            com.aerosense.controller.SignInController.errorMessege = "";
            mainStage.setScene(signInScene);
        });
        
        adminDashboard.setMinHeight(830);
        VBox.setVgrow(adminDashboard, Priority.ALWAYS);
        
        ScrollPane scrollPane = new ScrollPane(adminDashboard);
        scrollPane.setFitToWidth(true);
        
        Scene adminScene = new Scene(scrollPane, 1440, 830);
        mainStage.setScene(adminScene);
        mainStage.setTitle("Admin Dashboard - AeroSense");
        
        System.out.println("=== ADMIN DASHBOARD INITIALIZED ===");
    }

    // Message display methods
    private void showErrorMessage(String message) {
        errorMessageLabel.setText("❌ " + message);
        errorMessageLabel.setStyle("-fx-text-fill: red; -fx-font-size: 12; -fx-font-weight: bold;");
        errorMessageLabel.setVisible(true);
    }

    private void showSuccessMessage(String message) {
        errorMessageLabel.setText("✅ " + message);
        errorMessageLabel.setStyle("-fx-text-fill: green; -fx-font-size: 12; -fx-font-weight: bold;");
        errorMessageLabel.setVisible(true);
    }

    private void hideErrorMessage() {
        errorMessageLabel.setVisible(false);
    }

    // Setter method (implementation added)
    public void setSignInStage(Stage stage) {
        this.mainStage = stage;
    }
}