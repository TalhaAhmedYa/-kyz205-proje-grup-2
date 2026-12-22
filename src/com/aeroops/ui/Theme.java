package com.aeroops.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.ColorUIResource;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

public class Theme {
    // AeroOps
    public static final Color BG_DARK = new Color(0xF1F6FA);
    public static final Color BG_SIDEBAR = new Color(0xFFFFFF);
    public static final Color BG_PANEL = new Color(0xFFFFFF);
    public static final Color BG_CARD = new Color(0xE5F1FA);
    public static final Color BG_INPUT = new Color(0xF5F9FC);
    public static final Color BG_ROW_ALT = new Color(0xFFFFFF);
    public static final Color BG_HOVER = new Color(0xE1EFFB);
    public static final Color BORDER_SUBTLE = new Color(0xCBD8E3);
    public static final Color BORDER_FOCUS = new Color(0x006191);

    // Vurgu renkleri
    public static final Color ACCENT_BLUE = new Color(0x006191);
    public static final Color ACCENT_INDIGO = new Color(0x0A406F);
    public static final Color ACCENT_GOLD = new Color(0xA44813);
    public static final Color ACCENT_GREEN = new Color(0x00795E);
    public static final Color ACCENT_RED = new Color(0xC93426);
    public static final Color ACCENT_PURPLE = new Color(0x6846AA);
    public static final Color ACCENT_SLATE = new Color(71, 85, 105);

    // Metin renkleri
    public static final Color TEXT_LIGHT = new Color(0x0F2749);
    public static final Color TEXT_SECONDARY = new Color(0x304C67);
    public static final Color TEXT_MUTED = new Color(0x506881);

    // Fontlar
    public static final Font FONT_BRAND = new Font("Segoe UI", Font.BOLD, 19);
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_SECTION = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BADGE = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_MONO = new Font("Consolas", Font.BOLD, 13);
    public static final Font FONT_MONO_SM = new Font("Consolas", Font.BOLD, 12);
    public static final Font FONT_KPI = new Font("Segoe UI", Font.BOLD, 24);

    public static void applyGlobalTheme() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        UIManager.put("ScrollBar.width",12);
        UIManager.put("OptionPane.okButtonText","Tamam");
        UIManager.put("OptionPane.cancelButtonText","Vazgeç");
        UIManager.put("OptionPane.yesButtonText","Evet");
        UIManager.put("OptionPane.noButtonText","Hayır");
        UIManager.put("Panel.background", new ColorUIResource(BG_PANEL));
        UIManager.put("Panel.foreground", new ColorUIResource(TEXT_LIGHT));
        UIManager.put("OptionPane.background", new ColorUIResource(BG_PANEL));
        UIManager.put("OptionPane.messageForeground", new ColorUIResource(TEXT_LIGHT));
        UIManager.put("OptionPane.messageFont", FONT_BODY);
        UIManager.put("OptionPane.buttonFont", FONT_SECTION);

        UIManager.put("Label.foreground", new ColorUIResource(TEXT_LIGHT));
        UIManager.put("Label.font", FONT_BODY);

        UIManager.put("Button.background", new ColorUIResource(ACCENT_BLUE));
        UIManager.put("Button.foreground", new ColorUIResource(Color.WHITE));
        UIManager.put("Button.font", FONT_SECTION);
        UIManager.put("Button.select", new ColorUIResource(ACCENT_BLUE.darker()));

        UIManager.put("TextField.background", new ColorUIResource(BG_INPUT));
        UIManager.put("TextField.foreground", new ColorUIResource(TEXT_LIGHT));
        UIManager.put("TextField.caretForeground", new ColorUIResource(ACCENT_BLUE));
        UIManager.put("TextField.font", FONT_BODY);

        UIManager.put("PasswordField.background", new ColorUIResource(BG_INPUT));
        UIManager.put("PasswordField.foreground", new ColorUIResource(TEXT_LIGHT));
        UIManager.put("PasswordField.caretForeground", new ColorUIResource(ACCENT_BLUE));

        UIManager.put("ComboBox.background", new ColorUIResource(BG_INPUT));
        UIManager.put("ComboBox.foreground", new ColorUIResource(TEXT_LIGHT));
        UIManager.put("ComboBox.selectionBackground", new ColorUIResource(ACCENT_BLUE));
        UIManager.put("ComboBox.selectionForeground", new ColorUIResource(Color.WHITE));
        UIManager.put("ComboBox.buttonBackground", new ColorUIResource(BG_CARD));
        UIManager.put("ComboBox.buttonShadow", new ColorUIResource(BORDER_SUBTLE));
        UIManager.put("ComboBox.buttonDarkShadow", new ColorUIResource(BG_DARK));
        UIManager.put("ComboBox.buttonHighlight", new ColorUIResource(BORDER_SUBTLE));

        UIManager.put("List.background", new ColorUIResource(BG_PANEL));
        UIManager.put("List.foreground", new ColorUIResource(TEXT_LIGHT));
        UIManager.put("List.selectionBackground", new ColorUIResource(ACCENT_BLUE));
        UIManager.put("List.selectionForeground", new ColorUIResource(Color.WHITE));

        UIManager.put("Spinner.background", new ColorUIResource(BG_INPUT));
        UIManager.put("Spinner.foreground", new ColorUIResource(TEXT_LIGHT));

        UIManager.put("ScrollPane.background", new ColorUIResource(BG_DARK));
        UIManager.put("Viewport.background", new ColorUIResource(BG_DARK));

        UIManager.put("Table.background", new ColorUIResource(BG_DARK));
        UIManager.put("Table.foreground", new ColorUIResource(TEXT_LIGHT));
        UIManager.put("Table.gridColor", new ColorUIResource(new Color(28, 39, 64)));
        UIManager.put("Table.selectionBackground", new ColorUIResource(new Color(23, 66, 128)));
        UIManager.put("Table.selectionForeground", new ColorUIResource(Color.WHITE));

        UIManager.put("TableHeader.background", new ColorUIResource(BG_CARD));
        UIManager.put("TableHeader.foreground", new ColorUIResource(TEXT_SECONDARY));
        UIManager.put("TableHeader.font", FONT_BADGE);

        UIManager.put("ToolTip.background", new ColorUIResource(BG_CARD));
        UIManager.put("ToolTip.foreground", new ColorUIResource(TEXT_LIGHT));
        UIManager.put("ToolTip.border", BorderFactory.createLineBorder(ACCENT_BLUE));
    }

    public static ModernComponents.ModernButton createButton(String text, Color bg) {
        return new ModernComponents.ModernButton(text, bg);
    }

    public static ModernComponents.ModernButton createButton(String text, Color bg, int radius) {
        return new ModernComponents.ModernButton(text, bg, radius);
    }

    public static JLabel createLabel(String text, Color color, Font font) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(color);
        lbl.setFont(font);
        return lbl;
    }

    public static void styleTextField(JTextField field) {
        AeroUI.input(field);
    }
    public static void styleComboBox(JComboBox<?> combo) {
        AeroUI.combo(combo);
    }

    public static void styleSpinner(JSpinner spinner) {
        spinner.setBorder(BorderFactory.createLineBorder(BORDER_SUBTLE, 1));
        spinner.setBackground(BG_INPUT);
        JComponent editor = spinner.getEditor();
        if (editor instanceof JSpinner.DefaultEditor de) {
            de.getTextField().setBackground(BG_INPUT);
            de.getTextField().setForeground(TEXT_LIGHT);
            de.getTextField().setCaretColor(ACCENT_BLUE);
            de.getTextField().setFont(FONT_MONO_SM);
            de.getTextField().setBorder(new EmptyBorder(5, 8, 5, 8));
        }
    }

    public static JScrollPane createDarkScrollPane(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(BG_DARK);
        sp.setBackground(BG_DARK);
        if(view instanceof JTable t){
            sp.setColumnHeaderView(t.getTableHeader());
            sp.getViewport().setBackground(Color.WHITE);
            sp.getViewport().addComponentListener(new java.awt.event.ComponentAdapter(){
                public void componentResized(java.awt.event.ComponentEvent e){
                    Object min=t.getClientProperty("aero.min");
                    if(min instanceof Integer limit)t.setAutoResizeMode(sp.getViewport().getWidth()>=limit?JTable.AUTO_RESIZE_ALL_COLUMNS:JTable.AUTO_RESIZE_OFF);
                }
            });
        }
        sp.getVerticalScrollBar().setUI(new ModernComponents.ModernScrollBarUI());
        sp.getHorizontalScrollBar().setUI(new ModernComponents.ModernScrollBarUI());
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(48);
        table.setFont(JourneyPanel.face(13,false));
        table.setBackground(Color.WHITE);
        table.setForeground(TEXT_LIGHT);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(BORDER_SUBTLE);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(ACCENT_BLUE);
        table.setSelectionForeground(Color.WHITE);
        table.setFillsViewportHeight(true);

        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));
        table.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer(){
            public Component getTableCellRendererComponent(JTable t,Object v,boolean sel,boolean focus,int r,int col){
                super.getTableCellRendererComponent(t,v,false,false,r,col);
                setBackground(BG_CARD);setForeground(TEXT_LIGHT);setBorder(new EmptyBorder(0,8,0,6));
                setFont(JourneyPanel.face(12,true));return this;
            }
        });
        table.getTableHeader().setBackground(BG_CARD);
        table.getTableHeader().setForeground(TEXT_SECONDARY);
        table.getTableHeader().setFont(FONT_BADGE);
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, BORDER_SUBTLE));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                lbl.setBorder(new EmptyBorder(0, 8, 0, 5));
                if (!isSelected) {
                    lbl.setBackground(row % 2 == 0 ? Color.WHITE : BG_INPUT);
                    lbl.setForeground(column == 0 ? ACCENT_BLUE : TEXT_LIGHT);
                }
                return lbl;
            }
        });
    }
}
