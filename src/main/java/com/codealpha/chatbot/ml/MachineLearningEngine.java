package com.codealpha.chatbot.ml;

import com.codealpha.chatbot.nlp.NLPResult;
import com.codealpha.chatbot.nlp.Intent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Machine Learning Engine for intent classification and pattern matching
 * Uses simple but effective ML techniques for chatbot responses
 */
public class MachineLearningEngine {
    private static final Logger logger = LoggerFactory.getLogger(MachineLearningEngine.class);
    
    private final Map<String, List<String>> trainingData = new ConcurrentHashMap<>();
    private final Map<String, Double> intentConfidence = new ConcurrentHashMap<>();
    private final AtomicInteger trainingDataCount = new AtomicInteger(0);
    
    // Pattern matching for common intents
    private final Map<Intent, List<String>> intentPatterns = new HashMap<>();
    
    public MachineLearningEngine() {
        initializePatterns();
    }
    
    private void initializePatterns() {
        // Greeting patterns
        intentPatterns.put(Intent.GREETING, Arrays.asList(
            "hello", "hi", "hey", "good morning", "good afternoon", "good evening",
            "greetings", "salutations", "howdy", "sup", "what's up"
        ));
        
        // Farewell patterns
        intentPatterns.put(Intent.FAREWELL, Arrays.asList(
            "goodbye", "bye", "see you", "farewell", "take care", "until next time",
            "see ya", "later", "good night", "have a good day"
        ));
        
        // Help patterns
        intentPatterns.put(Intent.HELP, Arrays.asList(
            "help", "assist", "support", "what can you do", "how do you work",
            "guide me", "show me", "explain", "tell me more"
        ));
        
        // Thanks patterns
        intentPatterns.put(Intent.THANKS, Arrays.asList(
            "thank you", "thanks", "appreciate", "grateful", "thankful",
            "thanks a lot", "thank you so much"
        ));
        
        // Question patterns
        intentPatterns.put(Intent.QUESTION, Arrays.asList(
            "what", "when", "where", "who", "why", "how", "which", "whose", "whom",
            "can you", "could you", "would you", "do you know"
        ));
    }
    
    public void initialize() {
        logger.info("Machine Learning Engine initialized");
    }
    
    /**
     * Classify intent based on NLP result
     * @param nlpResult The NLP processing result
     * @return Classified intent
     */
    public Intent classifyIntent(NLPResult nlpResult) {
        if (nlpResult == null) {
            return Intent.UNKNOWN;
        }
        
        String text = nlpResult.getOriginalText().toLowerCase();
        List<String> tokens = nlpResult.getTokens();
        
        // Use pattern matching first
        Intent patternIntent = classifyByPatterns(text, tokens);
        if (patternIntent != Intent.UNKNOWN) {
            return patternIntent;
        }
        
        // Use trained data if available
        Intent trainedIntent = classifyByTrainingData(text);
        if (trainedIntent != Intent.UNKNOWN) {
            return trainedIntent;
        }
        
        // Fallback to NLP detected intent
        return nlpResult.getIntent();
    }
    
    private Intent classifyByPatterns(String text, List<String> tokens) {
        double bestScore = 0.0;
        Intent bestIntent = Intent.UNKNOWN;
        
        for (Map.Entry<Intent, List<String>> entry : intentPatterns.entrySet()) {
            Intent intent = entry.getKey();
            List<String> patterns = entry.getValue();
            
            double score = calculatePatternScore(text, tokens, patterns);
            if (score > bestScore) {
                bestScore = score;
                bestIntent = intent;
            }
        }
        
        return bestScore > 0.3 ? bestIntent : Intent.UNKNOWN;
    }
    
    private double calculatePatternScore(String text, List<String> tokens, List<String> patterns) {
        double score = 0.0;
        
        for (String pattern : patterns) {
            if (text.contains(pattern)) {
                score += 0.5;
            }
            
            for (String token : tokens) {
                if (pattern.contains(token) || token.contains(pattern)) {
                    score += 0.3;
                }
            }
        }
        
        return Math.min(score, 1.0);
    }
    
    private Intent classifyByTrainingData(String text) {
        double bestScore = 0.0;
        Intent bestIntent = Intent.UNKNOWN;
        
        for (Map.Entry<String, List<String>> entry : trainingData.entrySet()) {
            String intentStr = entry.getKey();
            List<String> examples = entry.getValue();
            
            double score = calculateSimilarity(text, examples);
            if (score > bestScore) {
                bestScore = score;
                bestIntent = Intent.valueOf(intentStr.toUpperCase());
            }
        }
        
        return bestScore > 0.6 ? bestIntent : Intent.UNKNOWN;
    }
    
    private double calculateSimilarity(String text, List<String> examples) {
        double maxSimilarity = 0.0;
        
        for (String example : examples) {
            double similarity = calculateJaccardSimilarity(text, example);
            maxSimilarity = Math.max(maxSimilarity, similarity);
        }
        
        return maxSimilarity;
    }
    
    private double calculateJaccardSimilarity(String text1, String text2) {
        Set<String> set1 = new HashSet<>(Arrays.asList(text1.toLowerCase().split("\\s+")));
        Set<String> set2 = new HashSet<>(Arrays.asList(text2.toLowerCase().split("\\s+")));
        
        Set<String> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);
        
        Set<String> union = new HashSet<>(set1);
        union.addAll(set2);
        
        return union.isEmpty() ? 0.0 : (double) intersection.size() / union.size();
    }
    
    /**
     * Train the ML engine with new data
     * @param question The input question
     * @param answer The expected answer
     */
    public void train(String question, String answer) {
        // Extract intent from the question/answer pair
        Intent intent = extractIntentFromTraining(question, answer);
        
        String intentKey = intent.getValue();
        trainingData.computeIfAbsent(intentKey, k -> new ArrayList<>()).add(question);
        
        trainingDataCount.incrementAndGet();
        logger.debug("Trained with: Q='{}', A='{}', Intent={}", question, answer, intent);
    }
    
    private Intent extractIntentFromTraining(String question, String answer) {
        String lowerQuestion = question.toLowerCase();
        String lowerAnswer = answer.toLowerCase();
        
        // Simple rule-based intent extraction
        if (lowerAnswer.contains("hello") || lowerAnswer.contains("hi")) {
            return Intent.GREETING;
        }
        
        if (lowerAnswer.contains("goodbye") || lowerAnswer.contains("bye")) {
            return Intent.FAREWELL;
        }
        
        if (lowerAnswer.contains("help") || lowerAnswer.contains("assist")) {
            return Intent.HELP;
        }
        
        if (lowerAnswer.contains("thank") || lowerAnswer.contains("welcome")) {
            return Intent.THANKS;
        }
        
        if (lowerQuestion.contains("?") || lowerQuestion.contains("what") || 
            lowerQuestion.contains("how") || lowerQuestion.contains("why")) {
            return Intent.QUESTION;
        }
        
        return Intent.STATEMENT;
    }
    
    public int getTrainingDataCount() {
        return trainingDataCount.get();
    }
    
    public void shutdown() {
        logger.info("Machine Learning Engine shutdown");
    }
} 