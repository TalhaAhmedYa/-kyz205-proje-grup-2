package com.aeroops.ui;

import com.aeroops.model.*;
import com.aeroops.service.AirportService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class BookingPanel extends JPanel {
    private final AirportService service;
    private final Runnable onDataChanged;

    private final JComboBox<Flight> flightCombo = new JComboBox<>();
    private final JComboBox<FarePackage> packageCombo = new JComboBox<>(FarePackage.values());
    private final JComboBox<String> paxTypeCombo = new JComboBox<>(new String[]{"ADT", "CHD", "INF"});
    private final JComboBox<Integer> extraBagCombo = new JComboBox<>(new Integer[]{0, 10, 20, 30});
    private final JComboBox<SsrCode> ssrCombo = new JComboBox<>(SsrCode.values());

    private final JTextField nameField = new JTextField(20);
    private final JTextField docField = new JTextField(16);
    private final JTextField emailField = new JTextField(20);
    private final JTextField phoneField = new JTextField(16);
    private final JTextField milesCardField = new JTextField(14);
    private final JSpinner redeemMilesSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 100000, 500));

    private final JLabel selectedSeatLabel = Theme.createLabel("Seçilmedi", Theme.ACCENT_GOLD, Theme.FONT_MONO);
    private final JLabel loyaltyInfoLabel = Theme.createLabel("Üye sorgulanmadı (Örn: TK100001)", Theme.TEXT_MUTED, Theme.FONT_BODY);
    private final JTextArea summaryArea = new JTextArea(16, 36);

    private String selectedSeat = null;

    public BookingPanel(AirportService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(12, 12));
        setBackground(Theme.BG_DARK);
        setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Theme.BG_PANEL);
        formPanel.setBorder(new EmptyBorder(16, 18, 16, 18));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 6, 6, 6);
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;

        int r = 0;
        addRow(formPanel, g, r++, "Uçuş Seçimi:", flightCombo);
        addRow(formPanel, g, r++, "Ücret Paketi (Branded Fare):", packageCombo);
        addRow(formPanel, g, r++, "Yolcu Tipi (ADT/CHD/INF):", paxTypeCombo);
        addRow(formPanel, g, r++, "Yolcu Adı Soyadı:", nameField);
        addRow(formPanel, g, r++, "TC Kimlik / Pasaport No:", docField);
        addRow(formPanel, g, r++, "E-Posta:", emailField);
        addRow(formPanel, g, r++, "Telefon:", phoneField);

        JPanel seatRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        seatRow.setOpaque(false);
        JButton seatMapBtn = Theme.createButton("2D Koltuk Haritasını Aç", Theme.ACCENT_BLUE);
        seatMapBtn.addActionListener(e -> openSeatMap());
        seatRow.add(seatMapBtn);
        seatRow.add(selectedSeatLabel);
        addRow(formPanel, g, r++, "Koltuk Seçimi:", seatRow);

        addRow(formPanel, g, r++, "Ekstra Bagaj (KG):", extraBagCombo);
        addRow(formPanel, g, r++, "Özel Hizmet (IATA SSR):", ssrCombo);

        JPanel milesRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        milesRow.setOpaque(false);
        milesRow.add(milesCardField);
        JButton lookupBtn = Theme.createButton("Sorgula", Theme.ACCENT_GOLD);
        lookupBtn.addActionListener(e -> lookupLoyalty());
        milesRow.add(lookupBtn);
        JButton newMemberBtn = Theme.createButton("Yeni Üye", new Color(71, 85, 105));
        newMemberBtn.addActionListener(e -> registerQuickMember());
        milesRow.add(newMemberBtn);
        addRow(formPanel, g, r++, "Miles&Smiles Kart No:", milesRow);
        addRow(formPanel, g, r++, "Sadakat Durumu:", loyaltyInfoLabel);
        addRow(formPanel, g, r++, "Harcanacak Mil (100 Mil=25 TL):", redeemMilesSpinner);

        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.setBackground(Theme.BG_PANEL);
        rightPanel.setBorder(new EmptyBorder(16, 16, 16, 16));
        rightPanel.setPreferredSize(new Dimension(410, 0));

        rightPanel.add(Theme.createLabel("CANLI ÜCRET & YIELD MANAGEMENT ÖZETİ", Theme.ACCENT_GOLD, Theme.FONT_SUBTITLE), BorderLayout.NORTH);

        summaryArea.setEditable(false);
        summaryArea.setBackground(new Color(12, 19, 34));
        summaryArea.setForeground(new Color(226, 232, 240));
        summaryArea.setFont(Theme.FONT_MONO);
        summaryArea.setBorder(new EmptyBorder(12, 12, 12, 12));
        rightPanel.add(new JScrollPane(summaryArea), BorderLayout.CENTER);

        JButton checkoutBtn = Theme.createButton("ÖDEMEYİ ONAYLA & BİLET KES (E-TICKET)", Theme.ACCENT_GREEN);
        checkoutBtn.setPreferredSize(new Dimension(0, 44));
        checkoutBtn.addActionListener(e -> completeBooking());
        rightPanel.add(checkoutBtn, BorderLayout.SOUTH);

        add(new JScrollPane(formPanel), BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);

        flightCombo.addActionListener(e -> { selectedSeat = null; selectedSeatLabel.setText("Seçilmedi"); updateSummary(); });
        packageCombo.addActionListener(e -> { selectedSeat = null; selectedSeatLabel.setText("Seçilmedi"); updateSummary(); });
        paxTypeCombo.addActionListener(e -> updateSummary());
        extraBagCombo.addActionListener(e -> updateSummary());
        ssrCombo.addActionListener(e -> updateSummary());
        redeemMilesSpinner.addChangeListener(e -> updateSummary());

        refreshFlights();
    }

    private void addRow(JPanel panel, GridBagConstraints g, int row, String label, Component comp) {
        g.gridx = 0; g.gridy = row; g.weightx = 0.32;
        panel.add(Theme.createLabel(label, Theme.TEXT_LIGHT, Theme.FONT_BODY), g);
        g.gridx = 1; g.weightx = 0.68;
        panel.add(comp, g);
    }

    public void refreshFlights() {
        Flight prev = (Flight) flightCombo.getSelectedItem();
        flightCombo.removeAllItems();
        for (Flight f : service.getAllFlights()) {
            if (f.getStatus() != FlightStatus.CANCELLED && f.getStatus() != FlightStatus.DEPARTED) {
                flightCombo.addItem(f);
            }
        }
        if (prev != null) {
            selectFlightByNumber(prev.getFlightNumber());
        }
        updateSummary();
    }

    public void selectFlightByNumber(String flightNo) {
        for (int i = 0; i < flightCombo.getItemCount(); i++) {
            if (flightCombo.getItemAt(i).getFlightNumber().equalsIgnoreCase(flightNo)) {
                flightCombo.setSelectedIndex(i);
                break;
            }
        }
    }

    private void openSeatMap() {
        Flight flight = (Flight) flightCombo.getSelectedItem();
        FarePackage pkg = (FarePackage) packageCombo.getSelectedItem();
        if (flight == null || pkg == null) return;

        SeatMapDialog dlg = new SeatMapDialog(SwingUtilities.getWindowAncestor(this), flight, pkg.isBusiness(), selectedSeat);
        dlg.setVisible(true);
        if (dlg.getSelectedSeat() != null) {
            selectedSeat = dlg.getSelectedSeat();
            selectedSeatLabel.setText(selectedSeat + (flight.isExitRowSeat(selectedSeat) ? " (ACİL ÇIKIŞ)" : ""));
            updateSummary();
        }
    }

    private void lookupLoyalty() {
        LoyaltyMember m = service.findLoyaltyMember(milesCardField.getText());
        if (m == null) {
            loyaltyInfoLabel.setText("Kart bulunamadı! Örnekler: TK100001 - TK100004");
            loyaltyInfoLabel.setForeground(Theme.ACCENT_RED);
        } else {
            loyaltyInfoLabel.setText(String.format("%s | %s | Bakiye: %d Mil (İndirim %%%d)",
                    m.getFullName(), m.getTier().getLabel(), m.getMilesBalance(), (int) (m.getTier().getDiscountRate() * 100)));
            loyaltyInfoLabel.setForeground(Theme.ACCENT_GREEN);
            if (nameField.getText().isBlank()) nameField.setText(m.getFullName());
        }
        updateSummary();
    }

    private void registerQuickMember() {
        String nm = nameField.getText().trim();
        if (nm.isEmpty()) {
            nm = JOptionPane.showInputDialog(this, "Yeni Miles&Smiles Üye Adı Soyadı:");
            if (nm == null || nm.isBlank()) return;
            nameField.setText(nm);
        }
        LoyaltyMember m = service.registerLoyaltyMember(nm);
        milesCardField.setText(m.getCardNumber());
        lookupLoyalty();
        JOptionPane.showMessageDialog(this, "Yeni kart oluşturuldu: " + m.getCardNumber() + " (Hoş geldin bonusu: 1000 Mil)");
    }

    private void updateSummary() {
        Flight flight = (Flight) flightCombo.getSelectedItem();
        FarePackage pkg = (FarePackage) packageCombo.getSelectedItem();
        if (flight == null || pkg == null) {
            summaryArea.setText("Aktif uçuş bulunamadı.");
            return;
        }
        String paxType = (String) paxTypeCombo.getSelectedItem();
        int extraBag = (Integer) extraBagCombo.getSelectedItem();
        SsrCode ssr = (SsrCode) ssrCombo.getSelectedItem();
        LoyaltyMember member = service.findLoyaltyMember(milesCardField.getText());
        int redeem = (Integer) redeemMilesSpinner.getValue();

        AirportService.PriceBreakdown pb = service.calculatePrice(flight, pkg, paxType, selectedSeat, extraBag, ssr, member, redeem);

        String sb = String.format("""
                UÇUŞ          : %s (%s)
                ROTA          : %s -> %s
                TARİH / SAAT  : %s  %s
                DOLULUK       : %%%.1f (Yield Çarpanı: %.2fx)
                PAKET         : %s
                KOLTUK        : %s
                BAGAJ HAKKI   : %d KG + %d KG Ekstra
                ─────────────────────────────────────────
                Baz Ücret     : %10.2f TL
                Vergi & Harç  : %10.2f TL
                Koltuk Ücreti : %10.2f TL
                Ekstra Bagaj  : %10.2f TL
                Özel Hizmet   : %10.2f TL
                Statü İndirimi: -%9.2f TL
                Mil İndirimi  : -%9.2f TL
                ═════════════════════════════════════════
                TOPLAM TUTAR  : %10.2f TL
                Kazanılacak   : %d Mil
                """,
                flight.getFlightNumber(), flight.getAirline(),
                flight.getOrigin(), flight.getDestination(),
                flight.getDepartureDate(), flight.getEstimatedTime(),
                flight.getLoadFactorPercent(), flight.getYieldMultiplier(),
                pkg.getDisplayName(),
                selectedSeat == null ? "Seçilmedi" : selectedSeat,
                pkg.getIncludedBaggageKg(), extraBag,
                pb.dynamicBaseFare(), pb.taxesAndFees(), pb.seatFee(),
                pb.baggageFee(), pb.ssrFee(), pb.tierDiscount(), pb.milesDiscount(),
                pb.totalPayable(), pb.estimatedMilesToEarn());
        summaryArea.setText(sb);
    }

    private void completeBooking() {
        Flight flight = (Flight) flightCombo.getSelectedItem();
        FarePackage pkg = (FarePackage) packageCombo.getSelectedItem();
        if (flight == null || pkg == null) return;

        try {
            Ticket t = service.bookTicket(
                    flight.getFlightNumber(),
                    nameField.getText(),
                    docField.getText(),
                    emailField.getText(),
                    phoneField.getText(),
                    (String) paxTypeCombo.getSelectedItem(),
                    milesCardField.getText(),
                    pkg,
                    selectedSeat,
                    (Integer) extraBagCombo.getSelectedItem(),
                    (SsrCode) ssrCombo.getSelectedItem(),
                    (Integer) redeemMilesSpinner.getValue()
            );

            JOptionPane.showMessageDialog(this,
                    "REZERVASYON TAMAMLANDI!\n\n" +
                    "PNR KODU     : " + t.getPnr() + "\n" +
                    "E-BİLET NO   : " + t.getETicketNumber() + "\n" +
                    "KOLTUK       : " + t.getSeatNumber() + "\n" +
                    "ÖDENEN TUTAR : " + String.format("%.2f TL", t.getTotalPrice()) + "\n" +
                    "KAZANILAN MİL: " + t.getMilesEarned() + "\n\n" +
                    "DCS (Check-in) sekmesinden PNR ile check-in yapıp biniş kartınızı yazdırabilirsiniz.",
                    "E-Bilet Kesildi", JOptionPane.INFORMATION_MESSAGE);

            selectedSeat = null;
            selectedSeatLabel.setText("Seçilmedi");
            redeemMilesSpinner.setValue(0);
            onDataChanged.run();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Biletleme Hatası", JOptionPane.ERROR_MESSAGE);
        }
    }
}
