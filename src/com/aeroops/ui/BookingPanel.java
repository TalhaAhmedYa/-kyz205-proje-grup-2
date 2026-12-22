package com.aeroops.ui;

import com.aeroops.model.*;
import com.aeroops.service.AirportService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.EnumMap;
import java.util.Map;

public class BookingPanel extends JPanel {
    private final AirportService service;
    private final java.util.function.Consumer<Ticket> onTicketBooked;

    private final JComboBox<String> originFilterCombo = new JComboBox<>();
    private final JComboBox<String> destFilterCombo = new JComboBox<>();
    private final JComboBox<String> airlineFilterCombo = new JComboBox<>();
    private final JComboBox<Flight> flightCombo = new JComboBox<>();
    private boolean updatingFilters = false;
    private final JComboBox<String> tripTypeCombo = new JComboBox<>(new String[]{"Tek Yön", "Gidiş-Dönüş", "Aktarmalı Uçuş"});
    private final JComboBox<String> leg2Combo = new JComboBox<>();
    private final JTextField leg2SeatField = new JTextField(6);
    private final JTextField natField = new JTextField("TR", 5);
    private final JTextField expField = new JTextField("2030-12-31", 10);
    private final JComboBox<String> visaCombo = new JComboBox<>(new String[]{"Vize Muaf", "Geçerli Vize Var", "Vize Gerekli (Eksik)"});
    private final JComboBox<String> paxTypeCombo = new JComboBox<>(new String[]{"Yetişkin", "Çocuk (%25 İndirim)", "Bebek (%85 İndirim)"});
    private final JComboBox<Integer> extraBagCombo = new JComboBox<>(new Integer[]{0, 10, 20, 30});
    private final JComboBox<SsrCode> ssrCombo = new JComboBox<>(SsrCode.values());

    private final JTextField nameField = new JTextField(20);
    private final JTextField docField = new JTextField(16);
    private final JTextField emailField = new JTextField(20);
    private final JTextField phoneField = new JTextField(16);
    private final JTextField milesCardField = new JTextField(10);
    private final JSpinner redeemMilesSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 100000, 500));

    private final JLabel selectedSeatLabel = Theme.createLabel("Koltuk seçilmedi", Theme.ACCENT_GOLD, Theme.FONT_MONO);
    private final JLabel loyaltyInfoLabel = Theme.createLabel("Üyelik kartınız varsa numarasını girin (Örnek: TK100001 - TK100004).", Theme.TEXT_MUTED, Theme.FONT_SMALL);

    // Sag ozet alanlari
    private final JLabel routeBadgeLbl = Theme.createLabel("—", Theme.TEXT_LIGHT, new Font("Segoe UI", Font.BOLD, 20));
    private final JLabel flightSubLbl = Theme.createLabel("—", Theme.TEXT_MUTED, Theme.FONT_SMALL);
    private final JPanel summaryArea = new JPanel(new GridLayout(0,1,0,3));
    private final JLabel totalBigLbl = Theme.createLabel("0,00 TL", Theme.ACCENT_GREEN, new Font("Segoe UI", Font.BOLD, 24));

    private final Map<FarePackage, FareCardButton> fareCards = new EnumMap<>(FarePackage.class);
    private FarePackage selectedPackage = FarePackage.EXTRA_FLY;
    private String selectedSeat = null;

    public BookingPanel(AirportService service, java.util.function.Consumer<Ticket> onTicketBooked) {
        this.service = service;
        this.onTicketBooked = onTicketBooked;

        setLayout(new BorderLayout(16, 0));
        setBackground(Theme.BG_DARK);
        setBorder(new EmptyBorder(16, 18, 16, 18));

        // Stil uygula
        Theme.styleComboBox(originFilterCombo);
        Theme.styleComboBox(destFilterCombo);
        Theme.styleComboBox(airlineFilterCombo);
        Theme.styleComboBox(flightCombo);
        Theme.styleComboBox(tripTypeCombo);
        Theme.styleComboBox(leg2Combo);
        Theme.styleTextField(leg2SeatField);
        Theme.styleTextField(natField);
        Theme.styleTextField(expField);
        Theme.styleComboBox(visaCombo);
        Theme.styleComboBox(paxTypeCombo);
        Theme.styleComboBox(extraBagCombo);
        Theme.styleComboBox(ssrCombo);
        Theme.styleTextField(nameField);
        Theme.styleTextField(docField);
        Theme.styleTextField(emailField);
        Theme.styleTextField(phoneField);
        Theme.styleTextField(milesCardField);
        Theme.styleSpinner(redeemMilesSpinner);

        // Sol Kaydirilabilir Kartlar
        JPanel leftStack = new JPanel();
        leftStack.setLayout(new BoxLayout(leftStack, BoxLayout.Y_AXIS));
        leftStack.setBackground(Theme.BG_DARK);

        // Kart 1: Ucus & Tarife Paketi
        ModernComponents.RoundedPanel step1 = createSectionCard("1   Uçuş ve tarife");
        JPanel s1Body = new JPanel(new BorderLayout(0, 12));
        s1Body.setOpaque(false);
        JPanel routeFilterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        routeFilterRow.setOpaque(false);
        originFilterCombo.setPreferredSize(new Dimension(136, 36));
        routeFilterRow.add(originFilterCombo);
        destFilterCombo.setPreferredSize(new Dimension(136, 36));
        routeFilterRow.add(destFilterCombo);
        airlineFilterCombo.setPreferredSize(new Dimension(136, 36));
        routeFilterRow.add(airlineFilterCombo);

        ModernComponents.ModernButton clearFilterBtn = Theme.createButton("Temizle", Theme.ACCENT_SLATE, 8);
        clearFilterBtn.addActionListener(e -> {
            updatingFilters = true;
            originFilterCombo.setSelectedIndex(0);
            destFilterCombo.setSelectedIndex(0);
            airlineFilterCombo.setSelectedIndex(0);
            updatingFilters = false;
            applyFlightFilters();
        });
        routeFilterRow.add(clearFilterBtn);

        ModernComponents.ModernButton openFilterTabBtn = Theme.createButton("Detaylı ara", Theme.ACCENT_INDIGO, 8);
        openFilterTabBtn.addActionListener(e -> openFlightFilterDialog());
        routeFilterRow.add(openFilterTabBtn);

        JPanel s1TopStack = new JPanel(new BorderLayout(0, 8));
        s1TopStack.setOpaque(false);
        s1TopStack.add(routeFilterRow, BorderLayout.NORTH);
        s1TopStack.add(flightCombo, BorderLayout.SOUTH);
        s1Body.add(s1TopStack, BorderLayout.NORTH);

        JPanel pkgGrid = new JPanel(new GridLayout(1, 4, 10, 0));
        pkgGrid.setOpaque(false);
        for (FarePackage fp : FarePackage.values()) {
            FareCardButton card = new FareCardButton(fp);
            card.addActionListener(e -> selectPackage(fp));
            fareCards.put(fp, card);
            pkgGrid.add(card);
        }
        s1Body.add(pkgGrid, BorderLayout.CENTER);
        JPanel legRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        legRow.setOpaque(false);
        legRow.add(Theme.createLabel("Yolculuk", Theme.TEXT_SECONDARY, Theme.FONT_SMALL));
        legRow.add(tripTypeCombo);
        legRow.add(Theme.createLabel("İkinci uçuş", Theme.TEXT_SECONDARY, Theme.FONT_SMALL));
        leg2Combo.setPreferredSize(new Dimension(190, 36));
        legRow.add(leg2Combo);
        legRow.add(Theme.createLabel("Koltuk", Theme.TEXT_SECONDARY, Theme.FONT_SMALL));
        legRow.add(leg2SeatField);
        s1Body.add(legRow, BorderLayout.SOUTH);
        step1.add(s1Body, BorderLayout.CENTER);
        leftStack.add(step1);
        leftStack.add(Box.createVerticalStrut(12));

        // Kart 2: Yolcu Bilgileri
        ModernComponents.RoundedPanel step2 = createSectionCard("2   Yolcu bilgileri");
        JPanel s2Grid = new JPanel(new GridBagLayout());
        s2Grid.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 6, 5, 10);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 0.5;

        addGridField(s2Grid, g, 0, 0, "Ad ve soyad *", nameField);
        addGridField(s2Grid, g, 1, 0, "T.C. kimlik veya pasaport numarası *", docField);
        addGridField(s2Grid, g, 0, 2, "E-Posta Adresi", emailField);
        addGridField(s2Grid, g, 1, 2, "Telefon Numarası", phoneField);
        addGridField(s2Grid, g, 0, 4, "Yolcu türü", paxTypeCombo);
        JPanel apisRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        apisRow.setOpaque(false);
        apisRow.add(Theme.createLabel("Uyruk", Theme.TEXT_SECONDARY, Theme.FONT_SMALL));
        apisRow.add(natField);
        apisRow.add(Theme.createLabel("Pasaport bitişi", Theme.TEXT_SECONDARY, Theme.FONT_SMALL));
        apisRow.add(expField);
        apisRow.add(Theme.createLabel("Vize", Theme.TEXT_SECONDARY, Theme.FONT_SMALL));
        apisRow.add(visaCombo);
        g.gridx = 0; g.gridy = 6; g.gridwidth = 2;
        s2Grid.add(apisRow, g);
        step2.add(s2Grid, BorderLayout.CENTER);
        leftStack.add(step2);
        leftStack.add(Box.createVerticalStrut(12));

        // Kart 3: Koltuk, Bagaj & SSR
        ModernComponents.RoundedPanel step3 = createSectionCard("3   Koltuk, bagaj ve ek hizmetler");
        JPanel s3Grid = new JPanel(new GridBagLayout());
        s3Grid.setOpaque(false);
        GridBagConstraints g3 = new GridBagConstraints();
        g3.insets = new Insets(5, 6, 5, 10);
        g3.fill = GridBagConstraints.HORIZONTAL;
        g3.weightx = 0.5;

        JPanel seatPicker = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        seatPicker.setOpaque(false);
        ModernComponents.ModernButton seatMapBtn = Theme.createButton("Koltuk seç", Theme.ACCENT_BLUE);
        seatMapBtn.addActionListener(e -> openSeatMap());
        seatPicker.add(seatMapBtn);
        seatPicker.add(selectedSeatLabel);

        g3.gridx = 0; g3.gridy = 0; g3.gridwidth = 2;
        s3Grid.add(seatPicker, g3);

        g3.gridwidth = 1;
        addGridField(s3Grid, g3, 0, 1, "Ek Bagaj (KG)", extraBagCombo);
        addGridField(s3Grid, g3, 1, 1, "Özel İstek (Menü, Refakat, Evcil Hayvan)", ssrCombo);
        step3.add(s3Grid, BorderLayout.CENTER);
        leftStack.add(step3);
        leftStack.add(Box.createVerticalStrut(12));

        // Kart 4: Miles&Smiles
        ModernComponents.RoundedPanel step4 = createSectionCard("4   Üyelik ve mil kullanımı");
        JPanel s4Body = new JPanel(new BorderLayout(0, 8));
        s4Body.setOpaque(false);

        JPanel milesTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        milesTop.setOpaque(false);
        milesTop.add(Theme.createLabel("Kart No:", Theme.TEXT_SECONDARY, Theme.FONT_BODY));
        milesTop.add(milesCardField);
        ModernComponents.ModernButton lookupBtn = Theme.createButton("Üyeyi bul", Theme.ACCENT_GOLD);
        lookupBtn.addActionListener(e -> lookupLoyalty());
        milesTop.add(lookupBtn);
        ModernComponents.ModernButton regBtn = Theme.createButton("Üye ol", Theme.ACCENT_SLATE);
        regBtn.addActionListener(e -> registerQuickMember());
        milesTop.add(regBtn);
        milesTop.add(Theme.createLabel("Mil", Theme.TEXT_SECONDARY, Theme.FONT_BODY));
        milesTop.add(redeemMilesSpinner);

        s4Body.add(milesTop, BorderLayout.NORTH);
        s4Body.add(loyaltyInfoLabel, BorderLayout.SOUTH);
        step4.add(s4Body, BorderLayout.CENTER);
        leftStack.add(step4);

        JScrollPane leftScroll = Theme.createDarkScrollPane(leftStack);
        JPanel editor=new JPanel(new BorderLayout(0,10));editor.setOpaque(false);
        JPanel links=new JPanel(new GridLayout(1,4,8,0));links.setOpaque(false);
        JPanel[] sections={step1,step2,step3,step4};
        String[] names={"Tarife","Yolcu","Koltuk ve bagaj","Miller"};
        for(int i=0;i<sections.length;i++){
            final JPanel section=sections[i];
            JButton jump=JourneyPanel.action(names[i],()->leftScroll.getVerticalScrollBar().setValue(section.getY()),Theme.BG_CARD);
            jump.setFont(JourneyPanel.face(14,true));links.add(jump);
        }
        editor.add(links,BorderLayout.NORTH);editor.add(leftScroll);add(editor);
        sectionScroll=leftScroll;

        // Sag Taraf: Canli Fiyat & Bilet Ozeti Karti
        ModernComponents.RoundedPanel rightCard = new ModernComponents.RoundedPanel(16, Theme.BG_PANEL, Theme.BORDER_SUBTLE);
        rightCard.setLayout(new BorderLayout(0, 12));
        rightCard.setBorder(new EmptyBorder(18, 18, 18, 18));
        rightCard.setPreferredSize(new Dimension(330, 0));

        JPanel rightTop = new JPanel(new GridLayout(3, 1, 0, 2));
        rightTop.setOpaque(false);
        rightTop.add(Theme.createLabel("Seyahat özeti", AeroUI.INK, JourneyPanel.face(19,true)));
        routeBadgeLbl.setIcon(new Stork(36));routeBadgeLbl.setIconTextGap(10);rightTop.add(routeBadgeLbl);
        rightTop.add(flightSubLbl);
        rightCard.add(rightTop, BorderLayout.NORTH);


        summaryArea.setBackground(Theme.BG_INPUT);
        summaryArea.setForeground(Theme.TEXT_LIGHT);
        summaryArea.setFont(Theme.FONT_MONO_SM);
        summaryArea.setBorder(new EmptyBorder(12, 12, 12, 12));
        rightCard.add(Theme.createDarkScrollPane(summaryArea), BorderLayout.CENTER);

        JPanel checkoutBox = new JPanel(new BorderLayout(0, 10));
        checkoutBox.setOpaque(false);

        JPanel totalRow = new JPanel(new BorderLayout());
        totalRow.setOpaque(false);
        totalRow.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER_SUBTLE),
                new EmptyBorder(10, 0, 4, 0)
        ));
        totalRow.add(Theme.createLabel("Toplam tutar", Theme.TEXT_MUTED, Theme.FONT_BADGE), BorderLayout.WEST);
        totalRow.add(totalBigLbl, BorderLayout.EAST);
        checkoutBox.add(totalRow, BorderLayout.NORTH);

        ModernComponents.ModernButton checkoutBtn = Theme.createButton("Ödemeyi onayla ve bilet al   →", AeroUI.RED, 12);
        checkoutBtn.setPreferredSize(new Dimension(0, 48));
        checkoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        checkoutBtn.addActionListener(e -> completeBooking());
        checkoutBox.add(checkoutBtn, BorderLayout.SOUTH);

        rightCard.add(checkoutBox, BorderLayout.SOUTH);
        add(rightCard, BorderLayout.EAST);

        // Dinleyiciler
        originFilterCombo.addActionListener(e -> { if (!updatingFilters) applyFlightFilters(); });
        destFilterCombo.addActionListener(e -> { if (!updatingFilters) applyFlightFilters(); });
        airlineFilterCombo.addActionListener(e -> { if (!updatingFilters) applyFlightFilters(); });
        flightCombo.addActionListener(e -> { selectedSeat = null; selectedSeatLabel.setText("Koltuk seçilmedi"); updateSummary(); });
        paxTypeCombo.addActionListener(e -> updateSummary());
        extraBagCombo.addActionListener(e -> updateSummary());
        ssrCombo.addActionListener(e -> updateSummary());
        redeemMilesSpinner.addChangeListener(e -> updateSummary());

        selectPackage(FarePackage.EXTRA_FLY);
        refreshFlights();
    }

    private ModernComponents.RoundedPanel createSectionCard(String title) {
        ModernComponents.RoundedPanel card = new ModernComponents.RoundedPanel(14, Theme.BG_PANEL);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(14, 16, 14, 16));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 345));
        card.add(AeroUI.heading(title), BorderLayout.NORTH);
        return card;
    }

    private void addGridField(JPanel panel, GridBagConstraints g, int col, int row, String label, Component comp) {
        g.gridx = col; g.gridy = row;
        panel.add(Theme.createLabel(label, Theme.TEXT_SECONDARY, Theme.FONT_SMALL), g);
        g.gridy = row + 1;
        panel.add(comp, g);
    }

    private String getSelectedPaxTypeCode() {
        String s = (String) paxTypeCombo.getSelectedItem();
        if (s == null) return "ADT";
        if (s.startsWith("Çocuk")) return "CHD";
        if (s.startsWith("Bebek")) return "INF";
        return "ADT";
    }

    private void selectPackage(FarePackage fp) {
        this.selectedPackage = fp;
        this.selectedSeat = null;
        this.selectedSeatLabel.setText("Koltuk seçilmedi");
        for (Map.Entry<FarePackage, FareCardButton> e : fareCards.entrySet()) {
            e.getValue().setChosen(e.getKey() == fp);
        }
        updateSummary();
    }

    private class FareCardButton extends JButton {
        private final FarePackage fp;
        private boolean chosen = false;

        FareCardButton(FarePackage fp) {
            this.fp = fp;
            setLayout(new GridLayout(4, 1, 0, 2));
            setOpaque(false);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(10, 10, 10, 10));
            setPreferredSize(new Dimension(130, 110));

            Color titleColor = fp.isBusiness() ? Theme.ACCENT_GOLD : Theme.TEXT_LIGHT;
            add(Theme.createLabel(fp.getDisplayName(), titleColor, JourneyPanel.face(15,true)));
            add(Theme.createLabel(fp.getCabinClass(), Theme.TEXT_MUTED, Theme.FONT_SMALL));
            add(Theme.createLabel(fp.getIncludedBaggageKg() + " kg bagaj", Theme.TEXT_SECONDARY, Theme.FONT_SMALL));
            add(Theme.createLabel("İade %" + (int) (fp.getRefundRate() * 100), Theme.ACCENT_GREEN, Theme.FONT_SMALL));
        }

        void setChosen(boolean chosen) {
            this.chosen = chosen;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(chosen ? Theme.BG_CARD : Theme.BG_INPUT);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g2.setColor(chosen ? (fp.isBusiness() ? Theme.ACCENT_GOLD : Theme.ACCENT_BLUE) : Theme.BORDER_SUBTLE);
            g2.setStroke(new BasicStroke(chosen ? 2f : 1f));
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public void refreshFlights() {
        updatingFilters = true;
        String prevOrig = (String) originFilterCombo.getSelectedItem();
        String prevDest = (String) destFilterCombo.getSelectedItem();
        String prevAir = (String) airlineFilterCombo.getSelectedItem();

        java.util.Set<String> origins = new java.util.TreeSet<>();
        java.util.Set<String> dests = new java.util.TreeSet<>();
        java.util.Set<String> airlines = new java.util.TreeSet<>();

        leg2Combo.removeAllItems();
        leg2Combo.addItem("İkinci uçuş eklenmesin");
        for (Flight f : service.getAllFlights()) {
            if (f.getStatus() != FlightStatus.CANCELLED && f.getStatus() != FlightStatus.DEPARTED) {
                origins.add(f.getOrigin());
                dests.add(f.getDestination());
                airlines.add(f.getAirline());
                leg2Combo.addItem(f.getFlightNumber() + " - " + f.getOrigin() + " -> " + f.getDestination() + " (" + f.getEstimatedTime() + ")");
            }
        }

        originFilterCombo.removeAllItems();
        originFilterCombo.addItem("Tüm kalkışlar");
        for (String o : origins) originFilterCombo.addItem(o);

        destFilterCombo.removeAllItems();
        destFilterCombo.addItem("Tüm varışlar");
        for (String d : dests) destFilterCombo.addItem(d);

        airlineFilterCombo.removeAllItems();
        airlineFilterCombo.addItem("Tüm firmalar");
        for (String a : airlines) airlineFilterCombo.addItem(a);

        if (prevOrig != null) originFilterCombo.setSelectedItem(prevOrig);
        if (prevDest != null) destFilterCombo.setSelectedItem(prevDest);
        if (prevAir != null) airlineFilterCombo.setSelectedItem(prevAir);
        updatingFilters = false;

        applyFlightFilters();
    }

    private void applyFlightFilters() {
        Flight prev = (Flight) flightCombo.getSelectedItem();
        String selOrig = (String) originFilterCombo.getSelectedItem();
        String selDest = (String) destFilterCombo.getSelectedItem();
        String selAir = (String) airlineFilterCombo.getSelectedItem();

        flightCombo.removeAllItems();
        for (Flight f : service.getAllFlights()) {
            if (f.getStatus() == FlightStatus.CANCELLED || f.getStatus() == FlightStatus.DEPARTED) continue;
            boolean okOrig = selOrig == null || selOrig.startsWith("Tüm ") || f.getOrigin().equals(selOrig);
            boolean okDest = selDest == null || selDest.startsWith("Tüm ") || f.getDestination().equals(selDest);
            boolean okAir = selAir == null || selAir.startsWith("Tüm ") || f.getAirline().equals(selAir);
            if (okOrig && okDest && okAir) {
                flightCombo.addItem(f);
            }
        }
        if (prev != null) {
            selectFlightByNumber(prev.getFlightNumber());
        }
        updateSummary();
    }

    private JScrollPane sectionScroll;
    void startFlight(String no) {
        sectionScroll.getVerticalScrollBar().setValue(0);
        updatingFilters = true;
        originFilterCombo.setSelectedIndex(0);
        destFilterCombo.setSelectedIndex(0);
        airlineFilterCombo.setSelectedIndex(0);
        updatingFilters = false;
        applyFlightFilters();
        selectFlightByNumber(no);
        selectedSeat = null;
        selectedSeatLabel.setText("Koltuk seçilmedi");
        leg2Combo.setSelectedIndex(0);
        leg2SeatField.setText("");
        tripTypeCombo.setSelectedIndex(0);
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
        if (flight == null || selectedPackage == null) return;

        SeatMapDialog dlg = new SeatMapDialog(SwingUtilities.getWindowAncestor(this), flight, selectedPackage.isBusiness(), selectedSeat);
        dlg.setVisible(true);
        if (dlg.getSelectedSeat() != null) {
            selectedSeat = dlg.getSelectedSeat();
            selectedSeatLabel.setText("Seçili: " + selectedSeat + (flight.isExitRowSeat(selectedSeat) ? " (ACİL ÇIKIŞ)" : ""));
            updateSummary();
        }
    }

    private void lookupLoyalty() {
        LoyaltyMember m = service.findLoyaltyMember(milesCardField.getText());
        if (m == null) {
            loyaltyInfoLabel.setText("Kart bulunamadı! Hazır test kartları: TK100001 - TK100004");
            loyaltyInfoLabel.setForeground(Theme.ACCENT_RED);
        } else {
            loyaltyInfoLabel.setText(String.format("%s  |  Statü: %s  |  Bakiye: %,d Mil  |  İndirim: %%%d",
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
        JOptionPane.showMessageDialog(this, "Yeni kart oluşturuldu: " + m.getCardNumber() + " (Hoş geldin bonusu: 1.000 Mil)");
    }

    private void updateSummary() {
        Flight flight = (Flight) flightCombo.getSelectedItem();
        if (flight == null || selectedPackage == null) {
            routeBadgeLbl.setText("Aktif Uçuş Yok");
            flightSubLbl.setText("OCC panelinden yeni uçuş ekleyebilirsiniz.");
            summaryArea.removeAll(); summaryArea.revalidate();summaryArea.repaint();
            totalBigLbl.setText("0,00 TL");
            return;
        }
        String originCode = flight.getOrigin().split(" ")[0];
        String destCode = flight.getDestination().split(" ")[0];
        routeBadgeLbl.setText(originCode + "   →   " + destCode + "   (" + flight.getFlightNumber() + ")");
        flightSubLbl.setText(flight.getAirline() + " • " + flight.getDepartureDate() + " " + flight.getEstimatedTime() + " • " + flight.getAircraftType().getModelName());

        String paxType = getSelectedPaxTypeCode();
        int extraBag = (Integer) extraBagCombo.getSelectedItem();
        SsrCode ssr = (SsrCode) ssrCombo.getSelectedItem();
        LoyaltyMember member = service.findLoyaltyMember(milesCardField.getText());
        int redeem = (Integer) redeemMilesSpinner.getValue();

        AirportService.PriceBreakdown pb = service.calculatePrice(flight, selectedPackage, paxType, selectedSeat, extraBag, ssr, member, redeem);

        summaryArea.removeAll();
        summaryLine("Tarife",selectedPackage.getDisplayName());
        summaryLine("Yolcu",paxTypeCombo.getSelectedItem());
        summaryLine("Koltuk",selectedSeat==null?"Seçilmedi":selectedSeat);
        summaryLine("Bagaj hakkı",(selectedPackage.getIncludedBaggageKg()+extraBag)+" kg");
        summaryLine("Özel hizmet",ssr==null?"Standart":ssr.getLabel());
        summaryArea.add(new JSeparator());
        summaryLine("Baz ücret",money(pb.dynamicBaseFare()));
        summaryLine("Vergi ve harçlar",money(pb.taxesAndFees()));
        summaryLine("Koltuk seçimi",money(pb.seatFee()));
        summaryLine("Ek bagaj",money(pb.baggageFee()));
        summaryLine("Hizmet bedeli",money(pb.ssrFee()));
        summaryLine("Üyelik indirimi",money(pb.tierDiscount()));
        summaryLine("Mil indirimi",money(pb.milesDiscount()));
        summaryLine("Kazanılacak mil",pb.estimatedMilesToEarn());
        summaryArea.revalidate();summaryArea.repaint();
        totalBigLbl.setText(String.format("%,.2f TL", pb.totalPayable()));
    }

    private String money(double v){return String.format(JourneyPanel.tr,"%,.2f TL",v);}
    private void summaryLine(String name,Object value){
        JPanel row=new JPanel(new BorderLayout(6,0));
        row.setOpaque(false);
        row.add(JourneyPanel.label(name,13,false,Theme.TEXT_MUTED),BorderLayout.WEST);
        JLabel val=JourneyPanel.label(String.valueOf(value),13,true,Theme.TEXT_LIGHT);
        val.setHorizontalAlignment(SwingConstants.RIGHT);val.setToolTipText(val.getText());
        row.add(val);row.setPreferredSize(new Dimension(254,23));summaryArea.add(row);
    }

    private void completeBooking() {
        Flight flight = (Flight) flightCombo.getSelectedItem();
        if (flight == null || selectedPackage == null) return;

        try {
            Ticket t = service.bookTicketExtended(
                    flight.getFlightNumber(),
                    extractFlightCode((String) leg2Combo.getSelectedItem()),
                    leg2SeatField.getText().trim(),
                    mapTripType((String) tripTypeCombo.getSelectedItem()),
                    nameField.getText(),
                    docField.getText(),
                    natField.getText(),
                    expField.getText(),
                    mapVisaStatus((String) visaCombo.getSelectedItem()),
                    emailField.getText(),
                    phoneField.getText(),
                    getSelectedPaxTypeCode(),
                    milesCardField.getText(),
                    selectedPackage,
                    selectedSeat,
                    (Integer) extraBagCombo.getSelectedItem(),
                    (SsrCode) ssrCombo.getSelectedItem(),
                    (Integer) redeemMilesSpinner.getValue()
            );

            JOptionPane.showMessageDialog(this,
                    "E-BİLET BAŞARIYLA KESİLDİ!\n\n" +
                    "PNR KODU     : " + t.getPnr() + "\n" +
                    "E-BİLET NO   : " + t.getETicketNumber() + "\n" +
                    "KOLTUK       : " + t.getSeatNumber() + "\n" +
                    "ÖDENEN TUTAR : " + String.format("%,.2f TL", t.getTotalPrice()) + "\n" +
                    "KAZANILAN MİL: " + t.getMilesEarned() + "\n\n" +
                    "Şimdi Biletlerim ekranına aktarılıyorsunuz; check-in, koltuk ve biniş kartı işlemlerini oradan yapabilirsiniz.",
                    "Rezervasyon Onayı", JOptionPane.INFORMATION_MESSAGE);

            selectedSeat = null;
            selectedSeatLabel.setText("Koltuk seçilmedi");
            redeemMilesSpinner.setValue(0);
            nameField.setText("");
            docField.setText("");
            emailField.setText("");
            phoneField.setText("");
            milesCardField.setText("");
            onTicketBooked.accept(t);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Biletleme Hatası", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String extractFlightCode(String label) {
        if (label == null || label.startsWith("İkinci uçuş")) return "YOK";
        int idx = label.indexOf(" - ");
        return idx > 0 ? label.substring(0, idx).trim() : label.trim();
    }

    private String mapTripType(String trLabel) {
        if (trLabel == null) return "ONE_WAY";
        return switch (trLabel) {
            case "Gidiş-Dönüş" -> "ROUND_TRIP";
            case "Aktarmalı Uçuş" -> "CONNECTING";
            default -> "ONE_WAY";
        };
    }

    private String mapVisaStatus(String trLabel) {
        if (trLabel == null) return "EXEMPT";
        return switch (trLabel) {
            case "Geçerli Vize Var" -> "VALID_VISA";
            case "Vize Gerekli (Eksik)" -> "VISA_REQUIRED";
            default -> "EXEMPT";
        };
    }

    private void openFlightFilterDialog() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dlg = new JDialog(owner, "Tarih, Rota ve Havayolu ile Uçuş Arama", Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setSize(1080, Math.min(650,GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds().height));
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout(0, 12));
        dlg.getContentPane().setBackground(Theme.BG_DARK);

        ModernComponents.RoundedPanel filterCard = new ModernComponents.RoundedPanel(12, Theme.BG_PANEL);
        filterCard.setLayout(new GridLayout(2, 1, 0, 6));
        filterCard.setBorder(new EmptyBorder(10, 14, 10, 14));

        // 1. Satir: Rota ve Havayolu
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row1.setOpaque(false);

        JComboBox<String> dlgOrig = new JComboBox<>();
        JComboBox<String> dlgDest = new JComboBox<>();
        JComboBox<String> dlgAir = new JComboBox<>();
        JTextField dlgSearch = new JTextField(12);

        Theme.styleComboBox(dlgOrig);
        Theme.styleComboBox(dlgDest);
        Theme.styleComboBox(dlgAir);
        Theme.styleTextField(dlgSearch);

        dlgOrig.setPreferredSize(new Dimension(160, 32));
        dlgDest.setPreferredSize(new Dimension(160, 32));
        dlgAir.setPreferredSize(new Dimension(160, 32));

        for (int i = 0; i < originFilterCombo.getItemCount(); i++) dlgOrig.addItem(originFilterCombo.getItemAt(i));
        for (int i = 0; i < destFilterCombo.getItemCount(); i++) dlgDest.addItem(destFilterCombo.getItemAt(i));
        for (int i = 0; i < airlineFilterCombo.getItemCount(); i++) dlgAir.addItem(airlineFilterCombo.getItemAt(i));

        dlgOrig.setSelectedItem(originFilterCombo.getSelectedItem());
        dlgDest.setSelectedItem(destFilterCombo.getSelectedItem());
        dlgAir.setSelectedItem(airlineFilterCombo.getSelectedItem());

        row1.add(Theme.createLabel("Nereden:", Theme.TEXT_SECONDARY, Theme.FONT_SMALL));
        row1.add(dlgOrig);
        row1.add(Theme.createLabel("Nereye:", Theme.TEXT_SECONDARY, Theme.FONT_SMALL));
        row1.add(dlgDest);
        row1.add(Theme.createLabel("Havayolu:", Theme.TEXT_SECONDARY, Theme.FONT_SMALL));
        row1.add(dlgAir);
        row1.add(Theme.createLabel("Ara:", Theme.TEXT_SECONDARY, Theme.FONT_SMALL));
        row1.add(dlgSearch);

        // 2. Satir: Tarih Araligi (Baslangic - Bitis) + Otomatik Atama
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row2.setOpaque(false);

        java.time.LocalDate today = java.time.LocalDate.now();
        JTextField startDateField = new JTextField(today.toString(), 10);
        JTextField endDateField = new JTextField(today.plusDays(7).toString(), 10);
        Theme.styleTextField(startDateField);
        Theme.styleTextField(endDateField);

        JLabel dateInfoLbl = Theme.createLabel("(Format: YYYY-AA-GG)", Theme.TEXT_MUTED, Theme.FONT_SMALL);

        ModernComponents.ModernButton autoAssignBtn = Theme.createButton("Tarihe göre seç", Theme.ACCENT_GOLD, 8);

        row2.add(Theme.createLabel("Başlangıç Tarihi:", Theme.TEXT_SECONDARY, Theme.FONT_SMALL));
        row2.add(startDateField);
        row2.add(Theme.createLabel("Bitiş Tarihi:", Theme.TEXT_SECONDARY, Theme.FONT_SMALL));
        row2.add(endDateField);
        row2.add(dateInfoLbl);
        row2.add(Box.createHorizontalStrut(10));
        row2.add(autoAssignBtn);

        filterCard.add(row1);
        filterCard.add(row2);

        JPanel northWrap = new JPanel(new BorderLayout());
        northWrap.setOpaque(false);
        northWrap.setBorder(new EmptyBorder(12, 14, 0, 14));
        northWrap.add(filterCard, BorderLayout.CENTER);
        dlg.add(northWrap, BorderLayout.NORTH);

        String[] cols = {"SEFER", "HAVAYOLU", "KALKIŞ", "VARIŞ", "TARİH", "SAAT", "BAZ FİYAT", "DURUM"};
        DefaultTableModel mdl = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable tbl = new JTable(mdl);
        Theme.styleTable(tbl);
        tbl.setRowHeight(34);

        Runnable reload = () -> {
            mdl.setRowCount(0);
            String so = (String) dlgOrig.getSelectedItem();
            String sd = (String) dlgDest.getSelectedItem();
            String sa = (String) dlgAir.getSelectedItem();
            String q = dlgSearch.getText().trim().toLowerCase();

            java.time.LocalDate dStart = null;
            java.time.LocalDate dEnd = null;
            String sTxt = startDateField.getText().trim();
            String eTxt = endDateField.getText().trim();
            try {
                if (!sTxt.isEmpty()) dStart = java.time.LocalDate.parse(sTxt);
                if (!eTxt.isEmpty()) dEnd = java.time.LocalDate.parse(eTxt);
                dateInfoLbl.setText("(Format: YYYY-AA-GG)");
                dateInfoLbl.setForeground(Theme.TEXT_MUTED);
            } catch (Exception ex) {
                dateInfoLbl.setText("Hatalı tarih formatı! Örn: " + today);
                dateInfoLbl.setForeground(Theme.ACCENT_RED);
                return;
            }

            for (Flight f : service.getAllFlights()) {
                if (f.getStatus() == FlightStatus.CANCELLED || f.getStatus() == FlightStatus.DEPARTED) continue;
                boolean okO = so == null || so.startsWith("Tüm ") || f.getOrigin().equals(so);
                boolean okD = sd == null || sd.startsWith("Tüm ") || f.getDestination().equals(sd);
                boolean okA = sa == null || sa.startsWith("Tüm ") || f.getAirline().equals(sa);
                boolean okQ = q.isEmpty()
                        || f.getFlightNumber().toLowerCase().contains(q)
                        || f.getOrigin().toLowerCase().contains(q)
                        || f.getDestination().toLowerCase().contains(q)
                        || f.getAirline().toLowerCase().contains(q);

                boolean okDate = true;
                try {
                    java.time.LocalDate fDate = java.time.LocalDate.parse(f.getDepartureDate());
                    if (dStart != null && fDate.isBefore(dStart)) okDate = false;
                    if (dEnd != null && fDate.isAfter(dEnd)) okDate = false;
                } catch (Exception ignored) {}

                if (okO && okD && okA && okQ && okDate) {
                    mdl.addRow(new Object[]{
                            f.getFlightNumber(),
                            f.getAirline(),
                            f.getOrigin(),
                            f.getDestination(),
                            f.getDepartureDate(),
                            f.getEstimatedTime(),
                            String.format("%.0f TL", f.getCurrentDynamicBasePrice()),
                            f.getStatus().getLabel()
                    });
                }
            }
        };

        dlgOrig.addActionListener(e -> reload.run());
        dlgDest.addActionListener(e -> reload.run());
        dlgAir.addActionListener(e -> reload.run());
        dlgSearch.addActionListener(e -> reload.run());
        startDateField.addActionListener(e -> reload.run());
        endDateField.addActionListener(e -> reload.run());
        reload.run();

        // Tarih araliginda eslesen ilk ucusa direkt ata
        autoAssignBtn.addActionListener(e -> {
            reload.run();
            if (mdl.getRowCount() == 0) {
                JOptionPane.showMessageDialog(dlg,
                        "Girdiğiniz tarih aralığında (" + startDateField.getText().trim() + " - " + endDateField.getText().trim() + ") uygun uçuş bulunamadı.",
                        "Uçuş Bulunamadı", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String assignedFno = (String) mdl.getValueAt(0, 0);
            String assignedDate = (String) mdl.getValueAt(0, 4);
            String assignedTime = (String) mdl.getValueAt(0, 5);
            updatingFilters = true;
            originFilterCombo.setSelectedItem(dlgOrig.getSelectedItem());
            destFilterCombo.setSelectedItem(dlgDest.getSelectedItem());
            airlineFilterCombo.setSelectedItem(dlgAir.getSelectedItem());
            updatingFilters = false;
            applyFlightFilters();
            selectFlightByNumber(assignedFno);
            dlg.dispose();
            JOptionPane.showMessageDialog(this,
                    "Uygun uçuş bulundu ve otomatik olarak seçildi!\n\n" +
                    "Sefer: " + assignedFno + "\n" +
                    "Tarih / Saat: " + assignedDate + " " + assignedTime,
                    "Otomatik Uçuş Atandı", JOptionPane.INFORMATION_MESSAGE);
        });

        JPanel centerWrap = new JPanel(new BorderLayout());
        centerWrap.setOpaque(false);
        centerWrap.setBorder(new EmptyBorder(0, 14, 0, 14));
        centerWrap.add(Theme.createDarkScrollPane(tbl), BorderLayout.CENTER);
        dlg.add(centerWrap, BorderLayout.CENTER);

        Runnable applySelection = () -> {
            int row = tbl.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(dlg, "Lütfen tablodan bir uçuş seçiniz.");
                return;
            }
            String selectedFno = (String) mdl.getValueAt(row, 0);
            updatingFilters = true;
            originFilterCombo.setSelectedItem(dlgOrig.getSelectedItem());
            destFilterCombo.setSelectedItem(dlgDest.getSelectedItem());
            airlineFilterCombo.setSelectedItem(dlgAir.getSelectedItem());
            updatingFilters = false;
            applyFlightFilters();
            selectFlightByNumber(selectedFno);
            dlg.dispose();
        };

        tbl.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) applySelection.run();
            }
        });

        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        south.setBackground(Theme.BG_SIDEBAR);
        ModernComponents.ModernButton resetBtn = Theme.createButton("Temizle", Theme.ACCENT_SLATE, 8);
        resetBtn.addActionListener(e -> {
            dlgOrig.setSelectedIndex(0);
            dlgDest.setSelectedIndex(0);
            dlgAir.setSelectedIndex(0);
            dlgSearch.setText("");
            startDateField.setText(today.toString());
            endDateField.setText(today.plusDays(7).toString());
            reload.run();
        });
        ModernComponents.ModernButton cancelBtn = Theme.createButton("Kapat", Theme.ACCENT_RED, 8);
        cancelBtn.addActionListener(e -> dlg.dispose());
        ModernComponents.ModernButton selectBtn = Theme.createButton("Uçuşu seç", Theme.ACCENT_GREEN, 8);
        selectBtn.addActionListener(e -> applySelection.run());

        south.add(resetBtn);
        south.add(cancelBtn);
        south.add(selectBtn);
        dlg.add(south, BorderLayout.SOUTH);

        dlg.setVisible(true);
    }
}
