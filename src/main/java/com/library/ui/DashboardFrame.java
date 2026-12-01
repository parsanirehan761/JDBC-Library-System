package com.library.ui;

import com.library.dao.impl.BookDAOImpl;
import com.library.dao.impl.BorrowDAOImpl;
import com.library.dao.impl.MemberDAOImpl;
import com.library.dao.impl.UserDAOImpl;
import com.library.model.User;
import com.library.service.AuthService;
import com.library.service.BookService;
import com.library.service.BorrowService;
import com.library.service.MemberService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.Map;

public class DashboardFrame extends JFrame {
    private final User user;
    private final JPanel content = new JPanel(new CardLayout());
    private final Map<String, JPanel> pages = new LinkedHashMap<>();
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private String activePage = "Dashboard";
    private final BookService bookService = new BookService(new BookDAOImpl());
    private final MemberService memberService = new MemberService(new MemberDAOImpl());
    private final BorrowService borrowService = new BorrowService(new BorrowDAOImpl());

    public DashboardFrame(User user) {
        super("Library Desk | " + user.username());
        this.user = user;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new java.awt.Dimension(1024, 680));
        setSize(1280, 820);
        setLocationRelativeTo(null);
        add(sidebar(), BorderLayout.WEST);
        content.setBackground(UIUtil.CANVAS);
        add(content, BorderLayout.CENTER);
        showPage("Dashboard");
    }

    private JPanel sidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(UIUtil.NAVY);
        sidebar.setPreferredSize(new java.awt.Dimension(225, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 12, 14, 12));
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel brand = new JLabel("LIBRARY DESK");
        brand.setForeground(Color.WHITE);
        brand.setFont(new Font("SansSerif", Font.BOLD, 19));
        brand.setBorder(BorderFactory.createEmptyBorder(0, 10, 22, 0));
        top.add(brand, BorderLayout.NORTH);
        JLabel signedIn = new JLabel("<html>" + user.username() + "<br><font color='#c8d3e2'>"
                + user.role() + "</font></html>");
        signedIn.setForeground(Color.WHITE);
        signedIn.setBorder(BorderFactory.createEmptyBorder(0, 10, 20, 0));
        top.add(signedIn, BorderLayout.CENTER);
        sidebar.add(top, BorderLayout.NORTH);

        JPanel links = new JPanel(new GridLayout(0, 1, 0, 5));
        links.setOpaque(false);
        String[] names = {"Dashboard", "Books", "Members", "Issue Books", "Return Books",
                "Borrowing History", "Overdue Books", "Reports", "Settings"};
        for (String name : names) {
            JButton button = new JButton(name);
            button.setHorizontalAlignment(JButton.LEFT);
            button.setForeground(new Color(230, 236, 245));
            button.setBackground(UIUtil.NAVY);
            button.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 8));
            button.setFocusPainted(false);
            button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
            button.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            button.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseEntered(java.awt.event.MouseEvent event) {
                    if (!name.equals(activePage)) {
                        button.setBackground(new Color(38, 57, 96));
                    }
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent event) {
                    if (!name.equals(activePage)) {
                        button.setBackground(UIUtil.NAVY);
                    }
                }
            });
            button.addActionListener(event -> showPage(name));
            navButtons.put(name, button);
            links.add(button);
        }
        sidebar.add(links, BorderLayout.CENTER);
        JButton logout = new JButton("Log out");
        logout.setHorizontalAlignment(JButton.LEFT);
        logout.setForeground(Color.WHITE);
        logout.setBackground(new Color(39, 57, 86));
        logout.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 8));
        logout.addActionListener(event -> {
            if (JOptionPane.showConfirmDialog(this, "Log out of Library Desk?", "Confirm",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                dispose();
                new LoginFrame().setVisible(true);
            }
        });
        sidebar.add(logout, BorderLayout.SOUTH);
        return sidebar;
    }

    private void showPage(String name) {
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean active = entry.getKey().equals(name);
            JButton button = entry.getValue();
            button.setBackground(active ? UIUtil.BLUE : UIUtil.NAVY);
            button.setForeground(active ? Color.WHITE : new Color(230, 236, 245));
            button.setFont(new Font("Segoe UI", active ? Font.BOLD : Font.PLAIN, 13));
        }
        activePage = name;
        JPanel existing = pages.get(name);
        if (existing != null) {
            ((CardLayout) content.getLayout()).show(content, name);
            UIUtil.animateEntry(existing);
            return;
        }
        JPanel page;
        switch (name) {
            case "Dashboard" -> page = new DashboardPanel(borrowService);
            case "Books" -> page = new BookPanel(bookService, user.role().equals("ADMIN"));
            case "Members" -> page = new MemberPanel(memberService, user.role().equals("ADMIN"));
            case "Issue Books" -> page = new IssueBookPanel(bookService, memberService, borrowService);
            case "Return Books" -> page = new ReturnBookPanel(borrowService);
            case "Borrowing History" -> page = new TransactionsPanel(borrowService, false);
            case "Overdue Books" -> page = new TransactionsPanel(borrowService, true);
            case "Reports" -> page = new ReportsPanel(bookService, memberService, borrowService);
            case "Settings" -> page = new SettingsPanel(user, new AuthService(new UserDAOImpl()));
            default -> throw new IllegalArgumentException("Unknown page: " + name);
        }
        pages.put(name, page);
        content.add(page, name);
        ((CardLayout) content.getLayout()).show(content, name);
        UIUtil.animateEntry(page);
        content.revalidate();
        content.repaint();
    }
}
