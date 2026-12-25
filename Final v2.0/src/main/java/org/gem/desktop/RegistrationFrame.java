package org.gem.desktop;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** New visitor account form. */
public class RegistrationFrame extends JFrame {
    private final JTextField usernameField = UiKit.textField(22);
    private final JPasswordField passwordField = UiKit.passwordField(22);
    private final JPasswordField confirmPasswordField = UiKit.passwordField(22);
    private final JComboBox<String> nationalityField = new JComboBox<>(new String[]{"Egyptian", "Saudi", "Jordanian", "Lebanese", "Syrian", "Other Arab"});
    private final JComboBox<String> genderField = new JComboBox<>(new String[]{"Male", "Female"});
    private final MuseumApiClient api = MuseumApiClient.getInstance(); private JButton createButton; private JButton cancelButton; private boolean inFlight; private long generation;

    public RegistrationFrame() {
        UiKit.open(this, "Create visitor account | Grand Egyptian Museum", 1120, 820);
        JPanel page = UiKit.page();
        page.add(UiKit.header("Create account", () -> backHome()), BorderLayout.NORTH);
        JPanel body = new JPanel(new GridBagLayout());
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(24, 36, 32, 36));
        JPanel card = UiKit.card(new BorderLayout(24, 0));
        card.setPreferredSize(new Dimension(950, 620));
        card.add(UiKit.imagePanel("gem-pyramid-view.jpg", 360, 570), BorderLayout.WEST);

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(12, 4, 12, 4));
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(UiKit.eyebrow("Visitor registration"));
        form.add(Box.createVerticalStrut(8));
        form.add(UiKit.title("Create your account"));
        form.add(Box.createVerticalStrut(7));
        form.add(UiKit.body("Join the GEM visitor community."));
        form.add(Box.createVerticalStrut(22));
        addField(form, "Username", usernameField);
        addField(form, "Password  ·  8-100 characters", passwordField);
        addField(form, "Confirm password", confirmPasswordField);
        styleCombo(nationalityField);
        addField(form, "Nationality", nationalityField);
        styleCombo(genderField);
        addField(form, "Gender", genderField);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actions.setOpaque(false);
        createButton = UiKit.primaryButton("Create account");
        createButton.addActionListener(e -> signUp());
        cancelButton = UiKit.secondaryButton("Cancel");
        cancelButton.addActionListener(e -> backHome());
        actions.add(createButton); actions.add(cancelButton);
        actions.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(Box.createVerticalStrut(12));
        form.add(actions);
        card.add(form, BorderLayout.CENTER);
        body.add(card);
        page.add(body, BorderLayout.CENTER);
        setContentPane(page);
        getRootPane().setDefaultButton(createButton);
        setVisible(true);
    }

    private void addField(JPanel form, String label, JComponent input) {
        form.add(UiKit.formLabel(label));
        form.add(Box.createVerticalStrut(5));
        input.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        input.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(input);
        form.add(Box.createVerticalStrut(11));
    }

    private void styleCombo(JComboBox<String> combo) {
        combo.setFont(UiKit.BODY);
        combo.setBackground(UiKit.WHITE);
        combo.setForeground(UiKit.INK);
        combo.setBorder(BorderFactory.createLineBorder(UiKit.LINE));
        combo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
    }

    private void signUp() { if (inFlight) return; long attemptGeneration = ++generation;
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        if (username.length() < 3 || username.length() > 50 || !username.matches("[A-Za-z0-9_.-]+")) {
            JOptionPane.showMessageDialog(this, "Use 3–50 letters, numbers, dots, underscores, or hyphens for your username.", "Check your username", JOptionPane.WARNING_MESSAGE);
            usernameField.requestFocusInWindow(); return;
        }
        if (password.length() < 8 || password.length() > 100) {
            JOptionPane.showMessageDialog(this, "Choose a password with 8-100 characters.", "Check your password", JOptionPane.WARNING_MESSAGE);
            passwordField.requestFocusInWindow(); return;
        }
        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this, "The passwords do not match.", "Check your password", JOptionPane.WARNING_MESSAGE);
            confirmPasswordField.requestFocusInWindow(); return;
        }
        String nationality = (String) nationalityField.getSelectedItem(); String gender = (String) genderField.getSelectedItem(); setInFlight(true); setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override protected Void doInBackground() throws Exception {
                api.register(username, password, nationality, gender);
                return null;
            }
            @Override protected void done() {
                if (attemptGeneration != generation) return; setInFlight(false); setCursor(Cursor.getDefaultCursor());
                try {
                    get();
                    JOptionPane.showMessageDialog(RegistrationFrame.this, "Your visitor account is ready. Sign in to continue.", "Account created", JOptionPane.INFORMATION_MESSAGE);
                    new SignInFrame(); dispose();
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() == null ? ex : ex.getCause();
                    String detail = cause.getMessage() == null || cause.getMessage().isBlank()
                            ? cause.getClass().getSimpleName() : cause.getMessage();
                    String message = cause instanceof MuseumApiClient.ApiException apiError
                            ? apiError.statusCode() == 409
                                    ? "That username is already registered. Choose another one."
                                    : "Registration failed (HTTP " + apiError.statusCode() + "): " + detail
                            : cause instanceof java.io.IOException
                                    ? "Could not connect to the museum API at " + api.baseUrl() + ": " + detail
                                    : "Registration failed: " + detail;
                    JOptionPane.showMessageDialog(RegistrationFrame.this, message, "Registration failed", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        worker.execute();
    }

    @Override public void dispose() { generation++; super.dispose(); } private void setInFlight(boolean busy) { inFlight = busy; usernameField.setEnabled(!busy); passwordField.setEnabled(!busy); confirmPasswordField.setEnabled(!busy); nationalityField.setEnabled(!busy); genderField.setEnabled(!busy); if (createButton != null) createButton.setEnabled(!busy); if (cancelButton != null) cancelButton.setEnabled(!busy); } private void backHome() { generation++; new VisitorHomeFrame(); dispose(); }
}
