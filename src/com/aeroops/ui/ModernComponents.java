package com.aeroops.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

public class ModernComponents {

    public static class RoundedPanel extends JPanel {
        private final int radius;
        private Color bgColor;
        private Color borderColor;

        public RoundedPanel(int radius, Color bgColor, Color borderColor) {
            this.radius = Math.max(16,radius);
            this.bgColor = bgColor;
            this.borderColor = borderColor;
            setOpaque(false);
        }

        public RoundedPanel(int radius, Color bgColor) {
            this(radius, bgColor, Theme.BORDER_SUBTLE);
        }

        public void setCardColors(Color bg, Color border) {
            this.bgColor = bg;
            this.borderColor = border;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Shape round = new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 4, 24, 24);
            g2.setColor(new Color(20,54,80,17));g2.fillRoundRect(0,3,getWidth()-1,getHeight()-3,24,24);
            g2.setColor(bgColor);
            g2.fill(round);
            if (borderColor != null && !borderColor.equals(Theme.BORDER_SUBTLE)) {
                g2.setColor(borderColor);
                g2.draw(round);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class ModernButton extends JButton {
        private Color baseColor;
        private boolean hovered = false;
        private boolean pressed = false;
        private final int radius;

        public ModernButton(String text, Color baseColor) {
            this(text, baseColor, 10);
        }

        public ModernButton(String text, Color baseColor, int radius) {
            super(text);
            this.baseColor = baseColor;
            this.radius = Math.max(16,radius);
            setForeground(Theme.BG_CARD.equals(baseColor)?Theme.TEXT_LIGHT:Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(10, 15, 10, 15));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                @Override
                public void mouseExited(MouseEvent e) { hovered = false; pressed = false; repaint(); }
                @Override
                public void mousePressed(MouseEvent e) { pressed = true; repaint(); }
                @Override
                public void mouseReleased(MouseEvent e) { pressed = false; repaint(); }
            });
        }

        public void setBaseColor(Color c) {
            this.baseColor = c; setForeground(Theme.BG_CARD.equals(c)?Theme.TEXT_LIGHT:Color.WHITE);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color fill = baseColor;
            if (!isEnabled()) {
                fill = new Color(51, 65, 85);
            } else if (pressed) {
                fill = baseColor.darker();
            } else if (hovered) {
                fill = brighten(baseColor, 18);
            }
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }

        private Color brighten(Color c, int delta) {
            return new Color(
                    Math.min(255, c.getRed() + delta),
                    Math.min(255, c.getGreen() + delta),
                    Math.min(255, c.getBlue() + delta)
            );
        }
    }

    public static class SidebarButton extends JButton {
        private boolean active = false;
        private boolean hovered = false;

        public SidebarButton(String icon, String title, String subtitle) {
            setLayout(new BorderLayout(10, 0));
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(10, 16, 10, 12));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
            setPreferredSize(new Dimension(236, 56));

            JLabel iconLbl = Theme.createLabel(icon, Theme.ACCENT_BLUE, new Font("Segoe UI Emoji", Font.PLAIN, 18));
            iconLbl.setPreferredSize(new Dimension(26, 26));
            iconLbl.setHorizontalAlignment(SwingConstants.CENTER);
            add(iconLbl, BorderLayout.WEST);

            JPanel textBox = new JPanel(new GridLayout(2, 1, 0, 1));
            textBox.setOpaque(false);
            textBox.add(Theme.createLabel(title, Theme.TEXT_LIGHT, new Font("Segoe UI", Font.BOLD, 14)));
            textBox.add(Theme.createLabel(subtitle, Theme.TEXT_MUTED, new Font("Segoe UI", Font.PLAIN, 11)));
            add(textBox, BorderLayout.CENTER);

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                @Override
                public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
            });
        }

        public void setActive(boolean active) {
            this.active = active;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active) {
                g2.setColor(new Color(26, 45, 79));
                g2.fillRoundRect(6, 2, getWidth() - 12, getHeight() - 4, 10, 10);
                g2.setColor(Theme.ACCENT_BLUE);
                g2.fillRoundRect(6, 10, 4, getHeight() - 20, 4, 4);
            } else if (hovered) {
                g2.setColor(new Color(23, 35, 58));
                g2.fillRoundRect(6, 2, getWidth() - 12, getHeight() - 4, 10, 10);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class KpiCard extends RoundedPanel {
        private final JLabel valueLabel;
        private final JLabel subLabel;
        private final Color accentColor;

        public KpiCard(String title, String initialVal, String subtitle, Color accentColor) {
            super(14, Theme.BG_PANEL, Theme.BORDER_SUBTLE);
            this.accentColor = accentColor;
            setLayout(new BorderLayout(4, 4));
            setBorder(new EmptyBorder(14, 16, 14, 16));

            JLabel titleLbl = Theme.createLabel(title, Theme.TEXT_MUTED, new Font("Segoe UI", Font.BOLD, 13));
            add(titleLbl, BorderLayout.NORTH);

            valueLabel = Theme.createLabel(initialVal, Theme.TEXT_LIGHT, Theme.FONT_KPI);
            add(valueLabel, BorderLayout.CENTER);

            subLabel = Theme.createLabel(subtitle, accentColor, new Font("Segoe UI", Font.BOLD, 13));
            add(subLabel, BorderLayout.SOUTH);
        }

        public void setValue(String value, String subtitle) {
            valueLabel.setText(value);
            if (subtitle != null) subLabel.setText(subtitle);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(accentColor);
            g2.fillRoundRect(0, 14, 4, getHeight() - 28, 4, 4);
            g2.dispose();
        }
    }

    public static class StatusBadgeRenderer extends JPanel implements TableCellRenderer {
        private String text = "";
        private Color pillBg = Theme.BG_CARD;
        private Color pillFg = Theme.TEXT_LIGHT;
        private Color rowBg = Theme.BG_DARK;

        public StatusBadgeRenderer() {
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            text = value == null ? "" : value.toString();
            rowBg = isSelected ? table.getSelectionBackground() : (row % 2 == 0 ? Color.WHITE : Theme.BG_INPUT);

            String u = text.toUpperCase();
            if (u.contains("ZAMANINDA") || u.contains("BİNDİ") || u.contains("ONAY")) {
                pillBg = new Color(0xDCF5ED);
                pillFg = Theme.ACCENT_GREEN;
            } else if (u.contains("BİNİŞ") || u.contains("CHECK-IN")) {
                pillBg = Theme.BG_CARD;
                pillFg = Theme.ACCENT_BLUE;
            } else if (u.contains("RÖTAR") || u.contains("SON ÇAĞRI") || u.contains("REZERVE")) {
                pillBg = new Color(0xFFF0D8);
                pillFg = Theme.ACCENT_GOLD;
            } else if (u.contains("İPTAL") || u.contains("KAPANDI") || u.contains("NO-SHOW")) {
                pillBg = new Color(0xFFE9E6);
                pillFg = Theme.ACCENT_RED;
            } else {
                pillBg = Theme.BG_CARD;
                pillFg = Theme.TEXT_LIGHT;
            }
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(rowBg);
            g2.fillRect(0, 0, getWidth(), getHeight());

            g2.setFont(Theme.FONT_BADGE);
            FontMetrics fm = g2.getFontMetrics();
            int tw = fm.stringWidth(text);
            int pw = Math.min(getWidth() - 10, tw + 18);
            int ph = 22;
            int px = (getWidth() - pw) / 2;
            int py = (getHeight() - ph) / 2;

            g2.setColor(pillBg);
            g2.fillRoundRect(px, py, pw, ph, 12, 12);

            g2.setColor(pillFg);
            int tx = (getWidth() - tw) / 2;
            int ty = py + ((ph - fm.getHeight()) / 2) + fm.getAscent();
            g2.drawString(text, tx, ty);
            g2.dispose();
        }
    }

    public static class LoadFactorBarRenderer extends JPanel implements TableCellRenderer {
        private double percent = 0;
        private String label = "";
        private Color rowBg = Theme.BG_DARK;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            label = value == null ? "0%" : value.toString();
            rowBg = isSelected ? table.getSelectionBackground() : (row % 2 == 0 ? Color.WHITE : Theme.BG_INPUT);
            percent = 0;
            try {
                int idx = label.indexOf('%');
                if (idx >= 0) {
                    String num = label.substring(idx + 1).replaceAll("[^0-9.,]", "").replace(",", ".");
                    if (!num.isEmpty()) percent = Math.min(100.0, Double.parseDouble(num));
                }
            } catch (Exception ignored) {
            }
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(rowBg);
            g2.fillRect(0, 0, getWidth(), getHeight());

            int pad = 8;
            int barW = getWidth() - pad * 2;
            int barH = 7;
            int barY = getHeight() - 12;

            g2.setFont(new Font("Consolas", Font.BOLD, 11));
            g2.setColor(Theme.TEXT_SECONDARY);
            g2.drawString(label, pad, 15);

            g2.setColor(Theme.BORDER_SUBTLE);
            g2.fillRoundRect(pad, barY, barW, barH, 6, 6);

            Color fill = percent >= 85 ? Theme.ACCENT_RED : (percent >= 55 ? Theme.ACCENT_GOLD : Theme.ACCENT_GREEN);
            int fillW = Math.max(0, (int) (barW * (percent / 100.0)));
            g2.setColor(fill);
            g2.fillRoundRect(pad, barY, fillW, barH, 6, 6);
            g2.dispose();
        }
    }

    public static class ModernScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            this.thumbColor = new Color(161,187,207);
            this.trackColor = Theme.BG_DARK;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) { return createZeroButton(); }

        @Override
        protected JButton createIncreaseButton(int orientation) { return createZeroButton(); }

        private JButton createZeroButton() {
            JButton btn = new JButton();
            btn.setPreferredSize(new Dimension(0, 0));
            return btn;
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isDragging ? Theme.ACCENT_BLUE : thumbColor);
            g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
            g2.dispose();
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(trackColor);
            g.fillRect(r.x, r.y, r.width, r.height);
        }
    }
}
