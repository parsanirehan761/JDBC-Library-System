package com.library.ui;

import com.library.model.Book;
import com.library.service.BookService;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.util.List;

public class BookPanel extends JPanel {
    private final BookService service;
    private final boolean canDelete;
    private final JTextField search = UIUtil.searchField("Title, author, ISBN");
    private final JComboBox<String> category = new JComboBox<>();
    private final JComboBox<String> availability = new JComboBox<>(new String[]{"All copies", "Available", "Unavailable"});
    private final JTable table = UIUtil.table("ID", "ISBN", "Title", "Author", "Category", "Year", "Copies", "Available", "Shelf");
    private List<Book> displayed;

    public BookPanel(BookService service, boolean canDelete) {
        super(new BorderLayout(0, 14));
        this.service = service;
        this.canDelete = canDelete;
        JPanel page = UIUtil.page("Books", "Maintain the catalogue and track copies on the shelves");
        add(page.getComponent(0), BorderLayout.NORTH);
        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        controls.setOpaque(false);
        category.addItem("All categories");
        controls.add(search);
        controls.add(category);
        controls.add(availability);
        controls.add(UIUtil.button("Search", event -> load()));
        controls.add(UIUtil.button("Add book", event -> edit(null)));
        controls.add(UIUtil.button("Edit", event -> editSelected()));
        if (this.canDelete) {
            controls.add(UIUtil.button("Delete", event -> deleteSelected()));
        }
        search.addActionListener(event -> load());
        availability.addActionListener(event -> load());
        body.add(controls, BorderLayout.NORTH);
        body.add(UIUtil.scroll(table), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
        reloadCategories();
        load();
    }

    private void reloadCategories() {
        try {
            String selected = (String) category.getSelectedItem();
            category.removeAllItems();
            category.addItem("All categories");
            for (String value : service.categories()) {
                category.addItem(value);
            }
            category.setSelectedItem(selected == null ? "All categories" : selected);
        } catch (Exception exception) {
            UIUtil.showError(this, exception);
        }
    }

    private void load() {
        try {
            displayed = service.search(search.getText(), (String) category.getSelectedItem(),
                    (String) availability.getSelectedItem());
            DefaultTableModel model = (DefaultTableModel) table.getModel();
            model.setRowCount(0);
            for (Book book : displayed) {
                model.addRow(new Object[]{book.id(), book.isbn(), book.title(), book.author(), book.category(),
                        book.publicationYear(), book.quantity(), book.availableQuantity(), book.shelfNumber()});
            }
        } catch (Exception exception) {
            UIUtil.showError(this, exception);
        }
    }

    private void editSelected() {
        Book selected = selectedBook();
        if (selected != null) {
            edit(selected);
        }
    }

    private Book selectedBook() {
        int row = table.getSelectedRow();
        if (row < 0 || displayed == null) {
            JOptionPane.showMessageDialog(this, "Select a book first.");
            return null;
        }
        return displayed.get(table.convertRowIndexToModel(row));
    }

    private void edit(Book book) {
        JTextField isbn = new JTextField(book == null ? "" : book.isbn());
        JTextField title = new JTextField(book == null ? "" : book.title());
        JTextField author = new JTextField(book == null ? "" : book.author());
        JTextField publisher = new JTextField(book == null ? "" : safe(book.publisher()));
        JTextField categoryField = new JTextField(book == null ? "" : safe(book.category()));
        JTextField year = new JTextField(book == null || book.publicationYear() == null ? "" : book.publicationYear().toString());
        JTextField quantity = new JTextField(book == null ? "1" : Integer.toString(book.quantity()));
        JTextField shelf = new JTextField(book == null ? "" : safe(book.shelfNumber()));
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        addField(form, "ISBN", isbn);
        addField(form, "Title", title);
        addField(form, "Author", author);
        addField(form, "Publisher", publisher);
        addField(form, "Category", categoryField);
        addField(form, "Publication year", year);
        addField(form, "Total copies", quantity);
        addField(form, "Shelf number", shelf);
        if (JOptionPane.showConfirmDialog(this, form, book == null ? "Add book" : "Edit book",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            int total = Integer.parseInt(quantity.getText().trim());
            Integer publicationYear = year.getText().isBlank() ? null : Integer.valueOf(year.getText().trim());
            int available = book == null ? total : 0;
            service.save(new Book(book == null ? 0 : book.id(), isbn.getText().trim(), title.getText().trim(),
                    author.getText().trim(), blankToNull(publisher.getText()), blankToNull(categoryField.getText()),
                    publicationYear, total, available, blankToNull(shelf.getText()),
                    book == null ? LocalDateTime.now() : book.createdAt()));
            reloadCategories();
            load();
        } catch (Exception exception) {
            UIUtil.showError(this, exception);
        }
    }

    private void deleteSelected() {
        Book selected = selectedBook();
        if (selected == null || JOptionPane.showConfirmDialog(this, "Delete \"" + selected.title() + "\"?",
                "Confirm deletion", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            service.delete(selected.id());
            load();
        } catch (Exception exception) {
            UIUtil.showError(this, exception);
        }
    }

    private static void addField(JPanel panel, String label, JTextField field) {
        panel.add(new JLabel(label));
        panel.add(field);
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    private static String blankToNull(String value) {
        return value.isBlank() ? null : value.trim();
    }
}
