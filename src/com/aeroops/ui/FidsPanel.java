package com.aeroops.ui;

import com.aeroops.model.Flight;
import com.aeroops.model.FlightStatus;
import com.aeroops.service.AirportService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.function.Consumer;

public class FidsPanel extends JPanel {
    private final AirportService service;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField searchField;
    private final JComboBox<String> statusFilter;

    public FidsPanel(AirportService service, Consumer<String> onBookFlightSelected) {
        this.service = service;

        setLayout(new BorderLayout(10, 10));
        setBackground(Theme.BG_DARK);
        setBorder(new EmptyBorder(12, 14, 12, 14));

        JPanel topBar = new JPanel(new BorderLayout(10, 0));
        topBar.setBackground(Theme.BG_PANEL);
        topBar.setBorder(new EmptyBorder(10, 14, 10, 14));

        JLabel title = Theme.createLabel("FIDS — CANLI UÇUŞ BİLGİ EKRANI (DEPARTURES / ARRIVALS)", Theme.ACCENT_GOLD, Theme.FONT_SUBTITLE);
        topBar.add(title, BorderLayout.WEST);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filters.setOpaque(false);
        filters.add(Theme.createLabel("Ara (Sefer/Şehir/Havayolu):", Theme.TEXT_LIGHT, Theme.FONT_BODY));
        searchField = new JTextField(16);
        searchField.addActionListener(e -> refreshData());
        filters.add(searchField);

        statusFilter = new JComboBox<>();
        statusFilter.addItem("TÜM DURUMLAR");
        for (FlightStatus fs : FlightStatus.values()) statusFilter.addItem(fs.getLabel());
        statusFilter.addActionListener(e -> refreshData());
        filters.add(statusFilter);

        JButton refreshBtn = Theme.createButton("Filtrele / Yenile", Theme.ACCENT_BLUE);
        refreshBtn.addActionListener(e -> refreshData());
        filters.add(refreshBtn);

        JButton quickBookBtn = Theme.createButton("Seçili Uçuşa Bilet Al ➔", Theme.ACCENT_GREEN);
        quickBookBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Lütfen tablodan bir uçuş seçiniz.");
                return;
            }
            String flightNo = (String) tableModel.getValueAt(row, 0);
            onBookFlightSelected.accept(flightNo);
        });
        filters.add(quickBookBtn);

        topBar.add(filters, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        String[] cols = {
                "SEFER", "HAVAYOLU", "KALKIŞ", "VARIŞ", "TARİH", "PLAN (STD)",
                "TAHMİNİ (ETD)", "TERMİNAL", "KONTUAR", "KAPI", "UÇAK TİPİ",
                "DOLULUK", "GÜNCEL FİYAT", "DURUM"
        };
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        table = new JTable(tableModel);
        table.setRowHeight(32);
        table.setFont(new Font("Consolas", Font.BOLD, 12));
        table.setBackground(new Color(10, 15, 28));
        table.setForeground(new Color(248, 250, 252));
        table.setGridColor(new Color(30, 41, 59));
        table.setSelectionBackground(new Color(30, 64, 175));
        table.setSelectionForeground(Color.WHITE);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(Theme.BG_CARD);
        table.getTableHeader().setForeground(Theme.ACCENT_GOLD);

        table.getColumnModel().getColumn(13).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean isSel, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, isSel, hasFocus, row, col);
                setHorizontalAlignment(SwingConstants.CENTER);
                String s = val == null ? "" : val.toString();
                if (!isSel) {
                    c.setBackground(new Color(10, 15, 28));
                    if (s.contains("ZAMANINDA")) c.setForeground(new Color(52, 211, 153));
                    else if (s.contains("BİNİŞ") || s.contains("CHECK-IN")) c.setForeground(new Color(56, 189, 248));
                    else if (s.contains("RÖTAR") || s.contains("SON ÇAĞRI")) c.setForeground(new Color(251, 191, 36));
                    else if (s.contains("İPTAL") || s.contains("KAPANDI")) c.setForeground(new Color(248, 113, 113));
                    else c.setForeground(Color.WHITE);
                }
                return c;
            }
        });

        JScrollPane sp = new JScrollPane(table);
        sp.getViewport().setBackground(new Color(10, 15, 28));
        add(sp, BorderLayout.CENTER);

        refreshData();
    }

    public void refreshData() {
        tableModel.setRowCount(0);
        String q = searchField.getText().trim().toLowerCase();
        String st = (String) statusFilter.getSelectedItem();

        List<Flight> list = service.getAllFlights();
        for (Flight f : list) {
            boolean matchText = q.isEmpty()
                    || f.getFlightNumber().toLowerCase().contains(q)
                    || f.getAirline().toLowerCase().contains(q)
                    || f.getOrigin().toLowerCase().contains(q)
                    || f.getDestination().toLowerCase().contains(q);
            boolean matchStatus = "TÜM DURUMLAR".equals(st) || f.getStatus().getLabel().equals(st);

            if (matchText && matchStatus) {
                tableModel.addRow(new Object[]{
                        f.getFlightNumber(),
                        f.getAirline(),
                        f.getOrigin(),
                        f.getDestination(),
                        f.getDepartureDate(),
                        f.getScheduledTime(),
                        f.getDelayMinutes() > 0 ? f.getEstimatedTime() + " (+" + f.getDelayMinutes() + "dk)" : f.getEstimatedTime(),
                        f.getTerminal(),
                        f.getCheckInCounter(),
                        f.getGate(),
                        f.getAircraftType().getModelName(),
                        String.format("%d/%d (%%%.0f)", f.getBookedCount(), f.getTotalCapacity(), f.getLoadFactorPercent()),
                        String.format("%.0f TL", f.getCurrentDynamicBasePrice()),
                        f.getStatus().getLabel()
                });
            }
        }
    }
}
