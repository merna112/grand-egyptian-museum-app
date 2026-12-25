package org.gem.desktop;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Lightweight rule-based visitor FAQ screen. */
public class AskQuestionFrame extends JFrame {
    private final JTextArea chatArea = new JTextArea();
    private final JTextField inputField = UiKit.textField(30);

    public AskQuestionFrame() {
        UiKit.open(this, "Visitor help | Grand Egyptian Museum", 1050, 720);
        JPanel page = UiKit.page();
        page.add(UiKit.header("Visitor help", () -> backHome()), BorderLayout.NORTH);
        JPanel content = UiKit.content();
        JPanel title = new JPanel(); title.setOpaque(false); title.setLayout(new BoxLayout(title, BoxLayout.Y_AXIS));
        title.add(UiKit.eyebrow("Visitor assistance")); title.add(Box.createVerticalStrut(8));
        title.add(UiKit.title("How can we help?")); title.add(Box.createVerticalStrut(7));
        title.add(UiKit.body("Ask about tours, tickets, opening hours, or getting to the museum."));
        content.add(title, BorderLayout.NORTH);

        JPanel conversation = UiKit.card(new BorderLayout(0, 14));
        conversation.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(UiKit.LINE), new EmptyBorder(18, 20, 18, 20)));
        JPanel quick = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); quick.setOpaque(false);
        quick.add(UiKit.eyebrow("Popular topics"));
        for (String question : new String[]{"Tickets", "Tours", "Opening hours", "Location"}) {
            JButton chip = UiKit.secondaryButton(question); chip.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            chip.addActionListener(e -> ask(question)); quick.add(chip);
        }
        conversation.add(quick, BorderLayout.NORTH);
        chatArea.setEditable(false); chatArea.setLineWrap(true); chatArea.setWrapStyleWord(true);
        chatArea.setFont(new Font("Segoe UI", Font.PLAIN, 14)); chatArea.setForeground(UiKit.INK); chatArea.setBackground(UiKit.PAPER);
        chatArea.setBorder(new EmptyBorder(16, 16, 16, 16));
        chatArea.setText("GEM VISITOR ASSISTANT\n\nWelcome. Choose a popular topic or type your question below.\n\nFor current visitor information, always confirm details on the official GEM website.");
        JScrollPane scroll = new JScrollPane(chatArea); scroll.setBorder(BorderFactory.createLineBorder(UiKit.LINE));
        conversation.add(scroll, BorderLayout.CENTER);
        JPanel input = new JPanel(new BorderLayout(10, 0)); input.setOpaque(false);
        JButton ask = UiKit.primaryButton("Ask question"); ask.addActionListener(e -> submit());
        inputField.addActionListener(e -> submit());
        input.add(inputField, BorderLayout.CENTER); input.add(ask, BorderLayout.EAST);
        conversation.add(input, BorderLayout.SOUTH);
        content.add(conversation, BorderLayout.CENTER);
        JLabel disclaimer = UiKit.body("This demo assistant uses built-in answers and does not connect to a live museum knowledge service.");
        disclaimer.setBorder(new EmptyBorder(12, 0, 0, 0)); content.add(disclaimer, BorderLayout.SOUTH);
        page.add(content, BorderLayout.CENTER); setContentPane(page); setVisible(true);
    }

    private void ask(String question) { inputField.setText(question); submit(); }
    private void submit() {
        String question = inputField.getText().trim();
        if (question.isEmpty()) return;
        append("YOU  ·  " + question);
        append("GEM GUIDE  ·  " + respondToUserInput(question));
        append(""); inputField.setText("");
    }
    private void append(String message) { chatArea.append("\n" + message); chatArea.setCaretPosition(chatArea.getDocument().getLength()); }

    private String respondToUserInput(String userInput) {
        String question = userInput.toLowerCase().trim();
        if (question.contains("ticket") || question.contains("تذكر") || question.contains("تذاكر")) return "For current tickets and visitor information, check https://visit-gem.com/.";
        if (question.contains("tour") || question.contains("workshop") || question.contains("جول") || question.contains("ورشة")) return "Explore available tours and experiences at https://visit-gem.com/en/tours.";
        if (question.contains("time") || question.contains("hour") || question.contains("مواعيد") || question.contains("ساع")) return "Opening hours may change. Please check https://visit-gem.com/ before your visit.";
        if (question.contains("location") || question.contains("where") || question.contains("مكان") || question.contains("فين")) return "The Grand Egyptian Museum is beside the Giza Pyramids. Visit https://visit-gem.com/ for current directions.";
        if (question.contains("hello") || question.contains("hi") || question.contains("مرحبا") || question.contains("اهلا")) return "Welcome. I can help with tickets, tours, opening hours, and location.";
        return "I can help with tickets, tours, opening hours, and location. For current details, visit https://visit-gem.com/.";
    }

    private void backHome() { new VisitorHomeFrame(); dispose(); }
}
