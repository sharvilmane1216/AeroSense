package com.aerosense.view;


import com.aerosense.controller.SignUpController;
import com.aerosense.dao.SignUpData;
import com.aerosense.model.SignUpModel;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.util.Duration;

public class SignUpPage {
    
    private Label errorMessageLabel; 
    
    public SignUpPage() {
    }

    public ScrollPane createSignUP(Runnable backToSignIn) {
        VBox signUpVBox = createVBox(backToSignIn);
        signUpVBox.setAlignment(Pos.CENTER);
        
        Pane mainPane = new Pane(signUpVBox);
        mainPane.setPrefSize(1440, 830);
        
        signUpVBox.layoutBoundsProperty().addListener((obs, oldBounds, newBounds) -> {
            signUpVBox.setLayoutX((mainPane.getPrefWidth() - newBounds.getWidth()) / 2);
            signUpVBox.setLayoutY((mainPane.getPrefHeight() - newBounds.getHeight()) / 2);
        });
        
        ScrollPane root = new ScrollPane(mainPane);
        return root;
    }
    
    public VBox createVBox(Runnable backToSignIn) {
        VBox card = createSignUpCard(backToSignIn);
        VBox root = new VBox(card);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setSpacing(10);

        return root;
    }
    
    private VBox createSignUpCard(Runnable backToSignIn) {
        VBox header = createHeader();
        VBox form = createForm(backToSignIn);
        HBox signIn = createSignInRow(backToSignIn);
        
        VBox card = new VBox(15, header, form, signIn);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(50, 50, 50, 50));
        card.setMaxWidth(550); 
        card.setMinWidth(500);
        card.setMaxHeight(1000);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 15;");

        // Create simple glowing shadow effect around the card with breathing animation
        DropShadow glowingShadow = new DropShadow();
        glowingShadow.setRadius(25);
        glowingShadow.setOffsetX(0);
        glowingShadow.setOffsetY(0);
        glowingShadow.setColor(Color.rgb(91, 44, 255, 0.2)); // Start with light glow
        
        // Apply the glowing shadow to the card
        card.setEffect(glowingShadow);
        
        // Create smooth intensity animation that goes up and down
        Timeline glowAnimation = new Timeline(
            new KeyFrame(Duration.ZERO, e -> {
                glowingShadow.setColor(Color.rgb(91, 44, 255, 0.2)); // Low intensity
                glowingShadow.setRadius(25);
            }),
            new KeyFrame(Duration.seconds(1.5), e -> {
                glowingShadow.setColor(Color.rgb(91, 44, 255, 0.35)); // Medium intensity
                glowingShadow.setRadius(30);
            }),
            new KeyFrame(Duration.seconds(3), e -> {
                glowingShadow.setColor(Color.rgb(91, 44, 255, 0.5)); // High intensity
                glowingShadow.setRadius(35);
            }),
            new KeyFrame(Duration.seconds(4.5), e -> {
                glowingShadow.setColor(Color.rgb(91, 44, 255, 0.35)); // Medium intensity
                glowingShadow.setRadius(30);
            }),
            new KeyFrame(Duration.seconds(6), e -> {
                glowingShadow.setColor(Color.rgb(91, 44, 255, 0.2)); // Back to low intensity
                glowingShadow.setRadius(25);
            })
        );
        glowAnimation.setCycleCount(Timeline.INDEFINITE);
        glowAnimation.setAutoReverse(false);
        glowAnimation.play();

        return card;
    }
    
    private VBox createHeader() {
        Image imageicon = new Image(getClass().getResourceAsStream("/assets/images/logo.png"));
        ImageView imageView = new ImageView(imageicon);
        imageView.setFitWidth(120);
        imageView.setPreserveRatio(true);

        Text title = new Text("AeroSense");
        title.setStyle("-fx-font-weight: Bold; -fx-font-size:40");
        title.setFill(Color.rgb(91, 44, 255));

        Text topic = new Text("Environmental Monitoring System");
        topic.setStyle("-fx-font-size:14");
        topic.setFill(Color.GRAY);

        VBox header = new VBox(12, imageView, title, topic);
        header.setAlignment(Pos.CENTER);
        return header;
    }
    
    private VBox createForm(Runnable backToSignIn) {
        // error message thing
        errorMessageLabel = new Label("");
        errorMessageLabel.setStyle("-fx-text-fill: red; -fx-font-size: 12; -fx-font-weight: bold;");
        errorMessageLabel.setVisible(false);
        
        Label fullName = new Label("Full Name:");
        fullName.setStyle("-fx-font-weight: Bold; -fx-font-size: 14");
        TextField fullNameTextField = new TextField();
        fullNameTextField.setPromptText("Enter your full name");
        fullNameTextField.setMaxWidth(450);
        fullNameTextField.setStyle("-fx-background-color: white; -fx-border-color: #dadce0; -fx-border-radius: 8; -fx-padding: 14; -fx-background-radius:8;-fx-font-size: 14;");

        Label userName = new Label("Email:");
        userName.setStyle("-fx-font-weight: Bold; -fx-font-size: 14");
        TextField userTextField = new TextField();
        userTextField.setPromptText("Enter your Email");
        userTextField.setMaxWidth(450);
        userTextField.setStyle("-fx-background-color: white; -fx-border-color: #dadce0; -fx-border-radius: 8; -fx-padding: 14; -fx-background-radius:8;-fx-font-size: 14;");

        Label password = new Label("Password:");
        password.setStyle("-fx-font-weight: Bold; -fx-font-size: 14");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your Password");
        passwordField.setMaxWidth(450);
        passwordField.setStyle("-fx-background-color: white; -fx-border-color: #dadce0; -fx-border-radius: 8; -fx-padding: 14; -fx-background-radius:8;-fx-font-size: 14;");

        Label confirmPassword = new Label("Confirm Password:");
        confirmPassword.setStyle("-fx-font-weight: Bold; -fx-font-size: 14");
        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm your Password");
        confirmPasswordField.setMaxWidth(450);
        confirmPasswordField.setStyle("-fx-background-color: white; -fx-border-color: #dadce0; -fx-border-radius: 8; -fx-padding: 14; -fx-background-radius:8;-fx-font-size: 14;");

        CheckBox agreeTerms = new CheckBox("I agree to the Terms and Conditions");
        agreeTerms.setStyle(" -fx-font-size: 14");
        Button signUpButton = new Button(" ✨  Sign Up");
        signUpButton.setMaxWidth(400);
        
        signUpButton.setStyle("-fx-background-color: linear-gradient(to right, #3B82F6, #8B5CF6); " +
                             "-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; " +
                             "-fx-background-radius: 8px; -fx-border-color: transparent;");

        // Add hover effect
        signUpButton.setOnMouseEntered(e -> {
            signUpButton.setStyle("-fx-background-color: linear-gradient(to right,  #3B82F6, #8B5CF6); " +
                                 "-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold; " +
                                 "-fx-background-radius: 8px; -fx-border-color: transparent;");
            signUpButton.setScaleX(1.05);
            signUpButton.setScaleY(1.05);
        });
        
        signUpButton.setOnMouseExited(e -> {
            signUpButton.setStyle("-fx-background-color: linear-gradient(to right, #3B82F6, #8B5CF6); " +
                                 "-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; " +
                                 "-fx-background-radius: 8px; -fx-border-color: transparent;");
            signUpButton.setScaleX(1.0);
            signUpButton.setScaleY(1.0);
        });

        VBox fullNameBox = new VBox(10, fullName, fullNameTextField);
        fullNameBox.setAlignment(Pos.CENTER_LEFT);
        VBox userNameBox = new VBox(10, userName, userTextField);
        userNameBox.setAlignment(Pos.CENTER_LEFT);
        VBox passwordBox = new VBox(10, password, passwordField);
        passwordBox.setAlignment(Pos.CENTER_LEFT);
        VBox confirmPasswordBox = new VBox(10, confirmPassword, confirmPasswordField);
        confirmPasswordBox.setAlignment(Pos.CENTER_LEFT);
        VBox form = new VBox();
        form.setAlignment(Pos.CENTER_LEFT);
        form.getChildren().addAll(fullNameBox, userNameBox, passwordBox, confirmPasswordBox, agreeTerms, signUpButton, errorMessageLabel);
        form.setSpacing(10);
        signUpButton.setOnAction(event -> {
            SignUpController.handleSignUp(fullNameTextField.getText().trim(), userTextField.getText().trim(),
                    passwordField.getText().trim(), confirmPasswordField.getText().trim());
            if(SignUpController.signUp){
                        backToSignIn.run();
            } else {
                errorMessageLabel.setText(SignUpController.errorMessege);
                form.setAlignment(Pos.CENTER_LEFT);
            }
           
        });
        return form;
    }
    
    private HBox createSignInRow(Runnable backToSignIn) {

        Label signInLabel = new Label("Already have an account?");
        signInLabel.setStyle("-fx-font-size: 14; -fx-text-fill: black;");
        Button signInButton = new Button("Sign In");
        signInButton.setStyle("-fx-background-color: transparent; -fx-text-fill: rgb(91,44,255); -fx-font-weight: Bold;-fx-font-size: 14;");
        signInButton.setOnAction(event -> {
            backToSignIn.run();
            
        });

        HBox signInRow = new HBox(8, signInLabel, signInButton);
        signInRow.setAlignment(Pos.CENTER);
        return signInRow;
    }
    
    private void handleSignUp(String fullName, String email, String password, String confirmPassword, boolean agreeTerms, Runnable backToSignIn) {
        
        hideErrorMessage();
        
        // check stuff
        if (fullName.isEmpty()) {
            showErrorMessage("Please enter your name.");
            return;
        }
        
        if (email.isEmpty()) {
            showErrorMessage("Please enter your email.");
            return;
        }
        
        if (password.isEmpty()) {
            showErrorMessage("Please enter a password.");
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            showErrorMessage("Passwords don't match.");
            return;
        }
        
        if (!agreeTerms) {
            showErrorMessage("Please agree to terms.");
            return;
        }
        
        // Create account locally
        showSuccessMessage("Account created! Welcome " + fullName + "!");
        
        // go to signin after 2 seconds
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(2), e -> {
            hideErrorMessage();
            backToSignIn.run(); // go back to signin
        }));
        timeline.play();
    }
    
    // show error in card
    private void showErrorMessage(String message) {
        errorMessageLabel.setText("❌ " + message);
        errorMessageLabel.setStyle("-fx-text-fill: red; -fx-font-size: 12; -fx-font-weight: bold;");
        errorMessageLabel.setVisible(true);
    }
    
    // show success in card
    private void showSuccessMessage(String message) {
        errorMessageLabel.setText("✅ " + message);
        errorMessageLabel.setStyle("-fx-text-fill: green; -fx-font-size: 12; -fx-font-weight: bold;");
        errorMessageLabel.setVisible(true);
    }
    
    // hide message
    private void hideErrorMessage() {
        errorMessageLabel.setVisible(false);
    }

}