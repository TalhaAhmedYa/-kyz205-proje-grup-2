package com.aeroops.ui;

import com.aeroops.model.Flight;
import com.aeroops.model.Ticket;
import com.aeroops.model.TicketStatus;
import com.aeroops.service.AirportService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class GateBoardingPanel extends JPanel {
    private final AirportService service;
    private final Runnable onDataChanged;

    private final JComboBox<Flight> flightCombo = new JComboBox<>();
    private final JTextField scanField = new JTextField(14);
    private final JLabel gateTitleLbl = Theme.createLabel("GATE —", AeroUI.INK, JourneyPanel.face(23,true));
    private final JLabel gateRouteLbl = Theme.createLabel("Uçuş seçiniz", Theme.TEXT_MUTED, Theme.FONT_SMALL);
    private final JLabel statusBanner = new JLabel("PNR girin veya listeden bir yolcuya çift tıklayın.", SwingConstants.CENTER);
    private final JProgressBar boardingBar = new JProgressBar(0, 100);
    private DefaultTableModel tableModel;
    private JTable table;

    public GateBoardingPanel(AirportService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG_DARK);
        setBorder(new EmptyBorder(16, 18, 16, 18));

        Theme.styleComboBox(flightCombo);
        flightCombo.setPreferredSize(new Dimension(345, 40));
        Theme.styleTextField(scanField);
        scanField.setFont(Theme.FONT_MONO);
        scanField.setPreferredSize(new Dimension(165, 40));

        ModernComponents.RoundedPanel topCard = new ModernComponents.RoundedPanel(14, Theme.BG_PANEL);
        topCard.setLayout(new BorderLayout(0, 12));
        topCard.setBorder(new EmptyBorder(14, 18, 14, 18));

        // 1. Satir: Buyuk GATE basligi ve altinda rota bilgisi (asla ust uste binmez)
        JPanel titleRow = new JPanel(new BorderLayout(12, 0));
        titleRow.setOpaque(false);
        JPanel titleStack = new JPanel(new GridLayout(2, 1, 0, 2));
        titleStack.setOpaque(false);
        titleStack.add(gateTitleLbl);
        titleStack.add(gateRouteLbl);
        titleRow.add(titleStack, BorderLayout.WEST);

        // 2. Satir: Kontroller (Ucus secimi + PNR tarama + Onay butonu)
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        controls.setOpaque(false);
        controls.add(Theme.createLabel("Uçuş:", Theme.TEXT_SECONDARY, Theme.FONT_SECTION));
        flightCombo.addActionListener(e -> refreshBoardingView());
        controls.add(flightCombo);

        controls.add(Box.createHorizontalStrut(8));
        controls.add(Theme.createLabel("PNR / E-Bilet:", Theme.TEXT_SECONDARY, Theme.FONT_SECTION));
        scanField.addActionListener(e -> scanPassenger());
        controls.add(scanField);

        ModernComponents.ModernButton scanBtn = Theme.createButton("Binişi onayla   →", AeroUI.RED, 10);
        scanBtn.setPreferredSize(new Dimension(180, 40));
        scanBtn.addActionListener(e -> scanPassenger());
        controls.add(scanBtn);

        JPanel headerBlock = new JPanel(new BorderLayout(0, 10));
        headerBlock.setOpaque(false);
        headerBlock.add(titleRow, BorderLayout.NORTH);
        headerBlock.add(controls, BorderLayout.SOUTH);

        topCard.add(headerBlock, BorderLayout.NORTH);

        // Orta: Durum bandi
        statusBanner.setOpaque(true);
        statusBanner.setBackground(Theme.BG_CARD);
        statusBanner.setForeground(Theme.TEXT_LIGHT);
        statusBanner.setFont(new Font("Segoe UI", Font.BOLD, 14));
        statusBanner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER_SUBTLE),
                new EmptyBorder(12, 14, 12, 14)
        ));
        topCard.add(statusBanner, BorderLayout.CENTER);

        // Alt: Ilerleme cubugu
        boardingBar.setStringPainted(true);
        boardingBar.setFont(Theme.FONT_SECTION);
        boardingBar.setBackground(Theme.BG_INPUT);
        boardingBar.setForeground(Theme.ACCENT_GREEN);
        boardingBar.setBorder(BorderFactory.createLineBorder(Theme.BORDER_SUBTLE));
        boardingBar.setPreferredSize(new Dimension(0, 28));
        topCard.add(boardingBar, BorderLayout.SOUTH);

        add(topCard, BorderLayout.NORTH);

        ModernComponents.RoundedPanel tableCard = new ModernComponents.RoundedPanel(14, Theme.BG_PANEL);
        tableCard.setLayout(new BorderLayout(0, 8));
        tableCard.setBorder(new EmptyBorder(12, 14, 12, 14));
        tableCard.add(Theme.createLabel("Yolcu listesi", AeroUI.INK, JourneyPanel.face(18,true)), BorderLayout.NORTH);

        String[] cols = {"Sıra", "PNR", "Yolcu", "Koltuk", "Biniş grubu", "Bagaj etiketi", "SSR", "Durum", "Biniş saati"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        Theme.styleTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(85);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(3).setPreferredWidth(70);
        table.getColumnModel().getColumn(4).setPreferredWidth(175);
        table.getColumnModel().getColumn(5).setPreferredWidth(110);
        table.getColumnModel().getColumn(6).setPreferredWidth(65);
        table.getColumnModel().getColumn(7).setPreferredWidth(135);
        table.getColumnModel().getColumn(8).setPreferredWidth(110);
        table.getColumnModel().getColumn(7).setCellRenderer(new ModernComponents.StatusBadgeRenderer());

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int r = table.getSelectedRow();
                    if (r >= 0) {
                        scanField.setText((String) tableModel.getValueAt(r, 1));
                        scanField.requestFocusInWindow();
                    }
                }
            }
        });

        tableCard.add(Theme.createDarkScrollPane(table), BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);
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

        gateTitleLbl.setText("Kapı " + f.getGate() + "  •  " + f.getFlightNumber());
        gateRouteLbl.setText(f.getAirline() + "  |  " + f.getOrigin() + " → " + f.getDestination()
                + "  |  " + f.getDepartureDate() + " " + f.getEstimatedTime() + "  |  " + f.getStatus().getLabel());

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
        boardingBar.setString(String.format("Kapı %s  |  Uçağa Binen: %d  |  Check-in: %d  |  Aktif Yolcu: %d  (%%%d)",
                f.getGate(), boarded, checkedInOrBoarded, activeBooked, pct));
    }

    private void scanPassenger() {
        Flight f = (Flight) flightCombo.getSelectedItem();
        if (f == null) return;
        String code = scanField.getText().trim();
        if (code.isEmpty()) return;

        try {
            String msg = service.boardPassengerAtGate(f.getFlightNumber(), code);
            statusBanner.setBackground(new Color(0xDBF5EF));
            statusBanner.setForeground(Theme.ACCENT_GREEN);
            statusBanner.setText("Biniş onaylandı (" + msg + ")");
            scanField.setText("");
            refreshBoardingView();
            onDataChanged.run();
        } catch (Exception ex) {
            statusBanner.setBackground(new Color(0xFFE9E5));
            statusBanner.setForeground(Theme.ACCENT_RED);
            statusBanner.setText("Biniş reddedildi. " + ex.getMessage());
            Toolkit.getDefaultToolkit().beep();
        }
    }
}
