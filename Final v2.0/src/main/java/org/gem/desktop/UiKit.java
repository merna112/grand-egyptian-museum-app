package org.gem.desktop;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Shared visual language for the desktop client. */
public final class UiKit {
    public static final Color NAVY = new Color(19, 34, 50);
    public static final Color NAVY_LIGHT = new Color(31, 51, 70);
    public static final Color GOLD = new Color(199, 156, 83);
    public static final Color GOLD_LIGHT = new Color(234, 216, 183);
    public static final Color PAPER = new Color(248, 247, 244);
    public static final Color WHITE = Color.WHITE;
    public static final Color INK = new Color(38, 47, 56);
    public static final Color MUTED = new Color(111, 120, 128);
    public static final Color LINE = new Color(226, 228, 229);
    public static final Font BODY = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font BODY_BOLD = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font TITLE = new Font("Segoe UI", Font.BOLD, 30);
    public static final Font DISPLAY = new Font("Segoe UI", Font.BOLD, 39);

    private UiKit() { }

    public static void initialize() {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception ignored) { }
        UIManager.put("Label.font", BODY);
        UIManager.put("Button.font", BODY_BOLD);
        UIManager.put("TextField.font", BODY);
        UIManager.put("PasswordField.font", BODY);
        UIManager.put("ComboBox.font", BODY);
        UIManager.put("OptionPane.messageFont", BODY);
        UIManager.put("OptionPane.buttonFont", BODY_BOLD);
    }

    public static JPanel page() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(PAPER);
        return panel;
    }

    public static JPanel header(String section, Runnable homeAction) {
        JPanel header = new JPanel(new BorderLayout(24, 0));
        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(15, 30, 15, 30));

        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brand.setOpaque(false);
        JLabel mark = new JLabel("G");
        mark.setOpaque(true);
        mark.setBackground(GOLD);
        mark.setForeground(NAVY);
        mark.setFont(new Font("Georgia", Font.BOLD, 22));
        mark.setHorizontalAlignment(SwingConstants.CENTER);
        mark.setPreferredSize(new Dimension(40, 40));
        JLabel name = new JLabel("GRAND EGYPTIAN MUSEUM");
        name.setForeground(WHITE);
        name.setFont(new Font("Segoe UI", Font.BOLD, 14));
        brand.add(mark);
        brand.add(name);

        JPanel nav = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        nav.setOpaque(false);
        if (homeAction != null) {
            JButton home = navButton("Home", homeAction);
            nav.add(home);
            JButton current = navButton(section, () -> { });
            current.setForeground(GOLD_LIGHT);
            nav.add(current);
        } else {
            JLabel current = new JLabel(section);
            current.setForeground(GOLD_LIGHT);
            current.setFont(BODY_BOLD);
            current.setBorder(new EmptyBorder(8, 10, 8, 10));
            nav.add(current);
        }
        header.add(brand, BorderLayout.WEST);
        header.add(nav, BorderLayout.EAST);
        return header;
    }

    private static JButton navButton(String text, Runnable action) {
        JButton button = new JButton(text);
        button.setForeground(new Color(226, 231, 235));
        button.setBackground(NAVY);
        button.setBorder(new EmptyBorder(8, 12, 8, 12));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(e -> action.run());
        return button;
    }

    public static JPanel content() {
        JPanel content = new JPanel(new BorderLayout());
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(30, 42, 34, 42));
        return content;
    }

    public static JPanel card(LayoutManager layout) {
        JPanel card = new JPanel(layout);
        card.setBackground(WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE, 1), new EmptyBorder(22, 24, 22, 24)));
        return card;
    }

    public static JLabel eyebrow(String text) {
        JLabel label = new JLabel(text.toUpperCase());
        label.setForeground(GOLD.darker());
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));
        return label;
    }

    public static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(INK);
        label.setFont(TITLE);
        return label;
    }

    public static JLabel body(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(MUTED);
        label.setFont(BODY);
        return label;
    }

    public static JButton primaryButton(String text) { return styledButton(text, true); }
    public static JButton secondaryButton(String text) { return styledButton(text, false); }

    private static JButton styledButton(String text, boolean primary) {
        JButton button = new JButton(text);
        button.setFont(BODY_BOLD);
        button.setForeground(primary ? WHITE : NAVY);
        button.setBackground(primary ? NAVY : WHITE);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(primary ? NAVY : LINE), new EmptyBorder(10, 18, 10, 18)));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
        return button;
    }

    public static JTextField textField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(BODY);
        field.setForeground(INK);
        field.setBackground(WHITE);
        field.setCaretColor(GOLD);
        field.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE), new EmptyBorder(11, 12, 11, 12)));
        return field;
    }

    public static JPasswordField passwordField(int columns) {
        JPasswordField field = new JPasswordField(columns);
        field.setFont(BODY);
        field.setForeground(INK);
        field.setBackground(WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE), new EmptyBorder(11, 12, 11, 12)));
        return field;
    }

    public static JLabel formLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(INK);
        label.setFont(BODY_BOLD);
        return label;
    }

    public static void open(JFrame frame, String title, int width, int height) {
        frame.setTitle(title);
        frame.setSize(width, height);
        frame.setMinimumSize(new Dimension(760, 560));
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    public static JPanel imagePanel(String fileName, int width, int height) {
        Image image = loadImage(fileName);
        JPanel panel = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawCover(g, image, getWidth(), getHeight());
            }
        };
        panel.setPreferredSize(new Dimension(width, height));
        panel.setMinimumSize(new Dimension(200, 150));
        return panel;
    }

    public static Image loadImage(String fileName) {
        java.net.URL resource = UiKit.class.getResource("/images/" + fileName);
        if (resource == null) {
            throw new IllegalArgumentException("Missing image resource: /images/" + fileName);
        }
        return new ImageIcon(resource).getImage();
    }

    public static void drawCover(Graphics graphics, Image image, int width, int height) {
        int imageWidth = image.getWidth(null);
        int imageHeight = image.getHeight(null);
        if (imageWidth <= 0 || imageHeight <= 0 || width <= 0 || height <= 0) return;

        double scale = Math.max((double) width / imageWidth, (double) height / imageHeight);
        int scaledWidth = (int) Math.ceil(imageWidth * scale);
        int scaledHeight = (int) Math.ceil(imageHeight * scale);
        Graphics2D g2 = (Graphics2D) graphics.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.drawImage(image, (width - scaledWidth) / 2, (height - scaledHeight) / 2, scaledWidth, scaledHeight, null);
        g2.dispose();
    }
}
