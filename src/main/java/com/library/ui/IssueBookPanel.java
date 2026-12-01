package com.library.ui;

import com.library.model.Book;
import com.library.model.Member;
import com.library.service.BookService;
import com.library.service.BorrowService;
import com.library.service.MemberService;

import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;

public class IssueBookPanel extends JPanel {
    private final BookService bookService;
    private final MemberService memberService;
    private final BorrowService borrowService;
    private final JComboBox<MemberOption> members = new JComboBox<>();
    private final JComboBox<BookOption> books = new JComboBox<>();
    private final JTextField issueDate = new JTextField(LocalDate.now().toString(), 12);

    public IssueBookPanel(BookService bookService, MemberService memberService, BorrowService borrowService) {
        super(new BorderLayout(0, 14));
        this.bookService = bookService;
        this.memberService = memberService;
        this.borrowService = borrowService;
        JPanel page = UIUtil.page("Issue a book", "Issue an available copy to an active member");
        add(page.getComponent(0), BorderLayout.NORTH);
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(java.awt.Color.WHITE);
        form.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 26, 24, 26));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(10, 8, 10, 8);
        addRow(form, c, "Member", members);
        addRow(form, c, "Available book", books);
        addRow(form, c, "Issue date (YYYY-MM-DD)", issueDate);
        JLabel due = new JLabel("Due date is automatically set 14 days after issue.");
        due.setForeground(new java.awt.Color(100, 112, 128));
        c.gridx = 1;
        c.gridy++;
        form.add(due, c);
        JButtonWithAction issueButton = new JButtonWithAction();
        c.gridx = 1;
        c.gridy++;
        form.add(issueButton.button, c);
        JPanel wrap = new JPanel(new FlowLayout(FlowLayout.LEFT));
        wrap.setOpaque(false);
        wrap.add(form);
        add(wrap, BorderLayout.CENTER);
        configureRenderers();
        issueButton.button.addActionListener(event -> issue());
        refreshChoices();
    }

    private void configureRenderers() {
        members.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(javax.swing.JList<?> list, Object value, int index,
                                                           boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                setText(value == null ? "" : value.toString());
                return this;
            }
        });
        books.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(javax.swing.JList<?> list, Object value, int index,
                                                           boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                setText(value == null ? "" : value.toString());
                return this;
            }
        });
    }

    private void refreshChoices() {
        try {
            members.removeAllItems();
            for (Member member : memberService.search("")) {
                if ("ACTIVE".equals(member.status())) {
                    members.addItem(new MemberOption(member.id(), member.fullName(), member.email()));
                }
            }
            books.removeAllItems();
            for (Book book : bookService.search("", null, "Available")) {
                books.addItem(new BookOption(book.id(), book.title(), book.author(), book.availableQuantity()));
            }
        } catch (Exception exception) {
            UIUtil.showError(this, exception);
        }
    }

    private void issue() {
        MemberOption member = (MemberOption) members.getSelectedItem();
        BookOption book = (BookOption) books.getSelectedItem();
        if (member == null || book == null) {
            JOptionPane.showMessageDialog(this, "Add an active member and an available book before issuing.");
            return;
        }
        try {
            borrowService.issue(member.id(), book.id(), LocalDate.parse(issueDate.getText().trim()));
            JOptionPane.showMessageDialog(this, "Issued \"" + book.title() + "\" to " + member.name() + ".");
            refreshChoices();
        } catch (Exception exception) {
            UIUtil.showError(this, exception);
        }
    }

    private static void addRow(JPanel panel, GridBagConstraints c, String label, Component field) {
        c.gridx = 0;
        panel.add(new JLabel(label), c);
        c.gridx = 1;
        c.gridy++;
        panel.add(field, c);
        c.gridx = 0;
        c.gridy++;
    }

    private record MemberOption(int id, String name, String email) {
        @Override
        public String toString() {
            return name + " · " + email;
        }
    }

    private record BookOption(int id, String title, String author, int available) {
        @Override
        public String toString() {
            return title + " — " + author + " (" + available + " available)";
        }
    }

    private static final class JButtonWithAction {
        private final javax.swing.JButton button = UIUtil.button("Confirm issue");
    }
}
