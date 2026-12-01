package com.aeroops.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class Theme {
    public static final Color BG_DARK = new Color(15, 23, 42);
    public static final Color BG_PANEL = new Color(24, 34, 56);
    public static final Color BG_CARD = new Color(30, 41, 66);
    public static final Color ACCENT_BLUE = new Color(14, 165, 233);
    public static final Color ACCENT_GOLD = new Color(245, 158, 11);
    public static final Color ACCENT_GREEN = new Color(16, 185, 129);
    public static final Color ACCENT_RED = new Color(239, 68, 68);
    public static final Color TEXT_LIGHT = new Color(241, 245, 249);
    public static final Color TEXT_MUTED = new Color(148, 163, 184);

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_MONO = new Font("Consolas", Font.BOLD, 13);

    public static JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
        return btn;
    }

    public static JLabel createLabel(String text, Color color, Font font) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(color);
        lbl.setFont(font);
        return lbl;
    }
}
