package com.library.ui;

import com.library.model.User;
import com.library.service.AuthService;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import java.awt.BorderLayout;
import java.awt.GridLayout;

public class SettingsPanel extends JPanel {
    public SettingsPanel(User user, AuthService authService) {
        super(new BorderLayout(0, 14));
        JPanel page = UIUtil.page("Settings", "Update the password for " + user.username());
        add(page.getComponent(0), BorderLayout.NORTH);
        JPanel form = new JPanel(new GridLayout(0, 2, 10, 12));
        form.setBackground(java.awt.Color.WHITE);
        form.setBorder(javax.swing.BorderFactory.createEmptyBorder(22, 24, 22, 24));
        JPasswordField current = new JPasswordField(24);
        JPasswordField next = new JPasswordField(24);
        JPasswordField confirm = new JPasswordField(24);
        form.add(new JLabel("Current password"));
        form.add(current);
        form.add(new JLabel("New password (at least 10 characters)"));
        form.add(next);
        form.add(new JLabel("Confirm new password"));
        form.add(confirm);
        JButton save = UIUtil.button("Change password");
        form.add(new JLabel());
        form.add(save);
        save.addActionListener(event -> {
            if (!java.util.Arrays.equals(next.getPassword(), confirm.getPassword())) {
                JOptionPane.showMessageDialog(this, "The new password and confirmation do not match.",
                        "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                authService.changePassword(user, new String(current.getPassword()), new String(next.getPassword()));
                current.setText("");
                next.setText("");
                confirm.setText("");
                JOptionPane.showMessageDialog(this, "Password updated successfully.");
            } catch (Exception exception) {
                UIUtil.showError(this, exception);
            }
        });
        JPanel settings = new JPanel(new java.awt.GridLayout(0, 1, 0, 18));
        settings.setOpaque(false);
        settings.add(form);
        if ("ADMIN".equals(user.role())) {
            JPanel librarian = new JPanel(new GridLayout(0, 2, 10, 12));
            librarian.setBackground(java.awt.Color.WHITE);
            librarian.setBorder(javax.swing.BorderFactory.createCompoundBorder(
                    javax.swing.BorderFactory.createTitledBorder("Librarian access"),
                    javax.swing.BorderFactory.createEmptyBorder(12, 14, 14, 14)));
            javax.swing.JTextField username = new javax.swing.JTextField(24);
            JPasswordField password = new JPasswordField(24);
            librarian.add(new JLabel("New librarian username"));
            librarian.add(username);
            librarian.add(new JLabel("Initial password (10+ characters)"));
            librarian.add(password);
            JButton create = UIUtil.button("Create librarian");
            librarian.add(new JLabel());
            librarian.add(create);
            create.addActionListener(event -> {
                try {
                    authService.createLibrarian(user, username.getText(), new String(password.getPassword()));
                    username.setText("");
                    password.setText("");
                    JOptionPane.showMessageDialog(this, "Librarian account created.");
                } catch (Exception exception) {
                    UIUtil.showError(this, exception);
                }
            });
            settings.add(librarian);
        }
        add(settings, BorderLayout.CENTER);
    }
}
