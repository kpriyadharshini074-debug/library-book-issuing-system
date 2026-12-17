package library.util;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

public final class UITheme {
    public static final Color NAVY = new Color(13, 43, 78);
    public static final Color NAVY_HOVER = new Color(22, 68, 118);
    public static final Color PRIMARY = new Color(30, 90, 168);
    public static final Color PRIMARY_DARK = new Color(21, 67, 128);
    public static final Color ACCENT = new Color(46, 134, 222);
    public static final Color BG = new Color(244, 247, 251);
    public static final Color TEXT = new Color(28, 40, 51);
    public static final Color MUTED = new Color(96, 110, 128);
    public static final Color LINE = new Color(214, 222, 232);
    public static final Color DANGER = new Color(176, 48, 40);
    public static final Color DANGER_DARK = new Color(140, 36, 30);
    public static final Color SUCCESS = new Color(27, 122, 78);
    public static final Color WHITE = Color.WHITE;

    private UITheme() {
    }

    public static Font font(int size, boolean bold) {
        return new Font("Segoe UI", bold ? Font.BOLD : Font.PLAIN, size);
    }

    public static JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(font(13, true));
        label.setForeground(TEXT);
        return label;
    }

    public static JTextField textField() {
        JTextField field = new JTextField();
        styleField(field);
        return field;
    }

    public static void styleField(JComponent field) {
        field.setFont(font(14, false));
        field.setForeground(TEXT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE),
                new EmptyBorder(6, 10, 6, 10)));
        field.setPreferredSize(new Dimension(220, 38));
    }

    public static JButton primaryButton(String text) {
        return new FlatButton(text, PRIMARY, PRIMARY_DARK, WHITE);
    }

    public static JButton dangerButton(String text) {
        return new FlatButton(text, DANGER, DANGER_DARK, WHITE);
    }

    public static JButton quietButton(String text) {
        FlatButton button = new FlatButton(text, WHITE, new Color(232, 240, 250), PRIMARY);
        button.setBorderColor(PRIMARY);
        return button;
    }

    public static void applyTable(JTable table) {
        table.setFont(font(13, false));
        table.setForeground(TEXT);
        table.setRowHeight(34);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(new Color(214, 231, 248));
        table.setSelectionForeground(TEXT);
        table.setBackground(WHITE);
        JTableHeader header = table.getTableHeader();
        header.setDefaultRenderer(new HeaderRenderer());
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 38));
        header.setReorderingAllowed(false);
        table.setDefaultRenderer(Object.class, new StripeRenderer());
    }

    public static class FlatButton extends JButton {
        private final Color fill;
        private final Color hover;
        private Color borderColor;

        public FlatButton(String text, Color fill, Color hover, Color foreground) {
            super(text);
            this.fill = fill;
            this.hover = hover;
            setForeground(foreground);
            setFont(font(13, true));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(130, 38));
        }

        public void setBorderColor(Color borderColor) {
            this.borderColor = borderColor;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color paint = fill;
            if (!isEnabled()) {
                paint = new Color(196, 204, 214);
            } else if (getModel().isPressed() || getModel().isRollover()) {
                paint = hover;
            }
            g.setColor(paint);
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            if (borderColor != null && isEnabled()) {
                g.setColor(borderColor);
                g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            }
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static class HeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                        boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, false, false, row, column);
            label.setBackground(NAVY);
            label.setForeground(WHITE);
            label.setFont(font(13, true));
            label.setBorder(new EmptyBorder(0, 12, 0, 12));
            label.setOpaque(true);
            return label;
        }
    }

    private static class StripeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                        boolean hasFocus, int row, int column) {
            Component component = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setBorder(new EmptyBorder(0, 12, 0, 12));
            if (!isSelected) {
                setBackground(row % 2 == 0 ? WHITE : new Color(247, 250, 253));
                setForeground(TEXT);
            }
            setFont(font(13, false));
            if (!isSelected && value != null) {
                String text = value.toString();
                if ("Overdue".equals(text)) {
                    setForeground(DANGER);
                    setFont(font(13, true));
                } else if ("Issued".equals(text)) {
                    setForeground(PRIMARY);
                    setFont(font(13, true));
                } else if ("Returned".equals(text)) {
                    setForeground(SUCCESS);
                    setFont(font(13, true));
                }
            }
            return component;
        }
    }
}
