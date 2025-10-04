package com.aerosense.view;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.CompletableFuture;

import com.aerosense.controller.GeminiService;
import com.aerosense.controller.WeatherService;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.animation.Interpolator;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

public class ChatPage {

    private Stage chatPageStage;
    private Scene chatPageScene;
    private GeminiService geminiService;
    private WeatherService weatherService;
    private VBox contentArea;
    private ScrollPane chatScrollPane;
    private TextArea textInput;
    private VBox summaryCard;
    private boolean isWaitingForResponse = false;
    private String currentLocationCoordinates = "18.5204,73.8567"; // Default to Pune
    private String currentLocationName = "Pune";
    
    // Constants for styling
    private static final String GRADIENT_BLUE_PURPLE = "linear-gradient(to right, #3B82F6, #8B5CF6)";
    private static final String GRADIENT_BLUE_PURPLE_HOVER = "linear-gradient(to right, #2563EB, #7C3AED)";
    private static final String BACKGROUND_GRADIENT = "linear-gradient(to bottom right, #cdf0f6ff, #f1f8e9)";
    
    public ChatPage() {
        this.geminiService = new GeminiService();
        this.weatherService = new WeatherService();
    }
    
    public ChatPage(String locationCoordinates, String locationName) {
        this.geminiService = new GeminiService();
        this.weatherService = new WeatherService();
        this.currentLocationCoordinates = locationCoordinates != null ? locationCoordinates : "18.5204,73.8567";
        this.currentLocationName = locationName != null ? locationName : "Pune";
    }
    
    public void setLocation(String locationCoordinates, String locationName) {
        this.currentLocationCoordinates = locationCoordinates != null ? locationCoordinates : "18.5204,73.8567";
        this.currentLocationName = locationName != null ? locationName : "Pune";
    }
    
    // Instant scroll to bottom without animation
    private void scrollToBottom(ScrollPane scrollPane) {
        Platform.runLater(() -> {
            scrollPane.setVvalue(1.0);
        });
    }
    
    // Create typing indicator for better UX
    private VBox createTypingIndicator() {
        HBox typingContainer = new HBox();
        typingContainer.setAlignment(Pos.CENTER_LEFT);
        typingContainer.setPadding(new Insets(5, 0, 5, 0));

        VBox typingBubble = new VBox();
        typingBubble.setStyle("-fx-background-color: #F5F7FA; -fx-background-radius: 16; -fx-padding: 16;");
        typingBubble.setSpacing(8);
        typingBubble.setMaxWidth(200);

        // Create animated dots
        HBox dotsContainer = new HBox(5);
        dotsContainer.setAlignment(Pos.CENTER_LEFT);
        
        for (int i = 0; i < 3; i++) {
            Label dot = new Label("●");
            dot.setTextFill(Color.web("#7F8C8D"));
            dot.setFont(Font.font("System", 12));
            
            // Add dots without animation
            dotsContainer.getChildren().add(dot);
        }

        Label typingLabel = new Label("AI is typing");
        typingLabel.setFont(Font.font("System", 12));
        typingLabel.setTextFill(Color.web("#7F8C8D"));

        typingBubble.getChildren().addAll(dotsContainer, typingLabel);
        typingContainer.getChildren().add(typingBubble);

        return new VBox(typingContainer);
    }
    
    // Enhanced message sending with better error handling and health tips
    private void sendMessage(String userMessage) {
        if (isWaitingForResponse) return;
        
        isWaitingForResponse = true;
        
        // Add user message
        VBox userMessageBubble = createUserMessage(userMessage);
        contentArea.getChildren().add(userMessageBubble);
        
        // Add typing indicator
        VBox typingIndicator = createTypingIndicator();
        contentArea.getChildren().add(typingIndicator);
        
        // Clear input and scroll
        textInput.clear();
        scrollToBottom(chatScrollPane);
        
        // Disable send functionality while waiting
        textInput.setDisable(true);
        
        // Enhance user message with context for health tips
        String enhancedMessage = enhanceMessageWithContext(userMessage);
        
        // Use CompletableFuture for better async handling
        CompletableFuture.supplyAsync(() -> {
            try {
                return geminiService.sendMessage(enhancedMessage);
            } catch (Exception e) {
                return "Sorry, I encountered an error while processing your request. Please try again.";
            }
        }).thenAcceptAsync(aiResponse -> {
            Platform.runLater(() -> {
                // Remove typing indicator
                contentArea.getChildren().remove(typingIndicator);
                
                // Format response for display but keep original for full view
                String formattedResponse = formatHealthResponse(aiResponse);
                
                // Add AI response with both formatted and original (full) text
                VBox aiMessageBubble = createAIMessageWithFullText(formattedResponse, aiResponse);
                contentArea.getChildren().add(aiMessageBubble);
                
                // Re-enable input
                textInput.setDisable(false);
                textInput.requestFocus();
                isWaitingForResponse = false;
                
                scrollToBottom(chatScrollPane);
            });
        });
    }
    
    private String enhanceMessageWithContext(String userMessage) {
        // Add context for health-focused responses with real environmental data
        StringBuilder enhancedMessage = new StringBuilder();
        enhancedMessage.append("You are an AI environmental health assistant called AeroSense AI. ");
        enhancedMessage.append("Respond naturally and conversationally from your perspective as a helpful assistant. ");
        enhancedMessage.append("Provide personalized health advice based on current environmental conditions. ");
        enhancedMessage.append("Keep your responses concise (4-5 sentences), friendly, and actionable. ");
        
        // Use dynamic location coordinates
        String coordinates = currentLocationCoordinates;
        String locationName = currentLocationName;
        
        try {
            // Get current weather data for the selected location
            String weatherData = weatherService.getWeather(coordinates);
            if (weatherData != null && !weatherData.startsWith("ERROR:")) {
                enhancedMessage.append("Current weather in ").append(locationName).append(": ").append(weatherData).append(". ");
            }
            
            // Get current AQI data for the selected location
            String aqiData = weatherService.getAQIData(coordinates);
            if (aqiData != null && !aqiData.equals("AQI: Unavailable") && !aqiData.equals("AQI: Error")) {
                enhancedMessage.append("Current Air Quality in ").append(locationName).append(": ").append(aqiData).append(". ");
            }
            
            // Get detailed weather for health recommendations for the selected location
            String detailedWeather = weatherService.getDetailedWeatherForHealth(coordinates);
            if (detailedWeather != null && !detailedWeather.startsWith("ERROR:")) {
                enhancedMessage.append("Environmental conditions in ").append(locationName).append(": ").append(detailedWeather).append(". ");
            }
            
        } catch (Exception e) {
            System.out.println("Error getting environmental data: " + e.getMessage());
            // Fallback to basic context
            enhancedMessage.append("Current location context: ").append(locationName).append(", India. ");
        }
        
        enhancedMessage.append("Now respond to this user question: \"").append(userMessage).append("\" ");
        enhancedMessage.append("Give specific, helpful advice based on the current environmental data provided above.");
        
        return enhancedMessage.toString();
    }
    
    private String formatHealthResponse(String response) {
        // Clean up the response while preserving natural conversation flow
        String formattedResponse = response.trim();
        
        // Remove any markdown formatting or excessive asterisks
        formattedResponse = formattedResponse.replaceAll("\\*\\*", "").replaceAll("\\*", "");
        
        // Split into sentences but preserve natural flow
        String[] sentences = formattedResponse.split("\\. ");
        StringBuilder result = new StringBuilder();
        int sentenceCount = 0;
        
        for (String sentence : sentences) {
            // Keep the response natural and conversational, limit to 5 sentences or 500 chars
            if (sentenceCount < 5 && result.length() < 500) {
                if (sentenceCount > 0) {
                    result.append(". ");
                }
                result.append(sentence.trim());
                sentenceCount++;
            } else {
                break;
            }
        }
        
        // Ensure proper ending punctuation
        String finalResult = result.toString();
        if (!finalResult.endsWith(".") && !finalResult.endsWith("!") && !finalResult.endsWith("?")) {
            finalResult += ".";
        }
        
        return finalResult;
    }

    public Stage getChatPageStage() {
        return chatPageStage;
    }

    public void setChatPageStage(Stage chatPageStage) {
        this.chatPageStage = chatPageStage;
    }

    public Scene getChatPageScene() {
        return chatPageScene;
    }

    public void setChatPageScene(Scene chatPageScene) {
        this.chatPageScene = chatPageScene;
    }

    public VBox createChatCardVBox(Runnable back) {
        // Dashboard
        VBox dashboardVBox = createChatBotDashboard(back, "Chat with AeroSense AI");
        dashboardVBox.setPadding(new Insets(0, 0, 30, 0));

        // Chat card
        VBox chatCard = new VBox();
        chatCard.setStyle(
            "-fx-background-color: white; -fx-background-radius: 12; " +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);"
        );
        chatCard.setSpacing(0);
        chatCard.setPrefWidth(1000);
        chatCard.setPrefHeight(700);

        // Header
        HBox header = createChatHeader();

        // Content area setup
        contentArea = new VBox();
        contentArea.setStyle("-fx-background-color: white;");
        contentArea.setPadding(new Insets(20));
        contentArea.setSpacing(20);
        contentArea.setPrefHeight(600);
        VBox.setVgrow(contentArea, Priority.ALWAYS);

        // Initial AI message
        VBox initialMessage = createInitialAIMessage();
        contentArea.getChildren().add(initialMessage);

        // Scroll pane setup
        chatScrollPane = new ScrollPane(contentArea);
        chatScrollPane.setFitToWidth(true);
        chatScrollPane.setFitToHeight(true);
        chatScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        chatScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        chatScrollPane.setStyle("-fx-background-color: transparent;");
        
        // Auto scroll when content changes
        contentArea.heightProperty().addListener((obs, oldVal, newVal) -> {
            Platform.runLater(() -> chatScrollPane.setVvalue(1.0));
        });

        // Input area
        VBox inputArea = createInputArea();
        
        chatCard.getChildren().addAll(header, chatScrollPane, inputArea);

        // Side panel
        VBox sideVBox = createSidePanel();

        HBox wholeBox = new HBox(20, sideVBox, chatCard);
        wholeBox.setPadding(new Insets(0, 20, 0, 20));
        
        VBox mainContainer = new VBox(dashboardVBox, wholeBox);
        mainContainer.setStyle(BACKGROUND_GRADIENT + "-fx-background-insets: 0;");

        return mainContainer;
    }
    
    private HBox createChatHeader() {
        HBox header = new HBox();
        header.setStyle("-fx-background-color: white; -fx-padding: 16; -fx-background-radius: 12 12 0 0;");
        header.setAlignment(Pos.CENTER_LEFT);
        header.setSpacing(12);

        Text chatIcon = new Text("🤖");
        chatIcon.setFont(Font.font("System", FontWeight.BOLD, 24));

        Label headerTitle = new Label("Chat with AeroSense AI");
        headerTitle.setFont(Font.font("System", FontWeight.BOLD, 18));
        headerTitle.setTextFill(Color.web("#2C3E50"));

        // Add status indicator
        Label statusIndicator = new Label("● Online");
        statusIndicator.setFont(Font.font("System", 12));
        statusIndicator.setTextFill(Color.web("#10b981"));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        header.getChildren().addAll(chatIcon, headerTitle, spacer, statusIndicator);
        return header;
    }
    
    private VBox createInitialAIMessage() {
        String initialMessage = "🌱 Hello! I'm your AeroSense health assistant with real-time environmental monitoring. I provide personalized health tips based on current air quality, weather conditions, and environmental factors in your area. Ask me about:\n\n" +
            "• Air quality health recommendations (based on live AQI data)\n" +
            "• Weather-based activity suggestions (using current conditions)\n" +
            "• Respiratory health tips for current air quality\n" +
            "• Indoor air quality advice\n\n" +
            "I'm currently monitoring " + currentLocationName + "'s environmental conditions. How can I help you stay healthy today?";
            
        return createAIMessageWithFullText(initialMessage, initialMessage);
    }
    
    private VBox createInputArea() {
        VBox inputArea = new VBox();
        inputArea.setStyle(
            "-fx-background-color: white; -fx-padding: 16; -fx-background-radius: 0 0 12 12; " +
            "-fx-border-color: #E8E8E8; -fx-border-width: 1 0 0 0;"
        );
        inputArea.setSpacing(8);

        HBox inputContainer = new HBox();
        inputContainer.setSpacing(8);
        inputContainer.setAlignment(Pos.CENTER);

        textInput = new TextArea();
        textInput.setPromptText("Ask me about air quality, weather, or health tips...");
        textInput.setStyle(
            "-fx-background-color: #F8F9FA; -fx-border-color: #E9ECEF; " +
            "-fx-border-radius: 20; -fx-background-radius: 20; -fx-padding: 12; -fx-font-size: 14;"
        );
        textInput.setPrefRowCount(1);
        textInput.setMaxHeight(40);
        textInput.setWrapText(true);
        HBox.setHgrow(textInput, Priority.ALWAYS);
        
        // Enhanced keyboard handling
        textInput.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                if (event.isShiftDown()) {
                    // Shift+Enter for new line
                    return;
                }
                event.consume();
                String userMessage = textInput.getText().trim();
                if (!userMessage.isEmpty() && !isWaitingForResponse) {
                    sendMessage(userMessage);
                }
            }
        });

        Button sendButton = createSendButton();
        
        inputContainer.getChildren().addAll(textInput, sendButton);
        inputArea.getChildren().add(inputContainer);
        
        return inputArea;
    }
    
    private Button createSendButton() {
        Button sendButton = new Button("✨");
        sendButton.setStyle(
            "-fx-background-color: " + GRADIENT_BLUE_PURPLE + "; " +
            "-fx-text-fill: white; -fx-background-radius: 20; -fx-border-radius: 20; " +
            "-fx-font-size: 16; -fx-font-weight: bold;"
        );
        sendButton.setPrefSize(40, 40);
        
        // Enhanced hover effects
        sendButton.setOnMouseEntered(e -> {
            sendButton.setStyle(
                "-fx-background-color: " + GRADIENT_BLUE_PURPLE_HOVER + "; " +
                "-fx-text-fill: white; -fx-background-radius: 20; -fx-border-radius: 20; " +
                "-fx-font-size: 16; -fx-font-weight: bold;"
            );
            
            Timeline scaleTimeline = new Timeline();
            KeyValue scaleValue = new KeyValue(sendButton.scaleXProperty(), 1.05, Interpolator.EASE_OUT);
            KeyValue scaleValueY = new KeyValue(sendButton.scaleYProperty(), 1.05, Interpolator.EASE_OUT);
            scaleTimeline.getKeyFrames().addAll(
                new KeyFrame(Duration.millis(150), scaleValue),
                new KeyFrame(Duration.millis(150), scaleValueY)
            );
            scaleTimeline.play();
        });
        
        sendButton.setOnMouseExited(e -> {
            sendButton.setStyle(
                "-fx-background-color: " + GRADIENT_BLUE_PURPLE + "; " +
                "-fx-text-fill: white; -fx-background-radius: 20; -fx-border-radius: 20; " +
                "-fx-font-size: 16; -fx-font-weight: bold;"
            );
            
            Timeline scaleTimeline = new Timeline();
            KeyValue scaleValue = new KeyValue(sendButton.scaleXProperty(), 1.0, Interpolator.EASE_OUT);
            KeyValue scaleValueY = new KeyValue(sendButton.scaleYProperty(), 1.0, Interpolator.EASE_OUT);
            scaleTimeline.getKeyFrames().addAll(
                new KeyFrame(Duration.millis(150), scaleValue),
                new KeyFrame(Duration.millis(150), scaleValueY)
            );
            scaleTimeline.play();
        });
        
        sendButton.setOnAction(event -> {
            String userMessage = textInput.getText().trim();
            if (!userMessage.isEmpty() && !isWaitingForResponse) {
                sendMessage(userMessage);
            }
        });
        
        return sendButton;
    }
    
    private VBox createSidePanel() {
        Text aeroText = new Text("AeroSense AI");
        aeroText.setFont(Font.font("System", FontWeight.BOLD, 25));

        HBox aeroHBox = new HBox(aeroText);
        aeroHBox.setAlignment(Pos.CENTER);

        Button newChatButton = createNewChatButton();
        Button summarizeButton = createSummarizeButton();

        // Create summary card (initially hidden)
        summaryCard = createSummaryCard();
        summaryCard.setVisible(false);
        summaryCard.setManaged(false);

        VBox sideVBox = new VBox(20, aeroHBox, newChatButton, summarizeButton, summaryCard);
        sideVBox.setPrefHeight(700);
        sideVBox.setStyle(
            "-fx-background-color: white; -fx-background-radius: 12; " +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);"
        );
        sideVBox.setPadding(new Insets(20));
        sideVBox.setPrefWidth(300);
        VBox.setVgrow(sideVBox, Priority.ALWAYS);
        
        return sideVBox;
    }
    
    private Button createNewChatButton() {
        Button newChatButton = new Button("+ New Chat");
        newChatButton.setStyle(
            "-fx-background-color: " + GRADIENT_BLUE_PURPLE + "; " +
            "-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; " +
            "-fx-background-radius: 8px; -fx-border-color: transparent; -fx-padding: 10 20;"
        );
        newChatButton.setPrefWidth(250);
        
        // Add enhanced hover effects
        newChatButton.setOnMouseEntered(e -> {
            newChatButton.setStyle(
                "-fx-background-color: " + GRADIENT_BLUE_PURPLE_HOVER + "; " +
                "-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; " +
                "-fx-background-radius: 8px; -fx-border-color: transparent; -fx-padding: 10 20;"
            );
            Timeline scaleTimeline = new Timeline();
            KeyValue scaleValue = new KeyValue(newChatButton.scaleXProperty(), 1.02, Interpolator.EASE_OUT);
            scaleTimeline.getKeyFrames().add(new KeyFrame(Duration.millis(150), scaleValue));
            scaleTimeline.play();
        });
        
        newChatButton.setOnMouseExited(e -> {
            newChatButton.setStyle(
                "-fx-background-color: " + GRADIENT_BLUE_PURPLE + "; " +
                "-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; " +
                "-fx-background-radius: 8px; -fx-border-color: transparent; -fx-padding: 10 20;"
            );
            Timeline scaleTimeline = new Timeline();
            KeyValue scaleValue = new KeyValue(newChatButton.scaleXProperty(), 1.0, Interpolator.EASE_OUT);
            scaleTimeline.getKeyFrames().add(new KeyFrame(Duration.millis(150), scaleValue));
            scaleTimeline.play();
        });
        
        newChatButton.setOnAction(event -> {
            contentArea.getChildren().clear();
            contentArea.getChildren().add(createInitialAIMessage());
            textInput.clear();
            textInput.setDisable(false);
            // Hide summary card when starting new chat
            if (summaryCard != null) {
                summaryCard.setVisible(false);
                summaryCard.setManaged(false);
            }
            isWaitingForResponse = false;
            chatScrollPane.setVvalue(0.0);
        });
        
        return newChatButton;
    }
    
    private Button createSummarizeButton() {
        Button summarizeButton = new Button("📋 Summarize Chat");
        summarizeButton.setStyle(
            "-fx-background-color: linear-gradient(to right, #10b981, #059669); " +
            "-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; " +
            "-fx-background-radius: 8px; -fx-border-color: transparent; -fx-padding: 10 20;"
        );
        summarizeButton.setPrefWidth(250);
        
        // Add enhanced hover effects
        summarizeButton.setOnMouseEntered(e -> {
            summarizeButton.setStyle(
                "-fx-background-color: linear-gradient(to right, #059669, #047857); " +
                "-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; " +
                "-fx-background-radius: 8px; -fx-border-color: transparent; -fx-padding: 10 20;"
            );
            Timeline scaleTimeline = new Timeline();
            KeyValue scaleValue = new KeyValue(summarizeButton.scaleXProperty(), 1.02, Interpolator.EASE_OUT);
            scaleTimeline.getKeyFrames().add(new KeyFrame(Duration.millis(150), scaleValue));
            scaleTimeline.play();
        });
        
        summarizeButton.setOnMouseExited(e -> {
            summarizeButton.setStyle(
                "-fx-background-color: linear-gradient(to right, #10b981, #059669); " +
                "-fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; " +
                "-fx-background-radius: 8px; -fx-border-color: transparent; -fx-padding: 10 20;"
            );
            Timeline scaleTimeline = new Timeline();
            KeyValue scaleValue = new KeyValue(summarizeButton.scaleXProperty(), 1.0, Interpolator.EASE_OUT);
            scaleTimeline.getKeyFrames().add(new KeyFrame(Duration.millis(150), scaleValue));
            scaleTimeline.play();
        });
        
        summarizeButton.setOnAction(event -> {
            if (contentArea.getChildren().size() > 1 && !isWaitingForResponse) {
                summarizeConversation();
            }
        });
        
        return summarizeButton;
    }
    
    private VBox createSummaryCard() {
        VBox summaryContainer = new VBox();
        summaryContainer.setStyle(
            "-fx-background-color: #F8F9FA; -fx-background-radius: 8; " +
            "-fx-border-color: #E9ECEF; -fx-border-radius: 8; -fx-border-width: 1; " +
            "-fx-padding: 15; -fx-spacing: 10;"
        );
        summaryContainer.setPrefWidth(260);
        summaryContainer.setMaxWidth(260);

        Label summaryTitle = new Label("📋 Chat Summary");
        summaryTitle.setFont(Font.font("System", FontWeight.BOLD, 14));
        summaryTitle.setTextFill(Color.web("#2C3E50"));

        Label summaryContent = new Label();
        summaryContent.setWrapText(true);
        summaryContent.setFont(Font.font("System", 12));
        summaryContent.setTextFill(Color.web("#5D6D7E"));
        summaryContent.setMaxWidth(250);
        summaryContent.setPrefWidth(250);
        summaryContent.setMaxHeight(200);
        summaryContent.setMinHeight(50);

        // Close button
        Button closeSummaryButton = new Button("✕");
        closeSummaryButton.setStyle(
            "-fx-background-color: transparent; -fx-text-fill: #7F8C8D; " +
            "-fx-font-size: 12; -fx-font-weight: bold; -fx-cursor: hand; " +
            "-fx-padding: 2 5;"
        );
        closeSummaryButton.setOnAction(e -> {
            summaryCard.setVisible(false);
            summaryCard.setManaged(false);
        });

        HBox titleContainer = new HBox();
        titleContainer.setAlignment(Pos.CENTER_LEFT);
        titleContainer.setSpacing(10);
        
        Region titleSpacer = new Region();
        HBox.setHgrow(titleSpacer, Priority.ALWAYS);
        
        titleContainer.getChildren().addAll(summaryTitle, titleSpacer, closeSummaryButton);

        summaryContainer.getChildren().addAll(titleContainer, summaryContent);
        
        return summaryContainer;
    }
    
    private void summarizeConversation() {
        if (isWaitingForResponse) return;
        
        isWaitingForResponse = true;
        
        // Extract conversation text
        StringBuilder conversationText = new StringBuilder();
        conversationText.append("As AeroSense AI, please provide a brief, friendly summary of our conversation. ");
        conversationText.append("Highlight the main health topics discussed and key advice given. ");
        conversationText.append("Keep it concise (2-3 sentences) and write from your perspective as the AI assistant. ");
        conversationText.append("Conversation content: ");
        
        for (int i = 0; i < contentArea.getChildren().size(); i++) {
            VBox messageContainer = (VBox) contentArea.getChildren().get(i);
            if (messageContainer.getChildren().size() > 0) {
                HBox messageBubbleContainer = (HBox) messageContainer.getChildren().get(0);
                if (messageBubbleContainer.getChildren().size() > 0) {
                    VBox messageBubble = (VBox) messageBubbleContainer.getChildren().get(0);
                    if (messageBubble.getChildren().size() > 0) {
                        Label messageLabel = (Label) messageBubble.getChildren().get(0);
                        conversationText.append(messageLabel.getText()).append(" ");
                    }
                }
            }
        }
        
        // Add typing indicator
        VBox typingIndicator = createTypingIndicator();
        contentArea.getChildren().add(typingIndicator);
        scrollToBottom(chatScrollPane);
        
        // Disable input
        textInput.setDisable(true);
        
        // Get summary from Gemini
        CompletableFuture.supplyAsync(() -> {
            try {
                return geminiService.sendMessage(conversationText.toString());
            } catch (Exception e) {
                return "Summary could not be generated at this time.";
            }
        }).thenAcceptAsync(summary -> {
            Platform.runLater(() -> {
                // Remove typing indicator
                contentArea.getChildren().remove(typingIndicator);
                
                // Display summary in the side panel summary card
                if (summaryCard != null && summaryCard.getChildren().size() > 1) {
                    Label summaryContentLabel = (Label) summaryCard.getChildren().get(1);
                    summaryContentLabel.setText(summary);
                    
                    // Show the summary card without animation
                    summaryCard.setVisible(true);
                    summaryCard.setManaged(true);
                }
                
                // Re-enable input
                textInput.setDisable(false);
                textInput.requestFocus();
                isWaitingForResponse = false;
                
                scrollToBottom(chatScrollPane);
            });
        });
    }

    private VBox createUserMessage(String messageText) {
        HBox messageBubbleContainer = new HBox();
        messageBubbleContainer.setAlignment(Pos.CENTER_RIGHT);
        messageBubbleContainer.setPadding(new Insets(5, 0, 5, 0));

        VBox messageBubble = new VBox();
        messageBubble.setStyle(
            "-fx-background-color: " + GRADIENT_BLUE_PURPLE + "; " +
            "-fx-background-radius: 16; -fx-padding: 16; -fx-cursor: hand;"
        );
        messageBubble.setSpacing(8);
        messageBubble.setMaxWidth(580);
        messageBubble.setPrefWidth(580);

        Label userMessageLabel = new Label(messageText);
        userMessageLabel.setWrapText(true);
        userMessageLabel.setFont(Font.font("System", 14));
        userMessageLabel.setTextFill(Color.WHITE);
        userMessageLabel.setLineSpacing(3);
        userMessageLabel.setMaxWidth(550);
        userMessageLabel.setPrefWidth(550);
        userMessageLabel.setMaxHeight(Double.MAX_VALUE);

        LocalTime time = LocalTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a");
        Label timestamp = new Label(time.format(formatter));
        timestamp.setFont(Font.font("System", 11));
        timestamp.setTextFill(Color.web("#E8E8E8"));

        messageBubble.getChildren().addAll(userMessageLabel, timestamp);
        messageBubbleContainer.getChildren().add(messageBubble);

        // Add click event to expand message (useful for long user messages)
        messageBubble.setOnMouseClicked(event -> {
            // Simple expansion animation
            Timeline expandTimeline = new Timeline();
            KeyValue scaleValue = new KeyValue(messageBubble.scaleYProperty(), 1.05, Interpolator.EASE_OUT);
            expandTimeline.getKeyFrames().add(new KeyFrame(Duration.millis(150), scaleValue));
            expandTimeline.setOnFinished(e -> {
                Timeline resetTimeline = new Timeline();
                KeyValue resetValue = new KeyValue(messageBubble.scaleYProperty(), 1.0, Interpolator.EASE_OUT);
                resetTimeline.getKeyFrames().add(new KeyFrame(Duration.millis(100), resetValue));
                resetTimeline.play();
            });
            expandTimeline.play();
        });

        // Add hover effects for better UX
        messageBubble.setOnMouseEntered(e -> {
            messageBubble.setStyle(
                "-fx-background-color: " + GRADIENT_BLUE_PURPLE_HOVER + "; " +
                "-fx-background-radius: 16; -fx-padding: 16; -fx-cursor: hand;"
            );
        });
        
        messageBubble.setOnMouseExited(e -> {
            messageBubble.setStyle(
                "-fx-background-color: " + GRADIENT_BLUE_PURPLE + "; " +
                "-fx-background-radius: 16; -fx-padding: 16; -fx-cursor: hand;"
            );
        });

        // Return message container without animation
        VBox messageContainer = new VBox(messageBubbleContainer);
        
        return messageContainer;
    }
    
    private VBox createAIMessageWithFullText(String displayText, String fullText) {
        HBox messageBubbleContainer = new HBox();
        messageBubbleContainer.setAlignment(Pos.CENTER_LEFT);
        messageBubbleContainer.setPadding(new Insets(5, 0, 5, 0));

        VBox messageBubble = new VBox();
        messageBubble.setStyle("-fx-background-color: #F5F7FA; -fx-background-radius: 16; -fx-padding: 16; -fx-cursor: hand;");
        messageBubble.setSpacing(8);
        messageBubble.setMaxWidth(650);
        messageBubble.setPrefWidth(650);

        Label aiMessageLabel = new Label(displayText);
        aiMessageLabel.setWrapText(true);
        aiMessageLabel.setFont(Font.font("System", 14));
        aiMessageLabel.setTextFill(Color.web("#2C3E50"));
        aiMessageLabel.setLineSpacing(3);
        aiMessageLabel.setMaxWidth(620);
        aiMessageLabel.setPrefWidth(620);
        // Important: Allow unlimited height for proper text wrapping and expansion
        aiMessageLabel.setMaxHeight(Double.MAX_VALUE);
        aiMessageLabel.setPrefHeight(Region.USE_COMPUTED_SIZE);
        aiMessageLabel.setMinHeight(Region.USE_PREF_SIZE);

        LocalTime time = LocalTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a");
        Label timestamp = new Label(time.format(formatter));
        timestamp.setFont(Font.font("System", 11));
        timestamp.setTextFill(Color.web("#7F8C8D"));

        // Track expansion state
        final boolean[] isExpanded = {false};
        
        // Add click-to-expand functionality only if text was truncated
        if (!displayText.equals(fullText)) {
            messageBubble.getChildren().addAll(aiMessageLabel, timestamp);
            
            // Add click event to expand/collapse message
            messageBubble.setOnMouseClicked(event -> {
                if (!isExpanded[0]) {
                    // Expand the message - show full text
                    aiMessageLabel.setText(fullText);
                    isExpanded[0] = true;
                    
                    // Animate expansion
                    Timeline expandTimeline = new Timeline();
                    KeyValue scaleValue = new KeyValue(messageBubble.scaleYProperty(), 1.05, Interpolator.EASE_OUT);
                    expandTimeline.getKeyFrames().add(new KeyFrame(Duration.millis(200), scaleValue));
                    expandTimeline.setOnFinished(e -> {
                        Timeline resetTimeline = new Timeline();
                        KeyValue resetValue = new KeyValue(messageBubble.scaleYProperty(), 1.0, Interpolator.EASE_OUT);
                        resetTimeline.getKeyFrames().add(new KeyFrame(Duration.millis(100), resetValue));
                        resetTimeline.play();
                    });
                    expandTimeline.play();
                } else {
                    // Collapse the message - show truncated text
                    aiMessageLabel.setText(displayText);
                    isExpanded[0] = false;
                    
                    // Animate collapse
                    Timeline collapseTimeline = new Timeline();
                    KeyValue scaleValue = new KeyValue(messageBubble.scaleYProperty(), 0.95, Interpolator.EASE_OUT);
                    collapseTimeline.getKeyFrames().add(new KeyFrame(Duration.millis(200), scaleValue));
                    collapseTimeline.setOnFinished(e -> {
                        Timeline resetTimeline = new Timeline();
                        KeyValue resetValue = new KeyValue(messageBubble.scaleYProperty(), 1.0, Interpolator.EASE_OUT);
                        resetTimeline.getKeyFrames().add(new KeyFrame(Duration.millis(100), resetValue));
                        resetTimeline.play();
                    });
                    collapseTimeline.play();
                }
                // Auto scroll to keep the message visible
                Platform.runLater(() -> scrollToBottom(chatScrollPane));
            });
        } else {
            messageBubble.getChildren().addAll(aiMessageLabel, timestamp);
        }
        
        messageBubbleContainer.getChildren().add(messageBubble);

        // Add hover effects for better UX
        messageBubble.setOnMouseEntered(e -> {
            messageBubble.setStyle("-fx-background-color: #E8F4FD; -fx-background-radius: 16; -fx-padding: 16; -fx-cursor: hand;");
        });
        
        messageBubble.setOnMouseExited(e -> {
            messageBubble.setStyle("-fx-background-color: #F5F7FA; -fx-background-radius: 16; -fx-padding: 16; -fx-cursor: hand;");
        });

        // Return message container without animation
        VBox messageContainer = new VBox(messageBubbleContainer);
        
        return messageContainer;
    }

    public static VBox createChatBotDashboard(Runnable back, String HeaderText) {
        VBox mainContainer = new VBox();
        HBox navBar = new HBox();
        navBar.setAlignment(Pos.CENTER_LEFT);
        navBar.setSpacing(320);
        navBar.setPrefHeight(60);

        navBar.setStyle("-fx-background-color: linear-gradient(to right, #4169E1, #8A2BE2);");

        Button backCartButton = HomePage.createNavButton(4, "⟵", "Back to Dashboard");
        backCartButton.setOnAction(event -> back.run());
        
        Region spacer1Region = new Region();
        HBox.setHgrow(spacer1Region, Priority.ALWAYS);
        
        Label headLabel = new Label(HeaderText);
        headLabel.setAlignment(Pos.CENTER);
        headLabel.setFont(Font.font("System", FontWeight.BOLD, 28));
        headLabel.setTextFill(Color.WHITE);
        headLabel.setAlignment(Pos.CENTER);
        
        navBar.setPadding(new Insets(0, 20, 0, 20));
        navBar.getChildren().addAll(backCartButton, headLabel, spacer1Region);

        mainContainer.getChildren().add(navBar);
        return mainContainer;
    }

    // Additional utility methods for better maintainability
    
    /**
     * Clears the current chat session and resets to initial state
     */
    public void clearChat() {
        if (contentArea != null) {
            contentArea.getChildren().clear();
            contentArea.getChildren().add(createInitialAIMessage());
        }
        if (textInput != null) {
            textInput.clear();
            textInput.setDisable(false);
        }
        // Hide summary card when clearing chat
        if (summaryCard != null) {
            summaryCard.setVisible(false);
            summaryCard.setManaged(false);
        }
        isWaitingForResponse = false;
        if (chatScrollPane != null) {
            chatScrollPane.setVvalue(0.0);
        }
    }
    
    /**
     * Sets focus to the text input area
     */
    public void focusInput() {
        if (textInput != null) {
            Platform.runLater(() -> textInput.requestFocus());
        }
    }
    
    /**
     * Gets the current message count in the chat
     */
    public int getMessageCount() {
        return contentArea != null ? contentArea.getChildren().size() : 0;
    }
    
    /**
     * Checks if the chat is currently waiting for an AI response
     */
    public boolean isWaitingForResponse() {
        return isWaitingForResponse;
    }
}