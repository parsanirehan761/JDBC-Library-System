package com.library.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionListener;
import java.sql.SQLException;

final class UIUtil {
    static final Color NAVY = new Color(24, 39, 74);
    static final Color BLUE = new Color(67, 97, 238);
    static final Color BLUE_DARK = new Color(51, 75, 196);
    static final Color GOLD = new Color(240, 177, 78);
    static final Color CANVAS = new Color(247, 249, 253);
    static final Color INK = new Color(36, 46, 66);
    static final Color MUTED = new Color(113, 125, 145);
    static final Color BORDER = new Color(224, 230, 240);
    static final Color SUCCESS = new Color(45, 156, 115);
    static final Color DANGER = new Color(205, 92, 92);

    private UIUtil() {
    }

    static JPanel page(String title, String subtitle) {
        JPanel page = new JPanel(new java.awt.BorderLayout(0, 18));
        page.setBackground(CANVAS);
        page.setBorder(BorderFactory.createEmptyBorder(24, 28, 26, 28));
        JPanel header = new JPanel(new java.awt.GridLayout(0, 1, 0, 5));
        header.setOpaque(false);
        JLabel heading = new JLabel(title);
        heading.setFont(new Font("SansSerif", Font.BOLD, 25));
        heading.setForeground(NAVY);
        JLabel detail = new JLabel(subtitle);
        detail.setFont(new Font("SansSerif", Font.PLAIN, 13));
        detail.setForeground(new Color(106, 117, 132));
        header.add(heading);
        header.add(detail);
        page.add(header, java.awt.BorderLayout.NORTH);
        return page;
    }

    static JTable table(String... columns) {
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        table.setRowHeight(34);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        table.setGridColor(new Color(238, 241, 247));
        table.setSelectionBackground(new Color(232, 237, 255));
        table.setSelectionForeground(NAVY);
        table.setIntercellSpacing(new java.awt.Dimension(0, 1));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(238, 242, 249));
        table.getTableHeader().setForeground(NAVY);
        table.getTableHeader().setPreferredSize(new java.awt.Dimension(0, 38));
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        return table;
    }

    static JScrollPane scroll(JTable table) {
        JScrollPane pane = new JScrollPane(table);
        pane.setBorder(BorderFactory.createLineBorder(BORDER));
        pane.getViewport().setBackground(Color.WHITE);
        return pane;
    }

    static JButton button(String text) {
        JButton button = new RoundedButton(text);
        button.setFocusPainted(false);
        button.setBackground(BLUE);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBorder(BorderFactory.createEmptyBorder(9, 15, 9, 15));
        button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        return button;
    }

    static JButton button(String text, ActionListener action) {
        JButton button = button(text);
        button.addActionListener(action);
        return button;
    }

    static JTextField searchField(String placeholder) {
        JTextField field = new JTextField();
        field.setColumns(20);
        field.setToolTipText(placeholder);
        styleField(field);
        return field;
    }

    static void styleField(javax.swing.text.JTextComponent field) {
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(9, 12, 9, 12)));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setForeground(INK);
        field.setCaretColor(BLUE);
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent event) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BLUE, 2),
                        BorderFactory.createEmptyBorder(8, 11, 8, 11)));
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent event) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(BORDER),
                        BorderFactory.createEmptyBorder(9, 12, 9, 12)));
            }
        });
    }

    static void animateEntry(JComponent component) {
        if (!component.isVisible()) {
            return;
        }
        final int[] inset = {18};
        component.setBorder(BorderFactory.createEmptyBorder(inset[0], 0, 0, 0));
        Timer timer = new Timer(18, null);
        timer.addActionListener(event -> {
            inset[0] -= 3;
            if (inset[0] <= 0) {
                inset[0] = 0;
                timer.stop();
            }
            component.setBorder(BorderFactory.createEmptyBorder(inset[0], 0, 0, 0));
            component.revalidate();
            component.repaint();
        });
        timer.start();
    }

    private static final class RoundedButton extends JButton {
        private Color from = BLUE;
        private Color target = BLUE;
        private Timer timer;

        private RoundedButton(String text) {
            super(text);
            setOpaque(false);
            setContentAreaFilled(false);
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseEntered(java.awt.event.MouseEvent event) {
                    animateTo(BLUE_DARK);
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent event) {
                    animateTo(BLUE);
                }

                @Override
                public void mousePressed(java.awt.event.MouseEvent event) {
                    animateTo(new Color(43, 64, 174));
                }

                @Override
                public void mouseReleased(java.awt.event.MouseEvent event) {
                    animateTo(BLUE_DARK);
                }
            });
        }

        private void animateTo(Color destination) {
            if (timer != null) {
                timer.stop();
            }
            from = getBackground();
            target = destination;
            final int[] step = {0};
            timer = new Timer(15, event -> {
                step[0]++;
                float progress = Math.min(step[0] / 5f, 1f);
                setBackground(new Color(
                        Math.round(from.getRed() + (target.getRed() - from.getRed()) * progress),
                        Math.round(from.getGreen() + (target.getGreen() - from.getGreen()) * progress),
                        Math.round(from.getBlue() + (target.getBlue() - from.getBlue()) * progress)));
                repaint();
                if (progress >= 1f) {
                    timer.stop();
                }
            });
            timer.start();
        }

        @Override
        protected void paintComponent(java.awt.Graphics graphics) {
            java.awt.Graphics2D g = (java.awt.Graphics2D) graphics.create();
            g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                    java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(getBackground());
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    static void showError(java.awt.Component parent, Exception exception) {
        System.getLogger(UIUtil.class.getName()).log(System.Logger.Level.ERROR, "Application operation failed", exception);
        String message = exception.getMessage();
        if (exception instanceof SQLException && ((SQLException) exception).getSQLState() != null
                && ((SQLException) exception).getSQLState().startsWith("23")) {
            message = "A record with the same unique value already exists, or this record is still referenced by a loan.";
        }
        JOptionPane.showMessageDialog(parent, message == null ? "The operation could not be completed." : message,
                "Unable to complete", JOptionPane.ERROR_MESSAGE);
    }
}
