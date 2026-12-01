package com.aeroops.ui;

import com.aeroops.model.Flight;
import com.aeroops.model.Ticket;
import com.aeroops.service.AirportService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.nio.file.Path;

public class CheckInPanel extends JPanel {
    private final AirportService service;
    private final Runnable onDataChanged;

    private final JTextField searchField = new JTextField(18);
    private final JTextArea ticketDetailArea = new JTextArea(18, 56);
    private Ticket currentTicket = null;

    public CheckInPanel(AirportService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(12, 12));
        setBackground(Theme.BG_DARK);
        setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        top.setBackground(Theme.BG_PANEL);
        top.add(Theme.createLabel("DCS — PNR / E-Bilet No / TC-Pasaport Ara:", Theme.ACCENT_GOLD, Theme.FONT_SUBTITLE));
        searchField.setFont(Theme.FONT_MONO);
        searchField.addActionListener(e -> searchTicket());
        top.add(searchField);

        JButton searchBtn = Theme.createButton("Bilet Sorgula", Theme.ACCENT_BLUE);
        searchBtn.addActionListener(e -> searchTicket());
        top.add(searchBtn);
        add(top, BorderLayout.NORTH);

        ticketDetailArea.setEditable(false);
        ticketDetailArea.setFont(Theme.FONT_MONO);
        ticketDetailArea.setBackground(new Color(12, 19, 34));
        ticketDetailArea.setForeground(new Color(226, 232, 240));
        ticketDetailArea.setBorder(new EmptyBorder(16, 16, 16, 16));
        ticketDetailArea.setText("Check-in, koltuk değişikliği, bagaj etiketi ve biniş kartı işlemleri için yukarıdan PNR kodunuzu sorgulayın.");
        add(new JScrollPane(ticketDetailArea), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        actions.setBackground(Theme.BG_PANEL);

        JButton checkInBtn = Theme.createButton("✔ Check-in Tamamla & Bagaj Etiketi Bas", Theme.ACCENT_GREEN);
        checkInBtn.addActionListener(e -> performCheckIn());
        actions.add(checkInBtn);

        JButton seatChangeBtn = Theme.createButton("Koltuk Değiştir (2D Harita)", Theme.ACCENT_BLUE);
        seatChangeBtn.addActionListener(e -> performSeatChange());
        actions.add(seatChangeBtn);

        JButton addBagBtn = Theme.createButton("+10 KG Ek Bagaj & IATA Tag", Theme.ACCENT_GOLD);
        addBagBtn.addActionListener(e -> performAddBaggage());
        actions.add(addBagBtn);

        JButton printBpBtn = Theme.createButton("🖨 HTML Biniş Kartı (Tarayıcıda Aç)", new Color(124, 58, 237));
        printBpBtn.addActionListener(e -> openHtmlBoardingPass());
        actions.add(printBpBtn);

        JButton cancelBtn = Theme.createButton("✖ Bileti İptal Et & İade Al", Theme.ACCENT_RED);
        cancelBtn.addActionListener(e -> performCancel());
        actions.add(cancelBtn);

        add(actions, BorderLayout.SOUTH);
    }

    private void searchTicket() {
        currentTicket = service.findTicket(searchField.getText());
        if (currentTicket == null) {
            ticketDetailArea.setText("Kayıt bulunamadı! Lütfen PNR, 13 haneli E-Bilet No veya Pasaport numarasını kontrol edin.");
            return;
        }
        renderCurrentTicket();
    }

    public void renderCurrentTicket() {
        if (currentTicket == null) return;
        currentTicket = service.findTicket(currentTicket.getPnr());
        Flight f = service.getFlight(currentTicket.getFlightNumber());

        String text = String.format("""
                ╔════════════════════════════════════════════════════════════════╗
                ║           AEROOPS DCS — YOLCU VE BİLET KAYDI (PNR)             ║
                ╠════════════════════════════════════════════════════════════════╣
                ║  PNR KODU       : %-12s   E-BİLET NO : %-16s ║
                ║  DURUM          : %-44s ║
                ╠════════════════════════════════════════════════════════════════╣
                ║  YOLCU          : %-44s ║
                ║  TC / PASAPORT  : %-18s   TİP : %-17s ║
                ║  MILES&SMILES   : %-18s   STATÜ: %-16s ║
                ╠════════════════════════════════════════════════════════════════╣
                ║  UÇUŞ           : %s (%s)
                ║  ROTA           : %s  --->  %s
                ║  TARİH / SAAT   : %s %s  |  UÇUŞ DURUMU: %s
                ║  TERMİNAL / KAPI: %s  |  KONTUAR: %s  |  KAPI: %s
                ╠════════════════════════════════════════════════════════════════╣
                ║  PAKET / KOLTUK : %s  /  %s
                ║  BİNİŞ GRUBU    : %s  |  SEQ: #%03d
                ║  BAGAJ HAKKI    : %d KG (IATA Bag Tag: %s)
                ║  ÖZEL HİZMET    : %s
                ║  TOPLAM ÖDENEN  : %.2f TL  (İade Edilen: %.2f TL)
                ╚════════════════════════════════════════════════════════════════╝
                """,
                currentTicket.getPnr(), currentTicket.getETicketNumber(),
                currentTicket.getStatus().getLabel(),
                currentTicket.getPassenger().getFullName(),
                currentTicket.getPassenger().getDocumentNo(), currentTicket.getPassenger().getPassengerType(),
                currentTicket.getPassenger().getMilesCardNo().isBlank() ? "-" : currentTicket.getPassenger().getMilesCardNo(),
                currentTicket.getPassenger().getLoyaltyTier().getLabel(),
                f.getFlightNumber(), f.getAirline(),
                f.getOrigin(), f.getDestination(),
                f.getDepartureDate(), f.getEstimatedTime(), f.getStatus().getLabel(),
                f.getTerminal(), f.getCheckInCounter(), f.getGate(),
                currentTicket.getFarePackage().getDisplayName(), currentTicket.getSeatNumber(),
                currentTicket.getBoardingGroup().isBlank() ? "Check-in Bekliyor" : currentTicket.getBoardingGroup(),
                currentTicket.getBoardingSequenceNo(),
                currentTicket.getTotalBaggageAllowanceKg(),
                currentTicket.getBaggageTagId().isBlank() ? "Henüz Etiketlenmedi" : currentTicket.getBaggageTagId(),
                currentTicket.getSsrCode().getDescription(),
                currentTicket.getTotalPrice(), currentTicket.getRefundedAmount()
        );
        ticketDetailArea.setText(text);
    }

    private void performCheckIn() {
        if (currentTicket == null) { JOptionPane.showMessageDialog(this, "Önce bir bilet sorgulayın."); return; }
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
        if (currentTicket == null) { JOptionPane.showMessageDialog(this, "Önce bir bilet sorgulayın."); return; }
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
        if (currentTicket == null) { JOptionPane.showMessageDialog(this, "Önce bir bilet sorgulayın."); return; }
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
        if (currentTicket == null) { JOptionPane.showMessageDialog(this, "Önce bir bilet sorgulayın."); return; }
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
        if (currentTicket == null) { JOptionPane.showMessageDialog(this, "Önce bir bilet sorgulayın."); return; }
        int conf = JOptionPane.showConfirmDialog(this,
                "PNR " + currentTicket.getPnr() + " iptal edilecek. Paket iade oranı: %" +
                (int) (currentTicket.getFarePackage().getRefundRate() * 100) + ". Onaylıyor musunuz?",
                "Bilet İptali", JOptionPane.YES_NO_OPTION);
        if (conf != JOptionPane.YES_OPTION) return;
        try {
            double refund = service.cancelTicket(currentTicket.getPnr());
            renderCurrentTicket();
            onDataChanged.run();
            JOptionPane.showMessageDialog(this, String.format("Bilet iptal edildi. İade tutarı: %.2f TL", refund));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "İptal Hatası", JOptionPane.ERROR_MESSAGE);
        }
    }
}
