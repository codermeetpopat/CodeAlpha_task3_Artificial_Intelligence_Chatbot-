package com.codealpha.chatbot;

import com.codealpha.chatbot.ai.AIEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Basic tests for the AI Engine
 */
@DisplayName("AI Engine Tests")
public class AIEngineTest {
    
    private AIEngine aiEngine;
    
    @BeforeEach
    void setUp() {
        aiEngine = new AIEngine();
    }
    
    @Test
    @DisplayName("Should process greeting message")
    void testGreetingMessage() throws Exception {
        String input = "Hello";
        CompletableFuture<String> future = aiEngine.processInput(input);
        String response = future.get(5, TimeUnit.SECONDS);
        
        assertNotNull(response);
        assertFalse(response.isEmpty());
        assertTrue(response.toLowerCase().contains("hello") || 
                  response.toLowerCase().contains("hi") ||
                  response.toLowerCase().contains("greeting"));
    }
    
    @Test
    @DisplayName("Should handle empty input")
    void testEmptyInput() throws Exception {
        String input = "";
        CompletableFuture<String> future = aiEngine.processInput(input);
        String response = future.get(5, TimeUnit.SECONDS);
        
        assertNotNull(response);
        assertFalse(response.isEmpty());
    }
    
    @Test
    @DisplayName("Should handle null input")
    void testNullInput() throws Exception {
        CompletableFuture<String> future = aiEngine.processInput(null);
        String response = future.get(5, TimeUnit.SECONDS);
        
        assertNotNull(response);
        assertFalse(response.isEmpty());
    }
    
    @Test
    @DisplayName("Should train AI with new knowledge")
    void testTraining() {
        String question = "What is the weather like?";
        String answer = "I don't have access to real-time weather data, but I can help you find weather information online.";
        
        // This should not throw an exception
        assertDoesNotThrow(() -> {
            aiEngine.train(question, answer);
        });
    }
    
    @Test
    @DisplayName("Should return valid statistics")
    void testStatistics() {
        AIEngine.EngineStats stats = aiEngine.getStats();
        
        assertNotNull(stats);
        assertTrue(stats.getKnowledgeCount() >= 0);
        assertTrue(stats.getTrainingDataCount() >= 0);
        assertTrue(stats.getProcessedCount() >= 0);
    }
    
    @Test
    @DisplayName("Should handle question intent")
    void testQuestionIntent() throws Exception {
        String input = "What can you do?";
        CompletableFuture<String> future = aiEngine.processInput(input);
        String response = future.get(5, TimeUnit.SECONDS);
        
        assertNotNull(response);
        assertFalse(response.isEmpty());
        // Should contain helpful information about capabilities
        assertTrue(response.toLowerCase().contains("help") || 
                  response.toLowerCase().contains("assist") ||
                  response.toLowerCase().contains("answer"));
    }
} 