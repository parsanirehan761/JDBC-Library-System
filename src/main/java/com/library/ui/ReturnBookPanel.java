package com.library.ui;

import com.library.model.BorrowTransaction;
import com.library.service.BorrowService;

import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

public class ReturnBookPanel extends JPanel {
    private final BorrowService service;
    private final JTable table = UIUtil.table("Loan ID", "Member", "Book", "Issued", "Due", "Status");
    private List<BorrowTransaction> active;

    public ReturnBookPanel(BorrowService service) {
        super(new BorderLayout(0, 14));
        this.service = service;
        JPanel page = UIUtil.page("Return a book", "Review active loans and process a return");
        add(page.getComponent(0), BorderLayout.NORTH);
        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        actions.add(UIUtil.button("Refresh", event -> load()));
        actions.add(UIUtil.button("Return selected", event -> returnSelected()));
        body.add(actions, BorderLayout.NORTH);
        body.add(UIUtil.scroll(table), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
        load();
    }

    private void load() {
        try {
            active = service.transactions("", "ISSUED", null, null);
            List<BorrowTransaction> overdue = service.transactions("", "OVERDUE", null, null);
            active.addAll(overdue);
            active.sort((a, b) -> a.dueDate().compareTo(b.dueDate()));
            DefaultTableModel model = (DefaultTableModel) table.getModel();
            model.setRowCount(0);
            for (BorrowTransaction transaction : active) {
                model.addRow(new Object[]{transaction.id(), transaction.memberName(), transaction.bookTitle(),
                        transaction.issueDate(), transaction.dueDate(), transaction.status()});
            }
        } catch (Exception exception) {
            UIUtil.showError(this, exception);
        }
    }

    private void returnSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || active == null) {
            JOptionPane.showMessageDialog(this, "Select an active loan first.");
            return;
        }
        BorrowTransaction transaction = active.get(table.convertRowIndexToModel(row));
        if (JOptionPane.showConfirmDialog(this, "Confirm return of \"" + transaction.bookTitle()
                + "\" from " + transaction.memberName() + " today?", "Confirm return",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            java.math.BigDecimal fine = service.returnBook(transaction.id(), java.time.LocalDate.now());
            JOptionPane.showMessageDialog(this, fine.signum() > 0
                    ? "Book returned. Fine due: ₹" + fine.toPlainString()
                    : "Book returned. No fine is due.");
            load();
        } catch (Exception exception) {
            UIUtil.showError(this, exception);
        }
    }
}
