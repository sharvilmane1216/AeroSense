package com.aerosense.view;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.application.HostServices;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import javafx.application.Application;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class NewsSection {

        private HostServices hostServices;

        public void setHostServices(HostServices hostServices) {
                this.hostServices = hostServices;
        }

        // Method to open links in browser with multiple fallback options
        private void openLinkInBrowser(String url) {
                System.out.println("Attempting to open link: " + url);
                try {
                        // First try using HostServices if available
                        if (hostServices != null) {
                                hostServices.showDocument(url);
                                System.out.println("Link opened using HostServices: " + url);
                                return;
                        }
                        
                        // Fallback 1: Try using Desktop API
                        if (java.awt.Desktop.isDesktopSupported()) {
                                java.awt.Desktop desktop = java.awt.Desktop.getDesktop();
                                if (desktop.isSupported(java.awt.Desktop.Action.BROWSE)) {
                                        desktop.browse(new java.net.URI(url));
                                        System.out.println("Link opened using Desktop API: " + url);
                                        return;
                                }
                        }
                        
                        // Fallback 2: Try using Runtime command
                        String os = System.getProperty("os.name").toLowerCase();
                        Runtime runtime = Runtime.getRuntime();
                        
                        if (os.contains("win")) {
                                // Windows
                                runtime.exec("rundll32 url.dll,FileProtocolHandler " + url);
                        } else if (os.contains("mac")) {
                                // macOS
                                runtime.exec("open " + url);
                        } else if (os.contains("nix") || os.contains("nux")) {
                                // Linux
                                runtime.exec("xdg-open " + url);
                        }
                        
                        System.out.println("Link opened using Runtime command: " + url);
                        
                } catch (Exception e) {
                        System.err.println("Failed to open link: " + url);
                        System.err.println("Error: " + e.getMessage());
                        
                        // Show error dialog to user
                        Platform.runLater(() -> {
                                Alert alert = new Alert(Alert.AlertType.ERROR);
                                alert.setTitle("Link Error");
                                alert.setHeaderText("Cannot Open Link");
                                alert.setContentText("Unable to open the link in your browser.\n\nURL: " + url + 
                                                    "\n\nPlease copy this URL and paste it in your browser manually.");
                                alert.showAndWait();
                        });
                }
        }

        private static final String API_KEY = "AIzaSyD3ixbQ1GseBwkAv4-wddekyvWvSyoqz9Y";
        private static final String CX = "11ff71529a25c4cac";

        private VBox newsBox = new VBox(10);

        Stage newsStage;
        Scene newsScene;

        public Stage getNewsStage() {
                return newsStage;
        }

        public void setNewsStage(Stage newsStage) {
                this.newsStage = newsStage;
        }

        public Scene getNewsScene() {
                return newsScene;
        }

        public void setNewsScene(Scene newsScene) {
                this.newsScene = newsScene;
        }

        // search news
        TextField searchField = new TextField();

        public VBox searchNews() {

                Label searchLabel = new Label("Search News");

                searchLabel.setStyle(
                                "-fx-background-color: #ffffff; -fx-padding: 10; -fx-border-radius: 5; -fx-background-radius: 5;");

                searchLabel.setFont(Font.font("Arial", FontWeight.BOLD, 17));
                searchLabel.setPadding(new Insets(10));
                searchLabel.setAlignment(Pos.CENTER_LEFT);
                // TextField searchField = new TextField();

                // if (object != null) {
                // searchField.setText((String) object);
                // } else {
                // searchField.setPromptText("Search articles..");
                // }

                searchField.setPromptText("Search Articles...");

                Button searchButton = new Button("Search");

                searchButton.setOnAction(e -> {
                        String query = searchField.getText();
                        if (!query.isEmpty()) {
                                fetchNews(query);
                        }
                });

                searchField.addEventHandler(MouseEvent.MOUSE_ENTERED, e -> {
                        searchField.setStyle(
                                        "-fx-background-color: #ffffff; -fx-border-color: #464646ff; -fx-border-radius: 5; -fx-padding: 5;");
                });
                searchField.addEventHandler(MouseEvent.MOUSE_EXITED, e -> {
                        searchField.setStyle(
                                        "-fx-background-color: #ffffff; -fx-border-color: #cccccc; -fx-border-radius: 5; -fx-padding: 5;");
                });
                searchField.setStyle(
                                "-fx-background-color: #ffffff; -fx-border-color: #cccccc; -fx-border-radius:5; -fx-padding: 5;");
                searchField.setFont(Font.font("Arial", FontWeight.NORMAL, 14));

                VBox searchCategory = new VBox(searchLabel, new HBox(5, searchField, searchButton));
                DropShadow shadow = new DropShadow();
                shadow.setRadius(8);
                shadow.setColor(Color.rgb(0, 0, 0, 0.15));
                searchCategory.setEffect(shadow);
                searchCategory.setStyle(
                                "-fx-background-color: white; -fx-border-radius: 10; -fx-background-radius:10;");
                searchCategory.setMaxHeight(300);
                searchCategory.setMaxWidth(300);
                // searchCategory.setStyle("-fx-background-color: #ffffff");
                searchCategory.setPadding(new Insets(10));
                return searchCategory;
        }

        // Left Side Category Select Box

        public Pane CategorySelect() {

                VBox container = new VBox(15);
                container.setAlignment(Pos.TOP_LEFT);
                container.setPadding(new Insets(20));
                container.setPrefWidth(250);
                container.setBackground(
                                new Background(new BackgroundFill(Color.WHITE, new CornerRadii(15),
                                                Insets.EMPTY)));
                container.setBorder(new Border(
                                new BorderStroke(Color.LIGHTGRAY, BorderStrokeStyle.SOLID, new CornerRadii(15),
                                                new BorderWidths(1))));
                container.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 10, 0,0, 4);");

                Label title = new Label("Categories");
                title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill:black;");

                Label all = new Label("All");
                Label environment = new Label("Environment");
                Label health = new Label("Health");
                Label technology = new Label("Technology");
                Label climate = new Label("Climate");

                Label[] labels = { all, environment, health, technology, climate };
                for (Label label : labels) {
                        label.setOnMouseClicked(e -> {
                                searchField.setText(label.getText());
                                fetchNews(label.getText());
                        });
                }

                // Style for all category labels
                for (Label label : labels) {
                        label.setStyle("-fx-font-size: 14px; -fx-text-fill: black; -fx-padding: 8 10,8 10;");
                        label.setMaxWidth(Double.MAX_VALUE);

                }

                // label.setOnDragDetected(event -> {
                // String query = label.getText();
                // fetchNews(query);
                // });

                // Gradient for selected item
                LinearGradient gradient = new LinearGradient(
                                0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                                new Stop(0, Color.web("#4A90E2")),
                                new Stop(1, Color.web("#9B51E0")));

                // Click selection logic
                for (Label label : labels) {

                        label.addEventHandler(MouseEvent.ANY, e -> {
                                for (Label l : labels) {
                                        l.setBackground(null);
                                        l.setTextFill(Color.BLACK);
                                }
                                label.setBackground(new Background(
                                                new BackgroundFill(gradient, new CornerRadii(5), Insets.EMPTY)));
                                label.setTextFill(Color.WHITE);
                        });
                }
                // Default selected ("All")
                all.setBackground(new Background(new BackgroundFill(gradient, new CornerRadii(5), Insets.EMPTY)));
                all.setTextFill(Color.WHITE);

                container.getChildren().addAll(title, all, environment, health, technology,
                                climate);

                return container;
        }

        // Fetch news from API and display in newsBox

        public void fetchNews(String query) {
                // Clear previous news items
                newsBox.getChildren().clear();
                
                // Add loading indicator
                VBox loadingBox = new VBox(10);
                loadingBox.setAlignment(Pos.CENTER);
                loadingBox.setPadding(new Insets(30));
                loadingBox.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-border-radius: 12;");
                
                Label loadingIcon = new Label("🔄");
                loadingIcon.setStyle("-fx-font-size: 24px;");
                
                Label loadingText = new Label("Loading news for: " + query);
                loadingText.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #4A90E2;");
                
                Label loadingSubtext = new Label("Please wait while we fetch the latest articles...");
                loadingSubtext.setStyle("-fx-font-size: 14px; -fx-text-fill: #666;");
                
                loadingBox.getChildren().addAll(loadingIcon, loadingText, loadingSubtext);
                newsBox.getChildren().add(loadingBox);

                new Thread(() -> {
                        try {
                                String urlStr = String.format(
                                                "https://www.googleapis.com/customsearch/v1?q=%s&key=%s&cx=%s",
                                                URLEncoder.encode(query, StandardCharsets.UTF_8.name()),
                                                API_KEY,
                                                CX);

                                URL url = new URL(urlStr);
                                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                                conn.setRequestMethod("GET");

                                BufferedReader reader = new BufferedReader(
                                                new InputStreamReader(conn.getInputStream()));
                                StringBuilder response = new StringBuilder();
                                String line;
                                while ((line = reader.readLine()) != null)
                                        response.append(line);
                                reader.close();

                                // Clear loading indicator before showing results
                                Platform.runLater(() -> newsBox.getChildren().clear());
                                
                                parseAndDisplayNews(response.toString());

                                System.out.println("News fetched successfully for query: " + query);

                        } catch (Exception e) {
                                Platform.runLater(() -> {
                                        newsBox.getChildren().clear();
                                        VBox errorBox = new VBox(10);
                                        errorBox.setAlignment(Pos.CENTER);
                                        errorBox.setPadding(new Insets(30));
                                        errorBox.setStyle("-fx-background-color: #ffebee; -fx-background-radius: 12; -fx-border-radius: 12;");
                                        
                                        Label errorIcon = new Label("❌");
                                        errorIcon.setStyle("-fx-font-size: 24px;");
                                        
                                        Label errorText = new Label("Failed to load news");
                                        errorText.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #d32f2f;");
                                        
                                        Label errorSubtext = new Label("Error: " + e.getMessage());
                                        errorSubtext.setStyle("-fx-font-size: 14px; -fx-text-fill: #666;");
                                        errorSubtext.setWrapText(true);
                                        
                                        errorBox.getChildren().addAll(errorIcon, errorText, errorSubtext);
                                        newsBox.getChildren().add(errorBox);
                                });
                        }
                }).start();
        }

        

        private void parseAndDisplayNews(String jsonResponse) {
                JsonObject jsonObject = JsonParser.parseString(jsonResponse).getAsJsonObject();
                JsonArray items = jsonObject.getAsJsonArray("items");

                if (items == null || items.size() == 0) {
                        System.out.println("No news found for the given query.");
                        Platform.runLater(() -> {
                                VBox noNewsBox = new VBox(10);
                                noNewsBox.setAlignment(Pos.CENTER);
                                noNewsBox.setPadding(new Insets(30));
                                noNewsBox.setStyle("-fx-background-color: #fff3e0; -fx-background-radius: 12; -fx-border-radius: 12;");
                                
                                Label noNewsIcon = new Label("📰");
                                noNewsIcon.setStyle("-fx-font-size: 24px;");
                                
                                Label noNewsText = new Label("No news found");
                                noNewsText.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #ef6c00;");
                                
                                Label noNewsSubtext = new Label("Try searching for different keywords or check back later.");
                                noNewsSubtext.setStyle("-fx-font-size: 14px; -fx-text-fill: #666;");
                                
                                noNewsBox.getChildren().addAll(noNewsIcon, noNewsText, noNewsSubtext);
                                newsBox.getChildren().add(noNewsBox);
                        });
                        return;
                }

                for (JsonElement itemElem : items) {

                        JsonObject item = itemElem.getAsJsonObject();

                        String title = item.get("title").getAsString();
                        String snippet = item.has("snippet") ? item.get("snippet").getAsString() : "No description";
                        String link = item.get("link").getAsString();

                        String imageUrl = null;
                        try {
                                imageUrl = item.getAsJsonObject("pagemap")
                                                .getAsJsonArray("cse_thumbnail")
                                                .get(0).getAsJsonObject()
                                                .get("src").getAsString();
                        } catch (Exception ignored) {
                        }

                        VBox itemBox = new VBox(15);
                        itemBox.setPadding(new Insets(20));

                        // Consistent styling with other cards in the application
                        itemBox.setStyle(
                                        "-fx-background-color: white; -fx-background-radius: 12; " +
                                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 3, 0, 0, 1); -fx-opacity: 0.95;");

                        // Enhanced hover effect to match application style
                        itemBox.setOnMouseEntered(
                                        e -> {
                                                itemBox.setStyle(
                                                                "-fx-background-color: #f8fafc; -fx-background-radius: 12; " +
                                                                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 8, 0, 0, 3); " +
                                                                "-fx-opacity: 1.0; -fx-scale-x: 1.02; -fx-scale-y: 1.02;");
                                        });
                        itemBox.setOnMouseExited(
                                        e -> {
                                                itemBox.setStyle(
                                                                "-fx-background-color: white; -fx-background-radius: 12; " +
                                                                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 3, 0, 0, 1); " +
                                                                "-fx-opacity: 0.95; -fx-scale-x: 1.0; -fx-scale-y: 1.0;");
                                        });

                        // Enhanced title styling
                        Label titleLabel = new Label(title);
                        titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 18px; -fx-text-fill: #1e293b; -fx-wrap-text: true;");
                        titleLabel.setWrapText(true);

                        // Enhanced description styling
                        Label descLabel = new Label(snippet);
                        descLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #64748b; -fx-line-spacing: 2px;");
                        descLabel.setWrapText(true);
                        descLabel.setPrefHeight(Region.USE_COMPUTED_SIZE);

                        // Enhanced link styling
                        Hyperlink linkLabel = new Hyperlink("🔗 Read Full Article");
                        linkLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #4169E1; -fx-font-weight: bold; " +
                                          "-fx-underline: false; -fx-cursor: hand;");
                        linkLabel.setOnMouseEntered(e -> linkLabel.setStyle(
                                "-fx-font-size: 13px; -fx-text-fill: #8A2BE2; -fx-font-weight: bold; " +
                                "-fx-underline: true; -fx-cursor: hand;"));
                        linkLabel.setOnMouseExited(e -> linkLabel.setStyle(
                                "-fx-font-size: 13px; -fx-text-fill: #4169E1; -fx-font-weight: bold; " +
                                "-fx-underline: false; -fx-cursor: hand;"));
                        linkLabel.setOnAction(e -> {
                                openLinkInBrowser(link);
                        });

                        // Image styling if available
                        if (imageUrl != null) {
                                ImageView imageView = new ImageView(new Image(imageUrl, 400, 200, true, true));
                                imageView.setStyle("-fx-background-radius: 8; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 2, 0, 0, 1);");
                                imageView.setPreserveRatio(true);
                                imageView.setSmooth(true);
                                
                                // Create separator line
                                Region separator = new Region();
                                separator.setPrefHeight(1);
                                separator.setStyle("-fx-background-color: #e2e8f0;");
                                
                                itemBox.getChildren().addAll(imageView, separator, titleLabel, descLabel, linkLabel);
                        } else {
                                // Create top accent line for articles without images
                                Region accentLine = new Region();
                                accentLine.setPrefHeight(3);
                                accentLine.setStyle("-fx-background-color: linear-gradient(to right, #4169E1, #8A2BE2); -fx-background-radius: 2;");
                                
                                itemBox.getChildren().addAll(accentLine, titleLabel, descLabel, linkLabel);
                        }
                        System.out.println("News item added: " + title);
                        Platform.runLater(() -> newsBox.getChildren().add(itemBox));
                }
        }

        // private VBox createNewsItem(String title, String description) {

        // VBox newsItem = new VBox(20);
        // newsItem.setPadding(new Insets(20));
        // newsItem.setStyle("-fx-background-color: white; -fx-border-radius: 10;
        // -fx-background-radius: 10;");
        // newsItem.setEffect(new DropShadow(5, Color.GRAY));
        // newsItem.setPrefWidth(400);
        // newsItem.setPrefHeight(400);

        // Label titleLabel = new Label(title);
        // titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        // titleLabel.setTextFill(Color.DARKBLUE);
        // titleLabel.setWrapText(true);

        // Label descriptionLabel = new Label(description);
        // descriptionLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        // descriptionLabel.setTextFill(Color.DARKGRAY);
        // descriptionLabel.setWrapText(true);
        // VBox.setVgrow(descriptionLabel, Priority.ALWAYS);

        // Label timeIcon = new Label("\uD83D\uDD50"); // clock emoji
        // timeIcon.setFont(Font.font(10));
        // Label timeLabel = new Label("2 hours ago");
        // timeLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 12));
        // HBox timeSection = new HBox(6, timeIcon, timeLabel);

        // timeSection.setPadding(new Insets(10, 0, 0, 0));
        // timeSection.setSpacing(5);
        // timeSection.setPrefWidth(400);
        // timeSection.setPrefHeight(100);
        // timeSection.setAlignment(Pos.BOTTOM_LEFT);
        // timeSection.setStyle("-fx-background-color: transparent; -fx-alignment :
        // bottom-left;");

        // // Hover effect
        // newsItem.setOnMouseEntered(
        // e -> {
        // newsItem.setStyle(
        // "-fx-background-color: #f1f5f9; -fx-background-radius: 12;"
        // + "-fx-border-radius: 12; -fx-effect:
        // dropshadow(three-pass-box,rgba(0,0,0,0.2), 12, 0, 0, 6);");
        // });
        // newsItem.setOnMouseExited(
        // e -> {
        // newsItem.setStyle("-fx-background-color: white; -fx-background-radius: 12;"
        // + "-fx-border-radius: 12; -fx-effect:
        // dropshadow(three-pass-box,rgba(0,0,0,0.1), 10, 0, 0, 5);");

        // });
        // newsItem.getChildren().addAll(titleLabel, descriptionLabel, timeSection);
        // return newsItem;

        // }

        // Main method to create the news section
        // This method will be called in the main application to display the news
        // section

        public VBox createNewsSection(Runnable back) {
                newsBox.setStyle("-fx-background-color: transparent; -fx-spacing: 20;");
                newsBox.setPadding(new Insets(10));
                
                ScrollPane scrollPane = new ScrollPane(newsBox);
                scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
                scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
                scrollPane.setFitToWidth(true);
                scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");

                Label titleLine = new Label("Latest Environmental News");
                titleLine.setFont(Font.font("Arial", FontWeight.BOLD, 30));
                titleLine.setStyle("-fx-text-fill: #1e293b;");
                
                Label title2 = new Label("Stay updated with the latest environmental and health news");
                title2.setFont(Font.font("Arial", FontWeight.NORMAL, 20));
                title2.setStyle("-fx-text-fill: #64748b;");

                VBox leftVbox = new VBox(searchNews(), CategorySelect());
                leftVbox.setPadding(new Insets(10));
                leftVbox.setSpacing(20);

                VBox rightVBox = new VBox(titleLine, title2, scrollPane);
                rightVBox.setPadding(new Insets(10));
                rightVBox.setSpacing(15);
                VBox.setVgrow(scrollPane, Priority.ALWAYS);

                HBox content = new HBox(leftVbox, rightVBox);
                content.setSpacing(20);
                content.setPadding(new Insets(30));

                VBox mainSection = new VBox();
                mainSection.setStyle("-fx-background-color: linear-gradient(to right, #d5f7f5ff, #ffffffff)");

                mainSection.getChildren().addAll(ChatPage.createChatBotDashboard(back,"Latest News"), content);
                
                // Automatically load default news when page is created
                Platform.runLater(() -> {
                    // Add enhanced loading indicator
                    VBox loadingContainer = new VBox(15);
                    loadingContainer.setAlignment(Pos.CENTER);
                    loadingContainer.setPadding(new Insets(40));
                    loadingContainer.setStyle("-fx-background-color: white; -fx-background-radius: 12; " +
                                            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 3, 0, 0, 1);");
                    
                    Label loadingIcon = new Label("🔄");
                    loadingIcon.setStyle("-fx-font-size: 32px;");
                    
                    Label loadingText = new Label("Loading Latest Environmental News");
                    loadingText.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #4169E1;");
                    
                    Label loadingSubtext = new Label("Fetching the most recent articles for you...");
                    loadingSubtext.setStyle("-fx-font-size: 14px; -fx-text-fill: #64748b;");
                    
                    loadingContainer.getChildren().addAll(loadingIcon, loadingText, loadingSubtext);
                    newsBox.getChildren().add(loadingContainer);
                    
                    // Load default environmental news
                    fetchNews("environment news today");
                });
                
                return mainSection;
        }

}
