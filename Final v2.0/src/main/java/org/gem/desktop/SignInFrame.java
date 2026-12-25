package org.gem.desktop;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Visitor sign-in screen. */
public class SignInFrame extends JFrame {
    private final JTextField usernameField = UiKit.textField(22);
    private final JPasswordField passwordField = UiKit.passwordField(22);
    private final MuseumApiClient api = MuseumApiClient.getInstance();

    public SignInFrame() {
        UiKit.open(this, "Visitor login | Grand Egyptian Museum", 1120, 760);
        JPanel page = UiKit.page();
        page.add(UiKit.header("Visitor access", () -> backHome()), BorderLayout.NORTH);
        JPanel body = new JPanel(new GridBagLayout());
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(28, 36, 36, 36));

        JPanel card = UiKit.card(new BorderLayout(24, 0));
        card.setPreferredSize(new Dimension(930, 500));
        JPanel image = UiKit.imagePanel("gem-pyramid-view.jpg", 400, 450);
        card.add(image, BorderLayout.WEST);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(20, 2, 20, 4));
        form.add(UiKit.eyebrow("Visitor account"));
        form.add(Box.createVerticalStrut(10));
        form.add(UiKit.title("Welcome back"));
        form.add(Box.createVerticalStrut(8));
        form.add(UiKit.body("Sign in to join the visitor community."));
        form.add(Box.createVerticalStrut(30));
        form.add(UiKit.formLabel("Username"));
        form.add(Box.createVerticalStrut(7));
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        form.add(usernameField);
        form.add(Box.createVerticalStrut(18));
        form.add(UiKit.formLabel("Password"));
        form.add(Box.createVerticalStrut(7));
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        form.add(passwordField);
        form.add(Box.createVerticalStrut(24));
        JButton loginButton = UiKit.primaryButton("Sign in");
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.addActionListener(e -> login());
        form.add(loginButton);
        form.add(Box.createVerticalStrut(22));
        JPanel register = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        register.setOpaque(false);
        register.add(UiKit.body("New to GEM?"));
        JButton create = new JButton("Create an account");
        create.setBorderPainted(false); create.setContentAreaFilled(false); create.setForeground(UiKit.GOLD.darker());
        create.setFont(UiKit.BODY_BOLD); create.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        create.addActionListener(e -> { new RegistrationFrame(); dispose(); });
        register.add(create);
        register.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(register);
        card.add(form, BorderLayout.CENTER);
        body.add(card);
        page.add(body, BorderLayout.CENTER);
        setContentPane(page);
        getRootPane().setDefaultButton(loginButton);
        setVisible(true);
    }

    private void login() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter your username and password.", "Missing information", JOptionPane.WARNING_MESSAGE);
            return;
        }
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        SwingWorker<MuseumApiClient.AuthResponse, Void> worker = new SwingWorker<>() {
            @Override protected MuseumApiClient.AuthResponse doInBackground() throws Exception { return api.login(username, password); }
            @Override protected void done() {
                setCursor(Cursor.getDefaultCursor());
                try {
                    MuseumApiClient.AuthResponse session = get();
                    new ChatRoomFrame(session.username(), session.nationality(), "general").setVisible(true);
                    dispose();
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() == null ? ex : ex.getCause();
                    String message = cause instanceof MuseumApiClient.ApiException apiError && apiError.statusCode() == 401
                            ? "The username or password is incorrect."
                            : "The museum API is unavailable at " + api.baseUrl() + ". Start it and try again.";
                    JOptionPane.showMessageDialog(SignInFrame.this, message, "Sign in failed", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    private void backHome() { new VisitorHomeFrame(); dispose(); }
}
