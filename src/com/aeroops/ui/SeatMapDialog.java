package com.aeroops.ui;

import com.aeroops.model.AircraftType;
import com.aeroops.model.Flight;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class SeatMapDialog extends JDialog {
    private String selectedSeat = null;
    private String pendingSeat = null;
    private JLabel selectionStatusLbl;
    private ModernComponents.ModernButton confirmBtn;

    public SeatMapDialog(Window owner, Flight flight, boolean businessOnly, String currentSeat) {
        super(owner, "Koltuk seçimi — " + flight.getFlightNumber() + " (" + flight.getAircraftType().getModelName() + ")", ModalityType.APPLICATION_MODAL);
        this.pendingSeat = currentSeat;

        setSize(840,Math.min(860,GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds().height));
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(0, 0));
        getContentPane().setBackground(Theme.BG_DARK);

        AircraftType ac = flight.getAircraftType();

        // Ust Baslik & Lejant
        JPanel top = new JPanel(new BorderLayout(8, 10));
        top.setBackground(Theme.BG_SIDEBAR);
        top.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_SUBTLE),
                new EmptyBorder(14, 18, 14, 18)
        ));

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        titleRow.add(Theme.createLabel("" + ac.getModelName() + "   /   Koltuk seçimi", Theme.TEXT_LIGHT, Theme.FONT_TITLE), BorderLayout.WEST);
        titleRow.add(Theme.createLabel("Kabin   " + (businessOnly ? "BUSINESS CLASS" : "ECONOMY CLASS"),
                businessOnly ? Theme.ACCENT_GOLD : Theme.ACCENT_GREEN, Theme.FONT_SUBTITLE), BorderLayout.EAST);
        top.add(titleRow, BorderLayout.NORTH);

        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 2));
        legend.setOpaque(false);
        legend.add(makeLegendChip("Business", AeroUI.INK));
        legend.add(makeLegendChip("Ekonomi", Theme.ACCENT_BLUE));
        legend.add(makeLegendChip("Acil çıkış +450 TL", new Color(0x00796B)));
        legend.add(makeLegendChip("Dolu", new Color(0xFFDAD4)));
        legend.add(makeLegendChip("Seçili koltuk", AeroUI.RED));
        legend.add(makeLegendChip("Tarife dışı", new Color(0xD5E0EA)));
        top.add(legend, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        // Ucagin govdesini cizen ozel kabin paneli
        JPanel fuselagePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int fw = 540;
                int fx = (getWidth() - fw) / 2;
                int fh = getHeight() - 30;

                // Govde arka plani
                g2.setColor(Theme.BG_CARD);
                g2.fillRoundRect(fx, 16, fw, fh, 180, 180);
                g2.setColor(Theme.BORDER_SUBTLE);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(fx, 16, fw, fh, 180, 180);

                // Kokpit cam silueti
                g2.setColor(new Color(14, 165, 233, 60));
                g2.fillArc(fx + fw / 2 - 75, 28, 150, 52, 20, 140);
                g2.dispose();
            }
        };
        fuselagePanel.setLayout(new BoxLayout(fuselagePanel, BoxLayout.Y_AXIS));
        fuselagePanel.setBackground(Theme.BG_DARK);
        fuselagePanel.setBorder(new EmptyBorder(46, 30, 36, 30));

        JLabel cockpit = Theme.createLabel("Ön bölüm", Theme.ACCENT_BLUE, Theme.FONT_BADGE);
        cockpit.setAlignmentX(Component.CENTER_ALIGNMENT);
        fuselagePanel.add(cockpit);
        fuselagePanel.add(Box.createVerticalStrut(14));

        // Galley / WC satiri
        JLabel frontGalley = Theme.createLabel("WC     /     Mutfak     /     WC", Theme.TEXT_MUTED, Theme.FONT_SMALL);
        frontGalley.setAlignmentX(Component.CENTER_ALIGNMENT);
        fuselagePanel.add(frontGalley);
        fuselagePanel.add(Box.createVerticalStrut(12));

        // Business Bolumu
        JLabel busLbl = Theme.createLabel("Business    /    2 + 2", Theme.ACCENT_GOLD, Theme.FONT_SECTION);
        busLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        fuselagePanel.add(busLbl);
        fuselagePanel.add(Box.createVerticalStrut(8));

        String[] busCols = {"A", "C", "", "D", "F"};
        for (int row = 1; row <= ac.getBusinessRows(); row++) {
            JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
            rowPanel.setOpaque(false);
            for (String col : busCols) {
                if (col.isEmpty()) {
                    JLabel aisle = Theme.createLabel(String.format("%02d", row), Theme.TEXT_MUTED, Theme.FONT_MONO_SM);
                    aisle.setPreferredSize(new Dimension(42, 34));
                    aisle.setHorizontalAlignment(SwingConstants.CENTER);
                    rowPanel.add(aisle);
                } else {
                    rowPanel.add(new SeatButton(row + col, flight, true, false, businessOnly));
                }
            }
            fuselagePanel.add(rowPanel);
        }

        fuselagePanel.add(Box.createVerticalStrut(16));
        JLabel ecoLbl = Theme.createLabel("Ekonomi    /    3 + 3", Theme.ACCENT_GREEN, Theme.FONT_SECTION);
        ecoLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        fuselagePanel.add(ecoLbl);
        fuselagePanel.add(Box.createVerticalStrut(8));

        String[] ecoCols = {"A", "B", "C", "", "D", "E", "F"};
        int startEco = ac.getBusinessRows() + 1;
        int endEco = ac.getBusinessRows() + ac.getEconomyRows();
        for (int row = startEco; row <= endEco; row++) {
            boolean isExit = (row == ac.getExitRowNumber());
            if (isExit) {
                JLabel exitBanner = Theme.createLabel("Acil çıkış sırası    /    Geniş diz mesafesi    +450 TL",
                        Theme.ACCENT_BLUE, Theme.FONT_BADGE);
                exitBanner.setAlignmentX(Component.CENTER_ALIGNMENT);
                fuselagePanel.add(Box.createVerticalStrut(6));
                fuselagePanel.add(exitBanner);
                fuselagePanel.add(Box.createVerticalStrut(4));
            }
            JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 3));
            rowPanel.setOpaque(false);
            for (String col : ecoCols) {
                if (col.isEmpty()) {
                    JLabel aisle = Theme.createLabel(String.format("%02d", row), Theme.TEXT_MUTED, Theme.FONT_MONO_SM);
                    aisle.setPreferredSize(new Dimension(34, 34));
                    aisle.setHorizontalAlignment(SwingConstants.CENTER);
                    rowPanel.add(aisle);
                } else {
                    rowPanel.add(new SeatButton(row + col, flight, false, isExit, businessOnly));
                }
            }
            fuselagePanel.add(rowPanel);
        }

        fuselagePanel.add(Box.createVerticalStrut(14));
        JLabel rearGalley = Theme.createLabel("WC     /     Arka bölüm     /     WC", Theme.TEXT_MUTED, Theme.FONT_SMALL);
        rearGalley.setAlignmentX(Component.CENTER_ALIGNMENT);
        fuselagePanel.add(rearGalley);

        add(Theme.createDarkScrollPane(fuselagePanel), BorderLayout.CENTER);

        // Alt Onay Cubugu
        JPanel bottom = new JPanel(new BorderLayout(12, 0));
        bottom.setBackground(Theme.BG_SIDEBAR);
        bottom.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER_SUBTLE),
                new EmptyBorder(12, 18, 12, 18)
        ));

        selectionStatusLbl = Theme.createLabel(
                pendingSeat == null ? "Lütfen haritadan bir koltuk seçiniz." : "Seçili koltuk: " + pendingSeat,
                Theme.ACCENT_GOLD, Theme.FONT_SUBTITLE);
        bottom.add(selectionStatusLbl, BorderLayout.WEST);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRow.setOpaque(false);
        ModernComponents.ModernButton cancelBtn = Theme.createButton("Vazgeç", Theme.ACCENT_SLATE);
        cancelBtn.addActionListener(e -> dispose());
        confirmBtn = Theme.createButton("Koltuğu onayla", AeroUI.RED);
        confirmBtn.setEnabled(pendingSeat != null);
        confirmBtn.addActionListener(e -> {
            this.selectedSeat = this.pendingSeat;
            dispose();
        });
        btnRow.add(cancelBtn);
        btnRow.add(confirmBtn);
        bottom.add(btnRow, BorderLayout.EAST);

        add(bottom, BorderLayout.SOUTH);
    }

    private class SeatButton extends JButton {
        private final String seatCode;
        private final boolean occupied;
        private final boolean allowedCabin;
        private final Color normalColor;
        private boolean hovered = false;

        SeatButton(String seatCode, Flight flight, boolean isBusSeat, boolean isExit, boolean businessOnly) {
            super(seatCode);
            this.seatCode = seatCode;
            this.occupied = flight.isSeatOccupied(seatCode);
            this.allowedCabin = (businessOnly == isBusSeat);
            this.normalColor = isBusSeat ? AeroUI.INK
                    : (isExit ? new Color(0x00796B) : Theme.ACCENT_BLUE);

            setPreferredSize(new Dimension(isBusSeat ? 69 : 56, 42));
            setFont(new Font("Consolas", Font.BOLD, 11));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);

            String pos = (seatCode.endsWith("A") || seatCode.endsWith("F")) ? "Cam Kenarı"
                    : ((seatCode.endsWith("B") || seatCode.endsWith("E")) ? "Orta Koltuk" : "Koridor");

            if (occupied) {
                setEnabled(false);
                setToolTipText(seatCode + " — Dolu");
            } else if (!allowedCabin) {
                setEnabled(false);
                setToolTipText(seatCode + " — Seçili tarife paketi bu kabin için geçerli değil");
            } else {
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                setToolTipText(seatCode + " (" + pos + (isExit ? " • Acil Çıkış +450 TL" : "") + ")");
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                    @Override
                    public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
                });
                addActionListener(e -> {
                    pendingSeat = seatCode;
                    selectionStatusLbl.setText("Seçili koltuk: " + seatCode + " (" + pos + (isExit ? " • Acil Çıkış +450 TL" : "") + ")");
                    confirmBtn.setEnabled(true);
                    getContentPane().repaint();
                });
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            boolean isSelected = seatCode.equalsIgnoreCase(pendingSeat);
            Color fill;
            if (isSelected) fill = AeroUI.RED;
            else if (occupied) fill = new Color(0xFFDAD4);
            else if (!allowedCabin) fill = new Color(0xD5E0EA);
            else fill = hovered ? normalColor.brighter() : normalColor;

            int w = getWidth();
            int h = getHeight();

            // Ucak koltugu arkaligi
            g2.setColor(fill);
            g2.fillRoundRect(4, 2, w - 8, h - 8, 10, 10);

            // Baslik (headrest) seridi
            g2.setColor(new Color(255, 255, 255, isSelected ? 90 : 40));
            g2.fillRoundRect(10, 4, w - 20, 5, 4, 4);

            // Alt minder & kolcak
            g2.setColor(fill.darker());
            g2.fillRoundRect(2, h - 10, w - 4, 8, 6, 6);

            // Koltuk kodu metni
            g2.setColor((occupied || !allowedCabin) ? Theme.TEXT_SECONDARY : Color.WHITE);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int tx = (w - fm.stringWidth(seatCode)) / 2;
            int ty = ((h - 6) - fm.getHeight()) / 2 + fm.getAscent() + 2;
            g2.drawString(seatCode, tx, ty);

            g2.dispose();
        }
    }

    private JPanel makeLegendChip(String text, Color c) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        p.setOpaque(false);
        JPanel box = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(c);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 5, 5);
                g2.dispose();
            }
        };
        box.setOpaque(false);
        box.setPreferredSize(new Dimension(14, 14));
        p.add(box);
        p.add(Theme.createLabel(text, Theme.TEXT_SECONDARY, Theme.FONT_SMALL));
        return p;
    }

    public String getSelectedSeat() {
        return selectedSeat;
    }
}
