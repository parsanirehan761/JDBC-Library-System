package com.library.ui;

import com.library.model.Book;
import com.library.model.BorrowTransaction;
import com.library.model.Member;
import com.library.service.BookService;
import com.library.service.BorrowService;
import com.library.service.MemberService;
import com.library.util.CSVExporter;

import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.File;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class ReportsPanel extends JPanel {
    private final BookService bookService;
    private final MemberService memberService;
    private final BorrowService borrowService;
    private final JComboBox<String> report = new JComboBox<>(new String[]{"Books", "Available books", "Members",
            "Issued loans", "Overdue loans", "Borrowing history", "Fine collection", "Monthly borrowing",
            "Most borrowed books"});
    private final JTextField from = new JTextField(10);
    private final JTextField to = new JTextField(10);
    private final JTable table = UIUtil.table("Report data");
    private List<String[]> rows = new ArrayList<>();

    public ReportsPanel(BookService bookService, MemberService memberService, BorrowService borrowService) {
        super(new BorderLayout(0, 14));
        this.bookService = bookService;
        this.memberService = memberService;
        this.borrowService = borrowService;
        JPanel page = UIUtil.page("Reports", "Live reports from your library records, ready to export");
        add(page.getComponent(0), BorderLayout.NORTH);
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        controls.setOpaque(false);
        controls.add(report);
        controls.add(new JLabel("From"));
        controls.add(from);
        controls.add(new JLabel("To"));
        controls.add(to);
        controls.add(UIUtil.button("Generate", event -> generate()));
        controls.add(UIUtil.button("Export CSV", event -> export()));
        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(controls, BorderLayout.NORTH);
        body.add(UIUtil.scroll(table), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
        generate();
    }

    private void generate() {
        try {
            LocalDate start = from.getText().isBlank() ? null : LocalDate.parse(from.getText().trim());
            LocalDate end = to.getText().isBlank() ? null : LocalDate.parse(to.getText().trim());
            if (start != null && end != null && start.isAfter(end)) {
                throw new IllegalArgumentException("Start date must not be after end date.");
            }
            String selected = (String) report.getSelectedItem();
            List<String[]> data;
            String[] headers;
            switch (selected) {
                case "Books", "Available books" -> {
                    headers = new String[]{"ID", "ISBN", "Title", "Author", "Publisher", "Category", "Year",
                            "Quantity", "Available", "Shelf", "Added"};
                    data = new ArrayList<>();
                    for (Book book : bookService.search("", null,
                            "Available books".equals(selected) ? "Available" : null)) {
                        data.add(new String[]{Integer.toString(book.id()), book.isbn(), book.title(), book.author(),
                                value(book.publisher()), value(book.category()), value(book.publicationYear()),
                                Integer.toString(book.quantity()), Integer.toString(book.availableQuantity()),
                                value(book.shelfNumber()), book.createdAt().toLocalDate().toString()});
                    }
                }
                case "Members" -> {
                    headers = new String[]{"ID", "Name", "Email", "Phone", "Address", "Registration date", "Status"};
                    data = new ArrayList<>();
                    for (Member member : memberService.search("")) {
                        data.add(new String[]{Integer.toString(member.id()), member.fullName(), member.email(), member.phone(),
                                value(member.address()), member.registrationDate().toString(), member.status()});
                    }
                }
                case "Fine collection" -> {
                    headers = new String[]{"Transaction ID", "Member", "Book", "Amount", "Payment date", "Method"};
                    data = borrowService.finePayments(start, end);
                }
                case "Most borrowed books" -> {
                    headers = new String[]{"Book", "Author", "Borrow count"};
                    data = borrowService.mostBorrowedBooks(1000);
                }
                case "Monthly borrowing" -> {
                    headers = new String[]{"Month", "Borrow count"};
                    List<BorrowTransaction> transactions = borrowService.transactions("", "All statuses", start, end);
                    Map<String, Integer> counts = new TreeMap<>();
                    for (BorrowTransaction transaction : transactions) {
                        counts.merge(transaction.issueDate().withDayOfMonth(1).toString().substring(0, 7), 1, Integer::sum);
                    }
                    data = new ArrayList<>();
                    counts.forEach((month, count) -> data.add(new String[]{month, Integer.toString(count)}));
                }
                default -> {
                    String statusFilter = switch (selected) {
                        case "Issued loans" -> "ISSUED";
                        case "Overdue loans" -> "OVERDUE";
                        default -> "All statuses";
                    };
                    headers = new String[]{"ID", "Member", "Email", "Phone", "Book", "Issue date", "Due date",
                            "Return date", "Fine", "Paid", "Status"};
                    data = transactionRows(borrowService.transactions("", statusFilter, start, end));
                }
            }
            rows = new ArrayList<>();
            rows.add(headers);
            rows.addAll(data);
            DefaultTableModel model = new DefaultTableModel(headers, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            for (String[] row : data) {
                model.addRow(row);
            }
            table.setModel(model);
            table.setRowHeight(26);
        } catch (Exception exception) {
            UIUtil.showError(this, exception);
        }
    }

    private void export() {
        if (rows.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Generate a report before exporting.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("library-report.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path path = chooser.getSelectedFile().toPath();
        try {
            CSVExporter.write(path, rows);
            JOptionPane.showMessageDialog(this, "Report exported to " + path.toAbsolutePath());
        } catch (Exception exception) {
            UIUtil.showError(this, exception);
        }
    }

    private static List<String[]> transactionRows(List<BorrowTransaction> transactions) {
        List<String[]> data = new ArrayList<>();
        for (BorrowTransaction transaction : transactions) {
            data.add(new String[]{Long.toString(transaction.id()), transaction.memberName(), transaction.memberEmail(),
                    transaction.memberPhone(), transaction.bookTitle(), transaction.issueDate().toString(),
                    transaction.dueDate().toString(), value(transaction.returnDate()), transaction.fineAmount().toPlainString(),
                    transaction.finePaid() ? "Yes" : "No", transaction.status()});
        }
        return data;
    }

    private static String value(Object value) {
        return value == null ? "" : value.toString();
    }
}
