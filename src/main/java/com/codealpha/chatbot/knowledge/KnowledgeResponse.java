package com.codealpha.chatbot.knowledge;

/**
 * Represents a response from the knowledge base
 */
public class KnowledgeResponse {
    private final String response;
    private final double confidence;
    private final String source;
    
    public KnowledgeResponse(String response, double confidence, String source) {
        this.response = response;
        this.confidence = confidence;
        this.source = source;
    }
    
    public String getResponse() { return response; }
    public double getConfidence() { return confidence; }
    public String getSource() { return source; }
    
    @Override
    public String toString() {
        return String.format("KnowledgeResponse{response='%s', confidence=%.2f, source='%s'}", 
                           response, confidence, source);
    }
} 