package cafe;

import javax.swing.*;

/**
 * Application entry point — launches the Food and Order Management System.
 * Sets Nimbus Look & Feel for a modern appearance, then opens the Login screen.
 *
 * @author DELL
 */
public class Cafe {

    public static void main(String[] args) {
        // Set Nimbus Look & Feel
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // Fall back to system L&F
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
        }

        // Nimbus color overrides for cafe theme
        UIManager.put("control", new java.awt.Color(255, 248, 240));
        UIManager.put("nimbusBase", new java.awt.Color(62, 39, 35));
        UIManager.put("nimbusFocus", new java.awt.Color(255, 204, 128));
        UIManager.put("nimbusSelectionBackground", new java.awt.Color(93, 64, 55));
        UIManager.put("nimbusSelectedText", java.awt.Color.WHITE);

        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}
