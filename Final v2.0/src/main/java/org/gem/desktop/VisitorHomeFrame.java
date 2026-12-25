package org.gem.desktop;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Visitor landing page and main navigation for the GEM desktop experience. */
public class VisitorHomeFrame extends JFrame {
    public VisitorHomeFrame() {
        UiKit.open(this, "Grand Egyptian Museum | Visitor Guide", 1120, 760);
        JPanel page = UiKit.page();
        page.add(UiKit.header("Visitor guide", null), BorderLayout.NORTH);

        JPanel content = UiKit.content();
        JPanel intro = new JPanel();
        intro.setOpaque(false);
        intro.setLayout(new BoxLayout(intro, BoxLayout.Y_AXIS));
        intro.add(UiKit.eyebrow("Welcome to the museum"));
        intro.add(Box.createVerticalStrut(10));
        JLabel headline = new JLabel("A journey through\nancient Egypt.");
        headline.setText("A journey through ancient Egypt.");
        headline.setForeground(UiKit.NAVY);
        headline.setFont(UiKit.DISPLAY);
        intro.add(headline);
        intro.add(Box.createVerticalStrut(8));
        intro.add(UiKit.body("Plan your visit, explore museum experiences, and connect with fellow visitors."));
        content.add(intro, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(22, 0));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(26, 0, 0, 0));
        JPanel hero = UiKit.imagePanel("gem-facade.jpg", 590, 420);
        hero.setPreferredSize(new Dimension(590, 420));
        body.add(hero, BorderLayout.CENTER);

        JPanel actions = new JPanel();
        actions.setOpaque(false);
        actions.setPreferredSize(new Dimension(330, 420));
        actions.setLayout(new BoxLayout(actions, BoxLayout.Y_AXIS));
        JLabel explore = UiKit.title("Explore GEM");
        explore.setFont(new Font("Segoe UI", Font.BOLD, 22));
        explore.setAlignmentX(Component.LEFT_ALIGNMENT);
        actions.add(explore);
        actions.add(Box.createVerticalStrut(16));
        actions.add(actionCard("01", "Museum information", "Discover the visitor guide and museum highlights.", () -> open(new MuseumInfoFrame())));
        actions.add(Box.createVerticalStrut(10));
        actions.add(actionCard("02", "Tours & workshops", "Browse experiences and official tour information.", () -> open(new TripWorkshopFrame())));
        actions.add(Box.createVerticalStrut(10));
        actions.add(actionCard("03", "Ask a question", "Get quick answers to common visitor questions.", () -> open(new AskQuestionFrame())));
        actions.add(Box.createVerticalGlue());
        JPanel account = new JPanel(new GridLayout(1, 2, 10, 0));
        account.setOpaque(false);
        JButton login = UiKit.primaryButton("Visitor login");
        login.addActionListener(e -> open(new SignInFrame()));
        JButton signUp = UiKit.secondaryButton("Create account");
        signUp.addActionListener(e -> open(new RegistrationFrame()));
        account.add(login);
        account.add(signUp);
        account.setAlignmentX(Component.LEFT_ALIGNMENT);
        actions.add(account);
        body.add(actions, BorderLayout.EAST);
        content.add(body, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(18, 0, 0, 0));
        footer.add(UiKit.body("GRAND EGYPTIAN MUSEUM  ·  GIZA, EGYPT"), BorderLayout.WEST);
        JLabel official = UiKit.body("Check the official GEM website for current visitor details.");
        footer.add(official, BorderLayout.EAST);
        content.add(footer, BorderLayout.SOUTH);
        page.add(content, BorderLayout.CENTER);
        setContentPane(page);
        setVisible(true);
    }

    private JPanel actionCard(String number, String title, String description, Runnable action) {
        JPanel card = new JPanel(new BorderLayout(12, 0));
        card.setBackground(UiKit.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(UiKit.LINE), new EmptyBorder(12, 12, 12, 12)));
        JLabel index = new JLabel(number);
        index.setForeground(UiKit.GOLD.darker());
        index.setFont(new Font("Segoe UI", Font.BOLD, 13));
        index.setVerticalAlignment(SwingConstants.TOP);
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel heading = new JLabel(title);
        heading.setForeground(UiKit.INK);
        heading.setFont(UiKit.BODY_BOLD);
        JLabel detail = UiKit.body("<html><div style='width:205px'>" + description + "</div></html>");
        detail.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        detail.setAlignmentX(Component.LEFT_ALIGNMENT);
        text.add(heading);
        text.add(Box.createVerticalStrut(5));
        text.add(detail);
        card.add(index, BorderLayout.WEST);
        card.add(text, BorderLayout.CENTER);
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.addMouseListener(new java.awt.event.MouseAdapter() { @Override public void mouseClicked(java.awt.event.MouseEvent e) { action.run(); } });
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        return card;
    }

    private void open(JFrame next) { next.setVisible(true); dispose(); }
}
