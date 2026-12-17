package library.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import library.util.UITheme;

public class StatCard extends JPanel {
    private final Color accent;
    private final JLabel valueLabel;

    public StatCard(String title, Color accent) {
        this.accent = accent;
        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(18, 24, 18, 16));
        setPreferredSize(new Dimension(220, 128));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(UITheme.font(13, true));
        titleLabel.setForeground(UITheme.MUTED);

        valueLabel = new JLabel("0");
        valueLabel.setFont(UITheme.font(34, true));
        valueLabel.setForeground(UITheme.TEXT);

        add(titleLabel, BorderLayout.NORTH);
        add(valueLabel, BorderLayout.CENTER);
    }

    public void setValue(int value) {
        valueLabel.setText(String.valueOf(value));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
        g.setColor(new Color(226, 233, 242));
        g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
        g.setColor(accent);
        g.fillRoundRect(0, 16, 6, getHeight() - 32, 6, 6);
        g.dispose();
        super.paintComponent(graphics);
    }
}
