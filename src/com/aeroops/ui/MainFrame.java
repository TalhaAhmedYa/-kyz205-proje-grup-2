package com.aeroops.ui;

import com.aeroops.service.AirportService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

public class MainFrame extends JFrame {
    private final AirportService service;
    private final JTabbedPane tabs;
    private final FidsPanel fidsPanel;
    private final BookingPanel bookingPanel;
    private final CheckInPanel checkInPanel;
    private final GateBoardingPanel gatePanel;
    private final AdminOccPanel adminPanel;
    private final JLabel clockLabel;

    public MainFrame() {
        super("AeroOps Enterprise — Havaalanı PSS / DCS / FIDS / OCC Yönetim Sistemi");
        this.service = new AirportService();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1360, 840);
        setMinimumSize(new Dimension(1120, 700));
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG_DARK);
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(10, 18, 34));
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, Theme.ACCENT_BLUE),
                new EmptyBorder(12, 18, 12, 18)
        ));

        JPanel brandBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brandBox.setOpaque(false);
        brandBox.add(Theme.createLabel("✈ AEROOPS ENTERPRISE", Theme.ACCENT_GOLD, Theme.FONT_TITLE));
        brandBox.add(Theme.createLabel("  |  PSS • DCS • FIDS • BHS • OCC", Theme.TEXT_MUTED, Theme.FONT_BODY));
        header.add(brandBox, BorderLayout.WEST);

        clockLabel = Theme.createLabel("", Theme.ACCENT_BLUE, Theme.FONT_MONO);
        header.add(clockLabel, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        tabs = new JTabbedPane();
        tabs.setFont(Theme.FONT_SUBTITLE);

        Runnable refreshAll = this::refreshAllTabs;

        fidsPanel = new FidsPanel(service, flightNo -> {
            bookingPanel.selectFlightByNumber(flightNo);
            tabs.setSelectedIndex(1);
        });
        bookingPanel = new BookingPanel(service, refreshAll);
        checkInPanel = new CheckInPanel(service, refreshAll);
        gatePanel = new GateBoardingPanel(service, refreshAll);
        adminPanel = new AdminOccPanel(service, refreshAll);

        tabs.addTab("1. FIDS (Canlı Uçuş Ekranı)", fidsPanel);
        tabs.addTab("2. PSS (Bilet Satış & 2D Koltuk)", bookingPanel);
        tabs.addTab("3. DCS (Check-in, Bagaj & Biniş Kartı)", checkInPanel);
        tabs.addTab("4. Gate (Kapı Biniş Tarayıcısı)", gatePanel);
        tabs.addTab("5. OCC (Yönetim, Finans & Loglar)", adminPanel);

        add(tabs, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 6));
        footer.setBackground(new Color(10, 18, 34));
        footer.add(Theme.createLabel("Veri Kaydı: ./aeroops_data/ (Otomatik CSV & Audit Log)", Theme.TEXT_MUTED, new Font("Segoe UI", Font.PLAIN, 11)));
        footer.add(Theme.createLabel("|  Admin Şifre: admin123  |  Örnek Kartlar: TK100001 - TK100004", Theme.ACCENT_GOLD, new Font("Segoe UI", Font.PLAIN, 11)));
        add(footer, BorderLayout.SOUTH);

        startAviationClock();
    }

    private void refreshAllTabs() {
        fidsPanel.refreshData();
        bookingPanel.refreshFlights();
        checkInPanel.renderCurrentTicket();
        gatePanel.refreshFlights();
        adminPanel.refreshAllAdminViews();
    }

    private void startAviationClock() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        Timer timer = new Timer(1000, e -> {
            String local = ZonedDateTime.now().format(fmt);
            String zulu = ZonedDateTime.now(ZoneOffset.UTC).format(DateTimeFormatter.ofPattern("HH:mm:ss")) + "Z";
            clockLabel.setText("LOCAL: " + local + "   |   UTC (ZULU): " + zulu);
        });
        timer.setInitialDelay(0);
        timer.start();
    }
}
