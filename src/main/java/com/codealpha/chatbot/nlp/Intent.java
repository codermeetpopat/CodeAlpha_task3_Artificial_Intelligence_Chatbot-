package com.codealpha.chatbot.nlp;

/**
 * Enum representing different types of user intents
 */
public enum Intent {
    GREETING("greeting"),
    FAREWELL("farewell"),
    QUESTION("question"),
    STATEMENT("statement"),
    HELP("help"),
    THANKS("thanks"),
    UNKNOWN("unknown");
    
    private final String value;
    
    Intent(String value) {
        this.value = value;
    }
    
    public String getValue() {
        return value;
    }
    
    @Override
    public String toString() {
        return value;
    }
} 