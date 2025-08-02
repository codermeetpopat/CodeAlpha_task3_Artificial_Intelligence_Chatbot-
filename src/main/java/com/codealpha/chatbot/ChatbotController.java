package com.codealpha.chatbot;

import com.codealpha.chatbot.ai.AIEngine;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.util.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.CompletableFuture;

/**
 * Controller for the Chatbot GUI
 * Handles all user interactions and AI communication
 */
public class ChatbotController {
    private static final Logger logger = LoggerFactory.getLogger(ChatbotController.class);
    
    @FXML private VBox chatContainer;
    @FXML private TextField messageInput;
    @FXML private Button sendBtn;
    @FXML private ScrollPane chatScrollPane;
    @FXML private VBox trainingPanel;
    @FXML private TextField questionInput;
    @FXML private TextField answerInput;
    @FXML private Button trainBtn;
    @FXML private Button trainingToggleBtn;
    @FXML private Button statsBtn;
    @FXML private Label statusLabel;
    @FXML private Button minimizeBtn;
    @FXML private Button closeBtn;
    
    private Stage stage;
    private AIEngine aiEngine;
    private boolean isTrainingMode = false;
    private Timeline typingAnimation;
    
    @FXML
    public void initialize() {
        // Initialize AI Engine
        aiEngine = new AIEngine();
        
        // Set up message input handling
        messageInput.setOnAction(e -> sendMessage());
        
        // Set up send button
        sendBtn.setOnAction(e -> sendMessage());
        
        // Set up training toggle
        trainingToggleBtn.setOnAction(e -> toggleTraining());
        
        // Set up stats button
        statsBtn.setOnAction(e -> showStats());
        
        // Set up window controls
        minimizeBtn.setOnAction(e -> minimizeWindow());
        closeBtn.setOnAction(e -> closeWindow());
        
        // Add welcome message
        addBotMessage("Hello! I'm your AI assistant. How can I help you today? 🤖");
        
        // Update status
        updateStatus("Ready to chat");
        
        logger.info("Chatbot GUI initialized successfully");
    }
    
    public void setStage(Stage stage) {
        this.stage = stage;
    }
    
    @FXML
    private void sendMessage() {
        String message = messageInput.getText().trim();
        if (message.isEmpty()) {
            return;
        }
        
        // Add user message to chat
        addUserMessage(message);
        messageInput.clear();
        
        // Show typing indicator
        showTypingIndicator();
        
        // Process with AI engine
        CompletableFuture<String> future = aiEngine.processInput(message);
        future.thenAcceptAsync(response -> {
            Platform.runLater(() -> {
                hideTypingIndicator();
                addBotMessage(response);
                updateStatus("Message processed");
            });
        }).exceptionally(throwable -> {
            Platform.runLater(() -> {
                hideTypingIndicator();
                addBotMessage("I apologize, but I encountered an error. Please try again.");
                updateStatus("Error occurred");
                logger.error("Error processing message", throwable);
            });
            return null;
        });
        
        updateStatus("Processing...");
    }
    
    @FXML
    private void trainAI() {
        String question = questionInput.getText().trim();
        String answer = answerInput.getText().trim();
        
        if (question.isEmpty() || answer.isEmpty()) {
            showAlert("Training Error", "Please provide both question and answer.");
            return;
        }
        
        // Train the AI
        aiEngine.train(question, answer);
        
        // Clear inputs
        questionInput.clear();
        answerInput.clear();
        
        // Add confirmation message
        addBotMessage("Thank you! I've learned from your training data. I'll do better next time! 📚");
        
        updateStatus("AI trained successfully");
    }
    
    @FXML
    private void toggleTraining() {
        isTrainingMode = !isTrainingMode;
        trainingPanel.setVisible(isTrainingMode);
        trainingToggleBtn.setText(isTrainingMode ? "Training Mode ✓" : "Training Mode");
        
        if (isTrainingMode) {
            addBotMessage("Training mode activated! You can now teach me new responses. 📖");
            updateStatus("Training mode enabled");
        } else {
            addBotMessage("Training mode deactivated. Back to normal chat mode! 💬");
            updateStatus("Training mode disabled");
        }
    }
    
    @FXML
    private void showStats() {
        AIEngine.EngineStats stats = aiEngine.getStats();
        
        String statsMessage = String.format(
            "📊 AI Statistics:\n" +
            "• Knowledge entries: %d\n" +
            "• Training data: %d\n" +
            "• Messages processed: %d\n" +
            "• System status: Active",
            stats.getKnowledgeCount(),
            stats.getTrainingDataCount(),
            stats.getProcessedCount()
        );
        
        addBotMessage(statsMessage);
        updateStatus("Statistics displayed");
    }
    
    @FXML
    private void minimizeWindow() {
        if (stage != null) {
            stage.setIconified(true);
        }
    }
    
    @FXML
    private void closeWindow() {
        if (aiEngine != null) {
            aiEngine.shutdown();
        }
        Platform.exit();
    }
    
    private void addUserMessage(String message) {
        VBox messageBox = createMessageBox(message, "user-message", true);
        chatContainer.getChildren().add(messageBox);
        scrollToBottom();
        animateMessage(messageBox);
    }
    
    private void addBotMessage(String message) {
        VBox messageBox = createMessageBox(message, "bot-message", false);
        chatContainer.getChildren().add(messageBox);
        scrollToBottom();
        animateMessage(messageBox);
    }
    
    private VBox createMessageBox(String message, String styleClass, boolean isUser) {
        VBox messageBox = new VBox(5);
        messageBox.getStyleClass().addAll("message-bubble", styleClass);
        messageBox.setMaxWidth(400);
        
        Text messageText = new Text(message);
        messageText.getStyleClass().add("message-text");
        messageText.setWrappingWidth(350);
        
        Text timeText = new Text(getCurrentTime());
        timeText.getStyleClass().add("message-time");
        
        messageBox.getChildren().addAll(messageText, timeText);
        
        if (isUser) {
            messageBox.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);
        } else {
            messageBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        }
        
        return messageBox;
    }
    
    private void showTypingIndicator() {
        VBox typingBox = new VBox(5);
        typingBox.getStyleClass().addAll("message-bubble", "bot-message", "typing-indicator");
        typingBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        
        HBox dotsBox = new HBox(5);
        dotsBox.getStyleClass().add("typing-dots");
        
        for (int i = 0; i < 3; i++) {
            javafx.scene.shape.Rectangle dot = new javafx.scene.shape.Rectangle(10, 10);
            dot.getStyleClass().add("typing-dot");
            dotsBox.getChildren().add(dot);
        }
        
        Text typingText = new Text("AI is typing...");
        typingText.getStyleClass().add("message-text");
        
        typingBox.getChildren().addAll(typingText, dotsBox);
        typingBox.setId("typing-indicator");
        
        chatContainer.getChildren().add(typingBox);
        scrollToBottom();
    }
    
    private void hideTypingIndicator() {
        chatContainer.getChildren().removeIf(node -> 
            node.getId() != null && node.getId().equals("typing-indicator")
        );
    }
    
    private void animateMessage(VBox messageBox) {
        Timeline timeline = new Timeline(
            new KeyFrame(Duration.ZERO, 
                new KeyValue(messageBox.opacityProperty(), 0),
                new KeyValue(messageBox.translateYProperty(), 20)
            ),
            new KeyFrame(Duration.millis(300), 
                new KeyValue(messageBox.opacityProperty(), 1),
                new KeyValue(messageBox.translateYProperty(), 0)
            )
        );
        timeline.play();
    }
    
    private void scrollToBottom() {
        Platform.runLater(() -> {
            chatScrollPane.setVvalue(1.0);
        });
    }
    
    private String getCurrentTime() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
    }
    
    private void updateStatus(String status) {
        statusLabel.setText(status);
    }
    
    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
} 