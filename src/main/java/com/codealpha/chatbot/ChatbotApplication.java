package com.codealpha.chatbot;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;

/**
 * Main application class for the AI Chatbot
 * Launches the JavaFX GUI with a professional design
 */
public class ChatbotApplication extends Application {

    private double xOffset = 0;
    private double yOffset = 0;

    @Override
    public void start(Stage primaryStage) throws IOException {
        // Load the FXML file
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/ChatbotGUI.fxml"));
        Parent root = loader.load();
        
        // Get the controller
        ChatbotController controller = loader.getController();
        controller.setStage(primaryStage);
        
        // Create scene with custom styling
        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("/css/styles.css").toExternalForm());
        
        // Configure the stage
        primaryStage.setTitle("AI Chatbot - Professional Assistant");
        primaryStage.setScene(scene);
        primaryStage.initStyle(StageStyle.UNDECORATED); // Custom window decoration
        primaryStage.setResizable(false);
        
        // Make window draggable
        root.setOnMousePressed(event -> {
            xOffset = event.getSceneX();
            yOffset = event.getSceneY();
        });
        
        root.setOnMouseDragged(event -> {
            primaryStage.setX(event.getScreenX() - xOffset);
            primaryStage.setY(event.getScreenY() - yOffset);
        });
        
        // Show the stage
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
} 