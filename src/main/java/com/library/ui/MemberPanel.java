package com.library.ui;

import com.library.model.Member;
import com.library.service.MemberService;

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
import java.time.LocalDate;
import java.util.List;

public class MemberPanel extends JPanel {
    private final MemberService service;
    private final boolean canDelete;
    private final JTextField search = UIUtil.searchField("Name, email, phone");
    private final JTable table = UIUtil.table("ID", "Name", "Email", "Phone", "Address", "Registered", "Status");
    private List<Member> displayed;

    public MemberPanel(MemberService service, boolean canDelete) {
        super(new BorderLayout(0, 14));
        this.service = service;
        this.canDelete = canDelete;
        JPanel page = UIUtil.page("Members", "Manage registrations and membership status");
        add(page.getComponent(0), BorderLayout.NORTH);
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        controls.setOpaque(false);
        controls.add(search);
        controls.add(UIUtil.button("Search", event -> load()));
        controls.add(UIUtil.button("Register member", event -> edit(null)));
        controls.add(UIUtil.button("Edit", event -> editSelected()));
        if (this.canDelete) {
            controls.add(UIUtil.button("Delete", event -> deleteSelected()));
        }
        search.addActionListener(event -> load());
        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(controls, BorderLayout.NORTH);
        body.add(UIUtil.scroll(table), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);
        load();
    }

    private void load() {
        try {
            displayed = service.search(search.getText());
            DefaultTableModel model = (DefaultTableModel) table.getModel();
            model.setRowCount(0);
            for (Member member : displayed) {
                model.addRow(new Object[]{member.id(), member.fullName(), member.email(), member.phone(),
                        member.address(), member.registrationDate(), member.status()});
            }
        } catch (Exception exception) {
            UIUtil.showError(this, exception);
        }
    }

    private void editSelected() {
        Member selected = selectedMember();
        if (selected != null) {
            edit(selected);
        }
    }

    private Member selectedMember() {
        int row = table.getSelectedRow();
        if (row < 0 || displayed == null) {
            JOptionPane.showMessageDialog(this, "Select a member first.");
            return null;
        }
        return displayed.get(table.convertRowIndexToModel(row));
    }

    private void edit(Member member) {
        JTextField name = new JTextField(member == null ? "" : member.fullName());
        JTextField email = new JTextField(member == null ? "" : member.email());
        JTextField phone = new JTextField(member == null ? "" : member.phone());
        JTextField address = new JTextField(member == null || member.address() == null ? "" : member.address());
        JTextField registration = new JTextField(member == null ? LocalDate.now().toString() : member.registrationDate().toString());
        JComboBox<String> status = new JComboBox<>(new String[]{"ACTIVE", "INACTIVE"});
        if (member != null) {
            status.setSelectedItem(member.status());
        }
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        addField(form, "Full name", name);
        addField(form, "Email", email);
        addField(form, "Phone", phone);
        addField(form, "Address", address);
        addField(form, "Registration date (YYYY-MM-DD)", registration);
        addField(form, "Status", status);
        if (JOptionPane.showConfirmDialog(this, form, member == null ? "Register member" : "Edit member",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            service.save(new Member(member == null ? 0 : member.id(), name.getText().trim(), email.getText().trim(),
                    phone.getText().trim(), address.getText().isBlank() ? null : address.getText().trim(),
                    LocalDate.parse(registration.getText().trim()), (String) status.getSelectedItem()));
            load();
        } catch (Exception exception) {
            UIUtil.showError(this, exception);
        }
    }

    private void deleteSelected() {
        Member selected = selectedMember();
        if (selected == null || JOptionPane.showConfirmDialog(this, "Delete member " + selected.fullName() + "?",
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

    private static void addField(JPanel panel, String label, java.awt.Component field) {
        panel.add(new JLabel(label));
        panel.add(field);
    }
}
