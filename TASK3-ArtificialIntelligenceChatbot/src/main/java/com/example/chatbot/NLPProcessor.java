package com.example.chatbot;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class NLPProcessor {
    private final Set<String> stopwords;
    private final Pattern tokenPattern = Pattern.compile("[a-zA-Z0-9]+");

    public NLPProcessor() {
        this.stopwords = defaultStopwords();
    }

    public List<String> tokenize(String text) {
        if (text == null) return Collections.emptyList();
        String lower = text.toLowerCase(Locale.ROOT);
        List<String> tokens = new ArrayList<>();
        var matcher = tokenPattern.matcher(lower);
        while (matcher.find()) {
            String t = matcher.group();
            if (!stopwords.contains(t)) {
                tokens.add(stem(t));
            }
        }
        return tokens;
    }

    private String stem(String token) {
        if (token.length() > 4) {
            if (token.endsWith("ing")) return token.substring(0, token.length()-3);
            if (token.endsWith("ed")) return token.substring(0, token.length()-2);
        }
        if (token.endsWith("s") && token.length() > 3) return token.substring(0, token.length()-1);
        return token;
    }

    private Set<String> defaultStopwords() {
        String[] sw = new String[]{
                "a","an","the","is","are","was","were","in","on","at","of","for","to",
                "and","or","but","if","then","with","as","by","this","that","it","be",
                "from","i","you","he","she","they","we","have","has","had","do","does","did"
        };
        return Arrays.stream(sw).map(String::toLowerCase).collect(Collectors.toSet());
    }
}
