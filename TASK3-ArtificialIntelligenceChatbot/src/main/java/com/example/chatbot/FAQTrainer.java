package com.example.chatbot;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class FAQTrainer {
    private final String csvPath;
    private final NLPProcessor nlp;

    public FAQTrainer(String csvPath, NLPProcessor nlp) {
        this.csvPath = csvPath;
        this.nlp = nlp;
    }

    public TFIDFModel buildModel() throws IOException {
        List<String> questions = new ArrayList<>();
        List<String> answers = new ArrayList<>();

        Path p = Paths.get(csvPath);
        if (!Files.exists(p)) throw new FileNotFoundException("FAQ file not found: " + csvPath);

        try (BufferedReader br = Files.newBufferedReader(p, StandardCharsets.UTF_8)) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = splitCsvLine(line);
                if (parts.length >= 2) {
                    questions.add(parts[0].trim());
                    answers.add(parts[1].trim());
                }
            }
        }

        TFIDFModel model = new TFIDFModel(nlp);
        model.fit(questions, answers);
        return model;
    }

    private String[] splitCsvLine(String line) {
        if (line.contains("\"")) line = line.replace("\"", "");
        int idx = line.indexOf(',');
        if (idx < 0) return new String[]{line};
        return new String[]{line.substring(0, idx), line.substring(idx+1)};
    }
}
