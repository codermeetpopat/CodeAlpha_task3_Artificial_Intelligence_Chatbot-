package com.codealpha.chatbot.knowledge;

import com.codealpha.chatbot.nlp.NLPResult;
import com.codealpha.chatbot.nlp.Intent;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Knowledge Base for storing and retrieving FAQ responses
 * Manages training data and provides intelligent response matching
 */
public class KnowledgeBase {
    private static final Logger logger = LoggerFactory.getLogger(KnowledgeBase.class);
    
    private final Map<String, List<KnowledgeEntry>> knowledgeMap = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String knowledgeFile = "knowledge_base.json";
    
    // Pre-defined knowledge for common scenarios
    private final Map<String, String> defaultKnowledge = new HashMap<>();
    
    public KnowledgeBase() {
        initializeDefaultKnowledge();
    }
    
    private void initializeDefaultKnowledge() {
        // Greetings
        defaultKnowledge.put("hello", "Hello! I'm your AI assistant. How can I help you today?");
        defaultKnowledge.put("hi", "Hi there! I'm here to assist you. What would you like to know?");
        defaultKnowledge.put("hey", "Hey! Great to see you. How can I be of service?");
        defaultKnowledge.put("good morning", "Good morning! I hope you're having a great start to your day. How can I assist you?");
        defaultKnowledge.put("good afternoon", "Good afternoon! How can I help you today?");
        defaultKnowledge.put("good evening", "Good evening! What can I help you with?");
        
        // Help
        defaultKnowledge.put("help", "I can help you with various tasks! I can answer questions, provide information, and assist with general queries. Just ask me anything!");
        defaultKnowledge.put("what can you do", "I'm an AI assistant that can help you with questions, provide information, and engage in conversation. I can answer general knowledge questions, help with explanations, and more!");
        
        // Farewells
        defaultKnowledge.put("goodbye", "Goodbye! It was nice chatting with you. Have a great day!");
        defaultKnowledge.put("bye", "Bye! Feel free to come back anytime if you need assistance.");
        defaultKnowledge.put("see you", "See you later! Take care!");
        
        // Thanks
        defaultKnowledge.put("thank you", "You're welcome! I'm happy to help. Is there anything else you'd like to know?");
        defaultKnowledge.put("thanks", "You're welcome! Let me know if you need anything else.");
        
        // General questions
        defaultKnowledge.put("how are you", "I'm doing well, thank you for asking! I'm ready to help you with any questions or tasks you might have.");
        defaultKnowledge.put("what is your name", "I'm an AI assistant created to help you. You can call me your AI assistant!");
        
        // Technical questions - AI/ML
        defaultKnowledge.put("what is ai", "Artificial Intelligence (AI) is a branch of computer science that aims to create intelligent machines that can perform tasks that typically require human intelligence, such as learning, reasoning, perception, and language understanding.");
        defaultKnowledge.put("what is artificial intelligence", "Artificial Intelligence (AI) is a branch of computer science that aims to create intelligent machines that can perform tasks that typically require human intelligence, such as learning, reasoning, perception, and language understanding.");
        defaultKnowledge.put("what is ml", "Machine Learning (ML) is a subset of artificial intelligence that focuses on the development of computer algorithms that improve automatically through experience and by the use of data. It enables computers to learn without being explicitly programmed.");
        defaultKnowledge.put("what is machine learning", "Machine Learning (ML) is a subset of artificial intelligence that focuses on the development of computer algorithms that improve automatically through experience and by the use of data. It enables computers to learn without being explicitly programmed.");
        defaultKnowledge.put("what is deep learning", "Deep Learning is a subset of machine learning that uses artificial neural networks with multiple layers (hence 'deep') to model and understand complex patterns in data. It's particularly effective for tasks like image recognition, natural language processing, and speech recognition.");
        defaultKnowledge.put("what is nlp", "Natural Language Processing (NLP) is a branch of AI that helps computers understand, interpret, and manipulate human language. It combines computational linguistics with statistical, machine learning, and deep learning models.");
        
        // Programming questions
        defaultKnowledge.put("what is java", "Java is a high-level, class-based, object-oriented programming language designed to have as few implementation dependencies as possible. It's widely used for building enterprise applications, mobile apps, and web applications.");
        defaultKnowledge.put("what is python", "Python is a high-level, interpreted programming language known for its simple syntax and readability. It's widely used in web development, data science, artificial intelligence, automation, and scientific computing.");
        defaultKnowledge.put("what is javascript", "JavaScript is a high-level, interpreted programming language that's primarily used for web development. It enables interactive web pages and is an essential part of web applications alongside HTML and CSS.");
        
        // Computer Science basics
        defaultKnowledge.put("what is programming", "Programming is the process of creating a set of instructions that tell a computer how to perform a task. It involves writing code in various programming languages to solve problems and automate processes.");
        defaultKnowledge.put("what is an algorithm", "An algorithm is a step-by-step procedure or formula for solving a problem. It's a finite sequence of well-defined instructions that can be followed to accomplish a specific task or solve a computational problem.");
        defaultKnowledge.put("what is data structure", "A data structure is a way of organizing and storing data in a computer so that it can be accessed and modified efficiently. Common examples include arrays, linked lists, stacks, queues, trees, and graphs.");
        
        // Science questions
        defaultKnowledge.put("what is physics", "Physics is the natural science that studies matter, its motion and behavior through space and time, and the related entities of energy and force.");
        defaultKnowledge.put("what is chemistry", "Chemistry is the scientific study of the properties and behavior of matter. It deals with atoms, molecules, and the chemical bonds formed between them.");
        defaultKnowledge.put("what is biology", "Biology is the natural science that studies life and living organisms, including their physical structure, chemical processes, molecular interactions, physiological mechanisms, development, and evolution.");
        
        // General knowledge
        defaultKnowledge.put("what is the capital of india", "The capital of India is New Delhi.");
        defaultKnowledge.put("what is the capital of usa", "The capital of the United States is Washington, D.C.");
        defaultKnowledge.put("what is the capital of uk", "The capital of the United Kingdom is London.");
        
        // How questions
        defaultKnowledge.put("how do you work", "I work using natural language processing and machine learning techniques. I analyze your input, understand your intent, and generate appropriate responses based on my knowledge base.");
        defaultKnowledge.put("how does ai work", "AI works by using algorithms and computational models to simulate human intelligence. It processes data, recognizes patterns, makes decisions, and learns from experience to perform tasks that typically require human intelligence.");
        
        // About the assistant
        defaultKnowledge.put("are you intelligent", "I'm designed to process information and provide helpful responses, but I'm an AI assistant focused on being useful rather than claiming human-like intelligence.");
        defaultKnowledge.put("who created you", "I'm an AI assistant created to help users with questions and tasks. I was built using Java and various AI technologies.");
        defaultKnowledge.put("what is your purpose", "My purpose is to assist users by answering questions, providing information, and helping with various tasks through natural conversation.");
    }
    
    public void loadKnowledge() {
        try {
            File file = new File(knowledgeFile);
            if (file.exists()) {
                Map<String, List<KnowledgeEntry>> loaded = objectMapper.readValue(
                    file, new TypeReference<Map<String, List<KnowledgeEntry>>>() {}
                );
                knowledgeMap.putAll(loaded);
                logger.info("Loaded {} knowledge categories", loaded.size());
            } else {
                logger.info("No existing knowledge file found, starting with default knowledge");
            }
        } catch (IOException e) {
            logger.error("Error loading knowledge base", e);
        }
    }
    
    public void saveKnowledge() {
        try {
            objectMapper.writeValue(new File(knowledgeFile), knowledgeMap);
            logger.info("Knowledge base saved successfully");
        } catch (IOException e) {
            logger.error("Error saving knowledge base", e);
        }
    }
    
    /**
     * Get response based on intent and NLP result
     * @param intent The detected intent
     * @param nlpResult The NLP processing result
     * @return Knowledge response
     */
    public KnowledgeResponse getResponse(Intent intent, NLPResult nlpResult) {
        String query = nlpResult.getOriginalText().toLowerCase();
        
        // First check default knowledge
        String defaultResponse = getDefaultResponse(query);
        if (defaultResponse != null) {
            return new KnowledgeResponse(defaultResponse, 1.0, "default");
        }
        
        // Check intent-based knowledge
        String intentKey = intent.getValue();
        List<KnowledgeEntry> entries = knowledgeMap.get(intentKey);
        
        if (entries != null && !entries.isEmpty()) {
            KnowledgeEntry bestMatch = findBestMatch(query, entries);
            if (bestMatch != null) {
                return new KnowledgeResponse(bestMatch.getAnswer(), bestMatch.getConfidence(), intentKey);
            }
        }
        
        // Fallback response
        return getFallbackResponse(intent);
    }
    
    private String getDefaultResponse(String query) {
        // Direct match first
        for (Map.Entry<String, String> entry : defaultKnowledge.entrySet()) {
            if (query.contains(entry.getKey())) {
                return entry.getValue();
            }
        }
        
        // Fuzzy matching for better results
        double bestScore = 0.0;
        String bestResponse = null;
        
        for (Map.Entry<String, String> entry : defaultKnowledge.entrySet()) {
            double score = calculateSimilarity(query, entry.getKey());
            if (score > bestScore && score > 0.4) {
                bestScore = score;
                bestResponse = entry.getValue();
            }
        }
        
        return bestResponse;
    }
    
    private KnowledgeEntry findBestMatch(String query, List<KnowledgeEntry> entries) {
        KnowledgeEntry bestMatch = null;
        double bestScore = 0.0;
        
        for (KnowledgeEntry entry : entries) {
            double score = calculateSimilarity(query, entry.getQuestion());
            if (score > bestScore && score > 0.3) {
                bestScore = score;
                bestMatch = entry;
            }
        }
        
        return bestMatch;
    }
    
    private double calculateSimilarity(String query1, String query2) {
        Set<String> words1 = new HashSet<>(Arrays.asList(query1.toLowerCase().split("\\s+")));
        Set<String> words2 = new HashSet<>(Arrays.asList(query2.toLowerCase().split("\\s+")));
        
        Set<String> intersection = new HashSet<>(words1);
        intersection.retainAll(words2);
        
        Set<String> union = new HashSet<>(words1);
        union.addAll(words2);
        
        return union.isEmpty() ? 0.0 : (double) intersection.size() / union.size();
    }
    
    private KnowledgeResponse getFallbackResponse(Intent intent) {
        switch (intent) {
            case GREETING:
                return new KnowledgeResponse("Hello! How can I assist you today?", 0.5, "fallback");
            case FAREWELL:
                return new KnowledgeResponse("Goodbye! Have a great day!", 0.5, "fallback");
            case HELP:
                return new KnowledgeResponse("I'm here to help! You can ask me questions, request information, or just chat with me.", 0.5, "fallback");
            case THANKS:
                return new KnowledgeResponse("You're welcome! Is there anything else I can help you with?", 0.5, "fallback");
            case QUESTION:
                return new KnowledgeResponse("That's an interesting question! I'm still learning, but I'll do my best to help you. Could you rephrase or ask something else?", 0.3, "fallback");
            default:
                return new KnowledgeResponse("I understand what you're saying. How can I help you further?", 0.3, "fallback");
        }
    }
    
    /**
     * Add new knowledge to the knowledge base
     * @param question The question
     * @param answer The answer
     * @param nlpResult The NLP result for context
     */
    public void addKnowledge(String question, String answer, NLPResult nlpResult) {
        Intent intent = nlpResult.getIntent();
        String intentKey = intent.getValue();
        
        KnowledgeEntry entry = new KnowledgeEntry(question, answer, 1.0);
        knowledgeMap.computeIfAbsent(intentKey, k -> new ArrayList<>()).add(entry);
        
        logger.info("Added knowledge: Intent={}, Q='{}', A='{}'", intent, question, answer);
    }
    
    public int getKnowledgeCount() {
        return knowledgeMap.values().stream().mapToInt(List::size).sum();
    }
} 