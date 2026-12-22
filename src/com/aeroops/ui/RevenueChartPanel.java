package com.aeroops.ui;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class RevenueChartPanel extends JPanel {
    public record BarItem(String label, double revenue, double loadFactor) {}

    private List<BarItem> items = new ArrayList<>();

    public RevenueChartPanel() {
        setOpaque(false);
        }
    @Override public Dimension getPreferredSize() {
        return new Dimension(0, getParent()==null ? 175 : Math.min(175, Math.max(112, getParent().getHeight()/2)));
    }

    public void setItems(List<BarItem> items) {
        this.items = items;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        g2.setColor(Theme.BG_PANEL);
        g2.fillRoundRect(0, 0, w, h, 14, 14);
        g2.setColor(Theme.BORDER_SUBTLE);
        g2.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);

        g2.setColor(Theme.TEXT_SECONDARY);
        g2.setFont(Theme.FONT_SECTION);
        g2.drawString("Seferlere göre net gelir ve doluluk", 16, 26);

        // Lejant
        g2.setColor(Theme.ACCENT_BLUE);
        g2.fillRoundRect(w - 235, 15, 12, 12, 4, 4);
        g2.setColor(Theme.TEXT_MUTED);
        g2.setFont(Theme.FONT_SMALL);
        g2.drawString("Ciro (TL)", w - 218, 25);

        g2.setColor(Theme.ACCENT_GOLD);
        g2.fillRoundRect(w - 140, 15, 12, 12, 4, 4);
        g2.setColor(Theme.TEXT_MUTED);
        g2.drawString("Doluluk (%)", w - 122, 25);

        if (items.isEmpty()) {
            g2.dispose();
            return;
        }

        double maxRev = 1000.0;
        for (BarItem item : items) {
            if (item.revenue() > maxRev) maxRev = item.revenue();
        }

        int chartTop = 44;
        int chartBottom = h - 32;
        int chartHeight = Math.max(40, chartBottom - chartTop);
        int leftPad = 24;
        int rightPad = 24;
        int usableW = Math.max(100, w - leftPad - rightPad);

        // Yatay referans cizgileri
        g2.setColor(Theme.BORDER_SUBTLE);
        for (int i = 0; i <= 3; i++) {
            int ly = chartTop + (chartHeight * i / 3);
            g2.drawLine(leftPad, ly, w - rightPad, ly);
        }

        int slotW = usableW / items.size();
        int barW = Math.min(28, Math.max(10, slotW / 3 - 4));

        for (int i = 0; i < items.size(); i++) {
            BarItem it = items.get(i);
            int centerX = leftPad + slotW * i + slotW / 2;

            int revH = (int) ((it.revenue() / maxRev) * (chartHeight - 14));
            int lfH = (int) ((it.loadFactor() / 100.0) * (chartHeight - 14));

            // Ciro cubugu
            g2.setPaint(new GradientPaint(0, chartBottom - revH, Theme.ACCENT_BLUE, 0, chartBottom, new Color(3, 105, 161)));
            g2.fillRoundRect(centerX - barW - 2, chartBottom - Math.max(0, revH), barW, Math.max(0, revH), 6, 6);

            // Doluluk cubugu
            g2.setPaint(new GradientPaint(0, chartBottom - lfH, Theme.ACCENT_GOLD, 0, chartBottom, AeroUI.RED));
            g2.fillRoundRect(centerX + 2, chartBottom - Math.max(0, lfH), barW, Math.max(0, lfH), 6, 6);

            // Ucus kodu alt etiketi
            g2.setColor(Theme.TEXT_LIGHT);
            g2.setFont(Theme.FONT_MONO_SM);
            int lw = g2.getFontMetrics().stringWidth(it.label());
            g2.drawString(it.label(), centerX - lw / 2, h - 12);

            // Ciro ust degeri
            if (it.revenue() > 0) {
                String rTxt = String.format("%.0f₺", it.revenue());
                g2.setColor(Theme.TEXT_MUTED);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                int rw = g2.getFontMetrics().stringWidth(rTxt);
                g2.drawString(rTxt, centerX - rw / 2, Math.max(chartTop + 8, chartBottom - Math.max(revH, lfH) - 6));
            }
        }
        g2.dispose();
    }
}
