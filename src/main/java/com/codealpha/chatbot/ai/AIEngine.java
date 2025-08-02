package com.codealpha.chatbot.ai;

import com.codealpha.chatbot.nlp.NLPProcessor;
import com.codealpha.chatbot.nlp.NLPResult;
import com.codealpha.chatbot.nlp.Intent;
import com.codealpha.chatbot.ml.MachineLearningEngine;
import com.codealpha.chatbot.knowledge.KnowledgeBase;
import com.codealpha.chatbot.knowledge.KnowledgeResponse;
import com.codealpha.chatbot.response.ResponseGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.CompletableFuture;

/**
 * Core AI Engine that orchestrates NLP, ML, and response generation
 * Provides intelligent conversation capabilities
 */
public class AIEngine {
    private static final Logger logger = LoggerFactory.getLogger(AIEngine.class);
    
    private final NLPProcessor nlpProcessor;
    private final MachineLearningEngine mlEngine;
    private final KnowledgeBase knowledgeBase;
    private final ResponseGenerator responseGenerator;
    
    public AIEngine() {
        this.nlpProcessor = new NLPProcessor();
        this.mlEngine = new MachineLearningEngine();
        this.knowledgeBase = new KnowledgeBase();
        this.responseGenerator = new ResponseGenerator();
        
        // Initialize components
        initializeComponents();
    }
    
    private void initializeComponents() {
        try {
            nlpProcessor.initialize();
            mlEngine.initialize();
            knowledgeBase.loadKnowledge();
            logger.info("AI Engine initialized successfully");
        } catch (Exception e) {
            logger.error("Failed to initialize AI Engine components", e);
        }
    }
    
    /**
     * Process user input and generate intelligent response
     * @param userInput The user's message
     * @return AI response asynchronously
     */
    public CompletableFuture<String> processInput(String userInput) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                logger.info("Processing user input: {}", userInput);
                
                // Step 1: NLP Processing
                NLPResult nlpResult = nlpProcessor.process(userInput);
                logger.debug("NLP Result: {}", nlpResult);
                
                // Step 2: Intent Classification
                Intent intent = mlEngine.classifyIntent(nlpResult);
                logger.debug("Classified Intent: {}", intent);
                
                // Step 3: Knowledge Retrieval
                KnowledgeResponse knowledge = knowledgeBase.getResponse(intent, nlpResult);
                
                // Step 4: Response Generation
                String response = responseGenerator.generateResponse(intent, knowledge, nlpResult);
                
                logger.info("Generated response: {}", response);
                return response;
                
            } catch (Exception e) {
                logger.error("Error processing user input", e);
                return "I apologize, but I encountered an error processing your request. Please try again.";
            }
        });
    }
    
    /**
     * Train the AI with new knowledge
     * @param question The question/input
     * @param answer The expected answer
     */
    public void train(String question, String answer) {
        CompletableFuture.runAsync(() -> {
            try {
                NLPResult nlpResult = nlpProcessor.process(question);
                knowledgeBase.addKnowledge(question, answer, nlpResult);
                mlEngine.train(question, answer);
                logger.info("Trained with new knowledge: Q={}, A={}", question, answer);
            } catch (Exception e) {
                logger.error("Error training AI", e);
            }
        });
    }
    
    /**
     * Get AI engine statistics
     * @return Engine statistics
     */
    public EngineStats getStats() {
        return new EngineStats(
            knowledgeBase.getKnowledgeCount(),
            mlEngine.getTrainingDataCount(),
            nlpProcessor.getProcessedCount()
        );
    }
    
    /**
     * Shutdown the AI engine
     */
    public void shutdown() {
        try {
            nlpProcessor.shutdown();
            mlEngine.shutdown();
            knowledgeBase.saveKnowledge();
            logger.info("AI Engine shutdown successfully");
        } catch (Exception e) {
            logger.error("Error during AI Engine shutdown", e);
        }
    }
    
    /**
     * Statistics for the AI Engine
     */
    public static class EngineStats {
        private final int knowledgeCount;
        private final int trainingDataCount;
        private final int processedCount;
        
        public EngineStats(int knowledgeCount, int trainingDataCount, int processedCount) {
            this.knowledgeCount = knowledgeCount;
            this.trainingDataCount = trainingDataCount;
            this.processedCount = processedCount;
        }
        
        public int getKnowledgeCount() { return knowledgeCount; }
        public int getTrainingDataCount() { return trainingDataCount; }
        public int getProcessedCount() { return processedCount; }
    }
} 