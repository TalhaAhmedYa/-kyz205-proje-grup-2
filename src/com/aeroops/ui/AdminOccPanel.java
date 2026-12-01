package com.aeroops.ui;

import com.aeroops.model.*;
import com.aeroops.service.AirportService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

public class AdminOccPanel extends JPanel {
    private final AirportService service;
    private final Runnable onDataChanged;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel container = new JPanel(cardLayout);

    private JComboBox<Flight> opsFlightCombo;
    private JComboBox<FlightStatus> opsStatusCombo;
    private JSpinner opsDelaySpinner;
    private JTextField opsGateField;
    private JTextField opsCounterField;

    private DefaultTableModel manifestModel;
    private JComboBox<String> manifestFilterCombo;

    private DefaultTableModel financeModel;
    private JLabel kpiRevenueLbl, kpiAncillaryLbl, kpiLoadFactorLbl, kpiRefundLbl;
    private JTextArea logArea;

    public AdminOccPanel(AirportService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout());
        setBackground(Theme.BG_DARK);

        container.add(buildLoginCard(), "LOGIN");
        container.add(buildDashboardCard(), "DASHBOARD");
        add(container, BorderLayout.CENTER);
        cardLayout.show(container, "LOGIN");
    }

    private JPanel buildLoginCard() {
        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setBackground(Theme.BG_DARK);

        JPanel box = new JPanel(new GridLayout(4, 1, 10, 10));
        box.setBackground(Theme.BG_PANEL);
        box.setBorder(new EmptyBorder(28, 36, 28, 36));

        box.add(Theme.createLabel("OCC — OPERASYON KONTROL MERKEZİ GİRİŞİ", Theme.ACCENT_GOLD, Theme.FONT_SUBTITLE));
        box.add(Theme.createLabel("Yönetici Şifresi (Varsayılan: admin123):", Theme.TEXT_LIGHT, Theme.FONT_BODY));

        JPasswordField passField = new JPasswordField(20);
        passField.setFont(Theme.FONT_MONO);
        box.add(passField);

        JButton loginBtn = Theme.createButton("Giriş Yap", Theme.ACCENT_BLUE);
        Runnable attempt = () -> {
            String pwd = new String(passField.getPassword());
            if (service.verifyAdminPassword(pwd)) {
                passField.setText("");
                refreshAllAdminViews();
                cardLayout.show(container, "DASHBOARD");
            } else {
                JOptionPane.showMessageDialog(this, "Hatalı şifre! (Varsayılan: admin123)", "Erişim Reddedildi", JOptionPane.ERROR_MESSAGE);
            }
        };
        loginBtn.addActionListener(e -> attempt.run());
        passField.addActionListener(e -> attempt.run());
        box.add(loginBtn);

        wrap.add(box);
        return wrap;
    }

    private JPanel buildDashboardCard() {
        JPanel main = new JPanel(new BorderLayout(8, 8));
        main.setBackground(Theme.BG_DARK);
        main.setBorder(new EmptyBorder(10, 12, 10, 12));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.BG_PANEL);
        header.setBorder(new EmptyBorder(8, 14, 8, 14));
        header.add(Theme.createLabel("OCC — HAVALİMANI OPERASYON, MANİFESTO & FİNANS YÖNETİMİ", Theme.ACCENT_GOLD, Theme.FONT_SUBTITLE), BorderLayout.WEST);

        JButton lockBtn = Theme.createButton("Oturumu Kilitle", Theme.ACCENT_RED);
        lockBtn.addActionListener(e -> cardLayout.show(container, "LOGIN"));
        header.add(lockBtn, BorderLayout.EAST);
        main.add(header, BorderLayout.NORTH);

        JTabbedPane subTabs = new JTabbedPane();
        subTabs.setFont(Theme.FONT_SUBTITLE);
        subTabs.addTab("Uçuş Operasyonları", buildFlightOpsTab());
        subTabs.addTab("Yolcu Manifestosu & Excel", buildManifestTab());
        subTabs.addTab("Finans & Doluluk (Revenue)", buildFinanceTab());
        subTabs.addTab("Sistem Denetim Logları", buildLogsTab());

        main.add(subTabs, BorderLayout.CENTER);
        return main;
    }

    private JPanel buildFlightOpsTab() {
        JPanel root = new JPanel(new GridLayout(1, 2, 14, 0));
        root.setBackground(Theme.BG_DARK);
        root.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel updatePanel = new JPanel(new GridBagLayout());
        updatePanel.setBackground(Theme.BG_PANEL);
        updatePanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Theme.ACCENT_BLUE), "Aktif Uçuş Durumu / Rötar / Kapı Güncelle",
                0, 0, Theme.FONT_SUBTITLE, Theme.ACCENT_GOLD));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 8, 8, 8);
        g.fill = GridBagConstraints.HORIZONTAL;

        opsFlightCombo = new JComboBox<>();
        opsStatusCombo = new JComboBox<>(FlightStatus.values());
        opsDelaySpinner = new JSpinner(new SpinnerNumberModel(0, 0, 720, 5));
        opsGateField = new JTextField(10);
        opsCounterField = new JTextField(10);

        opsFlightCombo.addActionListener(e -> {
            Flight f = (Flight) opsFlightCombo.getSelectedItem();
            if (f != null) {
                opsStatusCombo.setSelectedItem(f.getStatus());
                opsDelaySpinner.setValue(f.getDelayMinutes());
                opsGateField.setText(f.getGate());
                opsCounterField.setText(f.getCheckInCounter());
            }
        });

        addFormRow(updatePanel, g, 0, "Uçuş Seç:", opsFlightCombo);
        addFormRow(updatePanel, g, 1, "Yeni Durum:", opsStatusCombo);
        addFormRow(updatePanel, g, 2, "Rötar (Dakika):", opsDelaySpinner);
        addFormRow(updatePanel, g, 3, "Kapı (Gate):", opsGateField);
        addFormRow(updatePanel, g, 4, "Check-in Kontuarı:", opsCounterField);

        JButton saveOpsBtn = Theme.createButton("Operasyon Değişikliğini Uygula (FIDS'e Yansıt)", Theme.ACCENT_BLUE);
        saveOpsBtn.addActionListener(e -> {
            Flight f = (Flight) opsFlightCombo.getSelectedItem();
            if (f == null) return;
            service.updateFlightOperations(
                    f.getFlightNumber(),
                    (FlightStatus) opsStatusCombo.getSelectedItem(),
                    (Integer) opsDelaySpinner.getValue(),
                    opsGateField.getText().trim(),
                    opsCounterField.getText().trim()
            );
            onDataChanged.run();
            JOptionPane.showMessageDialog(this, f.getFlightNumber() + " güncellendi ve FIDS ekranına yansıtıldı.");
        });
        g.gridx = 0; g.gridy = 5; g.gridwidth = 2;
        updatePanel.add(saveOpsBtn, g);

        JPanel addPanel = new JPanel(new GridBagLayout());
        addPanel.setBackground(Theme.BG_PANEL);
        addPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Theme.ACCENT_GREEN), "Yeni Sefer Planla (Schedule New Flight)",
                0, 0, Theme.FONT_SUBTITLE, Theme.ACCENT_GREEN));

        JTextField fNo = new JTextField("TK2150");
        JTextField airline = new JTextField("Turkish Airlines");
        JTextField orig = new JTextField("ESB - Ankara");
        JTextField dest = new JTextField("ADB - İzmir");
        JTextField date = new JTextField(LocalDate.now().toString());
        JTextField time = new JTextField("21:30");
        JTextField gate = new JTextField("A11");
        JComboBox<String> term = new JComboBox<>(new String[]{"İç Hatlar", "Dış Hatlar"});
        JTextField counter = new JTextField("B01-B04");
        JComboBox<AircraftType> acCombo = new JComboBox<>(AircraftType.values());
        JTextField price = new JTextField("1650");
        JTextField miles = new JTextField("320");

        GridBagConstraints g2 = new GridBagConstraints();
        g2.insets = new Insets(4, 8, 4, 8);
        g2.fill = GridBagConstraints.HORIZONTAL;
        int r = 0;
        addFormRow(addPanel, g2, r++, "Uçuş Kodu:", fNo);
        addFormRow(addPanel, g2, r++, "Havayolu:", airline);
        addFormRow(addPanel, g2, r++, "Kalkış:", orig);
        addFormRow(addPanel, g2, r++, "Varış:", dest);
        addFormRow(addPanel, g2, r++, "Tarih (YYYY-AA-GG):", date);
        addFormRow(addPanel, g2, r++, "Saat (SS:DD):", time);
        addFormRow(addPanel, g2, r++, "Kapı (Gate):", gate);
        addFormRow(addPanel, g2, r++, "Terminal:", term);
        addFormRow(addPanel, g2, r++, "Kontuar:", counter);
        addFormRow(addPanel, g2, r++, "Uçak Tipi:", acCombo);
        addFormRow(addPanel, g2, r++, "Taban Fiyat (TL):", price);
        addFormRow(addPanel, g2, r++, "Mesafe (Mil):", miles);

        JButton addBtn = Theme.createButton("+ Yeni Uçuşu Sisteme Ekle", Theme.ACCENT_GREEN);
        addBtn.addActionListener(e -> {
            try {
                Flight nf = new Flight(
                        fNo.getText().trim(), airline.getText().trim(), orig.getText().trim(), dest.getText().trim(),
                        date.getText().trim(), time.getText().trim(), 0, gate.getText().trim(),
                        (String) term.getSelectedItem(), counter.getText().trim(),
                        (AircraftType) acCombo.getSelectedItem(),
                        Double.parseDouble(price.getText().trim()),
                        Integer.parseInt(miles.getText().trim()),
                        FlightStatus.ON_TIME
                );
                service.addFlight(nf);
                onDataChanged.run();
                JOptionPane.showMessageDialog(this, nf.getFlightNumber() + " seferi başarıyla eklendi!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Hata: " + ex.getMessage(), "Uçuş Eklenemedi", JOptionPane.ERROR_MESSAGE);
            }
        });
        g2.gridx = 0; g2.gridy = r; g2.gridwidth = 2;
        addPanel.add(addBtn, g2);

        root.add(updatePanel);
        root.add(new JScrollPane(addPanel));
        return root;
    }

    private JPanel buildManifestTab() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBackground(Theme.BG_DARK);
        p.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        top.setBackground(Theme.BG_PANEL);
        top.add(Theme.createLabel("Uçuş Filtresi:", Theme.TEXT_LIGHT, Theme.FONT_BODY));
        manifestFilterCombo = new JComboBox<>();
        manifestFilterCombo.addActionListener(e -> refreshManifestTable());
        top.add(manifestFilterCombo);

        JButton exportBtn = Theme.createButton("Excel (CSV) Olarak Dışa Aktar", Theme.ACCENT_GREEN);
        exportBtn.addActionListener(e -> {
            try {
                String flt = (String) manifestFilterCombo.getSelectedItem();
                Path out = service.exportManifestCsv(flt);
                JOptionPane.showMessageDialog(this, "Excel uyumlu manifesto kaydedildi:\n" + out.toAbsolutePath());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Dışa Aktarım Hatası", JOptionPane.ERROR_MESSAGE);
            }
        });
        top.add(exportBtn);
        p.add(top, BorderLayout.NORTH);

        String[] cols = {"PNR", "E-BİLET", "SEFER", "YOLCU", "TC/PASAPORT", "PAKET", "KOLTUK", "BAGAJ", "TAG", "SSR", "TUTAR", "DURUM"};
        manifestModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable tbl = new JTable(manifestModel);
        tbl.setRowHeight(26);
        tbl.setFont(Theme.FONT_MONO);
        tbl.setBackground(new Color(12, 19, 34));
        tbl.setForeground(Theme.TEXT_LIGHT);
        p.add(new JScrollPane(tbl), BorderLayout.CENTER);
        return p;
    }

    private JPanel buildFinanceTab() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(Theme.BG_DARK);
        p.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 10, 0));
        kpiGrid.setOpaque(false);
        kpiRevenueLbl = createKpiCard(kpiGrid, "NET TOPLAM CİRO", Theme.ACCENT_GREEN);
        kpiAncillaryLbl = createKpiCard(kpiGrid, "EK HİZMET GELİRİ (BAGAJ/KOLTUK)", Theme.ACCENT_BLUE);
        kpiLoadFactorLbl = createKpiCard(kpiGrid, "ORTALAMA DOLULUK (LOAD FACTOR)", Theme.ACCENT_GOLD);
        kpiRefundLbl = createKpiCard(kpiGrid, "TOPLAM İADE (REFUND)", Theme.ACCENT_RED);
        p.add(kpiGrid, BorderLayout.NORTH);

        String[] cols = {"SEFER", "ROTA", "UÇAK", "DOLULUK", "AKTİF BİLET", "NET GELİR (TL)", "EK HİZMET (TL)", "İADE (TL)"};
        financeModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable tbl = new JTable(financeModel);
        tbl.setRowHeight(28);
        tbl.setFont(Theme.FONT_MONO);
        tbl.setBackground(new Color(12, 19, 34));
        tbl.setForeground(Theme.TEXT_LIGHT);
        p.add(new JScrollPane(tbl), BorderLayout.CENTER);
        return p;
    }

    private JLabel createKpiCard(JPanel parent, String title, Color accent) {
        JPanel card = new JPanel(new BorderLayout(4, 6));
        card.setBackground(Theme.BG_PANEL);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(3, 0, 0, 0, accent),
                new EmptyBorder(12, 14, 12, 14)
        ));
        card.add(Theme.createLabel(title, Theme.TEXT_MUTED, new Font("Segoe UI", Font.BOLD, 11)), BorderLayout.NORTH);
        JLabel val = Theme.createLabel("0", accent, new Font("Consolas", Font.BOLD, 20));
        card.add(val, BorderLayout.CENTER);
        parent.add(card);
        return val;
    }

    private JPanel buildLogsTab() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBackground(Theme.BG_DARK);
        p.setBorder(new EmptyBorder(10, 10, 10, 10));

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(Theme.FONT_MONO);
        logArea.setBackground(new Color(10, 15, 28));
        logArea.setForeground(new Color(134, 239, 172));
        p.add(new JScrollPane(logArea), BorderLayout.CENTER);

        JButton refreshLogs = Theme.createButton("Logları Yenile", Theme.ACCENT_BLUE);
        refreshLogs.addActionListener(e -> refreshLogs());
        p.add(refreshLogs, BorderLayout.SOUTH);
        return p;
    }

    private void addFormRow(JPanel panel, GridBagConstraints g, int row, String lbl, Component c) {
        g.gridx = 0; g.gridy = row; g.gridwidth = 1; g.weightx = 0.35;
        panel.add(Theme.createLabel(lbl, Theme.TEXT_LIGHT, Theme.FONT_BODY), g);
        g.gridx = 1; g.weightx = 0.65;
        panel.add(c, g);
    }

    public void refreshAllAdminViews() {
        if (opsFlightCombo == null) return;
        Flight prev = (Flight) opsFlightCombo.getSelectedItem();
        opsFlightCombo.removeAllItems();
        manifestFilterCombo.removeAllItems();
        manifestFilterCombo.addItem("TÜMÜ");

        for (Flight f : service.getAllFlights()) {
            opsFlightCombo.addItem(f);
            manifestFilterCombo.addItem(f.getFlightNumber());
        }
        if (prev != null) {
            for (int i = 0; i < opsFlightCombo.getItemCount(); i++) {
                if (opsFlightCombo.getItemAt(i).getFlightNumber().equals(prev.getFlightNumber())) {
                    opsFlightCombo.setSelectedIndex(i);
                    break;
                }
            }
        }
        refreshManifestTable();
        refreshFinanceTable();
        refreshLogs();
    }

    private void refreshManifestTable() {
        manifestModel.setRowCount(0);
        String flt = (String) manifestFilterCombo.getSelectedItem();
        List<Ticket> list = (flt == null || "TÜMÜ".equals(flt)) ? service.getAllTickets() : service.getTicketsByFlight(flt);
        for (Ticket t : list) {
            manifestModel.addRow(new Object[]{
                    t.getPnr(), t.getETicketNumber(), t.getFlightNumber(),
                    t.getPassenger().getFullName(), t.getPassenger().getDocumentNo(),
                    t.getFarePackage().getDisplayName(), t.getSeatNumber(),
                    t.getTotalBaggageAllowanceKg() + " KG",
                    t.getBaggageTagId().isBlank() ? "-" : t.getBaggageTagId(),
                    t.getSsrCode().name(),
                    String.format("%.2f TL", t.getTotalPrice()),
                    t.getStatus().getLabel()
            });
        }
    }

    private void refreshFinanceTable() {
        financeModel.setRowCount(0);
        double grandNet = 0, grandAnc = 0, grandRef = 0, lfSum = 0;
        List<Flight> allFlights = service.getAllFlights();

        for (Flight f : allFlights) {
            lfSum += f.getLoadFactorPercent();
            List<Ticket> fTickets = service.getTicketsByFlight(f.getFlightNumber());
            int activeCount = 0;
            double net = 0, anc = 0, ref = 0;
            for (Ticket t : fTickets) {
                if (t.getStatus() != TicketStatus.CANCELLED) {
                    activeCount++;
                    net += t.getTotalPrice();
                    anc += t.getAncillaryFees();
                } else {
                    net += (t.getTotalPrice() - t.getRefundedAmount());
                    ref += t.getRefundedAmount();
                }
            }
            grandNet += net;
            grandAnc += anc;
            grandRef += ref;

            financeModel.addRow(new Object[]{
                    f.getFlightNumber(),
                    f.getOrigin() + " -> " + f.getDestination(),
                    f.getAircraftType().getModelName(),
                    String.format("%%%.1f (%d/%d)", f.getLoadFactorPercent(), f.getBookedCount(), f.getTotalCapacity()),
                    activeCount,
                    String.format("%.2f", net),
                    String.format("%.2f", anc),
                    String.format("%.2f", ref)
            });
        }

        double avgLf = allFlights.isEmpty() ? 0 : lfSum / allFlights.size();
        kpiRevenueLbl.setText(String.format("%,.2f TL", grandNet));
        kpiAncillaryLbl.setText(String.format("%,.2f TL", grandAnc));
        kpiLoadFactorLbl.setText(String.format("%%%.1f", avgLf));
        kpiRefundLbl.setText(String.format("%,.2f TL", grandRef));
    }

    private void refreshLogs() {
        StringBuilder sb = new StringBuilder();
        List<String> logs = service.getAuditLogs();
        for (int i = logs.size() - 1; i >= 0; i--) {
            sb.append(logs.get(i)).append("\n");
        }
        logArea.setText(sb.toString());
        logArea.setCaretPosition(0);
    }
}
