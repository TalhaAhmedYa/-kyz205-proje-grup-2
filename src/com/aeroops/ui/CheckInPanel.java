package com.aeroops.ui;

import com.aeroops.model.FarePackage;
import com.aeroops.model.Flight;
import com.aeroops.model.Ticket;
import com.aeroops.service.AirportService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class CheckInPanel extends JPanel {
    private final AirportService service;
    private final Runnable onDataChanged;
    private final boolean adminPrivileged;

    private final JTextField searchField = new JTextField(16);
    private final JComboBox<String> ownPnrCombo = new JComboBox<>();
    private final BoardingPassCard boardingPassCard = new BoardingPassCard();
    private final JLabel activeIdentityLbl = Theme.createLabel(
            "Yolcu seçilmedi", Theme.ACCENT_GOLD, Theme.FONT_SMALL);
    private final JLabel feedbackLbl = Theme.createLabel(
            "Rezervasyon kodunu, e-bilet numaranı veya kimlik bilgini gir.",
            Theme.TEXT_MUTED, Theme.FONT_BODY);

    private String lockedDocumentNo = null;
    private final Set<String> sessionOwnedPnrs = new LinkedHashSet<>();
    private Ticket currentTicket = null;
    private boolean updatingCombo = false;

    public CheckInPanel(AirportService service, Runnable onDataChanged, boolean adminPrivileged) {
        this.service = service;
        this.onDataChanged = onDataChanged;
        this.adminPrivileged = adminPrivileged;

        setLayout(new BorderLayout(0, 14));
        setBackground(Theme.BG_DARK);
        setBorder(new EmptyBorder(16, 18, 16, 18));

        Theme.styleTextField(searchField);
        Theme.styleComboBox(ownPnrCombo);

        ModernComponents.RoundedPanel topCard = new ModernComponents.RoundedPanel(14, Theme.BG_PANEL);
        topCard.setLayout(new BorderLayout(10, 8));
        topCard.setBorder(new EmptyBorder(12, 16, 12, 16));

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        searchRow.setOpaque(false);
        searchRow.add(Theme.createLabel(
                adminPrivileged ? "PNR veya belge no" : "PNR veya belge no",
                Theme.TEXT_SECONDARY, Theme.FONT_SECTION));
        searchField.setFont(Theme.FONT_MONO);
        searchField.addActionListener(e -> searchTicket());
        searchRow.add(searchField);

        ModernComponents.ModernButton searchBtn = Theme.createButton("Bileti bul", Theme.ACCENT_BLUE);
        searchBtn.addActionListener(e -> searchTicket());
        searchRow.add(searchBtn);

        if (!adminPrivileged) {
            searchRow.add(Theme.createLabel("   Biletlerim:", Theme.TEXT_MUTED, Theme.FONT_BODY));
            ownPnrCombo.setPreferredSize(new Dimension(225, 38));
            ownPnrCombo.addActionListener(e -> {
                if (updatingCombo) return;
                String sel = (String) ownPnrCombo.getSelectedItem();
                if (sel != null && sel.contains(" — ")) {
                    loadPnrDirectly(sel.split(" — ")[0].trim());
                }
            });
            searchRow.add(ownPnrCombo);

            ModernComponents.ModernButton switchPaxBtn = Theme.createButton("Oturumu kapat", Theme.ACCENT_SLATE, 8);
            switchPaxBtn.addActionListener(e -> resetPassengerSession());
            searchRow.add(switchPaxBtn);
        }

        JPanel statusStack = new JPanel(new GridLayout(2, 1, 0, 2));
        statusStack.setOpaque(false);
        if (!adminPrivileged) {
            statusStack.add(activeIdentityLbl);
        }
        statusStack.add(feedbackLbl);

        topCard.add(searchRow, BorderLayout.NORTH);
        topCard.add(statusStack, BorderLayout.SOUTH);
        add(topCard, BorderLayout.NORTH);

        JPanel centerWrap = new JPanel(new BorderLayout());
        centerWrap.setOpaque(false);
        centerWrap.add(boardingPassCard, BorderLayout.CENTER);
        add(centerWrap,BorderLayout.CENTER);

        ModernComponents.RoundedPanel actionBar = new ModernComponents.RoundedPanel(14, Theme.BG_PANEL);
        actionBar.setLayout(new GridLayout(1,6,8,0));
        actionBar.setBorder(new EmptyBorder(12, 14, 15, 14));

        ModernComponents.ModernButton checkInBtn = Theme.createButton("Check-in yap", AeroUI.RED);
        checkInBtn.addActionListener(e -> performCheckIn());
        actionBar.add(checkInBtn);

        ModernComponents.ModernButton seatChangeBtn = Theme.createButton("Koltuk değiştir", Theme.ACCENT_BLUE);
        seatChangeBtn.addActionListener(e -> performSeatChange());
        actionBar.add(seatChangeBtn);

        ModernComponents.ModernButton addBagBtn = Theme.createButton("10 kg bagaj ekle", Theme.BG_CARD);
        addBagBtn.addActionListener(e -> performAddBaggage());
        actionBar.add(addBagBtn);
        ModernComponents.ModernButton upsellBtn = Theme.createButton("Tarifeyi yükselt", Theme.BG_CARD);
        upsellBtn.addActionListener(e -> performUpsell());
        actionBar.add(upsellBtn);


        ModernComponents.ModernButton printBpBtn = Theme.createButton("Biniş kartını yazdır", Theme.ACCENT_BLUE);
        printBpBtn.addActionListener(e -> openHtmlBoardingPass());
        actionBar.add(printBpBtn);

        ModernComponents.ModernButton cancelBtn = Theme.createButton("Bileti iptal et", Theme.ACCENT_SLATE);
        cancelBtn.addActionListener(e -> performCancel());
        actionBar.add(cancelBtn);

        for(Component b:actionBar.getComponents())if(b instanceof JButton btn)btn.setBorder(new EmptyBorder(11,4,11,4));
        add(actionBar, BorderLayout.SOUTH);
        refreshOwnPnrList();
    }

    public String getLockedDocumentNo() {
        return lockedDocumentNo;
    }

    public void resetPassengerSession() {
        lockedDocumentNo = null;
        sessionOwnedPnrs.clear();
        currentTicket = null;
        searchField.setText("");
        boardingPassCard.setTicketData(null, null);
        activeIdentityLbl.setText("Yolcu seçilmedi");
        feedbackLbl.setText("Oturum kapatıldı. Yeni bilet aldığınızda veya kendi TC/PNR kodunuzu girdiğinizde listelenir.");
        feedbackLbl.setForeground(Theme.TEXT_MUTED);
        refreshOwnPnrList();
    }

    public void registerOwnedTicket(Ticket ticket) {
        if (ticket == null) return;
        String doc = ticket.getPassenger().getDocumentNo().trim().toUpperCase();

        // Farkli TC/Pasaport ile bilet alindiginda onceki yolcunun biletlerini temizle
        if (lockedDocumentNo != null && !lockedDocumentNo.equals(doc)) {
            sessionOwnedPnrs.clear();
        }
        lockedDocumentNo = doc;
        sessionOwnedPnrs.add(ticket.getPnr().toUpperCase());
        currentTicket = ticket;
        updateIdentityLabel();
        refreshOwnPnrList();
        loadPnrDirectly(ticket.getPnr());
    }

    private void updateIdentityLabel() {
        if (lockedDocumentNo == null || lockedDocumentNo.isBlank()) {
            activeIdentityLbl.setText("Yolcu seçilmedi");
        } else {
            String masked = lockedDocumentNo.length() > 4
                    ? "***" + lockedDocumentNo.substring(lockedDocumentNo.length() - 4)
                    : lockedDocumentNo;
            activeIdentityLbl.setText("Aktif Yolcu Kimliği: " + masked + " (Yalnızca bu kimliğe ait biletler gösterilir)");
        }
    }

    public void refreshOwnPnrList() {
        if (adminPrivileged) {
            renderCurrentTicket();
            return;
        }
        updatingCombo = true;
        String prevPnr = currentTicket != null ? currentTicket.getPnr() : null;
        ownPnrCombo.removeAllItems();
        ownPnrCombo.addItem("-- Biletlerim --");

        List<String> toRemove = new ArrayList<>();
        for (String pnr : sessionOwnedPnrs) {
            Ticket t = service.findTicket(pnr);
            if (t == null) {
                toRemove.add(pnr);
            } else if (lockedDocumentNo != null && !t.getPassenger().getDocumentNo().equalsIgnoreCase(lockedDocumentNo)) {
                toRemove.add(pnr);
            } else {
                ownPnrCombo.addItem(t.getPnr() + " — " + t.getFlightNumber() + " (" + t.getSeatNumber() + ")");
            }
        }
        sessionOwnedPnrs.removeAll(toRemove);

        if (prevPnr != null) {
            for (int i = 0; i < ownPnrCombo.getItemCount(); i++) {
                String item = ownPnrCombo.getItemAt(i);
                if (item.startsWith(prevPnr + " — ")) {
                    ownPnrCombo.setSelectedIndex(i);
                    break;
                }
            }
        }
        updatingCombo = false;
        updateIdentityLabel();
        renderCurrentTicket();
    }

    public void loadPnrDirectly(String query) {
        searchField.setText(query);
        searchTicket();
    }

    private void searchTicket() {
        String q = searchField.getText().trim().toUpperCase();
        Ticket found = service.findTicket(q);

        if (found == null) {
            currentTicket = null;
            boardingPassCard.setTicketData(null, null);
            feedbackLbl.setText("Kayıt bulunamadı. Kendi PNR, E-Bilet No veya TC/Pasaport kodunuzu kontrol edin.");
            feedbackLbl.setForeground(Theme.ACCENT_RED);
            return;
        }

        if (!adminPrivileged) {
            String ownerDoc = found.getPassenger().getDocumentNo().toUpperCase();
            boolean isOwnerBySession = sessionOwnedPnrs.contains(found.getPnr().toUpperCase());
            boolean isOwnerByLockedDoc = lockedDocumentNo != null && lockedDocumentNo.equals(ownerDoc);

            if (!isOwnerBySession && !isOwnerByLockedDoc) {
                currentTicket = null;
                boardingPassCard.setTicketData(null, null);
                feedbackLbl.setText("Gizlilik Engeli: Bu bilet başka bir yolcuya ait. Sadece kendi biletinizi görebilirsiniz.");
                feedbackLbl.setForeground(Theme.ACCENT_GOLD);
                return;
            }
            lockedDocumentNo = ownerDoc;
            sessionOwnedPnrs.add(found.getPnr().toUpperCase());
            updateIdentityLabel();
        }

        currentTicket = found;
        renderCurrentTicket();
    }

    public void renderCurrentTicket() {
        if (currentTicket == null) {
            boardingPassCard.setTicketData(null, null);
            return;
        }
        Ticket refreshed = service.findTicket(currentTicket.getPnr());
        if (refreshed == null) {
            currentTicket = null;
            boardingPassCard.setTicketData(null, null);
            return;
        }
        currentTicket = refreshed;
        Flight f = service.getFlight(currentTicket.getFlightNumber());
        boardingPassCard.setTicketData(currentTicket, f);
        feedbackLbl.setText(String.format("Biletiniz: %s | %s | Durum: %s | İade Oranı: %%%d",
                currentTicket.getPnr(), currentTicket.getPassenger().getFullName(),
                currentTicket.getStatus().getLabel(), (int) (currentTicket.getFarePackage().getRefundRate() * 100)));
        feedbackLbl.setForeground(Theme.ACCENT_GREEN);
    }

    private void performCheckIn() {
        if (currentTicket == null) { JOptionPane.showMessageDialog(this, "Önce kendi biletinizi sorgulayın."); return; }
        int dropBag = JOptionPane.showConfirmDialog(this, "Kayıtlı bagaj teslim edip 10 haneli IATA Bagaj Etiketi basılsın mı?",
                "Bagaj Teslimi (BHS)", JOptionPane.YES_NO_OPTION);
        try {
            service.checkInTicket(currentTicket.getPnr(), dropBag == JOptionPane.YES_OPTION);
            renderCurrentTicket();
            onDataChanged.run();
            JOptionPane.showMessageDialog(this, "Check-in tamamlandı! SEQ #" + currentTicket.getBoardingSequenceNo() +
                    " | " + currentTicket.getBoardingGroup());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Check-in Hatası", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void performSeatChange() {
        if (currentTicket == null) { JOptionPane.showMessageDialog(this, "Önce kendi biletinizi sorgulayın."); return; }
        Flight f = service.getFlight(currentTicket.getFlightNumber());
        SeatMapDialog dlg = new SeatMapDialog(SwingUtilities.getWindowAncestor(this), f,
                currentTicket.getFarePackage().isBusiness(), currentTicket.getSeatNumber());
        dlg.setVisible(true);
        if (dlg.getSelectedSeat() != null) {
            try {
                service.changeSeat(currentTicket.getPnr(), dlg.getSelectedSeat());
                renderCurrentTicket();
                onDataChanged.run();
                JOptionPane.showMessageDialog(this, "Yeni koltuğunuz atandı: " + dlg.getSelectedSeat());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void performAddBaggage() {
        if (currentTicket == null) { JOptionPane.showMessageDialog(this, "Önce kendi biletinizi sorgulayın."); return; }
        try {
            service.addBaggageAndGenerateTag(currentTicket.getPnr(), 10);
            renderCurrentTicket();
            onDataChanged.run();
            JOptionPane.showMessageDialog(this, "+10 KG bagaj eklendi. IATA Bag Tag: " + currentTicket.getBaggageTagId());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openHtmlBoardingPass() {
        if (currentTicket == null) { JOptionPane.showMessageDialog(this, "Önce kendi biletinizi sorgulayın."); return; }
        try {
            Path htmlPath = service.generateBoardingPassHtml(currentTicket.getPnr());
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(htmlPath.toUri());
            } else {
                JOptionPane.showMessageDialog(this, "Biniş kartı oluşturuldu: " + htmlPath.toAbsolutePath());
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Biniş kartı oluşturulamadı: " + ex.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void performCancel() {
        if (currentTicket == null) { JOptionPane.showMessageDialog(this, "Önce kendi biletinizi sorgulayın."); return; }
        int conf = JOptionPane.showConfirmDialog(this,
                "PNR " + currentTicket.getPnr() + " iptal edilecek. Paket iade oranı: %" +
                (int) (currentTicket.getFarePackage().getRefundRate() * 100) + ". Onaylıyor musunuz?",
                "Bilet İptali", JOptionPane.YES_NO_OPTION);
        if (conf != JOptionPane.YES_OPTION) return;
        try {
            double refund = service.cancelTicket(currentTicket.getPnr());
            renderCurrentTicket();
            onDataChanged.run();
            JOptionPane.showMessageDialog(this, String.format("Bilet iptal edildi. İade tutarı: %,.2f TL", refund));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "İptal Hatası", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void performUpsell() {
        if (currentTicket == null) { JOptionPane.showMessageDialog(this, "Önce kendi biletinizi sorgulayın."); return; }
        FarePackage[] options = {FarePackage.EXTRA_FLY, FarePackage.PRIME_FLY, FarePackage.BUSINESS};
        FarePackage chosen = (FarePackage) JOptionPane.showInputDialog(
                this, "Yükseltmek istediğiniz tarife paketini seçin:", "DCS Paket Yükseltme (Upsell)",
                JOptionPane.PLAIN_MESSAGE, null, options, FarePackage.BUSINESS);
        if (chosen == null) return;
        try {
            double diff = service.upsellTicketPackage(currentTicket.getPnr(), chosen);
            renderCurrentTicket();
            onDataChanged.run();
            JOptionPane.showMessageDialog(this, String.format("Paket %s olarak güncellendi! Fark: +%,.2f TL", chosen.getDisplayName(), diff));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Upsell Hatası", JOptionPane.ERROR_MESSAGE);
        }
    }
}
