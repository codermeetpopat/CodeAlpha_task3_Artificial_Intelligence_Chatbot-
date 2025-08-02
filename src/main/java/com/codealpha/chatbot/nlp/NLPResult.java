package com.codealpha.chatbot.nlp;

import java.util.List;

/**
 * Result of NLP processing containing extracted features
 */
public class NLPResult {
    private final String originalText;
    private final List<String> tokens;
    private final List<String> posTags;
    private final List<String> entities;
    private final String sentiment;
    private final double sentimentScore;
    private final Intent intent;
    
    public NLPResult(String originalText, List<String> tokens, List<String> posTags, 
                    List<String> entities, String sentiment, double sentimentScore, Intent intent) {
        this.originalText = originalText;
        this.tokens = tokens;
        this.posTags = posTags;
        this.entities = entities;
        this.sentiment = sentiment;
        this.sentimentScore = sentimentScore;
        this.intent = intent;
    }
    
    // Getters
    public String getOriginalText() { return originalText; }
    public List<String> getTokens() { return tokens; }
    public List<String> getPosTags() { return posTags; }
    public List<String> getEntities() { return entities; }
    public String getSentiment() { return sentiment; }
    public double getSentimentScore() { return sentimentScore; }
    public Intent getIntent() { return intent; }
    
    @Override
    public String toString() {
        return String.format("NLPResult{text='%s', tokens=%s, sentiment='%s', intent=%s}", 
                           originalText, tokens, sentiment, intent);
    }
} 