package org.gem.desktop;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.FileWriter;
import java.io.IOException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/** Authenticated desktop chat backed by persistent Spring Boot REST endpoints. */
public class ChatRoomFrame extends JFrame {
    private final JTextArea chatArea = new JTextArea();
    private final JTextField messageField = UiKit.textField(30);
    private final String username;
    private final String nationality;
    private final String room;
    private final MuseumApiClient api = MuseumApiClient.getInstance();
    private final ScheduledExecutorService chatWorker;
    private long lastMessageId; private long latestSendAttempt;
    private JLabel connectionLabel;

    public ChatRoomFrame(String username, String nationality) { this(username, nationality, "general"); }

    public ChatRoomFrame(String username, String nationality, String room) {
        this.username = username; this.nationality = nationality; this.room = room;
        chatWorker = Executors.newSingleThreadScheduledExecutor(task -> {
            Thread thread = new Thread(task, "gem-api-chat-" + username);
            thread.setDaemon(true);
            return thread;
        });
        UiKit.open(this, "Visitor community | " + room + " | Grand Egyptian Museum", 1100, 720);
        JPanel page = new JPanel(new BorderLayout()); page.setBackground(UiKit.PAPER);
        page.add(UiKit.header("Visitor community", this::backHome), BorderLayout.NORTH);

        JPanel layout = new JPanel(new BorderLayout()); layout.setBackground(UiKit.PAPER);
        JPanel sidebar = new JPanel(); sidebar.setBackground(UiKit.NAVY); sidebar.setBorder(new EmptyBorder(26, 20, 22, 20));
        sidebar.setPreferredSize(new Dimension(245, 0)); sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.add(UiKit.eyebrow("COMMUNITY")); sidebar.add(Box.createVerticalStrut(14));
        JLabel roomsTitle = new JLabel("Chat rooms"); roomsTitle.setForeground(Color.WHITE); roomsTitle.setFont(new Font("Segoe UI", Font.BOLD, 20)); sidebar.add(roomsTitle);
        sidebar.add(Box.createVerticalStrut(22));
        sidebar.add(roomButton("#  General visitors", "general")); sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(roomButton("#  Tours & workshops", "workshops")); sidebar.add(Box.createVerticalStrut(24));
        JSeparator separator = new JSeparator(); separator.setForeground(new Color(72, 89, 105)); sidebar.add(separator);
        sidebar.add(Box.createVerticalStrut(20));
        JLabel profileLabel = new JLabel("YOUR PROFILE"); profileLabel.setForeground(UiKit.GOLD_LIGHT); profileLabel.setFont(new Font("Segoe UI", Font.BOLD, 11)); sidebar.add(profileLabel);
        sidebar.add(Box.createVerticalStrut(12));
        JLabel user = new JLabel("●  " + username); user.setForeground(Color.WHITE); user.setFont(UiKit.BODY_BOLD); sidebar.add(user);
        JLabel origin = new JLabel(nationality == null ? "Visitor" : nationality); origin.setForeground(new Color(195, 204, 211)); origin.setBorder(new EmptyBorder(6, 19, 0, 0)); sidebar.add(origin);
        sidebar.add(Box.createVerticalGlue());
        JLabel safety = new JLabel("<html><div style='width:180px'>Be respectful and keep personal information private while chatting.</div></html>");
        safety.setForeground(new Color(190, 201, 208)); safety.setFont(new Font("Segoe UI", Font.PLAIN, 12)); sidebar.add(safety);
        layout.add(sidebar, BorderLayout.WEST);

        JPanel main = new JPanel(new BorderLayout()); main.setBackground(UiKit.PAPER); main.setBorder(new EmptyBorder(22, 26, 22, 26));
        JPanel titlePanel = new JPanel(new BorderLayout()); titlePanel.setOpaque(false);
        JPanel roomTitle = new JPanel(); roomTitle.setOpaque(false); roomTitle.setLayout(new BoxLayout(roomTitle, BoxLayout.Y_AXIS));
        roomTitle.add(UiKit.eyebrow("GEM VISITOR COMMUNITY")); roomTitle.add(Box.createVerticalStrut(5));
        JLabel heading = UiKit.title("#  " + room); heading.setFont(new Font("Segoe UI", Font.BOLD, 24)); roomTitle.add(heading);
        titlePanel.add(roomTitle, BorderLayout.WEST);
        JButton saveButton = UiKit.secondaryButton("Save conversation"); saveButton.addActionListener(e -> saveChatLog());
        titlePanel.add(saveButton, BorderLayout.EAST);
        titlePanel.setBorder(new EmptyBorder(0, 0, 16, 0)); main.add(titlePanel, BorderLayout.NORTH);

        JPanel conversation = UiKit.card(new BorderLayout());
        conversation.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(UiKit.LINE), new EmptyBorder(12, 14, 12, 14)));
        chatArea.setEditable(false); chatArea.setLineWrap(true); chatArea.setWrapStyleWord(true);
        chatArea.setFont(UiKit.BODY); chatArea.setForeground(UiKit.INK); chatArea.setBackground(UiKit.WHITE); chatArea.setBorder(new EmptyBorder(10, 12, 10, 12));
        conversation.add(new JScrollPane(chatArea), BorderLayout.CENTER); main.add(conversation, BorderLayout.CENTER);

        JPanel composer = new JPanel(new BorderLayout(10, 0)); composer.setOpaque(false); composer.setBorder(new EmptyBorder(14, 0, 0, 0));
        JButton sendButton = UiKit.primaryButton("Send message"); sendButton.addActionListener(e -> sendMessage());
        messageField.addActionListener(e -> sendMessage());
        composer.add(messageField, BorderLayout.CENTER); composer.add(sendButton, BorderLayout.EAST);
        JPanel bottom = new JPanel(new BorderLayout()); bottom.setOpaque(false); bottom.add(composer, BorderLayout.CENTER);
        connectionLabel = UiKit.body("Connecting to the museum API…"); connectionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12)); connectionLabel.setBorder(new EmptyBorder(8, 2, 0, 0));
        bottom.add(connectionLabel, BorderLayout.SOUTH); main.add(bottom, BorderLayout.SOUTH);
        layout.add(main, BorderLayout.CENTER); page.add(layout, BorderLayout.CENTER); setContentPane(page);

        addWindowListener(new WindowAdapter() { @Override public void windowClosed(WindowEvent e) { chatWorker.shutdownNow(); } });
        chatWorker.scheduleWithFixedDelay(this::pollMessages, 0, 1, TimeUnit.SECONDS);
        setVisible(true);
    }

    private JButton roomButton(String label, String roomName) {
        JButton button = new JButton(label);
        button.setHorizontalAlignment(SwingConstants.LEFT); button.setFont(UiKit.BODY);
        button.setForeground(room.equals(roomName) ? UiKit.NAVY : new Color(229, 234, 238));
        button.setBackground(room.equals(roomName) ? UiKit.GOLD_LIGHT : UiKit.NAVY_LIGHT);
        button.setBorder(new EmptyBorder(11, 12, 11, 12)); button.setFocusPainted(false); button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(e -> { if (!room.equals(roomName)) { new ChatRoomFrame(username, nationality, roomName); dispose(); } });
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42)); button.setAlignmentX(Component.LEFT_ALIGNMENT); return button;
    }

    private void pollMessages() {
        try {
            for (MuseumApiClient.ChatMessage message : api.messages(room, lastMessageId)) {
                lastMessageId = Math.max(lastMessageId, message.id());
                String line = "[" + formatTime(message.createdAt()) + "]  " + message.username() + "   " + message.message();
                SwingUtilities.invokeLater(() -> append(line));
            }
            SwingUtilities.invokeLater(() -> { connectionLabel.setForeground(new Color(50, 129, 89)); connectionLabel.setText("●  Connected to the museum API  ·  Messages are stored centrally"); });
        } catch (MuseumApiClient.ApiException ex) {
            String message = (ex.statusCode() == 401 || ex.statusCode() == 403) ? "Session expired. Sign in again to continue." : "Chat API returned HTTP " + ex.statusCode() + ".";
            SwingUtilities.invokeLater(() -> { connectionLabel.setForeground(new Color(166, 62, 55)); connectionLabel.setText(message); });
            if (ex.statusCode() == 401 || ex.statusCode() == 403) chatWorker.shutdown();
        } catch (Exception ex) {
            SwingUtilities.invokeLater(() -> { connectionLabel.setForeground(new Color(166, 62, 55)); connectionLabel.setText("Museum API is offline. Retrying shortly…"); });
        }
    }

    private String formatTime(String value) {
        try { return DateTimeFormatter.ofPattern("HH:mm").withZone(ZoneId.systemDefault()).format(Instant.parse(value)); }
        catch (Exception ex) { return "--:--"; }
    }

    private void sendMessage() {
        String text = messageField.getText().trim(); if (text.isEmpty()) return;
        if (text.length() > 1000) { JOptionPane.showMessageDialog(this, "Messages can contain up to 1000 characters."); return; }
        messageField.setText(""); long attempt = ++latestSendAttempt;
        try {
            chatWorker.execute(() -> {
                try {
                    api.sendMessage(room, text);
                    
                    pollMessages();
                } catch (Exception ex) { boolean expired = ex instanceof MuseumApiClient.ApiException apiEx && (apiEx.statusCode() == 401 || apiEx.statusCode() == 403); if (expired) chatWorker.shutdown(); SwingUtilities.invokeLater(() -> { if (attempt == latestSendAttempt && messageField.getText().isEmpty()) messageField.setText(text); connectionLabel.setText(expired ? "Session expired. Sign in again to continue." : "Unable to send. Check the API connection and retry."); });
                }
            });
        } catch (java.util.concurrent.RejectedExecutionException ignored) {
            connectionLabel.setText("Your session expired. Return home and sign in again.");
        }
    }

    private void append(String message) { chatArea.append(message + "\n\n"); chatArea.setCaretPosition(chatArea.getDocument().getLength()); }
    private void saveChatLog() {
        JFileChooser chooser = new JFileChooser(); chooser.setSelectedFile(new java.io.File(username + "_" + room + "_chat.txt"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try (FileWriter writer = new FileWriter(chooser.getSelectedFile(), java.nio.charset.StandardCharsets.UTF_8)) { writer.write(chatArea.getText()); }
        catch (IOException ex) { JOptionPane.showMessageDialog(this, "Unable to save conversation: " + ex.getMessage(), "Save failed", JOptionPane.ERROR_MESSAGE); return; } JOptionPane.showMessageDialog(this, "Conversation saved successfully.");
    }
    private void backHome() { MuseumApiClient.getInstance().logout(); new VisitorHomeFrame(); dispose(); }
}
