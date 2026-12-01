package com.library;

import com.library.ui.LoginFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Color;
import java.awt.Font;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception exception) {
            System.getLogger(Main.class.getName()).log(System.Logger.Level.WARNING,
                    "Could not apply the operating-system look and feel", exception);
        }
        UIManager.put("Panel.background", new Color(247, 249, 253));
        UIManager.put("Label.font", new Font("Segoe UI", Font.PLAIN, 13));
        UIManager.put("Button.font", new Font("Segoe UI", Font.BOLD, 12));
        UIManager.put("TextField.font", new Font("Segoe UI", Font.PLAIN, 13));
        UIManager.put("PasswordField.font", new Font("Segoe UI", Font.PLAIN, 13));
        UIManager.put("ToolTip.background", new Color(24, 39, 74));
        UIManager.put("ToolTip.foreground", Color.WHITE);
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
