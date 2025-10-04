package com.aerosense.view;

import com.aerosense.controller.WeatherService;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class WeatherWidget {
    
    private WeatherService weatherService;
    private VBox weatherContainer;
    private TextField locationField;
    private Button getWeatherButton;
    private Label weatherDataLabel;
    private Label statusLabel;
    private ProgressIndicator loadingIndicator;
    
    public WeatherWidget() {
        this.weatherService = new WeatherService();
        createWeatherWidget();
    }
    
    private void createWeatherWidget() {
        weatherContainer = new VBox(15);
        weatherContainer.setPadding(new Insets(20));
        weatherContainer.setStyle(
            "-fx-background-color: linear-gradient(to bottom right, #0f172a, #1e293b);" +
            "-fx-background-radius: 12;" +
            "-fx-border-color: #334155;" +
            "-fx-border-radius: 12;" +
            "-fx-border-width: 1;"
        );
        
        // Title
        Label titleLabel = new Label("🌤️ Weather Information");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 20));
        titleLabel.setTextFill(Color.WHITE);
        titleLabel.setAlignment(Pos.CENTER);
        
        // Location input section
        VBox locationSection = createLocationInputSection();
        
        // Weather display section
        VBox weatherDisplaySection = createWeatherDisplaySection();
        
        weatherContainer.getChildren().addAll(titleLabel, locationSection, weatherDisplaySection);
    }
    
    private VBox createLocationInputSection() {
        VBox locationSection = new VBox(10);
        locationSection.setAlignment(Pos.CENTER);
        
        // Location input label
        Label locationLabel = new Label("Enter Location:");
        locationLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));
        locationLabel.setTextFill(Color.web("#94a3b8"));
        
        // Location input field
        locationField = new TextField();
        locationField.setPromptText("e.g., Mumbai, India or 19.0760,72.8777");
        locationField.setFont(Font.font("System", FontWeight.NORMAL, 14));
        locationField.setStyle(
            "-fx-background-color: #1e293b;" +
            "-fx-text-fill: white;" +
            "-fx-prompt-text-fill: #64748b;" +
            "-fx-background-radius: 8;" +
            "-fx-border-color: #334155;" +
            "-fx-border-radius: 8;" +
            "-fx-border-width: 1;" +
            "-fx-padding: 10 12 10 12;"
        );
        locationField.setPrefWidth(300);
        
        // Focus effects for location field
        locationField.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                locationField.setStyle(
                    "-fx-background-color: #1e293b;" +
                    "-fx-text-fill: white;" +
                    "-fx-prompt-text-fill: #64748b;" +
                    "-fx-background-radius: 8;" +
                    "-fx-border-color: #3b82f6;" +
                    "-fx-border-radius: 8;" +
                    "-fx-border-width: 2;" +
                    "-fx-padding: 10 12 10 12;"
                );
            } else {
                locationField.setStyle(
                    "-fx-background-color: #1e293b;" +
                    "-fx-text-fill: white;" +
                    "-fx-prompt-text-fill: #64748b;" +
                    "-fx-background-radius: 8;" +
                    "-fx-border-color: #334155;" +
                    "-fx-border-radius: 8;" +
                    "-fx-border-width: 1;" +
                    "-fx-padding: 10 12 10 12;"
                );
            }
        });
        
        // Get weather button
        HBox buttonSection = createButtonSection();
        
        locationSection.getChildren().addAll(locationLabel, locationField, buttonSection);
        return locationSection;
    }
    
    private HBox createButtonSection() {
        HBox buttonSection = new HBox(15);
        buttonSection.setAlignment(Pos.CENTER);
        
        // Get Weather Button
        getWeatherButton = new Button("🌡️ Get Weather");
        getWeatherButton.setFont(Font.font("System", FontWeight.BOLD, 14));
        getWeatherButton.setStyle(
            "-fx-background-color: #3b82f6;" +
            "-fx-text-fill: white;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 12 20 12 20;" +
            "-fx-cursor: hand;"
        );
        
        // Loading indicator
        loadingIndicator = new ProgressIndicator();
        loadingIndicator.setPrefSize(25, 25);
        loadingIndicator.setVisible(false);
        loadingIndicator.setStyle("-fx-progress-color: #3b82f6;");
        
        // Get Default Weather Button
        Button defaultWeatherButton = new Button("📍 Mumbai Weather");
        defaultWeatherButton.setFont(Font.font("System", FontWeight.NORMAL, 12));
        defaultWeatherButton.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: #94a3b8;" +
            "-fx-background-radius: 8;" +
            "-fx-border-color: #334155;" +
            "-fx-border-radius: 8;" +
            "-fx-border-width: 1;" +
            "-fx-padding: 8 16 8 16;" +
            "-fx-cursor: hand;"
        );
        
        // Button event handlers
        getWeatherButton.setOnAction(e -> fetchWeatherData());
        defaultWeatherButton.setOnAction(e -> fetchDefaultWeather());
        
        // Button hover effects
        setupButtonHoverEffects(getWeatherButton, defaultWeatherButton);
        
        // Enter key support
        locationField.setOnAction(e -> fetchWeatherData());
        
        buttonSection.getChildren().addAll(getWeatherButton, loadingIndicator, defaultWeatherButton);
        return buttonSection;
    }
    
    private void setupButtonHoverEffects(Button getWeatherButton, Button defaultWeatherButton) {
        // Get Weather button hover
        getWeatherButton.setOnMouseEntered(e -> {
            getWeatherButton.setStyle(
                "-fx-background-color: #2563eb;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 8;" +
                "-fx-padding: 12 20 12 20;" +
                "-fx-cursor: hand;"
            );
        });
        
        getWeatherButton.setOnMouseExited(e -> {
            getWeatherButton.setStyle(
                "-fx-background-color: #3b82f6;" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 8;" +
                "-fx-padding: 12 20 12 20;" +
                "-fx-cursor: hand;"
            );
        });
        
        // Default weather button hover
        defaultWeatherButton.setOnMouseEntered(e -> {
            defaultWeatherButton.setStyle(
                "-fx-background-color: rgba(51, 65, 85, 0.3);" +
                "-fx-text-fill: white;" +
                "-fx-background-radius: 8;" +
                "-fx-border-color: #475569;" +
                "-fx-border-radius: 8;" +
                "-fx-border-width: 1;" +
                "-fx-padding: 8 16 8 16;" +
                "-fx-cursor: hand;"
            );
        });
        
        defaultWeatherButton.setOnMouseExited(e -> {
            defaultWeatherButton.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: #94a3b8;" +
                "-fx-background-radius: 8;" +
                "-fx-border-color: #334155;" +
                "-fx-border-radius: 8;" +
                "-fx-border-width: 1;" +
                "-fx-padding: 8 16 8 16;" +
                "-fx-cursor: hand;"
            );
        });
    }
    
    private VBox createWeatherDisplaySection() {
        VBox weatherDisplaySection = new VBox(10);
        weatherDisplaySection.setAlignment(Pos.CENTER);
        
        // Status label for loading/error messages
        statusLabel = new Label("");
        statusLabel.setFont(Font.font("System", FontWeight.NORMAL, 12));
        statusLabel.setTextFill(Color.web("#64748b"));
        statusLabel.setAlignment(Pos.CENTER);
        statusLabel.setWrapText(true);
        statusLabel.setMaxWidth(350);
        statusLabel.setVisible(false);
        
        // Weather data display
        weatherDataLabel = new Label("Click 'Get Weather' to fetch current weather data");
        weatherDataLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));
        weatherDataLabel.setTextFill(Color.WHITE);
        weatherDataLabel.setAlignment(Pos.CENTER);
        weatherDataLabel.setWrapText(true);
        weatherDataLabel.setMaxWidth(400);
        weatherDataLabel.setStyle(
            "-fx-background-color: #1e293b;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 15;" +
            "-fx-border-color: #334155;" +
            "-fx-border-radius: 8;" +
            "-fx-border-width: 1;"
        );
        
        weatherDisplaySection.getChildren().addAll(statusLabel, weatherDataLabel);
        return weatherDisplaySection;
    }
    
    private void fetchWeatherData() {
        String location = locationField.getText();
        
        // Validate location
        if (!weatherService.isValidLocation(location)) {
            showStatus("❌ Please enter a valid location (city name or coordinates)", true);
            return;
        }
        
        // Show loading state
        showLoadingState();
        
        // Create background task
        Task<String> weatherTask = new Task<String>() {
            @Override
            protected String call() throws Exception {
                return weatherService.getWeatherForLocation(location);
            }
        };
        
        weatherTask.setOnSucceeded(e -> {
            Platform.runLater(() -> {
                String result = weatherTask.getValue();
                hideLoadingState();
                
                if (weatherService.isErrorResponse(result)) {
                    showStatus(result.replace("ERROR: ", "❌ "), true);
                    weatherDataLabel.setText("Weather data unavailable");
                } else {
                    showStatus("✅ Weather data updated successfully", false);
                    weatherDataLabel.setText(result);
                }
            });
        });
        
        weatherTask.setOnFailed(e -> {
            Platform.runLater(() -> {
                hideLoadingState();
                showStatus("❌ Failed to fetch weather data", true);
                weatherDataLabel.setText("Weather service unavailable");
            });
        });
        
        // Run task in background thread
        new Thread(weatherTask).start();
    }
    
    private void fetchDefaultWeather() {
        locationField.setText("Mumbai, India");
        showLoadingState();
        
        Task<String> defaultWeatherTask = new Task<String>() {
            @Override
            protected String call() throws Exception {
                return weatherService.getDefaultWeather();
            }
        };
        
        defaultWeatherTask.setOnSucceeded(e -> {
            Platform.runLater(() -> {
                String result = defaultWeatherTask.getValue();
                hideLoadingState();
                
                if (weatherService.isErrorResponse(result)) {
                    showStatus(result.replace("ERROR: ", "❌ "), true);
                    weatherDataLabel.setText("Weather data unavailable");
                } else {
                    showStatus("✅ Mumbai weather data loaded", false);
                    weatherDataLabel.setText(result);
                }
            });
        });
        
        defaultWeatherTask.setOnFailed(e -> {
            Platform.runLater(() -> {
                hideLoadingState();
                showStatus("❌ Failed to fetch default weather data", true);
            });
        });
        
        new Thread(defaultWeatherTask).start();
    }
    
    private void showLoadingState() {
        getWeatherButton.setDisable(true);
        loadingIndicator.setVisible(true);
        statusLabel.setText("⏳ Loading weather data...");
        statusLabel.setTextFill(Color.web("#3b82f6"));
        statusLabel.setVisible(true);
        weatherDataLabel.setText("Fetching current weather conditions...");
    }
    
    private void hideLoadingState() {
        getWeatherButton.setDisable(false);
        loadingIndicator.setVisible(false);
    }
    
    private void showStatus(String message, boolean isError) {
        statusLabel.setText(message);
        statusLabel.setTextFill(isError ? Color.web("#ef4444") : Color.web("#10b981"));
        statusLabel.setVisible(true);
        
        // Auto-hide status after 5 seconds
        new Thread(() -> {
            try {
                Thread.sleep(5000);
                Platform.runLater(() -> statusLabel.setVisible(false));
            } catch (InterruptedException e) {
                // Ignore
            }
        }).start();
    }
    
    public VBox getWeatherWidget() {
        return weatherContainer;
    }
}
