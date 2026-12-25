package org.gem.desktop;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Museum visitor information screen. */
public class MuseumInfoFrame extends JFrame {
    public MuseumInfoFrame() {
        UiKit.open(this, "Museum information | Grand Egyptian Museum", 1100, 740);
        JPanel page = UiKit.page();
        page.add(UiKit.header("Museum information", () -> backHome()), BorderLayout.NORTH);
        JPanel content = UiKit.content();
        JPanel intro = new JPanel(); intro.setOpaque(false); intro.setLayout(new BoxLayout(intro, BoxLayout.Y_AXIS));
        intro.add(UiKit.eyebrow("Discover the destination"));
        intro.add(Box.createVerticalStrut(8));
        intro.add(UiKit.title("The story of Egypt, brought together."));
        intro.add(Box.createVerticalStrut(8));
        JLabel guideSummary = UiKit.body("Loading visitor information from the museum API…");
        intro.add(guideSummary);
        loadVisitorGuide(guideSummary);
        content.add(intro, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(24, 0)); body.setOpaque(false); body.setBorder(new EmptyBorder(24, 0, 0, 0));
        body.add(UiKit.imagePanel("gem-facade.jpg", 490, 400), BorderLayout.WEST);
        JPanel details = new JPanel(); details.setOpaque(false); details.setLayout(new BoxLayout(details, BoxLayout.Y_AXIS));
        details.add(UiKit.eyebrow("Plan a meaningful visit"));
        details.add(Box.createVerticalStrut(12));
        details.add(detailCard("01", "Explore the collections", "Discover the museum's visitor spaces and ancient Egyptian heritage."));
        details.add(Box.createVerticalStrut(12));
        details.add(detailCard("02", "Plan your route", "The museum is located beside the Giza Pyramids in Giza, Egypt."));
        details.add(Box.createVerticalStrut(12));
        details.add(detailCard("03", "Check current information", "Opening times, tickets, and visitor services may change. Verify details before travelling."));
        details.add(Box.createVerticalGlue());
        JButton official = UiKit.primaryButton("Visit the official GEM website");
        official.setAlignmentX(Component.LEFT_ALIGNMENT);
        official.addActionListener(e -> openWebsite("https://visit-gem.com/"));
        details.add(official);
        body.add(details, BorderLayout.CENTER);
        content.add(body, BorderLayout.CENTER);
        page.add(content, BorderLayout.CENTER);
        setContentPane(page); setVisible(true);
    }

    private JPanel detailCard(String number, String heading, String copy) {
        JPanel panel = UiKit.card(new BorderLayout(14, 0));
        panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(UiKit.LINE), new EmptyBorder(15, 16, 15, 16)));
        JLabel n = new JLabel(number); n.setForeground(UiKit.GOLD.darker()); n.setFont(UiKit.BODY_BOLD); n.setVerticalAlignment(SwingConstants.TOP);
        JPanel text = new JPanel(); text.setOpaque(false); text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel title = new JLabel(heading); title.setFont(UiKit.BODY_BOLD); title.setForeground(UiKit.INK);
        JLabel body = UiKit.body("<html><div style='width:330px'>" + copy + "</div></html>"); body.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        text.add(title); text.add(Box.createVerticalStrut(5)); text.add(body);
        panel.add(n, BorderLayout.WEST); panel.add(text, BorderLayout.CENTER); panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        return panel;
    }

    private void openWebsite(String address) {
        try { if (Desktop.isDesktopSupported()) Desktop.getDesktop().browse(java.net.URI.create(address)); }
        catch (java.io.IOException ex) { JOptionPane.showMessageDialog(this, "Unable to open the website: " + ex.getMessage()); }
    }
    private void loadVisitorGuide(JLabel target) {
        new SwingWorker<MuseumApiClient.VisitorGuide, Void>() {
            @Override protected MuseumApiClient.VisitorGuide doInBackground() throws Exception { return MuseumApiClient.getInstance().visitorGuide(); }
            @Override protected void done() {
                try {
                    MuseumApiClient.VisitorGuide guide = get();
                    target.setText("<html><div style='width:700px'>" + guide.description() + "  ·  " + guide.location() + "</div></html>");
                } catch (Exception ex) {
                    target.setText("Museum guide service is unavailable. Browse the official GEM website for current visitor details.");
                }
            }
        }.execute();
    }
    private void backHome() { new VisitorHomeFrame(); dispose(); }
}
