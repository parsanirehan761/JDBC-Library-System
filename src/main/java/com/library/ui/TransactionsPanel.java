package com.library.ui;

import com.library.model.BorrowTransaction;
import com.library.service.BorrowService;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.List;

public class TransactionsPanel extends JPanel {
    private final BorrowService service;
    private final boolean overdueOnly;
    private final JTextField search = UIUtil.searchField("Loan ID, member or book");
    private final JTextField from = new JTextField(10);
    private final JTextField to = new JTextField(10);
    private final JComboBox<String> status = new JComboBox<>(new String[]{"All statuses", "ISSUED", "OVERDUE", "RETURNED"});
    private final JComboBox<String> overdueDuration = new JComboBox<>(new String[]{"Any duration", "1-7 days", "8-30 days", "31+ days"});
    private final JTable table = UIUtil.table("Loan ID", "Member", "Email", "Phone", "Book", "Issue date", "Due date",
            "Return date", "Fine", "Paid", "Status");
    private List<BorrowTransaction> displayed;

    public TransactionsPanel(BorrowService service, boolean overdueOnly) {
        super(new BorderLayout(0, 14));
        this.service = service;
        this.overdueOnly = overdueOnly;
        JPanel page = UIUtil.page(overdueOnly ? "Overdue books" : "Borrowing history",
                overdueOnly ? "Identify overdue loans and follow up on fines" : "Search all issued and returned transactions");
        add(page.getComponent(0), BorderLayout.NORTH);
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        controls.setOpaque(false);
        controls.add(search);
        controls.add(new JLabel("From"));
        controls.add(from);
        controls.add(new JLabel("To"));
        controls.add(to);
        if (!overdueOnly) {
            controls.add(status);
        } else {
            controls.add(overdueDuration);
        }
        controls.add(UIUtil.button("Apply filters", event -> load()));
        if (!overdueOnly) {
            controls.add(UIUtil.button("Record fine payment", event -> payFine()));
        }
        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(controls, BorderLayout.NORTH);
        body.add(UIUtil.scroll(table), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
        search.addActionListener(event -> load());
        load();
    }

    private void load() {
        try {
            LocalDate start = from.getText().isBlank() ? null : LocalDate.parse(from.getText().trim());
            LocalDate end = to.getText().isBlank() ? null : LocalDate.parse(to.getText().trim());
            String selectedStatus = overdueOnly ? "OVERDUE" : (String) status.getSelectedItem();
            displayed = service.transactions(search.getText(), selectedStatus, start, end);
            if (overdueOnly && !"Any duration".equals(overdueDuration.getSelectedItem())) {
                displayed.removeIf(transaction -> !matchesDuration(
                        java.time.temporal.ChronoUnit.DAYS.between(transaction.dueDate(), LocalDate.now()),
                        (String) overdueDuration.getSelectedItem()));
            }
            DefaultTableModel model = (DefaultTableModel) table.getModel();
            model.setRowCount(0);
            for (BorrowTransaction transaction : displayed) {
                java.math.BigDecimal fine = transaction.fineAmount();
                if (overdueOnly && "OVERDUE".equals(transaction.status())) {
                    fine = BorrowService.calculateFine(transaction.dueDate(), LocalDate.now());
                }
                model.addRow(new Object[]{transaction.id(), transaction.memberName(), transaction.memberEmail(),
                        transaction.memberPhone(), transaction.bookTitle(), transaction.issueDate(), transaction.dueDate(), transaction.returnDate(),
                        fine, transaction.finePaid() ? "Yes" : "No", transaction.status()});
            }
        } catch (Exception exception) {
            UIUtil.showError(this, exception);
        }
    }

    private static boolean matchesDuration(long days, String selected) {
        return switch (selected) {
            case "1-7 days" -> days >= 1 && days <= 7;
            case "8-30 days" -> days >= 8 && days <= 30;
            case "31+ days" -> days >= 31;
            default -> true;
        };
    }

    private void payFine() {
        int row = table.getSelectedRow();
        if (row < 0 || displayed == null) {
            JOptionPane.showMessageDialog(this, "Select a returned loan with an outstanding fine.");
            return;
        }
        BorrowTransaction transaction = displayed.get(table.convertRowIndexToModel(row));
        if (!"RETURNED".equals(transaction.status()) || transaction.finePaid()
                || transaction.fineAmount() == null || transaction.fineAmount().signum() <= 0) {
            JOptionPane.showMessageDialog(this, "Fine payment can be recorded after return when a fine is due.");
            return;
        }
        String[] methods = {"Cash", "Card", "Bank transfer", "Other"};
        String method = (String) JOptionPane.showInputDialog(this, "Select payment method:",
                "Record fine payment", JOptionPane.QUESTION_MESSAGE, null, methods, methods[0]);
        if (method == null) {
            return;
        }
        try {
            service.payFine(transaction.id(), method);
            JOptionPane.showMessageDialog(this, "Payment recorded.");
            load();
        } catch (Exception exception) {
            UIUtil.showError(this, exception);
        }
    }
}
