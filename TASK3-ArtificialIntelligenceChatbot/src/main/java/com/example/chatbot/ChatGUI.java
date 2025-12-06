package com.example.chatbot;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class ChatGUI {
    private final ChatBot bot;
    private final JFrame frame;
    private final JTextArea chatArea;
    private final JTextField inputField;
    private final JButton sendBtn;
    private final JButton trainBtn;

    public ChatGUI(ChatBot bot) {
        this.bot = bot;
        this.frame = new JFrame("Chatty — Java Chatbot");
        this.chatArea = new JTextArea();
        this.inputField = new JTextField();
        this.sendBtn = new JButton("Send");
        this.trainBtn = new JButton("Train");
        build();
    }

    private void build() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(600, 500);
        frame.setLayout(new BorderLayout(8,8));

        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(chatArea);
        frame.add(scroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(6,6));
        bottom.add(inputField, BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btns.add(trainBtn);
        btns.add(sendBtn);
        bottom.add(btns, BorderLayout.EAST);

        frame.add(bottom, BorderLayout.SOUTH);

        inputField.registerKeyboardAction(e -> sendMessage(), KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), JComponent.WHEN_FOCUSED);
        sendBtn.addActionListener(e -> sendMessage());
        trainBtn.addActionListener(this::onTrain);

        appendBot("Hello! I'm Chatty. Ask me anything or type 'help'.");
    }

    public void show() {
        SwingUtilities.invokeLater(() -> frame.setVisible(true));
    }

    private void appendUser(String msg) {
        chatArea.append("\nYou: " + msg + "\n");
    }

    private void appendBot(String msg) {
        chatArea.append("\nBot: " + msg + "\n");
    }

    private void sendMessage() {
        String text = inputField.getText().trim();
        if (text.isEmpty()) return;
        appendUser(text);
        inputField.setText("");
        String reply = bot.reply(text);
        appendBot(reply);
    }

    private void onTrain(ActionEvent ev) {
        appendUser("train");
        String reply = bot.reply("train");
        appendBot(reply);
    }
}
