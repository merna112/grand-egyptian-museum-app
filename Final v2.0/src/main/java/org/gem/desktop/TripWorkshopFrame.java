package org.gem.desktop;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.net.URI;

/** Tour and workshop discovery page. */
public class TripWorkshopFrame extends JFrame {
    private static final String TRIP_WEBSITE_URL = "https://visit-gem.com/en/tours";
    private final javax.swing.Timer timer;
    private int currentImageIndex;

    public TripWorkshopFrame() {
        UiKit.open(this, "Tours & workshops | Grand Egyptian Museum", 1120, 760);
        JPanel page = UiKit.page();
        page.add(UiKit.header("Tours & workshops", () -> backHome()), BorderLayout.NORTH);
        JPanel content = UiKit.content();
        JPanel intro = new JPanel(); intro.setOpaque(false); intro.setLayout(new BoxLayout(intro, BoxLayout.Y_AXIS));
        intro.add(UiKit.eyebrow("Experiences at GEM")); intro.add(Box.createVerticalStrut(8));
        intro.add(UiKit.title("Make your visit your own.")); intro.add(Box.createVerticalStrut(8));
        intro.add(UiKit.body("Explore guided tours and visitor experiences from the official GEM programme."));
        content.add(intro, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(20, 0)); center.setOpaque(false); center.setBorder(new EmptyBorder(24, 0, 0, 0));
        JPanel banner = new JPanel(new BorderLayout()) {
            private final Image[] images = {
                    UiKit.loadImage("gem-pyramid-view.jpg"),
                    UiKit.loadImage("gem-facade.jpg")
            };
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                UiKit.drawCover(g, images[currentImageIndex], getWidth(), getHeight());
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, new Color(12, 24, 37, 225), getWidth(), 0, new Color(12, 24, 37, 20)));
                g2.fillRect(0, 0, getWidth(), getHeight()); g2.dispose();
            }
        };
        banner.setPreferredSize(new Dimension(650, 420));
        banner.setBorder(new EmptyBorder(28, 30, 28, 30));
        JPanel copy = new JPanel(); copy.setOpaque(false); copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));
        JLabel label = new JLabel("CURATED EXPERIENCES"); label.setForeground(UiKit.GOLD_LIGHT); label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        JLabel heading = new JLabel("Step into\nthe story."); heading.setText("Step into the story."); heading.setForeground(Color.WHITE); heading.setFont(new Font("Segoe UI", Font.BOLD, 34));
        JLabel detail = new JLabel("<html>Discover guided experiences<br>for every kind of visitor.</html>"); detail.setForeground(new Color(238, 240, 242)); detail.setFont(UiKit.BODY);
        copy.add(label); copy.add(Box.createVerticalStrut(13)); copy.add(heading); copy.add(Box.createVerticalStrut(10)); copy.add(detail);
        banner.add(copy, BorderLayout.SOUTH);
        banner.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        banner.addMouseListener(new java.awt.event.MouseAdapter() { @Override public void mouseClicked(java.awt.event.MouseEvent e) { openTours(); } });
        center.add(banner, BorderLayout.CENTER);

        JPanel side = UiKit.card(new BorderLayout(0, 16)); side.setPreferredSize(new Dimension(300, 420));
        JPanel sideIntro = new JPanel(); sideIntro.setOpaque(false); sideIntro.setLayout(new BoxLayout(sideIntro, BoxLayout.Y_AXIS));
        sideIntro.add(UiKit.eyebrow("Start planning")); sideIntro.add(Box.createVerticalStrut(9));
        JLabel sideTitle = UiKit.title("Tours &\nworkshops"); sideTitle.setFont(new Font("Segoe UI", Font.BOLD, 25)); sideIntro.add(sideTitle);
        sideIntro.add(Box.createVerticalStrut(12)); sideIntro.add(UiKit.body("Schedules and availability are managed by the museum."));
        side.add(sideIntro, BorderLayout.NORTH);
        JPanel benefits = new JPanel(); benefits.setOpaque(false); benefits.setLayout(new BoxLayout(benefits, BoxLayout.Y_AXIS));
        benefits.add(detailLine("Loading experiences from museum API…"));
        loadExperiences(benefits);
        side.add(benefits, BorderLayout.CENTER);
        JButton browse = UiKit.primaryButton("Browse official tours"); browse.addActionListener(e -> openTours()); side.add(browse, BorderLayout.SOUTH);
        center.add(side, BorderLayout.EAST);
        content.add(center, BorderLayout.CENTER);
        JLabel note = UiKit.body("Banner images rotate automatically  ·  Select the banner or button to visit the official tour page");
        note.setBorder(new EmptyBorder(14, 0, 0, 0)); content.add(note, BorderLayout.SOUTH);
        page.add(content, BorderLayout.CENTER); setContentPane(page);

        timer = new javax.swing.Timer(4500, e -> { currentImageIndex = (currentImageIndex + 1) % 2; banner.repaint(); });
        timer.start();
        addWindowListener(new java.awt.event.WindowAdapter() { @Override public void windowClosed(java.awt.event.WindowEvent e) { timer.stop(); } @Override public void windowClosing(java.awt.event.WindowEvent e) { timer.stop(); } });
        setVisible(true);
    }

    private JLabel detailLine(String text) {
        JLabel line = new JLabel("<html><div style='width:230px'>•  " + text + "</div></html>"); line.setForeground(UiKit.INK); line.setFont(UiKit.BODY); line.setAlignmentX(Component.LEFT_ALIGNMENT); return line;
    }
    private void loadExperiences(JPanel target) {
        new SwingWorker<java.util.List<MuseumApiClient.Experience>, Void>() {
            @Override protected java.util.List<MuseumApiClient.Experience> doInBackground() throws Exception { return MuseumApiClient.getInstance().experiences(); }
            @Override protected void done() {
                target.removeAll();
                try {
                    for (MuseumApiClient.Experience experience : get()) {
                        target.add(detailLine("<b>" + experience.title() + "</b><br>" + experience.description()));
                        target.add(Box.createVerticalStrut(12));
                    }
                } catch (Exception ex) {
                    target.add(detailLine("Museum API is unavailable. Check the official website for current tours."));
                }
                target.revalidate(); target.repaint();
            }
        }.execute();
    }
    private void openTours() {
        try { if (Desktop.isDesktopSupported()) Desktop.getDesktop().browse(new URI(TRIP_WEBSITE_URL)); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, "Unable to open the tour page: " + ex.getMessage()); }
    }
    private void backHome() { new VisitorHomeFrame(); dispose(); }
}
