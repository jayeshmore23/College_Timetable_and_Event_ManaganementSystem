import ui.LoginFrame;

import javax.swing.*;

/**
 * Main entry point for the College Management System.
 * Sets the look-and-feel and launches the Login screen.
 */
public class Main {

    public static void main(String[] args) {
        // Set system look-and-feel for native appearance
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Fall back to default if system L&F not available
            System.out.println("Using default look-and-feel.");
        }

        // Set some global UI defaults for a cleaner look
        UIManager.put("OptionPane.messageFont", new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
        UIManager.put("OptionPane.buttonFont", new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12));

        // Launch the login screen on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            LoginFrame loginFrame = new LoginFrame();
            loginFrame.setVisible(true);
        });
    }
}
