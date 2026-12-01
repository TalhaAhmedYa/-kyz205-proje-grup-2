package com.aeroops.ui;

import com.aeroops.model.AircraftType;
import com.aeroops.model.Flight;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class SeatMapDialog extends JDialog {
    private String selectedSeat = null;

    public SeatMapDialog(Window owner, Flight flight, boolean businessOnly, String currentSeat) {
        super(owner, "2D Kabin Koltuk Haritası — " + flight.getFlightNumber() + " (" + flight.getAircraftType().getModelName() + ")", ModalityType.APPLICATION_MODAL);
        setSize(680, 720);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(Theme.BG_DARK);

        AircraftType ac = flight.getAircraftType();

        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.setBackground(Theme.BG_PANEL);
        top.setBorder(new EmptyBorder(12, 16, 12, 16));

        JLabel title = Theme.createLabel(
                "✈ " + ac.getModelName() + "  |  Seçilebilir Kabin: " + (businessOnly ? "BUSINESS CLASS" : "ECONOMY CLASS"),
                Theme.TEXT_LIGHT, Theme.FONT_SUBTITLE);
        top.add(title, BorderLayout.NORTH);

        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 4));
        legend.setOpaque(false);
        legend.add(makeLegendChip("Business Boş", new Color(217, 119, 6)));
        legend.add(makeLegendChip("Economy Boş", new Color(16, 185, 129)));
        legend.add(makeLegendChip("Acil Çıkış (+450 TL)", new Color(14, 165, 233)));
        legend.add(makeLegendChip("Dolu", new Color(127, 29, 29)));
        legend.add(makeLegendChip("Seçili", new Color(168, 85, 247)));
        top.add(legend, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        JPanel cabinPanel = new JPanel();
        cabinPanel.setLayout(new BoxLayout(cabinPanel, BoxLayout.Y_AXIS));
        cabinPanel.setBackground(Theme.BG_DARK);
        cabinPanel.setBorder(new EmptyBorder(12, 24, 12, 24));

        JLabel cockpit = Theme.createLabel("▲  KOKPİT / UÇAK BURNU  ▲", Theme.ACCENT_GOLD, Theme.FONT_MONO);
        cockpit.setAlignmentX(Component.CENTER_ALIGNMENT);
        cabinPanel.add(cockpit);
        cabinPanel.add(Box.createVerticalStrut(10));

        JLabel busLbl = Theme.createLabel("── BUSINESS CLASS (2-2 GENİŞ KOLTUK) ──", Theme.ACCENT_GOLD, Theme.FONT_SUBTITLE);
        busLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        cabinPanel.add(busLbl);
        cabinPanel.add(Box.createVerticalStrut(6));

        String[] busCols = {"A", "C", "", "D", "F"};
        for (int row = 1; row <= ac.getBusinessRows(); row++) {
            JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
            rowPanel.setOpaque(false);
            for (String col : busCols) {
                if (col.isEmpty()) {
                    JLabel aisle = Theme.createLabel(String.format("%02d", row), Theme.TEXT_MUTED, Theme.FONT_MONO);
                    aisle.setPreferredSize(new Dimension(36, 30));
                    aisle.setHorizontalAlignment(SwingConstants.CENTER);
                    rowPanel.add(aisle);
                } else {
                    String seatCode = row + col;
                    rowPanel.add(createSeatButton(seatCode, flight, true, false, businessOnly, currentSeat));
                }
            }
            cabinPanel.add(rowPanel);
        }

        cabinPanel.add(Box.createVerticalStrut(14));
        JLabel ecoLbl = Theme.createLabel("── ECONOMY CLASS (3-3 STANDART KABİN) ──", Theme.ACCENT_GREEN, Theme.FONT_SUBTITLE);
        ecoLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        cabinPanel.add(ecoLbl);
        cabinPanel.add(Box.createVerticalStrut(6));

        String[] ecoCols = {"A", "B", "C", "", "D", "E", "F"};
        int startEco = ac.getBusinessRows() + 1;
        int endEco = ac.getBusinessRows() + ac.getEconomyRows();
        for (int row = startEco; row <= endEco; row++) {
            boolean isExit = (row == ac.getExitRowNumber());
            if (isExit) {
                JLabel exitBanner = Theme.createLabel("⚡ ACİL ÇIKIŞ SIRASI (GENİŞ DİZ MESAFESİ +450 TL) ⚡", Theme.ACCENT_BLUE, new Font("Segoe UI", Font.BOLD, 11));
                exitBanner.setAlignmentX(Component.CENTER_ALIGNMENT);
                cabinPanel.add(exitBanner);
            }
            JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 3));
            rowPanel.setOpaque(false);
            for (String col : ecoCols) {
                if (col.isEmpty()) {
                    JLabel aisle = Theme.createLabel(String.format("%02d", row), Theme.TEXT_MUTED, Theme.FONT_MONO);
                    aisle.setPreferredSize(new Dimension(32, 28));
                    aisle.setHorizontalAlignment(SwingConstants.CENTER);
                    rowPanel.add(aisle);
                } else {
                    String seatCode = row + col;
                    rowPanel.add(createSeatButton(seatCode, flight, false, isExit, businessOnly, currentSeat));
                }
            }
            cabinPanel.add(rowPanel);
        }

        JScrollPane scroll = new JScrollPane(cabinPanel);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setBorder(null);
        add(scroll, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setBackground(Theme.BG_PANEL);
        JButton cancelBtn = Theme.createButton("İptal", new Color(71, 85, 105));
        cancelBtn.addActionListener(e -> dispose());
        bottom.add(cancelBtn);
        add(bottom, BorderLayout.SOUTH);
    }

    private JButton createSeatButton(String seatCode, Flight flight, boolean isBusSeat,
                                     boolean isExit, boolean businessOnly, String currentSeat) {
        JButton btn = new JButton(seatCode);
        btn.setPreferredSize(new Dimension(isBusSeat ? 66 : 56, 32));
        btn.setFont(new Font("Consolas", Font.BOLD, 12));
        btn.setFocusPainted(false);

        boolean occupied = flight.isSeatOccupied(seatCode);
        boolean isCurrent = seatCode.equalsIgnoreCase(currentSeat);
        boolean allowedCabin = (businessOnly == isBusSeat);

        if (isCurrent) {
            btn.setBackground(new Color(168, 85, 247));
            btn.setForeground(Color.WHITE);
            btn.setToolTipText("Mevcut Seçiminiz");
        } else if (occupied) {
            btn.setBackground(new Color(127, 29, 29));
            btn.setForeground(new Color(252, 165, 165));
            btn.setEnabled(false);
            btn.setToolTipText("Dolu Koltuk");
        } else if (!allowedCabin) {
            btn.setBackground(new Color(51, 65, 85));
            btn.setForeground(Theme.TEXT_MUTED);
            btn.setEnabled(false);
            btn.setToolTipText("Seçtiğiniz ücret paketi bu kabin için geçerli değil");
        } else {
            Color bg = isBusSeat ? new Color(217, 119, 6)
                    : (isExit ? new Color(14, 165, 233) : new Color(16, 185, 129));
            btn.setBackground(bg);
            btn.setForeground(Color.WHITE);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.addActionListener(e -> {
                this.selectedSeat = seatCode;
                dispose();
            });
        }
        return btn;
    }

    private JPanel makeLegendChip(String text, Color c) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        p.setOpaque(false);
        JPanel box = new JPanel();
        box.setPreferredSize(new Dimension(14, 14));
        box.setBackground(c);
        p.add(box);
        p.add(Theme.createLabel(text, Theme.TEXT_LIGHT, new Font("Segoe UI", Font.PLAIN, 12)));
        return p;
    }

    public String getSelectedSeat() {
        return selectedSeat;
    }
}
