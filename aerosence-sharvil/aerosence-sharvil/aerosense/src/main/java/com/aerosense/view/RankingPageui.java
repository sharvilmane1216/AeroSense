package com.aerosense.view;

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

public class RankingPageui {

    Scene rankingScene;
    Stage rankingStage;

    public Stage getRankingStage() {
        return rankingStage;
    }

    public void setRankingStage(Stage rankingStage) {
        this.rankingStage = rankingStage;
    }

    public Scene getRankingScene() {
        return rankingScene;
    }

    public void setRankingScene(Scene rankingScene) {
        this.rankingScene = rankingScene;
    }

    // Data classes
    static class CityRanking {
        int rank;
        String city;
        String state;
        int aqi;
        String population;
        String trend;
        double healthScore;
        int activeUsers;
        int avgCompliance;
        String topPollutant;

        CityRanking(int rank, String city, String state, int aqi, String population,
                String trend, double healthScore, int activeUsers, int avgCompliance, String topPollutant) {
            this.rank = rank;
            this.city = city;
            this.state = state;
            this.aqi = aqi;
            this.population = population;
            this.trend = trend;
            this.healthScore = healthScore;
            this.activeUsers = activeUsers;
            this.avgCompliance = avgCompliance;
            this.topPollutant = topPollutant;
        }
    }

    static class StateRanking {
        int rank;
        String state;
        int avgAqi;
        int cities;
        String topCity;
        double healthScore;

        StateRanking(int rank, String state, int avgAqi, int cities, String topCity, double healthScore) {
            this.rank = rank;
            this.state = state;
            this.avgAqi = avgAqi;
            this.cities = cities;
            this.topCity = topCity;
            this.healthScore = healthScore;
        }
    }

    // Sample data with Indian cities
    private CityRanking[] cityRankings = {
            new CityRanking(1, "Satna", "MP", 15, "2,80,222", "improving", 9.5, 1547, 96, "PM2.5: 8 μg/m³"),
            new CityRanking(2, "Kurnool", "AP", 18, "4,84,327", "stable", 9.3, 2356, 94, "PM10: 12 μg/m³"),
            new CityRanking(3, "Puducherry", "PY", 22, "6,57,209", "improving", 9.1, 1892, 93, "PM2.5: 10 μg/m³"),
            new CityRanking(4, "Madurai", "TN", 28, "15,61,129", "improving", 8.9, 3134, 91, "Ozone: 28 μg/m³"),
            new CityRanking(5, "Coimbatore", "TN", 32, "21,51,466", "stable", 8.7, 4267, 89, "PM10: 18 μg/m³"),
            new CityRanking(6, "Pune", "MH", 38, "31,24,458", "declining", 8.5, 5156, 87, "PM2.5: 22 μg/m³"),
            new CityRanking(7, "Bangalore", "KA", 42, "84,43,675", "stable", 8.3, 7889, 85, "Ozone: 35 μg/m³"),
            new CityRanking(8, "Hyderabad", "TS", 48, "68,09,970", "improving", 8.1, 6743, 84, "PM10: 28 μg/m³"),
            new CityRanking(9, "Chennai", "TN", 55, "46,81,087", "declining", 7.8, 8234, 82, "PM2.5: 32 μg/m³"),
            new CityRanking(10, "Mumbai", "MH", 62, "1,24,78,447", "stable", 7.5, 12456, 80, "Ozone: 45 μg/m³"),
            new CityRanking(11, "Kolkata", "WB", 78, "45,96,292", "declining", 7.2, 7891, 78, "PM10: 48 μg/m³"),
            new CityRanking(12, "Delhi", "DL", 95, "1,67,87,941", "declining", 6.8, 15672, 75, "PM2.5: 68 μg/m³")
    };

    // private StateRanking[] stateRankings = {
    //         new StateRanking(1, "Hawaii", 34, 4, "Honolulu", 9.1),
    //         new StateRanking(2, "Vermont", 38, 6, "Burlington", 8.9),
    //         new StateRanking(3, "Maine", 42, 8, "Portland", 8.7),
    //         new StateRanking(4, "New Hampshire", 45, 7, "Concord", 8.5),
    //         new StateRanking(5, "Washington", 48, 12, "Bellingham", 8.3)
    // };

    public ScrollPane createRankingPage(Runnable back) {
        // Main container with gradient background matching other pages
        VBox mainContainer = new VBox();
        
        // Header
        VBox headerContainer = ChatPage.createChatBotDashboard(back, "Air Quality Rankings");
        headerContainer.setPadding(new Insets(0, 0, 30, 0));
        
        // Overview card
        VBox overviewCard = createOverviewCard();
        
        // Cities ranking grid
        VBox citiesContainer = createCitiesRankingContainer();
        
        // Main content container
        VBox contentContainer = new VBox(20);
        contentContainer.setPadding(new Insets(0, 20, 20, 20));
        contentContainer.getChildren().addAll(overviewCard, citiesContainer);
        
        mainContainer.getChildren().addAll(headerContainer, contentContainer);
        mainContainer.setStyle("linear-gradient(to bottom right, #cdf0f6ff, #f1f8e9)" + "-fx-background-insets: 0;");

        // Create scroll pane
        ScrollPane scrollPane = new ScrollPane(mainContainer);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");
        
        return scrollPane;
    }
    
    private VBox createOverviewCard() {
        VBox overviewCard = new VBox(15);
        overviewCard.setStyle(
            "-fx-background-color: white; -fx-background-radius: 12; " +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2); " +
            "-fx-padding: 25;"
        );
        overviewCard.setMaxWidth(Double.MAX_VALUE);
        
        // Title
        Label titleLabel = new Label("🏆 Air Quality Rankings - Indian Cities");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 22));
        titleLabel.setTextFill(Color.web("#2C3E50"));
        
        // Description
        Label descLabel = new Label("Ranking of major Indian cities based on Air Quality Index (AQI). Lower AQI values indicate better air quality.");
        descLabel.setFont(Font.font("System", 14));
        descLabel.setTextFill(Color.web("#5D6D7E"));
        descLabel.setWrapText(true);
        
        // Stats row
        HBox statsRow = new HBox(30);
        statsRow.setAlignment(Pos.CENTER_LEFT);
        statsRow.setPadding(new Insets(15, 0, 0, 0));
        
        VBox bestCityStats = createStatBox("🥇 Best City", cityRankings[0].city, "AQI: " + cityRankings[0].aqi, "#10b981");
        VBox worstCityStats = createStatBox("⚠️ Needs Attention", cityRankings[cityRankings.length-1].city, "AQI: " + cityRankings[cityRankings.length-1].aqi, "#ef4444");
        VBox totalCitiesStats = createStatBox("📊 Total Cities", String.valueOf(cityRankings.length), "Monitored", "#3b82f6");
        
        statsRow.getChildren().addAll(bestCityStats, worstCityStats, totalCitiesStats);
        
        overviewCard.getChildren().addAll(titleLabel, descLabel, statsRow);
        return overviewCard;
    }
    
    private VBox createStatBox(String title, String value, String subtitle, String color) {
        VBox statBox = new VBox(5);
        statBox.setAlignment(Pos.CENTER_LEFT);
        
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        titleLabel.setTextFill(Color.web("#7F8C8D"));
        
        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("System", FontWeight.BOLD, 18));
        valueLabel.setTextFill(Color.web(color));
        
        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.setFont(Font.font("System", 11));
        subtitleLabel.setTextFill(Color.web("#95A5A6"));
        
        statBox.getChildren().addAll(titleLabel, valueLabel, subtitleLabel);
        return statBox;
    }
    
    private VBox createCitiesRankingContainer() {
        VBox container = new VBox(20);
        container.setMaxWidth(Double.MAX_VALUE);
        
        // Create wide city cards in a single column, one by one
        VBox citiesContainer = new VBox(15);
        citiesContainer.setMaxWidth(Double.MAX_VALUE);
        
        for (CityRanking city : cityRankings) {
            VBox cityCard = createWideCityCard(city);
            citiesContainer.getChildren().add(cityCard);
        }
        
        container.getChildren().add(citiesContainer);
        return container;
    }
    
    private VBox createWideCityCard(CityRanking city) {
        VBox cityCard = new VBox(15);
        cityCard.setStyle(
            "-fx-background-color: white; -fx-background-radius: 12; " +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 2); " +
            "-fx-padding: 25; -fx-cursor: hand;"
        );
        cityCard.setMaxWidth(Double.MAX_VALUE);
        cityCard.setPrefHeight(120);
        
        // Add hover effect
        cityCard.setOnMouseEntered(e -> {
            cityCard.setStyle(
                "-fx-background-color: #f8f9fa; -fx-background-radius: 12; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 12, 0, 0, 4); " +
                "-fx-padding: 25; -fx-cursor: hand;"
            );
        });
        
        cityCard.setOnMouseExited(e -> {
            cityCard.setStyle(
                "-fx-background-color: white; -fx-background-radius: 12; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 2); " +
                "-fx-padding: 25; -fx-cursor: hand;"
            );
        });
        
        // Main horizontal layout for wide card
        HBox mainRow = new HBox(30);
        mainRow.setAlignment(Pos.CENTER_LEFT);
        mainRow.setMaxWidth(Double.MAX_VALUE);
        
        // Left section - Rank and city name
        HBox leftSection = new HBox(15);
        leftSection.setAlignment(Pos.CENTER_LEFT);
        leftSection.setPrefWidth(300);
        
        Label rankLabel = new Label("#" + city.rank);
        rankLabel.setFont(Font.font("System", FontWeight.BOLD, 20));
        rankLabel.setTextFill(Color.web("#3b82f6"));
        rankLabel.setStyle("-fx-background-color: #eff6ff; -fx-background-radius: 20; -fx-padding: 8 12;");
        rankLabel.setMinWidth(60);
        rankLabel.setAlignment(Pos.CENTER);
        
        VBox cityInfo = new VBox(2);
        Label cityLabel = new Label(city.city);
        cityLabel.setFont(Font.font("System", FontWeight.BOLD, 22));
        cityLabel.setTextFill(Color.web("#2C3E50"));
        
        Label populationLabel = new Label("Population: " + city.population);
        populationLabel.setFont(Font.font("System", 12));
        populationLabel.setTextFill(Color.web("#7F8C8D"));
        
        cityInfo.getChildren().addAll(cityLabel, populationLabel);
        leftSection.getChildren().addAll(rankLabel, cityInfo);
        
        // Center section - AQI
        VBox aqiSection = new VBox(3);
        aqiSection.setAlignment(Pos.CENTER);
        aqiSection.setPrefWidth(200);
        
        Label aqiTitleLabel = new Label("Air Quality Index");
        aqiTitleLabel.setFont(Font.font("System", 12));
        aqiTitleLabel.setTextFill(Color.web("#7F8C8D"));
        aqiTitleLabel.setAlignment(Pos.CENTER);
        
        Label aqiValueLabel = new Label(String.valueOf(city.aqi));
        aqiValueLabel.setFont(Font.font("System", FontWeight.BOLD, 32));
        aqiValueLabel.setAlignment(Pos.CENTER);
        
        // Color code based on AQI value
        String aqiColor = getAQIColor(city.aqi);
        String aqiStatus = getAQIStatus(city.aqi);
        aqiValueLabel.setTextFill(Color.web(aqiColor));
        
        Label statusLabel = new Label(aqiStatus);
        statusLabel.setFont(Font.font("System", FontWeight.BOLD, 11));
        statusLabel.setTextFill(Color.web(aqiColor));
        statusLabel.setStyle("-fx-background-color: " + aqiColor + "20; -fx-background-radius: 12; -fx-padding: 4 10;");
        statusLabel.setAlignment(Pos.CENTER);
        
        aqiSection.getChildren().addAll(aqiTitleLabel, aqiValueLabel, statusLabel);
        
        // Right section - Additional info
        HBox rightSection = new HBox(20);
        rightSection.setAlignment(Pos.CENTER_LEFT);
        rightSection.setPrefWidth(250);
        
        VBox trendBox = new VBox(3);
        trendBox.setAlignment(Pos.CENTER);
        Label trendTitleLabel = new Label("Trend");
        trendTitleLabel.setFont(Font.font("System", 11));
        trendTitleLabel.setTextFill(Color.web("#95A5A6"));
        trendTitleLabel.setAlignment(Pos.CENTER);
        
        String trendIcon = getTrendIcon(city.trend);
        Label trendLabel = new Label(trendIcon + " " + city.trend.substring(0, 1).toUpperCase() + city.trend.substring(1));
        trendLabel.setFont(Font.font("System", FontWeight.BOLD, 13));
        trendLabel.setTextFill(Color.web(getTrendColor(city.trend)));
        trendLabel.setAlignment(Pos.CENTER);
        
        trendBox.getChildren().addAll(trendTitleLabel, trendLabel);
        
        VBox scoreBox = new VBox(3);
        scoreBox.setAlignment(Pos.CENTER);
        Label scoreTitleLabel = new Label("Health Score");
        scoreTitleLabel.setFont(Font.font("System", 11));
        scoreTitleLabel.setTextFill(Color.web("#95A5A6"));
        scoreTitleLabel.setAlignment(Pos.CENTER);
        
        Label scoreLabel = new Label(String.format("%.1f/10", city.healthScore));
        scoreLabel.setFont(Font.font("System", FontWeight.BOLD, 13));
        scoreLabel.setTextFill(Color.web("#2C3E50"));
        scoreLabel.setAlignment(Pos.CENTER);
        
        scoreBox.getChildren().addAll(scoreTitleLabel, scoreLabel);
        
        VBox complianceBox = new VBox(3);
        complianceBox.setAlignment(Pos.CENTER);
        Label complianceTitleLabel = new Label("Compliance");
        complianceTitleLabel.setFont(Font.font("System", 11));
        complianceTitleLabel.setTextFill(Color.web("#95A5A6"));
        complianceTitleLabel.setAlignment(Pos.CENTER);
        
        Label complianceLabel = new Label(city.avgCompliance + "%");
        complianceLabel.setFont(Font.font("System", FontWeight.BOLD, 13));
        complianceLabel.setTextFill(Color.web("#8b5cf6"));
        complianceLabel.setAlignment(Pos.CENTER);
        
        complianceBox.getChildren().addAll(complianceTitleLabel, complianceLabel);
        
        rightSection.getChildren().addAll(trendBox, scoreBox, complianceBox);
        
        mainRow.getChildren().addAll(leftSection, aqiSection, rightSection);
        cityCard.getChildren().add(mainRow);
        
        return cityCard;
    }
    
    private String getAQIColor(int aqi) {
        if (aqi <= 50) return "#10b981"; // Good - Green
        else if (aqi <= 100) return "#f59e0b"; // Moderate - Yellow
        else if (aqi <= 150) return "#f97316"; // Unhealthy for Sensitive - Orange
        else if (aqi <= 200) return "#ef4444"; // Unhealthy - Red
        else if (aqi <= 300) return "#8b5cf6"; // Very Unhealthy - Purple
        else return "#7c2d12"; // Hazardous - Maroon
    }
    
    private String getAQIStatus(int aqi) {
        if (aqi <= 50) return "Good";
        else if (aqi <= 100) return "Moderate";
        else if (aqi <= 150) return "Unhealthy for Sensitive";
        else if (aqi <= 200) return "Unhealthy";
        else if (aqi <= 300) return "Very Unhealthy";
        else return "Hazardous";
    }
    
    private String getTrendIcon(String trend) {
        switch (trend.toLowerCase()) {
            case "improving": return "📈";
            case "declining": return "📉";
            case "stable": return "➡️";
            default: return "📊";
        }
    }
    
    private String getTrendColor(String trend) {
        switch (trend.toLowerCase()) {
            case "improving": return "#10b981";
            case "declining": return "#ef4444";
            case "stable": return "#6b7280";
            default: return "#6b7280";
        }
    }

    private HBox createCityRow(CityRanking city) {
        HBox row = new HBox(15);
        row.setPadding(new Insets(15));
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-background-color: #f9fafb; " +
                "-fx-background-radius: 12;");

        // Rank circle
        Circle rankCircle = new Circle(16);
        Label rankLabel = new Label(String.valueOf(city.rank));
        rankLabel.setFont(Font.font("System", FontWeight.BOLD, 12));

        if (city.rank == 1) {
            rankCircle.setFill(Color.web("#eab308"));
            rankLabel.setTextFill(Color.WHITE);
        } else if (city.rank == 2) {
            rankCircle.setFill(Color.web("#9ca3af"));
            rankLabel.setTextFill(Color.WHITE);
        } else if (city.rank == 3) {
            rankCircle.setFill(Color.web("#ea580c"));
            rankLabel.setTextFill(Color.WHITE);
        } else {
            rankCircle.setFill(Color.web("#e5e7eb"));
            rankLabel.setTextFill(Color.web("#374151"));
        }

        StackPane rankStack = new StackPane(rankCircle, rankLabel);

        // City info
        VBox cityInfo = new VBox(2);
        Label cityName = new Label(city.city + ", " + city.state);
        cityName.setFont(Font.font("System", FontWeight.BOLD, 14));
        cityName.setTextFill(Color.web("#1f2937"));

        Label population = new Label("Pop: " + city.population);
        population.setFont(Font.font("System", 12));
        population.setTextFill(Color.web("#6b7280"));

        cityInfo.getChildren().addAll(cityName, population);

        // Spacer
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Metrics
        VBox aqiInfo = new VBox(2);
        aqiInfo.setAlignment(Pos.CENTER);
        Label aqiValue = new Label("AQI " + city.aqi);
        aqiValue.setFont(Font.font("System", FontWeight.BOLD, 14));
        aqiValue.setTextFill(Color.web("#16a34a"));

        Label aqiBadge = new Label(getAqiBadgeText(city.aqi));
        aqiBadge.setFont(Font.font("System", 10));
        aqiBadge.setStyle(getAqiBadgeStyle(city.aqi));

        aqiInfo.getChildren().addAll(aqiValue, aqiBadge);

        VBox healthInfo = new VBox(2);
        healthInfo.setAlignment(Pos.CENTER);
        Label healthLabel = new Label("Health Score");
        healthLabel.setFont(Font.font("System", 10));
        healthLabel.setTextFill(Color.web("#6b7280"));

        Label healthValue = new Label(city.healthScore + "/10");
        healthValue.setFont(Font.font("System", FontWeight.BOLD, 12));
        healthValue.setTextFill(Color.web("#1f2937"));

        healthInfo.getChildren().addAll(healthLabel, healthValue);

        VBox usersInfo = new VBox(2);
        usersInfo.setAlignment(Pos.CENTER);
        Label usersLabel = new Label("Users");
        usersLabel.setFont(Font.font("System", 10));
        usersLabel.setTextFill(Color.web("#6b7280"));

        Label usersValue = new Label(String.format("%,d", city.activeUsers));
        usersValue.setFont(Font.font("System", FontWeight.BOLD, 12));
        usersValue.setTextFill(Color.web("#2563eb"));

        usersInfo.getChildren().addAll(usersLabel, usersValue);

        VBox complianceInfo = new VBox(2);
        complianceInfo.setAlignment(Pos.CENTER);
        Label complianceLabel = new Label("Compliance");
        complianceLabel.setFont(Font.font("System", 10));
        complianceLabel.setTextFill(Color.web("#6b7280"));

        Label complianceValue = new Label(city.avgCompliance + "%");
        complianceValue.setFont(Font.font("System", FontWeight.BOLD, 12));
        complianceValue.setTextFill(Color.web("#7c3aed"));

        complianceInfo.getChildren().addAll(complianceLabel, complianceValue);

        // Trend indicator
        Label trendIcon = new Label(getTrendIcon(city.trend));
        trendIcon.setFont(Font.font("System", 12));

        Label trendText = new Label(city.trend);
        trendText.setFont(Font.font("System", 10));
        trendText.setTextFill(Color.web("#6b7280"));

        VBox trendInfo = new VBox(2);
        trendInfo.setAlignment(Pos.CENTER);
        trendInfo.getChildren().addAll(trendIcon, trendText);

        row.getChildren().addAll(rankStack, cityInfo, spacer, aqiInfo, healthInfo, usersInfo, complianceInfo,
                trendInfo);

        return row;
    }

    private VBox createNationalOverviewCard() {
        VBox card = new VBox(15);
        card.setPadding(new Insets(25));
        card.setStyle("-fx-background-color: rgba(255, 255, 255, 0.8); " +
                "-fx-background-radius: 25; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 20, 0, 0, 5);");

        // Header
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("National Overview");
        title.setFont(Font.font("System", FontWeight.BOLD, 18));
        title.setTextFill(Color.web("#1f2937"));

        header.getChildren().add(title);

        // Stats
        VBox statsContainer = new VBox(15);
        statsContainer.setAlignment(Pos.CENTER);

        Label citiesCount = new Label("847");
        citiesCount.setFont(Font.font("System", FontWeight.BOLD, 24));
        citiesCount.setTextFill(Color.web("#2563eb"));

        Label citiesLabel = new Label("Cities Monitored");
        citiesLabel.setFont(Font.font("System", 12));
        citiesLabel.setTextFill(Color.web("#6b7280"));

        ProgressBar progressBar = new ProgressBar(0.68);
        progressBar.setPrefWidth(200);
        progressBar.setStyle("-fx-accent: #2563eb;");

        Label progressLabel = new Label("68% with Good AQI");
        progressLabel.setFont(Font.font("System", 10));
        progressLabel.setTextFill(Color.web("#6b7280"));

        statsContainer.getChildren().addAll(citiesCount, citiesLabel, progressBar, progressLabel);

        // Separator
        Separator separator = new Separator();

        // Additional stats
        VBox additionalStats = new VBox(10);

        HBox avgAqi = new HBox();
        avgAqi.setAlignment(Pos.CENTER_LEFT);
        Label avgAqiLabel = new Label("Avg National AQI");
        avgAqiLabel.setFont(Font.font("System", 12));
        avgAqiLabel.setTextFill(Color.web("#6b7280"));

        Region spacer1 = new Region();
        HBox.setHgrow(spacer1, Priority.ALWAYS);

        Label avgAqiValue = new Label("78");
        avgAqiValue.setFont(Font.font("System", FontWeight.BOLD, 12));
        avgAqiValue.setTextFill(Color.web("#eab308"));

        avgAqi.getChildren().addAll(avgAqiLabel, spacer1, avgAqiValue);

        HBox bestRegion = new HBox();
        bestRegion.setAlignment(Pos.CENTER_LEFT);
        Label bestRegionLabel = new Label("Best Region");
        bestRegionLabel.setFont(Font.font("System", 12));
        bestRegionLabel.setTextFill(Color.web("#6b7280"));

        Region spacer2 = new Region();
        HBox.setHgrow(spacer2, Priority.ALWAYS);

        Label bestRegionValue = new Label("Pacific Northwest");
        bestRegionValue.setFont(Font.font("System", FontWeight.BOLD, 12));
        bestRegionValue.setTextFill(Color.web("#16a34a"));

        bestRegion.getChildren().addAll(bestRegionLabel, spacer2, bestRegionValue);

        HBox mostImproved = new HBox();
        mostImproved.setAlignment(Pos.CENTER_LEFT);
        Label mostImprovedLabel = new Label("Most Improved");
        mostImprovedLabel.setFont(Font.font("System", 12));
        mostImprovedLabel.setTextFill(Color.web("#6b7280"));

        Region spacer3 = new Region();
        HBox.setHgrow(spacer3, Priority.ALWAYS);

        Label mostImprovedValue = new Label("California");
        mostImprovedValue.setFont(Font.font("System", FontWeight.BOLD, 12));
        mostImprovedValue.setTextFill(Color.web("#2563eb"));

        mostImproved.getChildren().addAll(mostImprovedLabel, spacer3, mostImprovedValue);

        additionalStats.getChildren().addAll(avgAqi, bestRegion, mostImproved);

        card.getChildren().addAll(header, statsContainer, separator, additionalStats);
        return card;
    }

    private ScrollPane createStatesContent() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(20));

        VBox stateRankingsCard = new VBox(15);
        stateRankingsCard.setPadding(new Insets(25));
        stateRankingsCard.setStyle("-fx-background-color: rgba(255, 255, 255, 0.8); " +
                "-fx-background-radius: 25; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 20, 0, 0, 5);");

        // Header
        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("State Rankings by Air Quality");
        title.setFont(Font.font("System", FontWeight.BOLD, 18));
        title.setTextFill(Color.web("#1f2937"));

        header.getChildren().add(title);
        stateRankingsCard.getChildren().add(header);

        // State rankings
        

        content.getChildren().add(stateRankingsCard);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");
        return scrollPane;
    }

    private HBox createStateRow(StateRanking state) {
        HBox row = new HBox(15);
        row.setPadding(new Insets(15));
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-background-color: #f9fafb; " +
                "-fx-background-radius: 12;");

        // Rank circle
        Circle rankCircle = new Circle(16);
        rankCircle.setFill(Color.web("#16a34a"));

        Label rankLabel = new Label(String.valueOf(state.rank));
        rankLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        rankLabel.setTextFill(Color.WHITE);

        StackPane rankStack = new StackPane(rankCircle, rankLabel);

        // State info
        VBox stateInfo = new VBox(2);
        Label stateName = new Label(state.state);
        stateName.setFont(Font.font("System", FontWeight.BOLD, 14));
        stateName.setTextFill(Color.web("#1f2937"));

        Label topCity = new Label("Top City: " + state.topCity);
        topCity.setFont(Font.font("System", 12));
        topCity.setTextFill(Color.web("#6b7280"));

        stateInfo.getChildren().addAll(stateName, topCity);

        // Spacer
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // AQI info
        VBox aqiInfo = new VBox(2);
        aqiInfo.setAlignment(Pos.CENTER_RIGHT);
        Label aqiValue = new Label("Avg AQI: " + state.avgAqi);
        aqiValue.setFont(Font.font("System", FontWeight.BOLD, 12));
        aqiValue.setTextFill(Color.web("#16a34a"));

        Label citiesCount = new Label(state.cities + " cities monitored");
        citiesCount.setFont(Font.font("System", 10));
        citiesCount.setTextFill(Color.web("#6b7280"));

        aqiInfo.getChildren().addAll(aqiValue, citiesCount);

        // Health score
        VBox healthInfo = new VBox(2);
        healthInfo.setAlignment(Pos.CENTER_RIGHT);
        Label healthValue = new Label(state.healthScore + "/10");
        healthValue.setFont(Font.font("System", FontWeight.BOLD, 12));
        healthValue.setTextFill(Color.web("#2563eb"));

        Label healthLabel = new Label("Health Score");
        healthLabel.setFont(Font.font("System", 10));
        healthLabel.setTextFill(Color.web("#6b7280"));

        healthInfo.getChildren().addAll(healthValue, healthLabel);

        row.getChildren().addAll(rankStack, stateInfo, spacer, aqiInfo, healthInfo);

        return row;
    }

    // Helper methods
    private String getAqiBadgeText(int aqi) {
        if (aqi <= 50)
            return "Good";
        if (aqi <= 100)
            return "Moderate";
        if (aqi <= 150)
            return "Unhealthy for Sensitive";
        return "Unhealthy";
    }

    private String getAqiBadgeStyle(int aqi) {
        if (aqi <= 50)
            return "-fx-background-color: #dcfce7; -fx-text-fill: #166534; -fx-background-radius: 4; -fx-padding: 2 6;";
        if (aqi <= 100)
            return "-fx-background-color: #fef3c7; -fx-text-fill: #92400e; -fx-background-radius: 4; -fx-padding: 2 6;";
        if (aqi <= 150)
            return "-fx-background-color: #fed7aa; -fx-text-fill: #c2410c; -fx-background-radius: 4; -fx-padding: 2 6;";
        return "-fx-background-color: #fecaca; -fx-text-fill: #dc2626; -fx-background-radius: 4; -fx-padding: 2 6;";
    }
}
