package org.gem.desktop;

import javax.swing.SwingUtilities;

/** Default application entry point. */
public final class Main {
    private Main() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> { UiKit.initialize(); new VisitorHomeFrame(); });
    }
}
