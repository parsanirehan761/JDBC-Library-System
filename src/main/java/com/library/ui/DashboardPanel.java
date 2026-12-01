package com.library.ui;

import com.library.model.DashboardStats;
import com.library.service.BorrowService;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;

public class DashboardPanel extends JPanel {
    public DashboardPanel(BorrowService service) {
        super(new BorderLayout(0, 18));
        setBackground(UIUtil.CANVAS);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 26, 28));
        JPanel heading = UIUtil.page("Dashboard", "Live collection and circulation overview");
        add(heading.getComponent(0), BorderLayout.NORTH);
        try {
            DashboardStats stats = service.dashboardStats();
            JPanel cards = new JPanel(new GridLayout(2, 3, 14, 14));
            cards.setOpaque(false);
            cards.add(card("TOTAL COPIES", Long.toString(stats.totalBooks()), UIUtil.BLUE));
            cards.add(card("AVAILABLE", Long.toString(stats.availableBooks()), new Color(45, 133, 104)));
            cards.add(card("ACTIVE LOANS", Long.toString(stats.issuedBooks()), UIUtil.GOLD));
            cards.add(card("ACTIVE MEMBERS", Long.toString(stats.totalMembers()), new Color(84, 106, 154)));
            cards.add(card("OVERDUE", Long.toString(stats.overdueBooks()), new Color(182, 79, 74)));
            BigDecimal collected = stats.finesCollected() == null ? BigDecimal.ZERO : stats.finesCollected();
            cards.add(card("FINES COLLECTED", "₹" + collected.toPlainString(), new Color(106, 92, 136)));
            add(cards, BorderLayout.CENTER);

            JPanel lower = new JPanel(new GridLayout(2, 2, 14, 12));
            lower.setOpaque(false);
            JTable recent = UIUtil.table("Recently added", "Author", "Category", "Added");
            for (String[] row : service.recentBooks(6)) {
                ((DefaultTableModel) recent.getModel()).addRow(row);
            }
            JTable monthly = UIUtil.table("Month", "Borrowings");
            for (String[] row : service.monthlyBorrowing(6)) {
                ((DefaultTableModel) monthly.getModel()).addRow(row);
            }
            JTable loans = UIUtil.table("Member", "Book", "Status", "Due");
            for (String[] row : service.recentTransactions(6)) {
                ((DefaultTableModel) loans.getModel()).addRow(row);
            }
            JTable popular = UIUtil.table("Most borrowed", "Author", "Loans");
            for (String[] row : service.mostBorrowedBooks(6)) {
                ((DefaultTableModel) popular.getModel()).addRow(row);
            }
            lower.add(UIUtil.scroll(recent));
            lower.add(UIUtil.scroll(loans));
            lower.add(UIUtil.scroll(monthly));
            lower.add(UIUtil.scroll(popular));
            add(lower, BorderLayout.SOUTH);
        } catch (Exception exception) {
            add(errorCard("Dashboard data could not be loaded: " + exception.getMessage()), BorderLayout.CENTER);
            System.getLogger(getClass().getName()).log(System.Logger.Level.ERROR, "Could not load dashboard", exception);
        }
    }

    private JPanel card(String title, String value, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                BorderFactory.createEmptyBorder(15, 16, 15, 16)));
        JLabel heading = new JLabel(title);
        heading.setForeground(new Color(111, 121, 136));
        heading.setFont(new Font("SansSerif", Font.BOLD, 11));
        JLabel metric = new JLabel(value);
        metric.setForeground(UIUtil.NAVY);
        metric.setFont(new Font("SansSerif", Font.BOLD, 27));
        card.add(heading, BorderLayout.NORTH);
        card.add(metric, BorderLayout.CENTER);
        return card;
    }

    private JPanel errorCard(String message) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        card.add(new JLabel(message), BorderLayout.NORTH);
        return card;
    }
}
