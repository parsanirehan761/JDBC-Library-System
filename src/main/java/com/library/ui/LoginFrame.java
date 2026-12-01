package com.library.ui;

import com.library.dao.impl.UserDAOImpl;
import com.library.model.User;
import com.library.service.AuthService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.SwingConstants;

public class LoginFrame extends JFrame {
    private final AuthService authService = new AuthService(new UserDAOImpl());
    private final JTextField username = new JTextField(22);
    private final JPasswordField password = new JPasswordField(22);

    public LoginFrame() {
        super("Library Desk | Sign in");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(470, 510);
        setResizable(false);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UIUtil.CANVAS);

        JPanel brand = new JPanel(new BorderLayout());
        brand.setBackground(UIUtil.NAVY);
        brand.setBorder(BorderFactory.createEmptyBorder(28, 34, 28, 34));
        JLabel name = new JLabel("LIBRARY DESK");
        name.setForeground(Color.WHITE);
        name.setFont(new Font("Segoe UI", Font.BOLD, 24));
        name.setIconTextGap(12);
        JLabel tagline = new JLabel("A calm space to manage your collection");
        tagline.setForeground(new Color(209, 219, 233));
        tagline.setBorder(BorderFactory.createEmptyBorder(7, 0, 0, 0));
        brand.add(name, BorderLayout.NORTH);
        brand.add(tagline, BorderLayout.CENTER);
        add(brand, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UIUtil.CANVAS);
        form.setBorder(BorderFactory.createEmptyBorder(25, 38, 30, 38));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(5, 0, 9, 0);
        JLabel heading = new JLabel("Welcome back");
        heading.setForeground(UIUtil.NAVY);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 20));
        form.add(heading, c);
        c.gridy++;
        JLabel userLabel = new JLabel("Username");
        form.add(userLabel, c);
        c.gridy++;
        form.add(username, c);
        UIUtil.styleField(username);
        c.gridy++;
        c.insets = new Insets(15, 0, 9, 0);
        form.add(new JLabel("Password"), c);
        c.gridy++;
        c.insets = new Insets(5, 0, 5, 0);
        form.add(password, c);
        UIUtil.styleField(password);
        c.gridy++;
        JCheckBox showPassword = new JCheckBox("Show password");
        showPassword.setOpaque(false);
        showPassword.addActionListener(event -> password.setEchoChar(showPassword.isSelected() ? (char) 0 : '\u2022'));
        form.add(showPassword, c);
        c.gridy++;
        c.insets = new Insets(18, 0, 5, 0);
        JButton signIn = UIUtil.button("Sign in");
        signIn.addActionListener(event -> login());
        form.add(signIn, c);
        password.addActionListener(event -> login());
        add(form, BorderLayout.CENTER);
    }

    private void login() {
        try {
            User user = authService.login(username.getText(), new String(password.getPassword()));
            if (user == null) {
                JOptionPane.showMessageDialog(this, "Username or password is incorrect.", "Sign in failed",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            dispose();
            new DashboardFrame(user).setVisible(true);
        } catch (Exception exception) {
            UIUtil.showError(this, exception);
        }
    }
}
