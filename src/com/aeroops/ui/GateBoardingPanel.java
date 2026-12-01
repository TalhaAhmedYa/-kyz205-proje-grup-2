package com.aeroops.ui;

import com.aeroops.model.Flight;
import com.aeroops.model.Ticket;
import com.aeroops.model.TicketStatus;
import com.aeroops.service.AirportService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class GateBoardingPanel extends JPanel {
    private final AirportService service;
    private final Runnable onDataChanged;

    private final JComboBox<Flight> flightCombo = new JComboBox<>();
    private final JTextField scanField = new JTextField(16);
    private final JLabel statusBanner = new JLabel("KAPI TARAYICI HAZIR — PNR VEYA E-BİLET OKUTUN", SwingConstants.CENTER);
    private final JProgressBar boardingBar = new JProgressBar(0, 100);
    private final DefaultTableModel tableModel;

    public GateBoardingPanel(AirportService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(12, 12));
        setBackground(Theme.BG_DARK);
        setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel top = new JPanel(new BorderLayout(10, 10));
        top.setBackground(Theme.BG_PANEL);
        top.setBorder(new EmptyBorder(12, 14, 12, 14));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        controls.setOpaque(false);
        controls.add(Theme.createLabel("Aktif Kapı Uçuşu:", Theme.ACCENT_GOLD, Theme.FONT_SUBTITLE));
        flightCombo.addActionListener(e -> refreshBoardingView());
        controls.add(flightCombo);

        controls.add(Theme.createLabel("Biniş Kartı Tara (PNR):", Theme.TEXT_LIGHT, Theme.FONT_BODY));
        scanField.setFont(Theme.FONT_MONO);
        scanField.addActionListener(e -> scanPassenger());
        controls.add(scanField);

        JButton scanBtn = Theme.createButton("TARAYICI ONAYLA (BOARD)", Theme.ACCENT_GREEN);
        scanBtn.addActionListener(e -> scanPassenger());
        controls.add(scanBtn);

        top.add(controls, BorderLayout.NORTH);

        statusBanner.setOpaque(true);
        statusBanner.setBackground(Theme.BG_CARD);
        statusBanner.setForeground(Theme.TEXT_LIGHT);
        statusBanner.setFont(new Font("Segoe UI", Font.BOLD, 16));
        statusBanner.setBorder(new EmptyBorder(12, 10, 12, 10));
        top.add(statusBanner, BorderLayout.CENTER);

        boardingBar.setStringPainted(true);
        boardingBar.setFont(Theme.FONT_SUBTITLE);
        boardingBar.setForeground(Theme.ACCENT_GREEN);
        boardingBar.setPreferredSize(new Dimension(0, 26));
        top.add(boardingBar, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);

        String[] cols = {"SEQ", "PNR", "YOLCU ADI", "KOLTUK", "BİNİŞ GRUBU", "BAGAJ TAG", "SSR", "DURUM", "BİNİŞ SAATİ"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setFont(Theme.FONT_MONO);
        table.setBackground(new Color(12, 19, 34));
        table.setForeground(Theme.TEXT_LIGHT);
        table.getTableHeader().setBackground(Theme.BG_CARD);
        table.getTableHeader().setForeground(Theme.ACCENT_GOLD);

        add(new JScrollPane(table), BorderLayout.CENTER);
        refreshFlights();
    }

    public void refreshFlights() {
        Flight prev = (Flight) flightCombo.getSelectedItem();
        flightCombo.removeAllItems();
        for (Flight f : service.getAllFlights()) {
            flightCombo.addItem(f);
        }
        if (prev != null) {
            for (int i = 0; i < flightCombo.getItemCount(); i++) {
                if (flightCombo.getItemAt(i).getFlightNumber().equals(prev.getFlightNumber())) {
                    flightCombo.setSelectedIndex(i);
                    break;
                }
            }
        }
        refreshBoardingView();
    }

    public void refreshBoardingView() {
        tableModel.setRowCount(0);
        Flight f = (Flight) flightCombo.getSelectedItem();
        if (f == null) return;

        List<Ticket> list = service.getTicketsByFlight(f.getFlightNumber());
        int activeBooked = 0;
        int checkedInOrBoarded = 0;
        int boarded = 0;

        for (Ticket t : list) {
            if (t.getStatus() != TicketStatus.CANCELLED) activeBooked++;
            if (t.getStatus() == TicketStatus.CHECKED_IN || t.getStatus() == TicketStatus.BOARDED) checkedInOrBoarded++;
            if (t.getStatus() == TicketStatus.BOARDED) boarded++;

            tableModel.addRow(new Object[]{
                    t.getBoardingSequenceNo() > 0 ? String.format("#%03d", t.getBoardingSequenceNo()) : "-",
                    t.getPnr(),
                    t.getPassenger().getFullName(),
                    t.getSeatNumber(),
                    t.getBoardingGroup().isBlank() ? "-" : t.getBoardingGroup(),
                    t.getBaggageTagId().isBlank() ? "-" : t.getBaggageTagId(),
                    t.getSsrCode().name(),
                    t.getStatus().getLabel(),
                    t.getBoardedAt().isBlank() ? "-" : t.getBoardedAt()
            });
        }

        int pct = activeBooked == 0 ? 0 : (boarded * 100 / activeBooked);
        boardingBar.setValue(pct);
        boardingBar.setString(String.format("Kapı %s | Uçağa Binen: %d | Check-in: %d | Aktif Yolcu: %d (%%%d)",
                f.getGate(), boarded, checkedInOrBoarded, activeBooked, pct));
    }

    private void scanPassenger() {
        Flight f = (Flight) flightCombo.getSelectedItem();
        if (f == null) return;
        String code = scanField.getText().trim();
        if (code.isEmpty()) return;

        try {
            String msg = service.boardPassengerAtGate(f.getFlightNumber(), code);
            statusBanner.setBackground(new Color(6, 95, 70));
            statusBanner.setForeground(Color.WHITE);
            statusBanner.setText("✔ BİNİŞ ONAYLANDI — İYİ UÇUŞLAR! (" + msg + ")");
            scanField.setText("");
            refreshBoardingView();
            onDataChanged.run();
        } catch (Exception ex) {
            statusBanner.setBackground(new Color(153, 27, 27));
            statusBanner.setForeground(Color.WHITE);
            statusBanner.setText("✖ REDDEDİLDİ: " + ex.getMessage());
            Toolkit.getDefaultToolkit().beep();
        }
    }
}
