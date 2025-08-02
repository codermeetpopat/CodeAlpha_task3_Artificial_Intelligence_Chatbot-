package com.codealpha.chatbot.response;

import com.codealpha.chatbot.nlp.NLPResult;
import com.codealpha.chatbot.nlp.Intent;
import com.codealpha.chatbot.knowledge.KnowledgeResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Random;

/**
 * Generates final responses by combining NLP, ML, and knowledge base results
 */
public class ResponseGenerator {
    private static final Logger logger = LoggerFactory.getLogger(ResponseGenerator.class);
    private final Random random = new Random();
    
    // Response templates for different scenarios
    private final String[] greetingResponses = {
        "Hello! I'm your AI assistant. How can I help you today?",
        "Hi there! I'm here to assist you. What would you like to know?",
        "Hey! Great to see you. How can I be of service?",
        "Greetings! I'm ready to help you with any questions or tasks."
    };
    
    private final String[] farewellResponses = {
        "Goodbye! It was nice chatting with you. Have a great day!",
        "Bye! Feel free to come back anytime if you need assistance.",
        "See you later! Take care and have a wonderful day!",
        "Farewell! It was a pleasure helping you today."
    };
    
    private final String[] thanksResponses = {
        "You're welcome! I'm happy to help. Is there anything else you'd like to know?",
        "You're welcome! Let me know if you need anything else.",
        "My pleasure! I'm here whenever you need assistance.",
        "You're very welcome! Feel free to ask me anything."
    };
    
    private final String[] lowConfidenceResponses = {
        "I'm not entirely sure about that, but I'll do my best to help. Could you rephrase your question?",
        "That's an interesting question! I'm still learning, but I'll try to assist you.",
        "I understand what you're asking, but I might need more context. Could you elaborate?",
        "Let me think about that... Could you provide more details?"
    };
    
    /**
     * Generate final response based on intent, knowledge, and NLP result
     * @param intent The detected intent
     * @param knowledge The knowledge base response
     * @param nlpResult The NLP processing result
     * @return Final generated response
     */
    public String generateResponse(Intent intent, KnowledgeResponse knowledge, NLPResult nlpResult) {
        // If we have a high-confidence knowledge response, use it
        if (knowledge != null && knowledge.getConfidence() > 0.7) {
            return knowledge.getResponse();
        }
        
        // Generate response based on intent
        String response = generateIntentBasedResponse(intent, nlpResult);
        
        // If confidence is low, add uncertainty
        if (knowledge != null && knowledge.getConfidence() < 0.5) {
            response = addUncertainty(response);
        }
        
        // Add personality and context
        response = addPersonality(response, nlpResult);
        
        return response;
    }
    
    private String generateIntentBasedResponse(Intent intent, NLPResult nlpResult) {
        switch (intent) {
            case GREETING:
                return getRandomResponse(greetingResponses);
                
            case FAREWELL:
                return getRandomResponse(farewellResponses);
                
            case THANKS:
                return getRandomResponse(thanksResponses);
                
            case HELP:
                return "I can help you with various tasks! I can answer questions, provide information, " +
                       "and assist with general queries. Just ask me anything!";
                
            case QUESTION:
                return "That's a great question! I'm here to help you find answers. " +
                       "Could you provide more details so I can give you a better response?";
                
            case STATEMENT:
                return "I understand what you're saying. How can I help you further?";
                
            default:
                return "I'm here to help! What would you like to know?";
        }
    }
    
    private String addUncertainty(String response) {
        if (random.nextDouble() < 0.3) {
            return response + " (I'm still learning, so please let me know if this helps!)";
        }
        return response;
    }
    
    private String addPersonality(String response, NLPResult nlpResult) {
        // Add sentiment-based personality
        if (nlpResult != null) {
            String sentiment = nlpResult.getSentiment();
            if ("VERY_POSITIVE".equals(sentiment) || "POSITIVE".equals(sentiment)) {
                response = response.replace("!", "! 😊");
            } else if ("VERY_NEGATIVE".equals(sentiment) || "NEGATIVE".equals(sentiment)) {
                response = response.replace("!", "! I hope I can help make things better.");
            }
        }
        
        return response;
    }
    
    private String getRandomResponse(String[] responses) {
        return responses[random.nextInt(responses.length)];
    }
    
    /**
     * Generate a response for low confidence scenarios
     * @return A helpful but uncertain response
     */
    public String generateLowConfidenceResponse() {
        return getRandomResponse(lowConfidenceResponses);
    }
    
    /**
     * Generate a response for unknown intents
     * @return A generic but helpful response
     */
    public String generateUnknownIntentResponse() {
        return "I'm not sure I understood that completely. Could you try rephrasing your question? " +
               "I'm here to help with various topics and questions!";
    }
} 