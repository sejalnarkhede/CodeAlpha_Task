package com.example.chatbot;

import java.util.*;

public class TFIDFModel {
    private final NLPProcessor nlp;
    private final List<String> docs = new ArrayList<>();
    private final List<String> answers = new ArrayList<>();
    private final List<Map<String, Double>> tfidfVectors = new ArrayList<>();
    private final Map<String, Double> idf = new HashMap<>();
    private final Set<String> vocab = new HashSet<>();

    public TFIDFModel() {
        this.nlp = new NLPProcessor();
    }

    public TFIDFModel(NLPProcessor nlp) {
        this.nlp = nlp;
    }

    public void fit(List<String> questions, List<String> answers) {
        docs.clear();
        this.answers.clear();
        tfidfVectors.clear();
        vocab.clear();
        idf.clear();

        docs.addAll(questions);
        this.answers.addAll(answers);

        List<List<String>> tokenized = new ArrayList<>();
        for (String q : questions) {
            List<String> toks = nlp.tokenize(q);
            tokenized.add(toks);
            vocab.addAll(toks);
        }

        int N = tokenized.size();
        Map<String, Integer> df = new HashMap<>();
        for (List<String> toks : tokenized) {
            Set<String> seen = new HashSet<>(toks);
            for (String t : seen) df.put(t, df.getOrDefault(t, 0) + 1);
        }

        for (String term : vocab) {
            int docFreq = df.getOrDefault(term, 0);
            double idfVal = Math.log((N + 1.0) / (1 + docFreq)) + 1.0;
            idf.put(term, idfVal);
        }

        for (List<String> toks : tokenized) {
            Map<String, Double> tf = new HashMap<>();
            for (String t : toks) tf.put(t, tf.getOrDefault(t, 0.0) + 1.0);
            double total = toks.size() > 0 ? toks.size() : 1.0;
            Map<String, Double> tfidf = new HashMap<>();
            for (Map.Entry<String, Double> e : tf.entrySet()) {
                double tfNorm = e.getValue() / total;
                double val = tfNorm * idf.getOrDefault(e.getKey(), 0.0);
                tfidf.put(e.getKey(), val);
            }
            tfidfVectors.add(tfidf);
        }
    }

    private Map<String, Double> vectorize(String text) {
        List<String> toks = nlp.tokenize(text);
        Map<String, Double> tf = new HashMap<>();
        for (String t : toks) if (vocab.contains(t)) tf.put(t, tf.getOrDefault(t, 0.0) + 1.0);
        double total = toks.size() > 0 ? toks.size() : 1.0;
        Map<String, Double> tfidf = new HashMap<>();
        for (Map.Entry<String, Double> e : tf.entrySet()) {
            double tfNorm = e.getValue() / total;
            double val = tfNorm * idf.getOrDefault(e.getKey(), 0.0);
            tfidf.put(e.getKey(), val);
        }
        return tfidf;
    }

    private double cosine(Map<String, Double> a, Map<String, Double> b) {
        if (a.isEmpty() || b.isEmpty()) return 0.0;
        double dot = 0.0;
        for (Map.Entry<String, Double> e : a.entrySet()) {
            dot += e.getValue() * b.getOrDefault(e.getKey(), 0.0);
        }
        double na = Math.sqrt(a.values().stream().mapToDouble(x -> x*x).sum());
        double nb = Math.sqrt(b.values().stream().mapToDouble(x -> x*x).sum());
        if (na == 0 || nb == 0) return 0.0;
        return dot / (na * nb);
    }

    public String findBestAnswer(String query, double threshold) {
        if (docs.isEmpty()) return null;
        Map<String, Double> qv = vectorize(query);
        double best = 0.0;
        int bestIdx = -1;

        for (int i = 0; i < tfidfVectors.size(); i++) {
            double sim = cosine(qv, tfidfVectors.get(i));
            if (sim > best) {
                best = sim;
                bestIdx = i;
            }
        }

        if (bestIdx >= 0 && best >= threshold) {
            return answers.get(bestIdx) + String.format(" (confidence: %.2f)", best);
        }
        return null;
    }
}
