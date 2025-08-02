package com.codealpha.chatbot.knowledge;

/**
 * Represents a single knowledge entry in the knowledge base
 */
public class KnowledgeEntry {
    private String question;
    private String answer;
    private double confidence;
    
    public KnowledgeEntry() {
        // Default constructor for JSON deserialization
    }
    
    public KnowledgeEntry(String question, String answer, double confidence) {
        this.question = question;
        this.answer = answer;
        this.confidence = confidence;
    }
    
    // Getters and setters
    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }
    
    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }
    
    public double getConfidence() { return confidence; }
    public void setConfidence(double confidence) { this.confidence = confidence; }
    
    @Override
    public String toString() {
        return String.format("KnowledgeEntry{q='%s', a='%s', conf=%.2f}", 
                           question, answer, confidence);
    }
} 