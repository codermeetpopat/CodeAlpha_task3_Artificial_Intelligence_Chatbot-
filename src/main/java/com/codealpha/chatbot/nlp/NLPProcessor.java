package com.codealpha.chatbot.nlp;

import edu.stanford.nlp.pipeline.StanfordCoreNLP;
import edu.stanford.nlp.pipeline.CoreDocument;
import edu.stanford.nlp.pipeline.CoreSentence;
import edu.stanford.nlp.pipeline.CoreEntityMention;
import edu.stanford.nlp.ling.CoreLabel;
import edu.stanford.nlp.ling.CoreAnnotations;
import edu.stanford.nlp.util.CoreMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Natural Language Processing component using Stanford CoreNLP
 * Handles text analysis, tokenization, POS tagging, and sentiment analysis
 */
public class NLPProcessor {
    private static final Logger logger = LoggerFactory.getLogger(NLPProcessor.class);
    
    private StanfordCoreNLP pipeline;
    private final AtomicInteger processedCount = new AtomicInteger(0);
    
    // Common question words for intent detection
    private static final Set<String> QUESTION_WORDS = Set.of(
        "what", "when", "where", "who", "why", "how", "which", "whose", "whom"
    );
    
    // Greeting patterns
    private static final Set<String> GREETINGS = Set.of(
        "hello", "hi", "hey", "good morning", "good afternoon", "good evening",
        "greetings", "salutations", "howdy"
    );
    
    // Farewell patterns
    private static final Set<String> FAREWELLS = Set.of(
        "goodbye", "bye", "see you", "farewell", "take care", "until next time"
    );
    
    public void initialize() {
        Properties props = new Properties();
        props.setProperty("annotators", "tokenize,ssplit,pos,parse,sentiment,ner");
        props.setProperty("corenlp.server", "false");
        
        try {
            pipeline = new StanfordCoreNLP(props);
            logger.info("NLP Pipeline initialized successfully");
        } catch (Exception e) {
            logger.warn("Failed to initialize Stanford CoreNLP pipeline, using fallback mode: {}", e.getMessage());
            pipeline = null; // Will use fallback processing
        }
    }
    
    /**
     * Process input text and extract NLP features
     * @param text The input text to process
     * @return NLP processing result
     */
    public NLPResult process(String text) {
        if (text == null || text.trim().isEmpty()) {
            return new NLPResult(text, Collections.emptyList(), Collections.emptyList(), 
                               Collections.emptyList(), "NEUTRAL", 0.0, Intent.UNKNOWN);
        }
        
        // Use Stanford CoreNLP if available, otherwise use fallback processing
        if (pipeline != null) {
            try {
                return processWithStanfordNLP(text);
            } catch (Exception e) {
                logger.warn("Stanford CoreNLP processing failed, using fallback: {}", e.getMessage());
                return processWithFallback(text);
            }
        } else {
            return processWithFallback(text);
        }
    }
    
    private NLPResult processWithStanfordNLP(String text) {
        CoreDocument document = new CoreDocument(text);
        pipeline.annotate(document);
        
        List<String> tokens = new ArrayList<>();
        List<String> posTags = new ArrayList<>();
        List<String> entities = new ArrayList<>();
        double sentimentScore = 0.0;
        int sentenceCount = 0;
        
        // Process each sentence
        for (CoreSentence sentence : document.sentences()) {
            sentenceCount++;
            
            // Extract tokens and POS tags
            for (CoreLabel token : sentence.tokens()) {
                tokens.add(token.word().toLowerCase());
                posTags.add(token.tag());
            }
            
            // Extract named entities
            for (CoreEntityMention entity : sentence.entityMentions()) {
                entities.add(entity.entityType());
            }
            
            // Aggregate sentiment (simplified approach)
            String sentimentString = sentence.sentiment();
            if (sentimentString != null) {
                switch (sentimentString) {
                    case "Very positive":
                        sentimentScore += 4;
                        break;
                    case "Positive":
                        sentimentScore += 3;
                        break;
                    case "Neutral":
                        sentimentScore += 2;
                        break;
                    case "Negative":
                        sentimentScore += 1;
                        break;
                    case "Very negative":
                        sentimentScore += 0;
                        break;
                    default:
                        sentimentScore += 2; // Default to neutral
                        break;
                }
            } else {
                sentimentScore += 2; // Default to neutral
            }
        }
        
        // Calculate average sentiment
        double avgSentiment = sentenceCount > 0 ? sentimentScore / sentenceCount : 0.0;
        String sentiment = getSentimentLabel(avgSentiment);
        
        // Detect intent
        Intent intent = detectIntent(text.toLowerCase(), tokens);
        
        processedCount.incrementAndGet();
        
        return new NLPResult(text, tokens, posTags, entities, sentiment, avgSentiment, intent);
    }
    
    private NLPResult processWithFallback(String text) {
        // Simple tokenization by splitting on whitespace and punctuation
        List<String> tokens = Arrays.asList(text.toLowerCase()
            .replaceAll("[^a-zA-Z0-9\\s]", " ")
            .split("\\s+"));
        
        // Remove empty tokens
        tokens = tokens.stream().filter(token -> !token.trim().isEmpty()).collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
        
        // Simple POS tagging (just mark everything as unknown)
        List<String> posTags = new ArrayList<>(Collections.nCopies(tokens.size(), "UNKNOWN"));
        
        // No entity extraction in fallback mode
        List<String> entities = new ArrayList<>();
        
        // Simple sentiment analysis based on keywords
        double sentimentScore = calculateSimpleSentiment(text.toLowerCase());
        String sentiment = getSentimentLabel(sentimentScore);
        
        // Detect intent using simple rule-based approach
        Intent intent = detectIntent(text.toLowerCase(), tokens);
        
        processedCount.incrementAndGet();
        
        return new NLPResult(text, tokens, posTags, entities, sentiment, sentimentScore, intent);
    }
    
    private double calculateSimpleSentiment(String text) {
        // Simple keyword-based sentiment analysis
        Set<String> positiveWords = Set.of("good", "great", "excellent", "amazing", "wonderful", 
                                          "fantastic", "awesome", "love", "like", "happy", "pleased");
        Set<String> negativeWords = Set.of("bad", "terrible", "awful", "horrible", "hate", 
                                          "dislike", "sad", "angry", "frustrated", "disappointed");
        
        String[] words = text.split("\\s+");
        int positiveCount = 0;
        int negativeCount = 0;
        
        for (String word : words) {
            if (positiveWords.contains(word)) {
                positiveCount++;
            } else if (negativeWords.contains(word)) {
                negativeCount++;
            }
        }
        
        if (positiveCount > negativeCount) {
            return 3.0; // Positive
        } else if (negativeCount > positiveCount) {
            return 1.0; // Negative
        } else {
            return 2.0; // Neutral
        }
    }
    
    /**
     * Detect intent from processed text
     */
    private Intent detectIntent(String text, List<String> tokens) {
        // Check for greetings
        if (isGreeting(text, tokens)) {
            return Intent.GREETING;
        }
        
        // Check for farewells
        if (isFarewell(text, tokens)) {
            return Intent.FAREWELL;
        }
        
        // Check for questions
        if (isQuestion(text, tokens)) {
            return Intent.QUESTION;
        }
        
        // Check for help requests
        if (isHelpRequest(text, tokens)) {
            return Intent.HELP;
        }
        
        // Check for thanks
        if (isThanks(text, tokens)) {
            return Intent.THANKS;
        }
        
        return Intent.STATEMENT;
    }
    
    private boolean isGreeting(String text, List<String> tokens) {
        return GREETINGS.stream().anyMatch(text::contains) ||
               tokens.stream().anyMatch(token -> GREETINGS.contains(token));
    }
    
    private boolean isFarewell(String text, List<String> tokens) {
        return FAREWELLS.stream().anyMatch(text::contains) ||
               tokens.stream().anyMatch(token -> FAREWELLS.contains(token));
    }
    
    private boolean isQuestion(String text, List<String> tokens) {
        return text.contains("?") || 
               tokens.stream().anyMatch(QUESTION_WORDS::contains) ||
               text.toLowerCase().startsWith("can you") ||
               text.toLowerCase().startsWith("could you") ||
               text.toLowerCase().startsWith("would you");
    }
    
    private boolean isHelpRequest(String text, List<String> tokens) {
        String lowerText = text.toLowerCase();
        return lowerText.contains("help") || 
               lowerText.contains("assist") || 
               lowerText.contains("support") ||
               lowerText.contains("what can you do");
    }
    
    private boolean isThanks(String text, List<String> tokens) {
        String lowerText = text.toLowerCase();
        return lowerText.contains("thank") || 
               lowerText.contains("thanks") || 
               lowerText.contains("appreciate");
    }
    
    private String getSentimentLabel(double score) {
        if (score >= 3.0) return "VERY_POSITIVE";
        if (score >= 2.0) return "POSITIVE";
        if (score >= 1.0) return "SLIGHTLY_POSITIVE";
        if (score >= 0.0) return "NEUTRAL";
        if (score >= -1.0) return "SLIGHTLY_NEGATIVE";
        if (score >= -2.0) return "NEGATIVE";
        return "VERY_NEGATIVE";
    }
    
    public int getProcessedCount() {
        return processedCount.get();
    }
    
    public void shutdown() {
        if (pipeline != null) {
            // Stanford CoreNLP pipeline doesn't have a close method
            // Setting pipeline to null for garbage collection
            pipeline = null;
            logger.info("NLP Pipeline shutdown successfully");
        }
    }
} 