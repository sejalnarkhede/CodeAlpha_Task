package com.example.chatbot;

import java.io.IOException;
import java.util.Optional;

public class ChatBot {
    private final FAQTrainer trainer;
    private final NLPProcessor nlp;
    private TFIDFModel model;

    public ChatBot(String faqCsvPath) {
        this.nlp = new NLPProcessor();
        this.trainer = new FAQTrainer(faqCsvPath, nlp);
        try {
            this.model = trainer.buildModel();
        } catch (IOException e) {
            System.err.println("Failed to load FAQs: " + e.getMessage());
            this.model = new TFIDFModel();
        }
    }

    public String reply(String userInput) {
        if (userInput == null || userInput.trim().isEmpty()) {
            return "Please type something.";
        }

        String cleaned = userInput.trim();

        Optional<String> rule = ruleBased(cleaned);
        if (rule.isPresent()) return rule.get();

        double threshold = 0.28;
        String answer = model.findBestAnswer(cleaned, threshold);
        if (answer != null) return answer;

        return "I couldn't find an exact answer. Please ask something else or type 'help'.";
    }

    private Optional<String> ruleBased(String text) {
        String t = text.toLowerCase();
        if (t.matches(".*\\b(hi|hello|hey|good morning|good afternoon|good evening)\\b.*")) {
            return Optional.of("Hello! How can I assist you?");
        }
        if (t.matches(".*\\b(thanks|thank you|thx)\\b.*")) {
            return Optional.of("You're welcome!");
        }
        if (t.matches(".*\\b(help|what can you do)\\b.*")) {
            return Optional.of("I can answer FAQs, explain concepts, and learn new answers when trained.");
        }
        if (t.matches(".*\\b(exit|quit|bye)\\b.*")) {
            return Optional.of("Goodbye!");
        }
        if (t.equalsIgnoreCase("train")) {
            try {
                this.model = trainer.buildModel();
                return Optional.of("Training complete!");
            } catch (Exception e) {
                return Optional.of("Training failed: " + e.getMessage());
            }
        }
        return Optional.empty();
    }
}
 