package com.aeroops.ui;

import com.aeroops.model.*;
import com.aeroops.service.AirportService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AdminOccPanel extends JPanel {
    private final AirportService service;
    private final Runnable onDataChanged;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel container = new JPanel(cardLayout);

    private final CardLayout subLayout = new CardLayout();
    private final JPanel subContainer = new JPanel(subLayout);
    private final List<ModernComponents.ModernButton> subTabBtns = new ArrayList<>();

    private JComboBox<Flight> opsFlightCombo;
    private JComboBox<FlightStatus> opsStatusCombo;
    private JSpinner opsDelaySpinner;
    private JTextField opsGateField;
    private JTextField opsCounterField;

    private DefaultTableModel manifestModel;
    private JComboBox<String> manifestFilterCombo;

    private DefaultTableModel financeModel;
    private ModernComponents.KpiCard kpiRevenueCard, kpiAncillaryCard, kpiLoadFactorCard, kpiRefundCard;
    private RevenueChartPanel chartPanel;
    private JTextArea logArea;

    public AdminOccPanel(AirportService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout());
        setBackground(Theme.BG_DARK);

        container.setBackground(Theme.BG_DARK);
        container.add(buildLoginCard(), "LOGIN");
        container.add(buildDashboardCard(), "DASHBOARD");
        add(container, BorderLayout.CENTER);
        cardLayout.show(container, "LOGIN");
    }

    private JPanel buildLoginCard() {
        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setBackground(Theme.BG_DARK);

        ModernComponents.RoundedPanel box = new ModernComponents.RoundedPanel(18, Theme.BG_PANEL, Theme.ACCENT_BLUE);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBorder(new EmptyBorder(32, 42, 32, 42));
        box.setPreferredSize(new Dimension(450, 335));

        JLabel icon = Theme.createLabel("Personel girişi", AeroUI.INK, JourneyPanel.face(24,true));
        icon.setAlignmentX(Component.LEFT_ALIGNMENT);
        box.add(new JLabel(new Stork(60)));box.add(Box.createVerticalStrut(12));box.add(icon);
        box.add(Box.createVerticalStrut(6));

        JLabel sub = Theme.createLabel("Operasyon paneli için parolanızı girin.", Theme.TEXT_MUTED, Theme.FONT_SMALL);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        box.add(sub);
        box.add(Box.createVerticalStrut(20));

        JPasswordField passField = new JPasswordField(22);
        Theme.styleTextField(passField);
        passField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        passField.setAlignmentX(Component.LEFT_ALIGNMENT);
        box.add(passField);
        box.add(Box.createVerticalStrut(18));

        ModernComponents.ModernButton loginBtn = Theme.createButton("Giriş yap   →", AeroUI.RED, 10);
        loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        Runnable attempt = () -> {
            String pwd = new String(passField.getPassword());
            if (service.verifyAdminPassword(pwd)) {
                passField.setText("");
                refreshAllAdminViews();
                cardLayout.show(container, "DASHBOARD");
            } else {
                JOptionPane.showMessageDialog(this, "Hatalı şifre. Lütfen tekrar deneyin.", "Erişim Reddedildi", JOptionPane.ERROR_MESSAGE);
            }
        };
        loginBtn.addActionListener(e -> attempt.run());
        passField.addActionListener(e -> attempt.run());
        box.add(loginBtn);

        wrap.add(box);
        return wrap;
    }

    private JPanel buildDashboardCard() {
        JPanel main = new JPanel(new BorderLayout(0, 12));
        main.setBackground(Theme.BG_DARK);
        main.setBorder(new EmptyBorder(16, 30, 16, 30));

        ModernComponents.RoundedPanel navBar = new ModernComponents.RoundedPanel(12, Theme.BG_PANEL);
        navBar.setLayout(new BorderLayout());
        navBar.setBorder(new EmptyBorder(8, 12, 8, 12));

        JPanel pillTabs = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pillTabs.setOpaque(false);

        String[][] tabsDef = {
                {"OPS", "Sefer yönetimi"},
                {"MANIFEST", "Yolcu listesi"},
                {"FINANCE", "Finans"},
                {"LOGS", "İşlem geçmişi"},
                {"TICKETS", "Bilet işlemleri"}
        };
        for (int i = 0; i < tabsDef.length; i++) {
            final int idx = i;
            final String key = tabsDef[i][0];
            ModernComponents.ModernButton btn = Theme.createButton(tabsDef[i][1], i == 0 ? Theme.ACCENT_BLUE : Theme.BG_CARD, 8);
            btn.addActionListener(e -> switchSubTab(idx, key));
            subTabBtns.add(btn);
            pillTabs.add(btn);
        }
        navBar.add(pillTabs, BorderLayout.WEST);

        ModernComponents.ModernButton lockBtn = Theme.createButton("Oturumu kilitle", Theme.ACCENT_RED, 8);
        lockBtn.addActionListener(e -> cardLayout.show(container, "LOGIN"));
        navBar.add(lockBtn, BorderLayout.EAST);
        main.add(navBar, BorderLayout.NORTH);

        subContainer.setBackground(Theme.BG_DARK);
        subContainer.add(buildFlightOpsTab(), "OPS");
        subContainer.add(buildManifestTab(), "MANIFEST");
        subContainer.add(buildFinanceTab(), "FINANCE");
        subContainer.add(buildLogsTab(), "LOGS");
        subContainer.add(new CheckInPanel(service, onDataChanged, true), "TICKETS");

        main.add(subContainer, BorderLayout.CENTER);
        return main;
    }

    private void switchSubTab(int activeIdx, String key) {
        for (int i = 0; i < subTabBtns.size(); i++) {
            subTabBtns.get(i).setBaseColor(i == activeIdx ? Theme.ACCENT_BLUE : Theme.BG_CARD);
        }
        subLayout.show(subContainer, key);
        refreshAllAdminViews();
    }

    private JPanel buildFlightOpsTab() {
        JPanel root = new JPanel(new GridLayout(1, 2, 16, 0));
        root.setBackground(Theme.BG_DARK);

        // Sol: Aktif ucus guncelleme
        ModernComponents.RoundedPanel updateCard = new ModernComponents.RoundedPanel(14, Theme.BG_PANEL);
        updateCard.setLayout(new BorderLayout(0, 12));
        updateCard.setBorder(new EmptyBorder(16, 18, 16, 18));
        updateCard.add(Theme.createLabel("Seferi güncelle", AeroUI.INK, JourneyPanel.face(20,true)), BorderLayout.NORTH);

        JPanel updateForm = new JPanel(new BorderLayout(0,14));
        updateForm.setOpaque(false);
        JPanel info=new JPanel(new GridLayout(3,1,0,4));
        info.setBorder(new EmptyBorder(12,18,12,18));info.setBackground(Theme.BG_CARD);
        JLabel route=AeroUI.heading("Sefer seçin");
        JLabel detail=JourneyPanel.label("",14,false,Theme.TEXT_SECONDARY);
        JLabel seats=JourneyPanel.label("",14,true,Theme.ACCENT_BLUE);
        info.add(route);info.add(detail);info.add(seats);
        updateForm.add(info,BorderLayout.NORTH);
        opsFlightCombo = new JComboBox<>();
        opsStatusCombo = new JComboBox<>(FlightStatus.values());
        opsDelaySpinner = new JSpinner(new SpinnerNumberModel(0, 0, 720, 5));
        opsGateField = new JTextField(10);
        opsCounterField = new JTextField(10);

        Theme.styleComboBox(opsFlightCombo);
        Theme.styleComboBox(opsStatusCombo);
        Theme.styleSpinner(opsDelaySpinner);
        Theme.styleTextField(opsGateField);
        Theme.styleTextField(opsCounterField);

        opsFlightCombo.addActionListener(e -> {
            Flight f = (Flight) opsFlightCombo.getSelectedItem();
            if (f != null) {
                route.setText(f.getOrigin()+"   →   "+f.getDestination());
                detail.setText(f.getAirline()+"   ·   "+JourneyPanel.pretty(f.getDepartureDate())+"   ·   "+f.getEstimatedTime());
                seats.setText(f.getAircraftType().getModelName()+"   ·   "+f.getBookedCount()+" / "+f.getTotalCapacity()+" koltuk dolu");
                opsStatusCombo.setSelectedItem(f.getStatus());
                opsDelaySpinner.setValue(f.getDelayMinutes());
                opsGateField.setText(f.getGate());
                opsCounterField.setText(f.getCheckInCounter());
            }
        });

        JPanel edit=AeroUI.form();
        AeroUI.field(edit,"Uçuş durumu",opsStatusCombo);
        AeroUI.field(edit,"Gecikme (dakika)",opsDelaySpinner);
        AeroUI.field(edit,"Biniş kapısı",opsGateField);
        AeroUI.field(edit,"Check-in kontuarı",opsCounterField);
        JPanel formWrap=new JPanel(new BorderLayout(0,12));
        opsFlightCombo.setPreferredSize(new Dimension(278,40));
        formWrap.add(opsFlightCombo,BorderLayout.NORTH);
        formWrap.add(edit,BorderLayout.CENTER);
        updateForm.add(formWrap);
        JPanel topAlign=new JPanel(new BorderLayout());topAlign.add(updateForm,BorderLayout.NORTH);
        updateCard.add(AeroUI.scroll(topAlign),BorderLayout.CENTER);

        ModernComponents.ModernButton saveOpsBtn = Theme.createButton("Değişiklikleri kaydet", Theme.ACCENT_BLUE);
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
        ModernComponents.ModernButton rerouteBtn = Theme.createButton("Yolcuyu başka sefere aktar", Theme.BG_CARD);
        rerouteBtn.addActionListener(e -> {
            String pnr = JOptionPane.showInputDialog(this, "Aktarılacak PNR Kodu:");
            if (pnr == null || pnr.isBlank()) return;
            String newFlt = JOptionPane.showInputDialog(this, "Yeni Uçuş Kodu (Örn: TK1985):");
            if (newFlt == null || newFlt.isBlank()) return;
            int vol = JOptionPane.showConfirmDialog(this, "Gönüllü (VDB) mi? (Hayır = Zorunlu IDB)", "Overbooking", JOptionPane.YES_NO_OPTION);
            try {
                String res = service.involuntaryReroute(pnr.trim(), newFlt.trim(), vol == JOptionPane.YES_OPTION);
                onDataChanged.run();
                JOptionPane.showMessageDialog(this, "Reroute tamamlandı: " + res);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Reroute Hatası", JOptionPane.ERROR_MESSAGE);
            }
        });
        JPanel opsSouth = new JPanel(new GridLayout(2, 1, 0, 6));
        opsSouth.setOpaque(false);
        opsSouth.add(saveOpsBtn);
        opsSouth.add(rerouteBtn);
        updateCard.add(opsSouth, BorderLayout.SOUTH);

        // Sag: Yeni sefer planlama
        ModernComponents.RoundedPanel addCard = new ModernComponents.RoundedPanel(14, Theme.BG_PANEL);
        addCard.setLayout(new BorderLayout(0, 12));
        addCard.setBorder(new EmptyBorder(16, 18, 16, 18));
        addCard.add(Theme.createLabel("Yeni sefer planla", AeroUI.INK, JourneyPanel.face(20,true)), BorderLayout.NORTH);

        JPanel addForm = AeroUI.form();
        addForm.setOpaque(false);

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

        for (JTextField tf : new JTextField[]{fNo, airline, orig, dest, date, time, gate, counter, price, miles}) {
            Theme.styleTextField(tf);
        }
        Theme.styleComboBox(term);
        Theme.styleComboBox(acCombo);

        AeroUI.field(addForm,"Sefer kodu",fNo);
        AeroUI.field(addForm,"Havayolu",airline);
        AeroUI.field(addForm,"Kalkış",orig);
        AeroUI.field(addForm,"Varış",dest);
        AeroUI.field(addForm,"Tarih (YYYY-AA-GG)",date);
        AeroUI.field(addForm,"Saat (SS:DD)",time);
        AeroUI.field(addForm,"Kapı",gate);
        AeroUI.field(addForm,"Terminal",term);
        AeroUI.field(addForm,"Kontuar",counter);
        AeroUI.field(addForm,"Uçak modeli",acCombo);
        AeroUI.field(addForm,"Taban fiyat (TL)",price);
        AeroUI.field(addForm,"Mesafe (mil)",miles);
        addCard.add(AeroUI.scroll(addForm), BorderLayout.CENTER);

        ModernComponents.ModernButton addBtn = Theme.createButton("Yeni sefer ekle   +", AeroUI.RED);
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
        addCard.add(addBtn, BorderLayout.SOUTH);

        root.add(updateCard);
        root.add(addCard);
        return root;
    }

    private JPanel buildManifestTab() {
        ModernComponents.RoundedPanel card = new ModernComponents.RoundedPanel(14, Theme.BG_PANEL);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(12, 14, 12, 14));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        top.setOpaque(false);
        top.add(Theme.createLabel("Sefer", Theme.TEXT_SECONDARY, Theme.FONT_SECTION));
        manifestFilterCombo = new JComboBox<>();
        Theme.styleComboBox(manifestFilterCombo);
        manifestFilterCombo.addActionListener(e -> refreshManifestTable());
        top.add(manifestFilterCombo);

        ModernComponents.ModernButton exportBtn = Theme.createButton("Listeyi indir (CSV)", Theme.ACCENT_BLUE);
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
        card.add(top, BorderLayout.NORTH);

        String[] cols = {"PNR", "E-bilet", "Sefer", "Yolcu", "Belge no", "Tarife", "Koltuk", "Bagaj", "Etiket", "SSR", "Tutar", "Durum"};
        manifestModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable tbl = new JTable(manifestModel);
        Theme.styleTable(tbl);
        AeroUI.columns(tbl,90,147,88,154,130,114,84,78,120,72,120,148);tbl.getColumnModel().getColumn(11).setCellRenderer(new ModernComponents.StatusBadgeRenderer());
        card.add(Theme.createDarkScrollPane(tbl), BorderLayout.CENTER);
        return card;
    }

    private JPanel buildFinanceTab() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(Theme.BG_DARK);

        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 12, 0));
        kpiGrid.setOpaque(false);
        kpiRevenueCard = new ModernComponents.KpiCard("Net Toplam Ciro", "0 TL", "İadeler Düşülmüş", Theme.ACCENT_GREEN);
        kpiAncillaryCard = new ModernComponents.KpiCard("Ek Hizmet Geliri", "0 TL", "Bagaj, Koltuk, SSR", Theme.ACCENT_BLUE);
        kpiLoadFactorCard = new ModernComponents.KpiCard("Ortalama Doluluk", "%0", "Tüm seferler", Theme.ACCENT_GOLD);
        kpiRefundCard = new ModernComponents.KpiCard("Toplam İade", "0 TL", "İptal Edilen Biletler", Theme.ACCENT_RED);
        kpiGrid.add(kpiRevenueCard);
        kpiGrid.add(kpiAncillaryCard);
        kpiGrid.add(kpiLoadFactorCard);
        kpiGrid.add(kpiRefundCard);
        p.add(kpiGrid, BorderLayout.NORTH);

        JPanel midSplit = new JPanel(new BorderLayout(0, 12));
        midSplit.setOpaque(false);

        chartPanel = new RevenueChartPanel();
        midSplit.add(chartPanel, BorderLayout.NORTH);

        ModernComponents.RoundedPanel tableCard = new ModernComponents.RoundedPanel(14, Theme.BG_PANEL);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(new EmptyBorder(10, 10, 10, 10));

        String[] cols = {"Sefer", "Rota", "Uçak", "Doluluk", "Aktif bilet", "Net gelir (TL)", "Ek hizmet (TL)", "İade (TL)"};
        financeModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable tbl = new JTable(financeModel);
        Theme.styleTable(tbl);
        AeroUI.columns(tbl,94,265,172,130,110,130,130,105);tbl.getColumnModel().getColumn(3).setCellRenderer(new ModernComponents.LoadFactorBarRenderer());
        tableCard.add(Theme.createDarkScrollPane(tbl), BorderLayout.CENTER);
        midSplit.add(tableCard, BorderLayout.CENTER);

        p.add(midSplit, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildLogsTab() {
        ModernComponents.RoundedPanel card = new ModernComponents.RoundedPanel(14, Theme.BG_PANEL);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(12, 14, 12, 14));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(Theme.createLabel("İşlem kayıtları", Theme.ACCENT_GREEN, Theme.FONT_SECTION), BorderLayout.WEST);
        ModernComponents.ModernButton refreshLogsBtn = Theme.createButton("Yenile", Theme.ACCENT_BLUE);
        refreshLogsBtn.addActionListener(e -> refreshLogs());
        top.add(refreshLogsBtn, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(JourneyPanel.face(14,false)); logArea.setLineWrap(true);logArea.setWrapStyleWord(true);
        logArea.setBackground(Theme.BG_INPUT);
        logArea.setForeground(AeroUI.INK);
        logArea.setBorder(new EmptyBorder(10, 12, 10, 12));
        card.add(Theme.createDarkScrollPane(logArea), BorderLayout.CENTER);
        return card;
    }

    public void refreshAllAdminViews() {
        if (opsFlightCombo == null) return;
        Flight prev = (Flight) opsFlightCombo.getSelectedItem();
        opsFlightCombo.removeAllItems();
        Object filter=manifestFilterCombo.getSelectedItem();manifestFilterCombo.removeAllItems();
        manifestFilterCombo.addItem("TÜMÜ");

        for (Flight f : service.getAllFlights()) {
            opsFlightCombo.addItem(f);
            manifestFilterCombo.addItem(f.getFlightNumber());
        }
        if(filter!=null)manifestFilterCombo.setSelectedItem(filter);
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
        List<RevenueChartPanel.BarItem> chartItems = new ArrayList<>();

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

            chartItems.add(new RevenueChartPanel.BarItem(f.getFlightNumber(), net, f.getLoadFactorPercent()));

            financeModel.addRow(new Object[]{
                    f.getFlightNumber(),
                    f.getOrigin() + " -> " + f.getDestination(),
                    f.getAircraftType().getModelName(),
                    String.format("%d/%d %%%.1f", f.getBookedCount(), f.getTotalCapacity(), f.getLoadFactorPercent()),
                    activeCount,
                    String.format("%,.2f", net),
                    String.format("%,.2f", anc),
                    String.format("%,.2f", ref)
            });
        }

        double avgLf = allFlights.isEmpty() ? 0 : lfSum / allFlights.size();
        kpiRevenueCard.setValue(String.format("%,.0f TL", grandNet), "İadeler Düşülmüş Net Ciro");
        kpiAncillaryCard.setValue(String.format("%,.0f TL", grandAnc), "Ek Bagaj, Koltuk & SSR");
        kpiLoadFactorCard.setValue(String.format("%%%.1f", avgLf), "Filo Ortalama Doluluk");
        kpiRefundCard.setValue(String.format("%,.0f TL", grandRef), "Toplam İade Tutarı");
        chartPanel.setItems(chartItems);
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
