package com.aerosense.view;

//package com.aerosense;

import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;

public class AboutUs {
    Scene AboutUsScene;
    Stage aboutUsPage;
    
    public void setAboutUsScene(Scene aboutUsScene) {
        AboutUsScene = aboutUsScene;
    }
    public void setAboutUsPage(Stage aboutUsPage) {
        this.aboutUsPage = aboutUsPage;
    }


    public  VBox createAboutus(Runnable backAction) {
        VBox card = new VBox(10);
        card.setAlignment(Pos.TOP_CENTER);
        card.setPadding(new Insets(30, 40, 30, 40));
        card.setStyle("-fx-background-color: linear-gradient(to bottom right, #e6f5ec, #eef4fc)");

        Button backButton = new Button("Back");
        backButton.setOnAction(event -> {
            if (backAction != null) {
                backAction.run();
            }
        });
        backButton.setStyle("-fx-background-color: #e0e7ef; -fx-text-fill: #2c3e50; -fx-font-size: 14; -fx-font-weight: bold; -fx-background-radius: 8; -fx-padding: 5 15;");
        HBox backBox = new HBox(backButton);
        backBox.setAlignment(Pos.TOP_LEFT);
        VBox.setMargin(backBox, new Insets(0, 0, 10, 0));

        Label title = new Label("About Our Project");
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        title.setTextFill(Color.web("#2c3e50"));
        title.setAlignment(Pos.CENTER);
        title.setMaxWidth(Double.MAX_VALUE);
        VBox.setMargin(title, new Insets(0, 0, 10, 0));

        Label projectDesc = new Label("Presenting Our Project AeroSense");
        projectDesc.setFont(Font.font("Segoe UI",FontWeight.BOLD, 30));
        projectDesc.setTextFill(Color.web("#2c1dd0ff"));
        projectDesc.setWrapText(true);
        projectDesc.setAlignment(Pos.CENTER);
        projectDesc.setMaxWidth(700);
        VBox.setMargin(projectDesc, new Insets(0, 0, 20, 0));

        Label classLabel = new Label("Our Institute - Core2Web");
        classLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        classLabel.setTextFill(Color.web("#2980b9"));
        classLabel.setAlignment(Pos.CENTER);
        classLabel.setMaxWidth(Double.MAX_VALUE);
        VBox.setMargin(classLabel, new Insets(10, 0, 5, 0));

        HBox clasBox = new HBox(50);
        clasBox.setAlignment(Pos.CENTER);

        Image logoImg = new Image(getClass().getResourceAsStream("/assets/images/C2w.png"));
        ImageView logo = new ImageView(logoImg);
        logo.setFitWidth(150);
        logo.setFitHeight(150);
        logo.setPreserveRatio(true);
        logo.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0.5, 0, 4);");

        Label classDesc = new Label("Core2Web is renowned for its real-world coding sessions, dedicated mentors, and hands-on project building, shaping students into job-ready professionals.");
        classDesc.setFont(Font.font("Segoe UI", 15));
        classDesc.setWrapText(true);
        classDesc.setTextFill(Color.web("#34495e"));
        classDesc.setMaxWidth(500);
        classDesc.setTextAlignment(TextAlignment.LEFT);
        HBox.setHgrow(classDesc, Priority.ALWAYS);

        clasBox.getChildren().addAll(logo, classDesc);
        VBox.setMargin(clasBox, new Insets(0, 0, 20, 0));

        Label sirLabel = new Label("Special Thanks to Shashi Sir");
        sirLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 24));
        sirLabel.setTextFill(Color.web("#2980b9"));
        sirLabel.setAlignment(Pos.CENTER);
        sirLabel.setMaxWidth(Double.MAX_VALUE);
        VBox.setMargin(sirLabel, new Insets(10, 0, 5, 0));

        HBox sirBox = new HBox(30);
        sirBox.setAlignment(Pos.CENTER);

        Image sirImage = new Image(getClass().getResourceAsStream("/assets/images/master.png"));
        ImageView imageView = new ImageView(sirImage);
        imageView.setFitWidth(350);
        imageView.setFitHeight(350);
        imageView.setPreserveRatio(true);
        imageView.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0.5, 0, 4);");

        Label sirDesc = new Label("We sincerely thank Shashi Sir for his inspirational teaching and constant support throughout our learning journey. His clear explanations and motivating guidance helped us turn complex concepts into achievable goals. The environment he created made learning truly engaging and effective. We are deeply grateful to Shashi Sir, Sachin Sir, Pramod Sir and the entire Core2Web team for their commitment to excellence and our growth.");
        sirDesc.setFont(Font.font("Segoe UI", 15));
        sirDesc.setWrapText(true);
        sirDesc.setTextFill(Color.web("#34495e"));
        sirDesc.setMaxWidth(500);
        sirDesc.setTextAlignment(TextAlignment.LEFT);
        HBox.setHgrow(sirDesc, Priority.ALWAYS);

        sirBox.getChildren().addAll(imageView, sirDesc);
        VBox.setMargin(sirBox, new Insets(0, 0, 20, 0));

        Label mentorLabel = new Label("Project Members :");
        mentorLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 22));
        mentorLabel.setTextFill(Color.web("#2980b9"));
        mentorLabel.setAlignment(Pos.CENTER);
        mentorLabel.setMaxWidth(Double.MAX_VALUE);
        VBox.setMargin(mentorLabel, new Insets(10, 0, 5, 0));

        Label mentors = new Label("Anjali Shelake, Sharvil Mane, Shreya Gade, Omkar Sutar");
        mentors.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        mentors.setTextFill(Color.web("#2c3e50"));
        mentors.setAlignment(Pos.CENTER);
        mentors.setMaxWidth(Double.MAX_VALUE);

        Label mentorDesc = new Label("Thank You From Bottom Of Our Heart To Entire Core2Web Team...");
        mentorDesc.setFont(Font.font("Segoe UI", 15));
        mentorDesc.setWrapText(true);
        mentorDesc.setTextFill(Color.web("#34495e"));
        mentorDesc.setTextAlignment(TextAlignment.CENTER);
        mentorDesc.setAlignment(Pos.CENTER);
        mentorDesc.setMaxWidth(700);
        VBox.setMargin(mentorDesc, new Insets(10, 0, 10, 0));

        card.getChildren().addAll(
            backBox,
            title,
            projectDesc,
            classLabel, clasBox,
            sirLabel, sirBox,
            mentorLabel, mentors,
            mentorDesc
        );

        return card;
    }
}
