package com.aeroops.ui;

import com.aeroops.model.Flight;
import com.aeroops.model.FlightStatus;
import com.aeroops.model.TicketStatus;
import com.aeroops.service.AirportService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.Consumer;

public class FidsPanel extends JPanel {
    private final AirportService service;
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField searchField;
    private JComboBox<String> statusFilter;

    private ModernComponents.KpiCard kpiFlights;
    private ModernComponents.KpiCard kpiActivePax;
    private ModernComponents.KpiCard kpiAvgLoad;
    private ModernComponents.KpiCard kpiDelayed;

    public FidsPanel(AirportService service, Consumer<String> onBookFlightSelected) {
        this.service = service;

        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG_DARK);
        setBorder(new EmptyBorder(16, 18, 16, 18));

        // Ust KPI Kartlari + Filtre Barini tasiyan kapsayici
        JPanel northWrap = new JPanel(new BorderLayout(0, 12));
        northWrap.setOpaque(false);

        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiGrid.setOpaque(false);
        kpiFlights = new ModernComponents.KpiCard("Planlı Uçuşlar", "0", "Aktif Seferler", Theme.ACCENT_BLUE);
        kpiActivePax = new ModernComponents.KpiCard("Aktif Biletler", "0", "Kayıtlı Yolcular", Theme.ACCENT_GREEN);
        kpiAvgLoad = new ModernComponents.KpiCard("Ortalama Doluluk", "%0", "Tüm seferler", Theme.ACCENT_GOLD);
        kpiDelayed = new ModernComponents.KpiCard("Rötar / Kritik", "0", "Operasyon Takibi", Theme.ACCENT_RED);
        kpiGrid.add(kpiFlights);
        kpiGrid.add(kpiActivePax);
        kpiGrid.add(kpiAvgLoad);
        kpiGrid.add(kpiDelayed);
        northWrap.add(kpiGrid, BorderLayout.NORTH);

        // Filtre ve Aksiyon Cubugu
        ModernComponents.RoundedPanel filterBar = new ModernComponents.RoundedPanel(12, Theme.BG_PANEL);
        filterBar.setLayout(new BorderLayout(10, 0));
        filterBar.setBorder(new EmptyBorder(10, 14, 10, 14));

        JPanel leftSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftSearch.setOpaque(false);
        leftSearch.add(Theme.createLabel("Sefer, şehir veya havayolu", Theme.TEXT_SECONDARY, Theme.FONT_SECTION));

        searchField = new JTextField(20);
        Theme.styleTextField(searchField);
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refreshData(); }
            @Override public void removeUpdate(DocumentEvent e) { refreshData(); }
            @Override public void changedUpdate(DocumentEvent e) { refreshData(); }
        });
        leftSearch.add(searchField);

        statusFilter = new JComboBox<>();
        statusFilter.addItem("Tüm durumlar");
        for (FlightStatus fs : FlightStatus.values()) statusFilter.addItem(fs.getLabel());
        Theme.styleComboBox(statusFilter);
        statusFilter.addActionListener(e -> refreshData());
        leftSearch.add(statusFilter);
        filterBar.add(leftSearch, BorderLayout.WEST);

        JPanel rightBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightBtns.setOpaque(false);
        ModernComponents.ModernButton refreshBtn = Theme.createButton("Yenile", Theme.BG_CARD);
        refreshBtn.addActionListener(e -> refreshData());
        rightBtns.add(refreshBtn);

        ModernComponents.ModernButton quickBookBtn = Theme.createButton("Bilet al   →", AeroUI.RED);
        rightBtns.add(quickBookBtn);
        filterBar.add(rightBtns, BorderLayout.EAST);

        northWrap.add(filterBar, BorderLayout.SOUTH);
        add(northWrap, BorderLayout.NORTH);

        // FIDS Tablo Karti
        ModernComponents.RoundedPanel tableCard = new ModernComponents.RoundedPanel(14, Theme.BG_PANEL);
        tableCard.setLayout(new BorderLayout(0, 8));
        tableCard.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel tableHeaderBar = new JPanel(new BorderLayout());
        tableHeaderBar.setOpaque(false);
        tableHeaderBar.add(Theme.createLabel("Seferler",
                AeroUI.INK, JourneyPanel.face(19,true)), BorderLayout.WEST);
        tableCard.add(tableHeaderBar, BorderLayout.NORTH);

        String[] cols = {
                "Sefer", "Havayolu", "Kalkış", "Varış", "Tarih", "Plan",
                "Tahmini", "Terminal", "Kontuar", "Kapı", "Uçak",
                "Doluluk", "Taban fiyat", "Durum"
        };
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        table = new JTable(tableModel);
        Theme.styleTable(table);
        table.setRowHeight(50);
        table.getColumnModel().getColumn(11).setCellRenderer(new ModernComponents.LoadFactorBarRenderer());
        table.getColumnModel().getColumn(13).setCellRenderer(new ModernComponents.StatusBadgeRenderer());
        table.getColumnModel().getColumn(11).setPreferredWidth(115);
        table.getColumnModel().getColumn(13).setPreferredWidth(120);

        quickBookBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Lütfen tablodan bir uçuş seçiniz.");
                return;
            }
            String flightNo = (String) tableModel.getValueAt(row, 0);
            onBookFlightSelected.accept(flightNo);
        });

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = table.getSelectedRow();
                    if (row >= 0) {
                        String flightNo = (String) tableModel.getValueAt(row, 0);
                        onBookFlightSelected.accept(flightNo);
                    }
                }
            }
        });

        // Keep extra details available without crowding the route and status columns.
        var cm=table.getColumnModel();
        int[] sequence={0,2,3,4,6,9,13,12,1,11,5,7,8,10};
        for(int i=0;i<sequence.length;i++)cm.moveColumn(table.convertColumnIndexToView(sequence[i]),i);
        AeroUI.columns(table,84,153,152,106,123,65,145,115,150,130,84,104,95,159);
        tableCard.add(Theme.createDarkScrollPane(table), BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);

        refreshData();
    }

    public void refreshData() {
        tableModel.setRowCount(0);
        String q = searchField.getText().trim().toLowerCase();
        String st = (String) statusFilter.getSelectedItem();

        List<Flight> list = service.getAllFlights();
        int delayedOrCrit = 0;
        double lfSum = 0;

        for (Flight f : list) {
            lfSum += f.getLoadFactorPercent();
            if (f.getStatus() == FlightStatus.DELAYED || f.getStatus() == FlightStatus.CANCELLED) {
                delayedOrCrit++;
            }

            boolean matchText = q.isEmpty()
                    || f.getFlightNumber().toLowerCase().contains(q)
                    || f.getAirline().toLowerCase().contains(q)
                    || f.getOrigin().toLowerCase().contains(q)
                    || f.getDestination().toLowerCase().contains(q);
            boolean matchStatus = st == null || "Tüm durumlar".equals(st) || f.getStatus().getLabel().equals(st);

            if (matchText && matchStatus) {
                tableModel.addRow(new Object[]{
                        f.getFlightNumber(),
                        f.getAirline(),
                        f.getOrigin(),
                        f.getDestination(),
                        JourneyPanel.pretty(f.getDepartureDate()),
                        f.getScheduledTime(),
                        f.getDelayMinutes() > 0 ? f.getEstimatedTime() + " (+" + f.getDelayMinutes() + "dk)" : f.getEstimatedTime(),
                        f.getTerminal(),
                        f.getCheckInCounter(),
                        f.getGate(),
                        f.getAircraftType().getModelName(),
                        String.format("%d/%d %%%.0f", f.getBookedCount(), f.getTotalCapacity(), f.getLoadFactorPercent()),
                        String.format("%.0f TL", f.getCurrentDynamicBasePrice()),
                        f.getStatus().getLabel()
                });
            }
        }

        long activeTickets = service.getAllTickets().stream()
                .filter(t -> t.getStatus() != TicketStatus.CANCELLED)
                .count();
        double avgLf = list.isEmpty() ? 0.0 : lfSum / list.size();

        kpiFlights.setValue(String.valueOf(list.size()), "Toplam Planlı Sefer");
        kpiActivePax.setValue(String.valueOf(activeTickets), "Onaylı & Check-in Bilet");
        kpiAvgLoad.setValue(String.format("%%%.1f", avgLf), "Kabin Doluluk Oranı");
        kpiDelayed.setValue(String.valueOf(delayedOrCrit), delayedOrCrit == 0 ? "Tüm Uçuşlar Normal" : "Dikkat Gerektiren Sefer");
    }
}
