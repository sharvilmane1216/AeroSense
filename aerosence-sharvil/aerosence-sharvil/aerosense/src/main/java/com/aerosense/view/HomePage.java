package com.aerosense.view;

import java.util.ArrayList;
import java.util.List;

import com.aerosense.controller.WeatherService;
import com.aerosense.dao.Firebaseinit;
import com.aerosense.model.FireBaseModel;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.animation.Interpolator;
import javafx.application.Application;
import javafx.application.HostServices;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.util.Duration;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.BackgroundImage;
import javafx.scene.layout.BackgroundPosition;
import javafx.scene.layout.BackgroundRepeat;
import javafx.scene.layout.BackgroundSize;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Polygon;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;

public class HomePage  {
    Stage homeStage;
    Scene homeScene, signInScene, chatScene , shopScene,newsScene, rankingScene;
    private HostServices hostServices; // For opening links in browser
    
    public void setSignInScene(Scene signInScene) {
        this.signInScene = signInScene;
    }
    
    public void setHostServices(HostServices hostServices) {
        this.hostServices = hostServices;
    }
    


    private WeatherService weatherService; // weather service for the page
    private HBox weatherDashboard; // reference to weather dashboard
    private HBox healthRecommendations; // reference to health recommendations
    
    // References to components that need dynamic updates
    private VBox aqiTrendChart; // reference to AQI trend chart
    
    // Current location tracking
    private String currentLocationCoordinates = "18.5204,73.8567"; // Default to Pune
    private String currentLocationName = "Pune";
    
    // References to individual weather cards for updating
    private VBox tempCard;
    private VBox humidityCard;
    private VBox windCard;
    private VBox aqiCard;
    
    public HomePage() {
        this.weatherService = new WeatherService(); // initialize weather service
    }
    
    // Getter methods for current location
    public String getCurrentLocationCoordinates() {
        return currentLocationCoordinates;
    }
    
    public String getCurrentLocationName() {
        return currentLocationName;
    }
    
    
    private String getCityCoordinates(String cityName) {
        // Map of major Indian cities with their coordinates
        switch (cityName.toLowerCase()) {
            case "delhi, india":
            case "delhi":
                return "28.6139,77.2090";
            case "mumbai, india":
            case "mumbai":
                return "19.0760,72.8777";
            case "kolkata, india":
            case "kolkata":
                return "22.5726,88.3639";
            case "bangalore, india":
            case "bangalore":
                return "12.9716,77.5946";
            case "chennai, india":
            case "chennai":
                return "13.0827,80.2707";
            case "hyderabad, india":
            case "hyderabad":
                return "17.3850,78.4867";
            case "pune, india":
            case "pune":
                return "18.5204,73.8567";
            case "ahmedabad, india":
            case "ahmedabad":
                return "23.0225,72.5714";
            default:
                return "18.5204,73.8567"; // Default to Pune
        }
    }
    
    // update weather data for new location
    private void updateWeatherForLocation(String coordinates) {
        try {
            System.out.println("Starting weather update for coordinates: " + coordinates);
            
            if (coordinates == null || coordinates.isEmpty()) {
                System.out.println("Error: Invalid coordinates provided");
                return;
            }
            
            // use the refresh methods from weather service
            String newWeatherData = weatherService.refreshWeatherData(coordinates);
            String newDetailedWeather = weatherService.refreshDetailedWeatherForHealth(coordinates);
            
            System.out.println("Weather service returned: " + newWeatherData);
            System.out.println("Detailed weather: " + newDetailedWeather);
            
            // refresh the weather dashboard with new data
            refreshWeatherDashboard(newWeatherData, newDetailedWeather);
            
            // Update AQI card with data for the new location
            updateAQICard(coordinates);
            
            // Update AQI trend chart with new location data
            updateAQITrend();
            
            System.out.println("Weather update completed successfully");
            
        } catch (Exception e) {
            System.out.println("Error updating weather: " + e.getMessage());
            e.printStackTrace();
        }
    }
   
    
    // refresh weather dashboard with new data
    private void refreshWeatherDashboard(String weatherData, String detailedWeather) {
        // parse the new weather data
        WeatherData newWeather = parseWeatherResponse(weatherData);
        
        // log the new weather data
        System.out.println("=== WEATHER REFRESH ===");
        System.out.println("New weather data: " + weatherData);
        System.out.println("Temperature: " + newWeather.temperature + " - " + newWeather.tempStatus);
        System.out.println("Humidity: " + newWeather.humidity + " - " + newWeather.humidityStatus);
        System.out.println("Wind: " + newWeather.windSpeed + " - " + newWeather.windStatus);
        System.out.println("Detailed weather: " + detailedWeather);
        System.out.println("=== REFRESH COMPLETE ===");
        
        // Update the actual UI cards if they exist
        if (tempCard != null) {
            updateWeatherCard(tempCard, "Temperature", newWeather.temperature, newWeather.tempStatus);
        }
        if (humidityCard != null) {
            updateWeatherCard(humidityCard, "Humidity", newWeather.humidity, newWeather.humidityStatus);
        }
        if (windCard != null) {
            updateWeatherCard(windCard, "Wind Speed", newWeather.windSpeed, newWeather.windStatus);
        }
        
        // Update AQI card with real data if coordinates are available
        if (aqiCard != null) {
            updateAQICard();
        }
        
        // Update health recommendations with new detailed weather
        if (healthRecommendations != null) {
            updateHealthRecommendations(detailedWeather);
        }
    }
    
    // Helper method to update individual weather card values
    private void updateWeatherCard(VBox card, String title, String value, String status) {
        try {
            // The weather card structure: titleLabel, valueLabel, statusLabel
            if (card.getChildren().size() >= 3) {
                Label valueLabel = (Label) card.getChildren().get(1);
                Label statusLabel = (Label) card.getChildren().get(2);
                
                valueLabel.setText(value);
                statusLabel.setText(status);
                
                System.out.println("Updated " + title + " card: " + value + " - " + status);
            }
        } catch (Exception e) {
            System.out.println("Error updating " + title + " card: " + e.getMessage());
        }
    }
    
    // Helper method to update AQI card with real data
    private void updateAQICard() {
        try {
            // Get AQI data for current location (we'll use Pune as default, but this could be enhanced to use the selected city)
            String aqiData = weatherService.getAQIData("18.5204,73.8567"); // Default coordinates for Pune
            String aqiValue = "45";
            String aqiStatus = "Good";
            
            if (aqiData != null && !aqiData.equals("AQI: Unavailable") && !aqiData.equals("AQI: Error")) {
                // Parse AQI data like "50 (Good)" or "150 (Poor)"
                if (aqiData.contains("(") && aqiData.contains(")")) {
                    aqiValue = aqiData.substring(0, aqiData.indexOf("(")).trim();
                    aqiStatus = aqiData.substring(aqiData.indexOf("(") + 1, aqiData.indexOf(")")).trim();
                }
            }
            
            // Update the AQI card
            if (aqiCard.getChildren().size() >= 3) {
                Label valueLabel = (Label) aqiCard.getChildren().get(1);
                Label statusLabel = (Label) aqiCard.getChildren().get(2);
                
                valueLabel.setText(aqiValue);
                statusLabel.setText(aqiStatus);
                
                // Update status label color
                String statusColor = getAQIStatusColor(aqiStatus);
                statusLabel.setStyle("-fx-background-color: " + statusColor + ";" +
                                   "-fx-background-radius: 15;" +
                                   "-fx-padding: 5 10 5 10;");
                statusLabel.setTextFill(Color.WHITE);
                
                System.out.println("Updated AQI card: " + aqiValue + " - " + aqiStatus);
            }
        } catch (Exception e) {
            System.out.println("Error updating AQI card: " + e.getMessage());
        }
    }
    
    // Enhanced version to update AQI for specific coordinates
    private void updateAQICard(String coordinates) {
        try {
            String aqiData = weatherService.getAQIData(coordinates);
            String aqiValue = "45";
            String aqiStatus = "Good";
            
            if (aqiData != null && !aqiData.equals("AQI: Unavailable") && !aqiData.equals("AQI: Error")) {
                if (aqiData.contains("(") && aqiData.contains(")")) {
                    aqiValue = aqiData.substring(0, aqiData.indexOf("(")).trim();
                    aqiStatus = aqiData.substring(aqiData.indexOf("(") + 1, aqiData.indexOf(")")).trim();
                }
            }
            
            // Update the AQI card
            if (aqiCard.getChildren().size() >= 3) {
                Label valueLabel = (Label) aqiCard.getChildren().get(1);
                Label statusLabel = (Label) aqiCard.getChildren().get(2);
                
                valueLabel.setText(aqiValue);
                statusLabel.setText(aqiStatus);
                
                // Update status label color
                String statusColor = getAQIStatusColor(aqiStatus);
                statusLabel.setStyle("-fx-background-color: " + statusColor + ";" +
                                   "-fx-background-radius: 15;" +
                                   "-fx-padding: 5 10 5 10;");
                statusLabel.setTextFill(Color.WHITE);
                
                System.out.println("Updated AQI card for coordinates " + coordinates + ": " + aqiValue + " - " + aqiStatus);
            }
        } catch (Exception e) {
            System.out.println("Error updating AQI card for coordinates " + coordinates + ": " + e.getMessage());
        }
    }
    private void updateHealthRecommendations(String detailedWeather) {
        try {
            // Get current weather data for updated recommendations
            WeatherData currentWeather = parseWeatherResponse(weatherService.getDefaultWeather());
            
            // Generate updated recommendations based on current conditions
            String exerciseRecommendation = getExerciseRecommendation(currentWeather, detailedWeather);
            String indoorRecommendation = getIndoorRecommendation(currentWeather, detailedWeather);
            String healthRecommendation = getHealthRecommendation(currentWeather, detailedWeather);
            
            // Update the health recommendations container with new data
            if (healthRecommendations != null && healthRecommendations.getChildren().size() >= 3) {
                // Get the three recommendation cards
                VBox exerciseCard = (VBox) healthRecommendations.getChildren().get(0);
                VBox indoorCard = (VBox) healthRecommendations.getChildren().get(1);
                VBox healthCard = (VBox) healthRecommendations.getChildren().get(2);
                
                // Update each card's description text (3rd child is the description label)
                if (exerciseCard.getChildren().size() >= 3) {
                    Label exerciseDesc = (Label) exerciseCard.getChildren().get(2);
                    exerciseDesc.setText(exerciseRecommendation);
                }
                
                if (indoorCard.getChildren().size() >= 3) {
                    Label indoorDesc = (Label) indoorCard.getChildren().get(2);
                    indoorDesc.setText(indoorRecommendation);
                }
                
                if (healthCard.getChildren().size() >= 3) {
                    Label healthDesc = (Label) healthCard.getChildren().get(2);
                    healthDesc.setText(healthRecommendation);
                }
                
                System.out.println("Updated health recommendations:");
                System.out.println("Exercise: " + exerciseRecommendation);
                System.out.println("Indoor: " + indoorRecommendation);
                System.out.println("Health: " + healthRecommendation);
            }
        } catch (Exception e) {
            System.out.println("Error updating health recommendations: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // simple weather data holder
    static class WeatherData {
        String temperature = "25°C";
        String tempStatus = "Comfortable";
        String humidity = "65%";
        String humidityStatus = "Normal";
        String windSpeed = "8 km/h";
        String windStatus = "Light Breeze";
    }
    
    public void handleBack() {
        homeStage.setScene(homeScene);
    }

    public void initializeNewsPage() {

        NewsSection newsPage = new NewsSection();
        
        // Pass HostServices to NewsSection for opening links
        if (hostServices != null) {
            newsPage.setHostServices(hostServices);
            System.out.println("HostServices passed to NewsSection successfully");
        } else {
            System.out.println("Warning: HostServices is null - links may not work properly");
        }
        
        // VBox vBox = shopPage.createShopPage(this::handleBack);
        ScrollPane scrollPane = new ScrollPane(newsPage.createNewsSection(this::handleBack));
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        newsScene = new Scene( scrollPane , 1430, 830);
        newsPage.setNewsScene(newsScene);
        homeStage.setScene(newsScene);
        newsPage.setNewsStage(homeStage);

        
        
    }

    public void initializeShopPage() {

        ShopPage shopPage = new ShopPage();
        shopPage.setShopPageStage(homeStage);
        shopPage.setAsCurrentInstance(); // Set as current instance for cart counter updates
        // VBox vBox = shopPage.createShopPage(this::handleBack);
        ScrollPane scrollPane = new ScrollPane(shopPage.createShopPage(this::handleBack));
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        shopPage.setShopPageScene(homeScene);
        shopScene = new Scene( scrollPane , 1430, 830);
        shopPage.setShopPageScene(shopScene);
        homeStage.setScene(shopScene);
        
        

        
        
    }

    public void initializeRankingPage() {
        RankingPageui rankingPage = new RankingPageui();
        rankingPage.setRankingStage(homeStage);
        ScrollPane scrollPane = rankingPage.createRankingPage(this::handleBack);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        Scene rankingScene = new Scene(scrollPane, 1430, 830);
        rankingPage.setRankingScene(rankingScene);
        homeStage.setScene(rankingScene);
    }

    public void initilizeProfilePage() {
        ProfilePage profilePage = new ProfilePage();
        
        ScrollPane scrollPane = profilePage.createProfilePage(this::handleBack);

        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        Scene profileScene = new Scene(scrollPane, 1430, 830);
        homeStage.setScene(profileScene);
        profilePage.setProfileScene(profileScene);
        profilePage.setProfileStage(homeStage);
        profilePage.setSignInScene(signInScene);

    }
    public void initilizeChatScene() {
        
        ChatPage chatPage = new ChatPage(currentLocationCoordinates, currentLocationName);
        chatPage.setChatPageStage(homeStage);
        VBox chatBox = chatPage.createChatCardVBox(this::handleBack);
        
        Scene chatsceneBox = new Scene(chatBox, 1430, 830);
        
        chatPage.setChatPageScene(chatsceneBox);
        this.chatScene = chatsceneBox; 
        homeStage.setScene(chatsceneBox); 

    }

    public void setsignInScene(Scene signInScene) {
        this.signInScene = signInScene;
    }
    
    public void sethomeScene(Scene homeScene) {
        this.homeScene = homeScene;
    }

    public void sethomeStage(Stage homeStage) {
        this.homeStage = homeStage;
    }
    
    public StackPane createHomePage(Runnable backRunnable){

      

      
        VBox hBox2 = createAeroSenseDashboard();
        

        //health card amd chart
        VBox healthStatusCard = createHealthStatusCard();
        aqiTrendChart = createAQITrendChart();
        

        aqiTrendChart.setAlignment(Pos.CENTER);
        aqiTrendChart.setPadding(new Insets(20));
        aqiTrendChart.setMaxWidth(600);
        aqiTrendChart.setMaxHeight(400);
        
         
        healthStatusCard.setMaxWidth(600);
        healthStatusCard.setMaxHeight(400);
        healthStatusCard.setAlignment(Pos.CENTER);
        
        // Create centered container for AQI chart and health status card side by side
        HBox chartAndHealthBox = new HBox(30, aqiTrendChart, healthStatusCard);
        chartAndHealthBox.setAlignment(Pos.CENTER);
        chartAndHealthBox.setPadding(new Insets(20));


        // Welcome label
        VBox welcomeBox = new VBox();
        welcomeBox.setAlignment(Pos.TOP_LEFT);
        Label welcomeLabel = new Label("Welcome back "+FireBaseModel.name+"!");
        Label dashLabel = new Label("Here's your environmental monitoring dashboard");
        dashLabel.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 18));
        
        // Cities button to show overlay
        Button citiesButton = new Button("🏭 Top Cities");
        citiesButton.setStyle("-fx-background-color: #4169E1; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 20; -fx-background-radius: 8; -fx-cursor: hand;");
        
        citiesButton.setOnMouseEntered(e -> {
            citiesButton.setStyle("-fx-background-color: #5a7fd6; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 20; -fx-background-radius: 8; -fx-cursor: hand;");
        });
        
        citiesButton.setOnMouseExited(e -> {
            citiesButton.setStyle("-fx-background-color: #4169E1; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 20; -fx-background-radius: 8; -fx-cursor: hand;");
        });
        
       welcomeBox.getChildren().addAll(welcomeLabel, dashLabel, citiesButton);
       welcomeLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 30));
       HBox welcomeHBox = new HBox(welcomeBox);
       welcomeHBox.setAlignment(Pos.CENTER_LEFT);
       welcomeHBox.setPadding(new Insets(20, 20, 20, 120));
         
        //weather dashboard - centered
        WeatherService weatherService = new WeatherService();
        this.weatherDashboard = createWeatherDashboard(weatherService);
        this.weatherDashboard.setAlignment(Pos.CENTER);
        this.weatherDashboard.setPadding(new Insets(20));
        
        // Create centered container for weather dashboard
        VBox weatherContainer = new VBox();
        weatherContainer.setAlignment(Pos.CENTER);
        weatherContainer.getChildren().add(this.weatherDashboard);
        
        // Health recommendations - centered
        this.healthRecommendations = createHealthRecommendations(weatherService);
        VBox healthRecContainer = new VBox();
        healthRecContainer.setAlignment(Pos.CENTER);
        healthRecContainer.getChildren().add(this.healthRecommendations);
        

        VBox finalVBox = new VBox(30, hBox2, welcomeHBox, weatherContainer, chartAndHealthBox, healthRecContainer);
        finalVBox.setAlignment(Pos.TOP_CENTER);
        finalVBox.setStyle(
    "-fx-background-color: linear-gradient(to bottom right, #cdf0f6ff, #f1f8e9);" +
    "-fx-background-insets: 0;"
        );
        
        // Create the overlay pane
        Pane overlayPane = new Pane();
        overlayPane.setVisible(false);
        
        // Create cities overlay
        VBox citiesOverlay = createCitiesOverlay();
        citiesOverlay.setLayoutX(150); // Position from left
        citiesOverlay.setLayoutY(220); // Position from top
        
        overlayPane.getChildren().add(citiesOverlay);
        
        // Add click handler to cities button
        VBox welcomeBoxRef = (VBox) ((HBox) finalVBox.getChildren().get(1)).getChildren().get(0);
        Button citiesBtnRef = (Button) welcomeBoxRef.getChildren().get(2);
        citiesBtnRef.setOnAction(e -> {
            overlayPane.setVisible(!overlayPane.isVisible());
        });
        
        // Create stack pane to hold both main content and overlay
        StackPane stackPane = new StackPane();
        stackPane.getChildren().addAll(finalVBox, overlayPane);
        
        // Ensure the stack pane fills available space
        StackPane.setAlignment(finalVBox, Pos.TOP_CENTER);
        StackPane.setAlignment(overlayPane, Pos.TOP_LEFT);
        
        // Set minimum and preferred sizes to ensure proper scroll pane coverage
        stackPane.setMinWidth(1430);
        stackPane.setMinHeight(830);
        stackPane.setPrefWidth(1430);
        stackPane.setPrefHeight(Region.USE_COMPUTED_SIZE);
        
    return stackPane;
    }
    
    

    public VBox createAeroSenseDashboard() {

        VBox mainContainer = new VBox();

        HBox navBar = new HBox();
        navBar.setAlignment(Pos.CENTER_LEFT);
        navBar.setPadding(new Insets(10, 20, 10, 20));
        navBar.setSpacing(40);
        navBar.setPrefHeight(60);

        navBar.setStyle("-fx-background-color: linear-gradient(to right, #4169E1, #8A2BE2);");

        HBox logoSection = new HBox();
        logoSection.setAlignment(Pos.CENTER_LEFT);
        logoSection.setSpacing(8);
        logoSection.setPadding(new Insets(0, 0, 0, 100));

        Label globeIcon = new Label("🌐");
        globeIcon.setTextFill(Color.WHITE);
        globeIcon.setFont(Font.font("Segoe UI", FontWeight.BOLD, 35));

        Label titleLabel = new Label("AeroSense Dashboard");
        titleLabel.setTextFill(Color.WHITE);
        titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 28));

        logoSection.getChildren().addAll(globeIcon, titleLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button homeBtn = HomePage.createNavButton(20, "🏠", "Home");
        Button aiChatBtn = HomePage.createNavButton(20, "💬", "AI Chat");
        Button shopBtn = HomePage.createNavButton(20, "🛒", "Shop");
        Button rankBtn = HomePage.createNavButton(20, "📈", "Ranking");
        Button newsBtn = HomePage.createNavButton(20, "📰", "News");
        Button profileBtn = HomePage.createNavButton(20, "👤", "Profile");

        homeBtn.setOnAction(event -> {
            // Already on home page, could add refresh functionality if needed
        });

        rankBtn.setOnAction(event -> {
            initializeRankingPage();
        });

        aiChatBtn.setOnAction(event -> {
            initilizeChatScene();
        });

        newsBtn.setOnAction(event -> {
            initializeNewsPage();
        });
        shopBtn.setOnAction(event -> {
            initializeShopPage();
        });
        
        profileBtn.setOnAction(event -> {
            initilizeProfilePage();
        });
        
        HBox rightSection = new HBox();
        rightSection.setAlignment(Pos.CENTER_RIGHT);
        rightSection.setSpacing(20);
        rightSection.setPadding(new Insets(0, 100, 0, 0));

        HBox userSection = new HBox();
        userSection.setAlignment(Pos.CENTER);
        userSection.setSpacing(5);
        userSection.setStyle("-fx-cursor: hand; -fx-background-radius: 5; -fx-padding: 5;");


        rightSection.getChildren().addAll(homeBtn, aiChatBtn, shopBtn, rankBtn, newsBtn, profileBtn);

        navBar.getChildren().addAll(
                logoSection,
                spacer,
                rightSection);

        mainContainer.getChildren().add(navBar);

        return mainContainer;
    }
    
    
    public static Button createNavButton(int space, String icon, String text) {
    
    Button button = new Button();
    
    HBox content = new HBox();
    content.setAlignment(Pos.CENTER);
    content.setSpacing(space);
    
    Label iconLabel = new Label(icon);
    iconLabel.setTextFill(Color.WHITE);
    iconLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
    
    Label textLabel = new Label(text);
    textLabel.setTextFill(Color.WHITE);
    textLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));
    
    content.getChildren().addAll(iconLabel, textLabel);
    button.setGraphic(content);
    
    button.setStyle(
        "-fx-background-color: transparent; -fx-border-color: transparent; -fx-cursor: hand; -fx-padding: 8 12 8 12; "
    );
    
   
    button.setOnMouseEntered(e -> {
        iconLabel.setTextFill(Color.BLACK);
         textLabel.setTextFill(Color.BLACK);
        button.setStyle(
            "-fx-background-color: rgba(255, 255, 255, 0.2); -fx-border-color: transparent; -fx-cursor: hand; -fx-padding: 8 12 8 12; -fx-background-radius: 6; "
        );
    });
    
    button.setOnMouseExited(e -> {
        iconLabel.setTextFill(Color.WHITE);
        textLabel.setTextFill(Color.WHITE);
        button.setStyle(
            "-fx-background-color: transparent; -fx-border-color: transparent; -fx-cursor: hand; -fx-padding: 8 12 8 12;"
        );
    });
    
    return button;
}
  

public VBox createHealthStatusCard() {
    VBox mainCard = new VBox();
    mainCard.setAlignment(Pos.TOP_LEFT);
    mainCard.setPadding(new Insets(20));
    mainCard.setSpacing(30);
   
    mainCard.setStyle(
        "-fx-background-color: white; " +
        "-fx-background-radius: 16; " +
        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 20, 0, 0, 4);"
    );
    
    
    HBox headerBox = new HBox();
    headerBox.setAlignment(Pos.CENTER_LEFT);
    headerBox.setSpacing(15);
    
    Label heartIcon = new Label("❤");
    heartIcon.setTextFill(Color.web("#ef4444"));
    heartIcon.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 23));
    
    Label titleLabel = new Label("Health Status");
    titleLabel.setTextFill(Color.web("#111827"));
    titleLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 25));
    
    headerBox.getChildren().addAll(heartIcon, titleLabel);
    
    
    VBox airQualitySection = createHealthBarSection(
        "Air Quality Impact", 
        "Moderate", 
        0.5,
        0
    );
    
    
    VBox outdoorActivitySection = createHealthBarSection(
        "Outdoor Activity Safety", 
        "Good", 
        0.8,
        200
    );
    
    
    VBox respiratoryHealthSection = createHealthBarSection(
        "Respiratory Health", 
        "Normal", 
        0.95,
        400
    );
    
    
    VBox recommendationSection = new VBox();
    recommendationSection.setAlignment(Pos.TOP_LEFT);
    recommendationSection.setSpacing(15);
   
    recommendationSection.setStyle(
        "-fx-background-color: #f0fdf4; " +
        "-fx-background-radius: 12;"
    );
    
    HBox recommendationHeader = new HBox();
    recommendationHeader.setAlignment(Pos.CENTER_LEFT);
    recommendationHeader.setSpacing(10);
    
   
    Label recommendationTitle = new Label("Recommendation");
    recommendationTitle.setTextFill(Color.web("#22c55e"));
    recommendationTitle.setFont(Font.font("Segoe UI", FontWeight.BOLD, 20));
    
    recommendationHeader.getChildren().addAll( recommendationTitle);
    
    
    Label recommendationText = new Label(
        "Current conditions are suitable for outdoor activities. Stay hydrated and monitor air quality changes."
    );
    recommendationText.setTextFill(Color.web("#22c55e"));
    recommendationText.setFont(Font.font("Segoe UI", FontWeight.NORMAL, 16));
    recommendationText.setWrapText(true);
    
    
    recommendationSection.getChildren().addAll(recommendationHeader, recommendationText);
    
    
    mainCard.getChildren().addAll(
        headerBox,
        airQualitySection,
        outdoorActivitySection,
        respiratoryHealthSection,
        recommendationSection
    );
    
    return mainCard;
}

private VBox createHealthBarSection(String metricName, String status, double progress, int delayMs) {
       

        VBox section = new VBox();
        section.setAlignment(Pos.TOP_LEFT);
        section.setSpacing(8);

        HBox headerBox = new HBox();
        headerBox.setAlignment(Pos.CENTER_LEFT);
        Label metricLabel = new Label(metricName);
        metricLabel.setTextFill(Color.web("#374151"));
        metricLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Set status color based on metric
        Color statusColor = getStatusColor(metricName, status);
        Label statusLabel = new Label(status);
        statusLabel.setTextFill(statusColor);
        statusLabel.setFont(Font.font("Segoe UI", FontWeight.BOLD, 14));

        headerBox.getChildren().addAll(metricLabel, spacer, statusLabel);

        HBox progressContainer = new HBox();
        progressContainer.setAlignment(Pos.CENTER_LEFT);
        progressContainer.setPrefWidth(280);
        progressContainer.setPrefHeight(6);
        progressContainer.setStyle(
                "-fx-background-color: #f3f4f6; " +
                        "-fx-background-radius: 3;");

        HBox progressFill = new HBox();
        // Start with zero width for hover animation
        progressFill.setPrefWidth(0);
        progressFill.setPrefHeight(6);
        progressFill.setStyle(
                "-fx-background-color: " + toHexString(statusColor) + "; " +
                        "-fx-background-radius: 3;");

        progressContainer.getChildren().add(progressFill);

        // Store timeline references for controlling animation
        Timeline[] barTimeline = new Timeline[1];
        Timeline[] opacityTimeline = new Timeline[1];

        // Add hover effects to trigger animations
        section.setOnMouseEntered(e -> {
            // Stop any existing animations
            if (barTimeline[0] != null) {
                barTimeline[0].stop();
            }
            if (opacityTimeline[0] != null) {
                opacityTimeline[0].stop();
            }

            // Create smooth animation with easing
            barTimeline[0] = new Timeline();
            
            // Add bounce effect with multiple keyframes
            KeyValue startValue = new KeyValue(progressFill.prefWidthProperty(), 0, Interpolator.EASE_OUT);
            KeyValue midValue = new KeyValue(progressFill.prefWidthProperty(), (280 * progress) * 1.1, Interpolator.EASE_BOTH);
            KeyValue endValue = new KeyValue(progressFill.prefWidthProperty(), 280 * progress, Interpolator.EASE_OUT);
            
            KeyFrame startFrame = new KeyFrame(Duration.ZERO, startValue);
            KeyFrame midFrame = new KeyFrame(Duration.millis(800), midValue);
            KeyFrame endFrame = new KeyFrame(Duration.millis(1000), endValue);
            
            barTimeline[0].getKeyFrames().addAll(startFrame, midFrame, endFrame);
            
            // Add opacity animation for smooth appearance
            opacityTimeline[0] = new Timeline();
            KeyValue opacityStart = new KeyValue(section.opacityProperty(), 0.7);
            KeyValue opacityEnd = new KeyValue(section.opacityProperty(), 1);
            KeyFrame opacityFrame = new KeyFrame(Duration.millis(300), opacityEnd);
            opacityTimeline[0].getKeyFrames().addAll(
                new KeyFrame(Duration.ZERO, opacityStart),
                opacityFrame
            );
            
            // Add scale effect for extra interactivity
            Timeline scaleTimeline = new Timeline();
            KeyValue scaleStart = new KeyValue(section.scaleXProperty(), 1.0);
            KeyValue scaleEnd = new KeyValue(section.scaleXProperty(), 1.02);
            KeyFrame scaleFrame = new KeyFrame(Duration.millis(200), scaleEnd);
            scaleTimeline.getKeyFrames().addAll(
                new KeyFrame(Duration.ZERO, scaleStart),
                scaleFrame
            );
            
            // Play animations
            barTimeline[0].play();
            opacityTimeline[0].play();
            scaleTimeline.play();
        });

        // Add mouse exit effects
        // section.setOnMouseExited(e -> {
        //     // Reset to empty state with smooth animation
        //     Timeline resetTimeline = new Timeline();
        //     KeyValue resetValue = new KeyValue(progressFill.prefWidthProperty(), 0, Interpolator.EASE_IN);
        //     KeyFrame resetFrame = new KeyFrame(Duration.millis(500), resetValue);
        //     resetTimeline.getKeyFrames().add(resetFrame);
            
        //     // Reset opacity
        //     Timeline resetOpacityTimeline = new Timeline();
        //     KeyValue resetOpacityValue = new KeyValue(section.opacityProperty(), 0.8, Interpolator.EASE_IN);
        //     KeyFrame resetOpacityFrame = new KeyFrame(Duration.millis(300), resetOpacityValue);
        //     resetOpacityTimeline.getKeyFrames().add(resetOpacityFrame);
            
        //     // Reset scale
        //     Timeline resetScaleTimeline = new Timeline();
        //     KeyValue resetScaleValue = new KeyValue(section.scaleXProperty(), 1.0, Interpolator.EASE_OUT);
        //     KeyFrame resetScaleFrame = new KeyFrame(Duration.millis(200), resetScaleValue);
        //     resetScaleTimeline.getKeyFrames().add(resetScaleFrame);
            
        //     resetTimeline.play();
        //     resetOpacityTimeline.play();
        //     resetScaleTimeline.play();
        // });

        // Add cursor change for better UX
        section.setStyle("-fx-cursor: hand;");
        
        // Set initial opacity
        section.setOpacity(0.8);

        section.getChildren().addAll(headerBox, progressContainer);

        return section;
    }

    public HBox createWeatherDashboard(WeatherService weatherService) {
    
    HBox dashboard = new HBox(20);
    dashboard.setAlignment(Pos.CENTER);
    dashboard.setPadding(new Insets(20));
    dashboard.setStyle("-fx-background-color:transperent;");
    
    // get real weather data
    WeatherData realWeather = parseWeatherResponse(weatherService.getDefaultWeather());
    
    // Get real AQI data using the new method
    String aqiData = weatherService.getAQIData("18.5204,73.8567"); // Default Pune coordinates
    String aqiValue = "45"; // Default fallback
    String aqiStatus = "Good"; // Default fallback
    
    try {
        if (aqiData != null && !aqiData.equals("AQI: Unavailable") && !aqiData.equals("AQI: Error")) {
            // Parse AQI data like "50 (Good)" or "150 (Poor)"
            if (aqiData.contains("(") && aqiData.contains(")")) {
                aqiValue = aqiData.substring(0, aqiData.indexOf("(")).trim();
                aqiStatus = aqiData.substring(aqiData.indexOf("(") + 1, aqiData.indexOf(")")).trim();
            }
        }
    } catch (Exception e) {
        System.out.println("Error parsing AQI data: " + e.getMessage());
        // Use defaults
    }
    
    // Air Quality Index Card with real data
    this.aqiCard = createWeatherCard(
        "Air Quality Index",
        aqiValue,
        aqiStatus,
        createLinearGradient("#3498DB", "#abcce2ff"),
        getAQIStatusColor(aqiStatus)
    );

    
    // Temperature Card
    this.tempCard = createWeatherCard(
        "Temperature",
        realWeather.temperature,
        realWeather.tempStatus,
        createLinearGradient("#5DADE2", "#85C1E9"),
        null
    );

    this.tempCard.setOnMouseClicked(e -> {
        // Handle temperature card click
        System.out.println("Temperature Card Clicked");
    });
    

    // Humidity Card
    this.humidityCard = createWeatherCard(
        "Humidity",
        realWeather.humidity,
        realWeather.humidityStatus,
        createLinearGradient("#7FB3D3", "#659fc5ff"),
        null
    );
    

    // Wind Speed Card
    this.windCard = createWeatherCard(
        "Wind Speed",
        realWeather.windSpeed,
        realWeather.windStatus,
        createLinearGradient("#7abcd8ff", "#97ddecff"),
        null
    );
    
    dashboard.getChildren().addAll(this.aqiCard, this.tempCard, this.humidityCard, this.windCard);
    
    return dashboard;
}


private WeatherData parseWeatherResponse(String weatherResponse) {
    WeatherData data = new WeatherData();
    
    try {
        // parse the weather string like "Temperature: 25.5°C, Humidity: 65%, Wind: 8.2 km/h"
        if (weatherResponse.contains("Temperature:")) {
            String tempPart = weatherResponse.substring(weatherResponse.indexOf("Temperature:") + 12);
            if (tempPart.contains(",")) {
                String temp = tempPart.substring(0, tempPart.indexOf(",")).trim();
                data.temperature = temp;
                
                // set temperature status
                double tempValue = Double.parseDouble(temp.replace("°C", ""));
                if (tempValue > 35) data.tempStatus = "Very Hot";
                else if (tempValue > 30) data.tempStatus = "Hot";
                else if (tempValue > 25) data.tempStatus = "Warm";
                else if (tempValue > 15) data.tempStatus = "Comfortable";
                else if (tempValue > 10) data.tempStatus = "Cool";
                else data.tempStatus = "Cold";
            }
        }
        
        if (weatherResponse.contains("Humidity:")) {
            String humidityPart = weatherResponse.substring(weatherResponse.indexOf("Humidity:") + 9);
            if (humidityPart.contains(",") || humidityPart.contains("%")) {
                String humidity = humidityPart.substring(0, humidityPart.indexOf("%") + 1).trim();
                data.humidity = humidity;
                
                // set humidity status
                double humidityValue = Double.parseDouble(humidity.replace("%", ""));
                if (humidityValue > 80) data.humidityStatus = "Very Humid";
                else if (humidityValue > 60) data.humidityStatus = "Humid";
                else if (humidityValue > 40) data.humidityStatus = "Normal";
                else data.humidityStatus = "Dry";
            }
        }
        
        if (weatherResponse.contains("Wind:")) {
            String windPart = weatherResponse.substring(weatherResponse.indexOf("Wind:") + 5);
            String wind = windPart.trim();
            if (wind.contains(",")) wind = wind.substring(0, wind.indexOf(","));
            data.windSpeed = wind;
            
            // set wind status
            double windValue = Double.parseDouble(wind.replace(" km/h", ""));
            if (windValue > 40) data.windStatus = "Strong Wind";
            else if (windValue > 20) data.windStatus = "Moderate Wind";
            else if (windValue > 10) data.windStatus = "Light Breeze";
            else data.windStatus = "Calm";
        }
        
    } catch (Exception e) {
        // if parsing fails, use default values
        System.out.println("Error parsing weather: " + e.getMessage());
    }
    
    return data;
}

// generate exercise recommendation based on weather and AQI
private String getExerciseRecommendation(WeatherData weather, String detailedWeather) {
    String temp = weather.temperature.replace("°C", "");
    int currentAQI = getCurrentLocationAQI();
    
    try {
        double tempValue = Double.parseDouble(temp);
        String humidity = weather.humidity.replace("%", "");
        double humidityValue = Double.parseDouble(humidity);
        
        // Check AQI first as it's critical for outdoor activities
        if (currentAQI > 200) return "Very unhealthy air quality (AQI " + currentAQI + "). Avoid all outdoor exercise.";
        if (currentAQI > 150) return "Unhealthy air quality (AQI " + currentAQI + "). Exercise indoors only.";
        if (currentAQI > 100) return "Moderate air quality (AQI " + currentAQI + "). Light outdoor exercise with caution.";
        
        // Temperature and humidity considerations with good AQI
        if (tempValue > 35) return "Good air quality but too hot (" + tempValue + "°C). Indoor exercise recommended.";
        if (tempValue > 30 && humidityValue > 70) return "Good air quality but hot and humid. Early morning exercise advised.";
        if (tempValue > 25 && tempValue <= 30) return "Great conditions! Good air quality (AQI " + currentAQI + ") and comfortable temperature.";
        if (tempValue >= 15 && tempValue <= 25) return "Perfect conditions! Excellent air quality (AQI " + currentAQI + ") and ideal temperature.";
        if (tempValue < 15) return "Good air quality but cool weather. Warm up properly before outdoor exercise.";
        
    } catch (Exception e) {
        System.out.println("Error in exercise recommendation: " + e.getMessage());
    }
    return "Current conditions are suitable for light outdoor activities. AQI: " + currentAQI;
}

// generate indoor recommendation based on weather and AQI
private String getIndoorRecommendation(WeatherData weather, String detailedWeather) {
    String humidity = weather.humidity.replace("%", "");
    int currentAQI = getCurrentLocationAQI();
    String temp = weather.temperature.replace("°C", "");
    
    try {
        double humidityValue = Double.parseDouble(humidity);
        double tempValue = Double.parseDouble(temp);
        
        // AQI-based indoor air quality recommendations
        if (currentAQI > 200) return "Extremely poor outdoor air (AQI " + currentAQI + "). Seal windows, use air purifiers.";
        if (currentAQI > 150) return "Very poor outdoor air (AQI " + currentAQI + "). Keep windows closed, run air purifiers.";
        if (currentAQI > 100) return "Moderate outdoor air (AQI " + currentAQI + "). Limited ventilation, consider air purifiers.";
        if (currentAQI > 50) return "Fair outdoor air (AQI " + currentAQI + "). Good ventilation during cooler hours.";
        
        // Temperature and humidity with good AQI
        if (tempValue > 35) return "Good air quality but very hot. Use AC and maintain cool indoor environment.";
        if (humidityValue > 80) return "Good air quality but very humid. Use dehumidifier and AC for comfort.";
        if (humidityValue > 60) return "Good air quality. Consider fans or AC for better air circulation.";
        if (humidityValue < 30) return "Good air quality but low humidity. Consider humidifier to prevent dry air.";
        
    } catch (Exception e) {
        System.out.println("Error in indoor recommendation: " + e.getMessage());
    }
    return "Good air quality (AQI " + currentAQI + "). Maintain comfortable indoor temperature and ventilation.";
}

// generate health recommendation based on weather and AQI
private String getHealthRecommendation(WeatherData weather, String detailedWeather) {
    String temp = weather.temperature.replace("°C", "");
    int currentAQI = getCurrentLocationAQI();
    String windSpeed = weather.windSpeed.replace(" km/h", "");
    
    try {
        double tempValue = Double.parseDouble(temp);
        double windValue = Double.parseDouble(windSpeed);
        
        // Critical AQI-based health precautions
        if (currentAQI > 200) return "Health Alert! AQI " + currentAQI + ". Wear N95 masks, limit outdoor exposure.";
        if (currentAQI > 150) return "Health Warning! AQI " + currentAQI + ". Sensitive groups avoid outdoors, masks recommended.";
        if (currentAQI > 100) return "Unhealthy for sensitive groups (AQI " + currentAQI + "). Children and elderly stay indoors.";
        if (currentAQI > 50) return "Moderate air quality (AQI " + currentAQI + "). Sensitive individuals may experience symptoms.";
        
        // Temperature-based health recommendations with good AQI
        if (tempValue > 40) return "Good air quality but extreme heat. Risk of heat stroke - stay hydrated and cool.";
        if (tempValue > 35) return "Good air quality but very hot (" + tempValue + "°C). Heat stress risk - drink plenty of water.";
        if (tempValue < 5) return "Good air quality but very cold. Risk of hypothermia - dress warmly.";
        if (tempValue < 10) return "Good air quality but cold weather. Warm clothes and hot drinks recommended.";
        
        // Wind considerations
        if (windValue > 40) return "Good air quality but strong winds (" + windValue + " km/h). Secure outdoor items.";
        
        // Detailed weather considerations
        if (detailedWeather.contains("HOT weather")) return "Good air quality but heat stress risk. Avoid direct sun, stay hydrated.";
        if (detailedWeather.contains("COLD weather")) return "Good air quality but cold exposure risk. Dress warmly, protect exposed skin.";
        if (detailedWeather.contains("HIGH humidity")) return "Good air quality but high humidity. Stay cool, take breaks in air-conditioned areas.";
        
    } catch (Exception e) {
        System.out.println("Error in health recommendation: " + e.getMessage());
    }
    return "Excellent conditions! Good air quality (AQI " + currentAQI + ") and comfortable weather.";
}

private static VBox createWeatherCard(String title, String value, String status, 
        LinearGradient gradient, String statusColor) {
                                        
    VBox card = new VBox(10);
    card.setAlignment(Pos.TOP_LEFT);
    card.setPadding(new Insets(20));
    card.setPrefSize(250, 120); 
    card.setMaxSize(250, 120);
    card.setStyle("-fx-effect: dropshadow(gaussian, rgba(20, 19, 19, 0.08), 20, 0, 0, 4);");
    
    
    BackgroundFill backgroundFill = new BackgroundFill(gradient, 
        new CornerRadii(15), Insets.EMPTY);
    Background background = new Background(backgroundFill);
    card.setBackground(background);
    
    
    Label titleLabel = new Label(title);
    titleLabel.setTextFill(Color.WHITE);
    titleLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));
    titleLabel.setOpacity(0.9);
    
    
    Label valueLabel = new Label(value);
    valueLabel.setTextFill(Color.WHITE);
    valueLabel.setFont(Font.font("System", FontWeight.BOLD, 48));
    
    
    Label statusLabel = new Label(status);
    statusLabel.setTextFill(Color.WHITE);
    statusLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));
    statusLabel.setOpacity(0.9);
    
    
    if (statusColor != null) {
        statusLabel.setStyle("-fx-background-color: " + statusColor + ";" +
                           "-fx-background-radius: 15;" +
                           "-fx-padding: 5 10 5 10;");
        statusLabel.setTextFill(Color.WHITE);
    }
    
    card.getChildren().addAll(titleLabel, valueLabel, statusLabel);
    
    // Add hover effect
    card.setOnMouseEntered(e -> {
        card.setScaleX(1.05);
        card.setScaleY(1.05);
    });
    
    card.setOnMouseExited(e -> {
        card.setScaleX(1.0);
        card.setScaleY(1.0);
    });
    
    return card;
}

 
public VBox createAQITrendChart() {
    VBox container = new VBox(10);
    container.setPadding(new Insets(5));
    container.setStyle("-fx-background-color: #ffffffff; -fx-background-radius: 15; -fx-effect: dropshadow(gaussian, rgba(20, 19, 19, 0.08), 20, 0, 0, 4);");
    
    
    
    HBox titleContainer = new HBox(10);
    titleContainer.setAlignment(Pos.CENTER_LEFT);
    
    
    Polygon chartIcon = new Polygon();
    chartIcon.getPoints().addAll(new Double[]{
        0.0, 8.0,
        4.0, 2.0,
        8.0, 6.0,
        12.0, 0.0,
        16.0, 4.0
    });
    
    
    Label titleLabel = new Label("AQI Trend (Last 24 Hours) - " + currentLocationName);
    titleLabel.setFont(Font.font("System", FontWeight.BOLD, 24));
    titleLabel.setTextFill(Color.web("#2C3E50"));
    
    titleContainer.getChildren().addAll(chartIcon, titleLabel);
    
    
    LineChart<String, Number> lineChart = createDynamicLineChart();
    
    container.getChildren().addAll(titleContainer, lineChart);
    
    return container;
}

private LineChart<String, Number> createDynamicLineChart() {
    
    CategoryAxis xAxis = new CategoryAxis();
    xAxis.setLabel("Time");
    xAxis.setTickLabelFill(Color.web("#7F8C8D"));
    xAxis.setTickLabelFont(Font.font("System", 14));
    
    NumberAxis yAxis = new NumberAxis(0, 200, 50);
    yAxis.setLabel("AQI");
    yAxis.setTickLabelFill(Color.web("#7F8C8D"));
    yAxis.setTickLabelFont(Font.font("System", 14));
    
    
    LineChart<String, Number> lineChart = new LineChart<>(xAxis, yAxis);
    lineChart.setTitle("");
    lineChart.setLegendVisible(false);
    lineChart.setCreateSymbols(true);
    lineChart.setAnimated(false);
    lineChart.setPrefHeight(400);
    
    
    lineChart.setStyle("-fx-background-color: transparent;");
    
    // Generate dynamic AQI trend data based on current location and real AQI
    XYChart.Series<String, Number> series = new XYChart.Series<>();
    
    // Get current AQI for the location
    int currentAQI = getCurrentLocationAQI();
    
    // Generate realistic 24-hour trend data around the current AQI
    String[] timeLabels = {"00:00", "04:00", "08:00", "12:00", "16:00", "20:00", "24:00"};
    int[] trendData = generateRealisticAQITrend(currentAQI);
    
    for (int i = 0; i < timeLabels.length; i++) {
        series.getData().add(new XYChart.Data<>(timeLabels[i], trendData[i]));
    }
    
    lineChart.getData().add(series);
    
    // Style the chart
    Platform.runLater(() -> {
        if (lineChart.lookup(".chart-vertical-grid-lines") != null) {
            lineChart.lookup(".chart-vertical-grid-lines").setStyle("-fx-stroke: #E5E7EB; -fx-stroke-dash-array: 5 5;");
        }
        if (lineChart.lookup(".chart-horizontal-grid-lines") != null) {
            lineChart.lookup(".chart-horizontal-grid-lines").setStyle("-fx-stroke: #E5E7EB; -fx-stroke-dash-array: 5 5;");
        }
    });
    
    return lineChart;
}

// Get current AQI for the selected location
private int getCurrentLocationAQI() {
    try {
        String aqiData = weatherService.getAQIData(currentLocationCoordinates);
        if (aqiData != null && !aqiData.equals("AQI: Unavailable") && !aqiData.equals("AQI: Error")) {
            // Parse the AQI value from format "150 (Unhealthy)"
            String[] parts = aqiData.split(" ");
            if (parts.length > 0) {
                try {
                    return Integer.parseInt(parts[0]);
                } catch (NumberFormatException e) {
                    // If parsing fails, return a default based on location
                    return getDefaultAQIForLocation();
                }
            }
        }
    } catch (Exception e) {
        System.out.println("Error getting current AQI: " + e.getMessage());
    }
    
    // Fallback to location-based defaults
    return getDefaultAQIForLocation();
}

// Get default AQI based on location (for fallback)
private int getDefaultAQIForLocation() {
    // Different cities have different typical AQI ranges
    switch (currentLocationName.toLowerCase()) {
        case "delhi": return 165;
        case "mumbai": return 89;
        case "kolkata": return 123;
        case "chennai": return 67;
        case "bangalore": return 45;
        case "hyderabad": return 78;
        case "ahmedabad": return 156;
        case "pune": return 75;
        case "surat": return 134;
        case "jaipur": return 87;
        case "lucknow": return 145;
        case "kanpur": return 158;
        default: return 85; // Average for Indian cities
    }
}

// Generate realistic 24-hour AQI trend data around a base value
private int[] generateRealisticAQITrend(int baseAQI) {
    int[] trend = new int[7]; // 7 data points for 24 hours
    
    // Apply typical daily AQI patterns
    // Morning (00:00) - slightly higher due to overnight accumulation
    trend[0] = Math.max(10, baseAQI + (int)(Math.random() * 20 - 5));
    
    // Early morning (04:00) - peak pollution time in many cities
    trend[1] = Math.max(10, baseAQI + (int)(Math.random() * 30 + 10));
    
    // Morning (08:00) - traffic peak, highest values
    trend[2] = Math.max(15, baseAQI + (int)(Math.random() * 40 + 15));
    
    // Noon (12:00) - slight improvement due to wind/sun
    trend[3] = Math.max(10, baseAQI + (int)(Math.random() * 15 - 10));
    
    // Afternoon (16:00) - moderate levels
    trend[4] = Math.max(10, baseAQI + (int)(Math.random() * 20 - 5));
    
    // Evening (20:00) - evening traffic peak
    trend[5] = Math.max(10, baseAQI + (int)(Math.random() * 25 + 5));
    
    // Late night (24:00) - back to moderate
    trend[6] = Math.max(10, baseAQI + (int)(Math.random() * 15 - 5));
    
    return trend;
}

// Method to update AQI trend when location changes
public void updateAQITrend() {
    if (aqiTrendChart != null) {
        // Clear existing children and recreate with new data
        aqiTrendChart.getChildren().clear();
        
        HBox titleContainer = new HBox(10);
        titleContainer.setAlignment(Pos.CENTER_LEFT);
        
        Polygon chartIcon = new Polygon();
        chartIcon.getPoints().addAll(new Double[]{
            0.0, 8.0,
            4.0, 2.0,
            8.0, 6.0,
            12.0, 0.0,
            16.0, 4.0
        });
        
        Label titleLabel = new Label("AQI Trend (Last 24 Hours) - " + currentLocationName);
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 24));
        titleLabel.setTextFill(Color.web("#2C3E50"));
        
        titleContainer.getChildren().addAll(chartIcon, titleLabel);
        
        LineChart<String, Number> lineChart = createDynamicLineChart();
        
        aqiTrendChart.getChildren().addAll(titleContainer, lineChart);
    }
}

public HBox createHealthRecommendations(WeatherService weatherService) {
    
    HBox container = new HBox(25);
    container.setAlignment(Pos.CENTER);
    container.setPadding(new Insets(30, 30, 40, 30));
    container.setStyle("-fx-background-color: transparent;");
    
    // get real weather for recommendations
    WeatherData weather = parseWeatherResponse(weatherService.getDefaultWeather());
    String detailedWeather = weatherService.getDetailedWeatherForHealth();
    
    // generate weather and AQI-based recommendations using instance methods
    String exerciseRecommendation = getExerciseRecommendation(weather, detailedWeather);
    String indoorRecommendation = getIndoorRecommendation(weather, detailedWeather);
    String healthRecommendation = getHealthRecommendation(weather, detailedWeather);
    
    // Exercise Outdoors Card
    VBox exerciseCard = createRecommendationCard(
        "🏃", // Running person emoji
        "Exercise Outdoors",
        exerciseRecommendation,
        createLinearGradient("#3498DB", "#5DADE2")
    );
    
    // Indoor Air Quality Card
    VBox indoorCard = createRecommendationCard(
        "🏠", // House emoji
        "Indoor Air Quality",
        indoorRecommendation,
        createLinearGradient("#E74C3C", "#F39C12")
    );
    
    // Health Precautions Card
    VBox healthCard = createRecommendationCard(
        "😷", // Face with mask emoji
        "Health Precautions",
        healthRecommendation,
        createLinearGradient("#1ABC9C", "#16A085")
    );
    
    // Ensure all cards have equal width allocation
    HBox.setHgrow(exerciseCard, Priority.ALWAYS);
    HBox.setHgrow(indoorCard, Priority.ALWAYS);
    HBox.setHgrow(healthCard, Priority.ALWAYS);
    
    container.getChildren().addAll(exerciseCard, indoorCard, healthCard);
    
    return container;
}

private static VBox createRecommendationCard(String emoji, String title, String description, LinearGradient gradient) {
    VBox card = new VBox(20);
    card.setAlignment(Pos.TOP_CENTER);
    card.setPadding(new Insets(30));
    card.setPrefSize(450, 280);
    card.setMaxSize(450, 280);
    card.setMinSize(420, 280);
    
    // Add drop shadow effect for better visual appeal
    card.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 15, 0, 0, 5);");
    
    BackgroundFill backgroundFill = new BackgroundFill(gradient, 
        new CornerRadii(15), Insets.EMPTY);
    Background background = new Background(backgroundFill);
    card.setBackground(background);
    
    // Icon container for better alignment
    VBox iconContainer = new VBox();
    iconContainer.setAlignment(Pos.CENTER);
    Label iconLabel = new Label(emoji);
    iconLabel.setFont(Font.font("System", 42));
    iconContainer.getChildren().add(iconLabel);
    
    // Title with better alignment
    Label titleLabel = new Label(title);
    titleLabel.setTextFill(Color.WHITE);
    titleLabel.setFont(Font.font("System", FontWeight.BOLD, 24));
    titleLabel.setAlignment(Pos.CENTER);
    titleLabel.setMaxWidth(Double.MAX_VALUE);
    titleLabel.setTextAlignment(TextAlignment.CENTER);
    
    // Description with better text wrapping and alignment
    Label descriptionLabel = new Label(description);
    descriptionLabel.setTextFill(Color.WHITE);
    descriptionLabel.setFont(Font.font("System", FontWeight.NORMAL, 16));
    descriptionLabel.setWrapText(true);
    descriptionLabel.setOpacity(0.95);
    descriptionLabel.setAlignment(Pos.CENTER);
    descriptionLabel.setTextAlignment(TextAlignment.CENTER);
    descriptionLabel.setMaxWidth(400);
    descriptionLabel.setPrefWidth(400);
    descriptionLabel.setLineSpacing(3);
    
    card.getChildren().addAll(iconContainer, titleLabel, descriptionLabel);
    
    // Enhanced hover effect
    card.setOnMouseEntered(e -> {
        card.setScaleX(1.05);
        card.setScaleY(1.05);
        card.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.25), 20, 0, 0, 8);");
    });
    
    card.setOnMouseExited(e -> {
        card.setScaleX(1.0);
        card.setScaleY(1.0);
        card.setStyle("-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 15, 0, 0, 5);");
    });
    
    return card;
}

private static LinearGradient createLinearGradient(String startColor, String endColor) {
    return new LinearGradient(0, 0, 1, 1, true, null,
        new Stop(0, Color.web(startColor)),
        new Stop(1, Color.web(endColor))
    );
}

// Helper method to get status color based on metric and status
private static Color getStatusColor(String metricName, String status) {
    if (metricName.contains("Air Quality")) {
        return Color.web("#10b981"); // Green for air quality
    } else if (metricName.contains("Outdoor Activity")) {
        return Color.web("#f59e0b"); // Orange for outdoor activity
    } else if (metricName.contains("Respiratory")) {
        return Color.web("#06b6d4"); // Blue for respiratory health
    }
    return Color.web("#111827"); // Default dark color
}

// Helper method to convert Color to hex string
private static String toHexString(Color color) {
    return String.format("#%02X%02X%02X",
        (int) (color.getRed() * 255),
        (int) (color.getGreen() * 255),
        (int) (color.getBlue() * 255));
}

// Helper method to get AQI status color
private static String getAQIStatusColor(String aqiStatus) {
    switch (aqiStatus.toLowerCase()) {
        case "good":
            return "#00FF00"; // Green
        case "fair":
            return "#FFFF00"; // Yellow
        case "moderate":
            return "#FFA500"; // Orange
        case "poor":
            return "#FF6B6B"; // Red
        case "very poor":
            return "#8B0000"; // Dark Red
        default:
            return "#2ecc71ff"; // Default green
    }
}

// Create cities overlay that appears on top of the UI
private VBox createCitiesOverlay() {
    VBox overlay = new VBox(5);
    overlay.setAlignment(Pos.TOP_LEFT);
    overlay.setPrefWidth(250);
    overlay.setStyle("-fx-background-color: white; -fx-border-color: #ccc; -fx-border-width: 1; -fx-border-radius: 10; -fx-background-radius: 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 15, 0, 0, 5); -fx-padding: 15;");
    
    // Title
    Label titleLabel = new Label("Top Cities");
    titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #333; -fx-padding: 0 0 10 0;");
    
    overlay.getChildren().add(titleLabel);
    
    // Top Indian cities (just names)
    String[] topCities = {
        "Delhi", "Mumbai", "Kolkata", "Bangalore", 
        "Chennai", "Hyderabad", "Pune", "Ahmedabad"
    };
    
    for (String cityName : topCities) {
        Label cityLabel = createCityLabel(cityName);
        overlay.getChildren().add(cityLabel);
    }
    
    return overlay;
}

// Helper method to create simple city labels
private Label createCityLabel(String cityName) {
    Label cityLabel = new Label(cityName);
    cityLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #333; -fx-padding: 8 10; -fx-cursor: hand; -fx-background-radius: 5;");
    
    // Hover effect
    cityLabel.setOnMouseEntered(e -> {
        cityLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: white; -fx-background-color: #4169E1; -fx-padding: 8 10; -fx-cursor: hand; -fx-background-radius: 5;");
    });
    
    cityLabel.setOnMouseExited(e -> {
        cityLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #333; -fx-padding: 8 10; -fx-cursor: hand; -fx-background-radius: 5;");
    });
    
    // Click action
    cityLabel.setOnMouseClicked(e -> {
        String coordinates = getCityCoordinates(cityName);
        System.out.println("Fetching weather for: " + cityName + " at coordinates: " + coordinates);
        
        // Update current location tracking
        if (coordinates != null && !coordinates.isEmpty()) {
            currentLocationCoordinates = coordinates;
            currentLocationName = cityName;
            System.out.println("Updated current location to: " + currentLocationName + " (" + currentLocationCoordinates + ")");
        }
        
        // Hide the overlay when city is selected
        if (cityLabel.getParent() != null && cityLabel.getParent().getParent() != null) {
            Pane overlayPane = (Pane) cityLabel.getParent().getParent();
            overlayPane.setVisible(false);
        }
        
        // Update weather with real coordinates
        if (coordinates != null && !coordinates.isEmpty()) {
            updateWeatherForLocation(coordinates);
            System.out.println("Weather update initiated for " + cityName);
        } else {
            System.out.println("Error: No coordinates found for " + cityName);
        }
    });
    
    return cityLabel;
}


}