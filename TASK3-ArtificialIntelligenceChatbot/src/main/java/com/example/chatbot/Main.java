package com.example.chatbot;

public class Main {
    public static void main(String[] args) {
        ChatBot bot = new ChatBot("data/faqs.csv");
        ChatGUI gui = new ChatGUI(bot);
        gui.show();
    }
}
