package com.aeroops.ui;

import com.aeroops.model.Flight;
import com.aeroops.model.Ticket;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class BoardingPassCard extends JPanel {
    private Ticket ticket;
    private Flight flight;

    public BoardingPassCard() {
        setOpaque(false);
        setPreferredSize(new Dimension(880, 340));
    }

    public void setTicketData(Ticket ticket, Flight flight) {
        this.ticket = ticket;
        this.flight = flight;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        double ratio=Math.min(1.0,Math.min(getWidth()/964.0,getHeight()/350.0));
        if(ratio<=0){g2.dispose();return;}
        int w=940,h=330,x=0,y=0;
        g2.translate((getWidth()-w*ratio)/2,(getHeight()-h*ratio)/2);
        g2.scale(ratio,ratio);

        if (ticket == null || flight == null) {
            g2.setColor(Theme.BG_PANEL);
            g2.fillRoundRect(x, y, w, h, 20, 20);
            int middle=y+h/2;
            new Stork(68).paintIcon(this,g2,x+w/2-34,middle-79);
            g2.setColor(AeroUI.INK);g2.setFont(JourneyPanel.face(23,true));
            String heading="Biniş kartın burada görünecek";
            g2.drawString(heading,x+(w-g2.getFontMetrics().stringWidth(heading))/2,middle+29);
            g2.setColor(Theme.TEXT_MUTED);g2.setFont(JourneyPanel.face(15,false));
            String desc="Biletini bulduktan sonra koltuğunu değiştirebilir veya check-in yapabilirsin.";
            g2.drawString(desc,x+(w-g2.getFontMetrics().stringWidth(desc))/2,middle+64);
            g2.dispose();
            return;
        }

        // Kart golge + ana govde (beyaz havacilik biniş kartı)
        g2.setColor(new Color(18, 51, 76, 27));
        g2.fillRoundRect(x + 4, y + 6, w, h, 20, 20);

        Shape cardClip = new RoundRectangle2D.Float(x, y, w, h, 20, 20);
        Shape oldClip=g2.getClip();g2.clip(cardClip);

        // Sol ana kisim (beyaz) + sag kupon (acik gri)
        int splitX = x + (int) (w * 0.70);
        g2.setColor(Color.WHITE);
        g2.fillRect(x, y, splitX - x, h);
        g2.setColor(new Color(0xE5F1FA));
        g2.fillRect(splitX, y, (x + w) - splitX, h);

        // Ust havayolu seridi (gradient)
        Color headerLeft = ticket.getFarePackage().isBusiness() ? new Color(120, 53, 15) : AeroUI.INK;
        Color headerRight = ticket.getFarePackage().isBusiness() ? new Color(180, 83, 9) : new Color(2, 132, 199);
        g2.setPaint(new GradientPaint(x, y, headerLeft, x + w, y, headerRight));
        g2.fillRect(x, y, w, 54);

        // Baslik yazilari
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 17));
        boolean aeroOps = "AeroOps".equalsIgnoreCase(flight.getAirline());
        if (aeroOps) new Stork(40).paintIcon(this, g2, x + 14, y + 7);
        g2.drawString(flight.getAirline().toUpperCase(java.util.Locale.ROOT) + "  •  BİNİŞ KARTI", x + (aeroOps ? 65 : 24), y + 33);

        // Paket rozeti
        String pkgName = ticket.getFarePackage().getDisplayName().toUpperCase();
        g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
        int pkgW = g2.getFontMetrics().stringWidth(pkgName) + 20;
        g2.setColor(new Color(255, 255, 255, 45));
        g2.fillRoundRect(splitX - pkgW - 18, y + 15, pkgW, 24, 12, 12);
        g2.setColor(Color.WHITE);
        g2.drawString(pkgName, splitX - pkgW - 8, y + 31);

        // Sag stub basligi
        g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
        g2.drawString("BİNİŞ KUPONU", splitX + 18, y + 33);

        // Kesikli yirtma cizgisi
        g2.setColor(new Color(148, 163, 184));
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[]{6, 6}, 0));
        g2.drawLine(splitX, y + 54, splitX, y + h);
        g2.setStroke(new BasicStroke(1f));

        // Rota (Buyuk IATA kodlari)
        String originCode = flight.getOrigin().split(" ")[0];
        String destCode = flight.getDestination().split(" ")[0];

        g2.setColor(new Color(15, 23, 42));
        g2.setFont(new Font("Segoe UI", Font.BOLD, 36));
        g2.drawString(originCode, x + 26, y + 105);

        int destW = g2.getFontMetrics().stringWidth(destCode);
        g2.drawString(destCode, splitX - destW - 26, y + 105);

        // Sehir alt yazilari
        g2.setColor(new Color(100, 116, 139));
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        g2.drawString(flight.getOrigin(), x + 26, y + 123);
        int destSubW = g2.getFontMetrics().stringWidth(flight.getDestination());
        g2.drawString(flight.getDestination(), splitX - destSubW - 26, y + 123);

        // Ortadaki ucak rotasi cizgisi
        int lineStart = x + 135;
        int lineEnd = splitX - 135;
        g2.setColor(new Color(14, 165, 233));
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10, new float[]{4, 4}, 0));
        g2.drawLine(lineStart, y + 92, lineEnd, y + 92);
        g2.setStroke(new BasicStroke(1f));
        g2.setFont(new Font("Segoe UI", Font.BOLD, 20));
        int midX = (lineStart + lineEnd) / 2;
        g2.drawString("-> ", midX - 8, y + 99);
        g2.setColor(new Color(71, 85, 105));
        g2.setFont(new Font("Consolas", Font.BOLD, 11));
        String fltMeta = flight.getFlightNumber() + " • " + flight.getAircraftType().getModelName();
        int metaW = g2.getFontMetrics().stringWidth(fltMeta);
        g2.drawString(fltMeta, midX - metaW / 2, y + 118);

        // Ana bilgi izgarasi (2 satir x 4 kolon)
        int colW = (splitX - x - 52) / 4;
        int row1Y = y + 154;
        int row2Y = y + 206;

        drawField(g2, x + 26, row1Y, "YOLCU ADI", ticket.getPassenger().getFullName(), new Color(15, 23, 42), false);
        drawField(g2, x + 26 + colW, row1Y, "TARİH / SAAT", flight.getDepartureDate() + " " + flight.getEstimatedTime(), new Color(15, 23, 42), false);
        drawField(g2, x + 26 + colW * 2, row1Y, "PNR KODU", ticket.getPnr(), new Color(2, 132, 199), true);
        drawField(g2, x + 26 + colW * 3, row1Y, "DURUM", ticket.getStatus().getLabel(), statusColor(ticket.getStatus().getLabel()), false);

        String seqStr = ticket.getBoardingSequenceNo() > 0 ? String.format("#%03d", ticket.getBoardingSequenceNo()) : "BEKLİYOR";
        String bagTag = ticket.getBaggageTagId().isBlank() ? "KABİN" : ticket.getBaggageTagId();
        drawField(g2, x + 26, row2Y, "KAPI (GATE)", flight.getGate(), new Color(185, 28, 28), true);
        drawField(g2, x + 26 + colW, row2Y, "KOLTUK (SEAT)", ticket.getSeatNumber(), new Color(185, 28, 28), true);
        drawField(g2, x + 26 + colW * 2, row2Y, "SIRA (SEQ)", seqStr, new Color(15, 23, 42), true);
        drawField(g2, x + 26 + colW * 3, row2Y, "BAGAJ / ETİKET", ticket.getTotalBaggageAllowanceKg() + "KG | " + bagTag, new Color(15, 23, 42), false);

        // Alt barkod & E-Bilet seridi
        g2.setColor(new Color(226, 232, 240));
        g2.drawLine(x + 24, y + 244, splitX - 24, y + 244);

        // Gercekci 1D barkod cizimi
        String seed = ticket.getPnr() + ticket.getETicketNumber();
        int bx = x + 26;
        int by = y + 256;
        g2.setColor(new Color(15, 23, 42));
        for (int i = 0; i < 48; i++) {
            int bw = ((seed.charAt(i % seed.length()) + i * 5) % 3) + 1;
            g2.fillRect(bx, by, bw * 2, 42);
            bx += (bw * 2) + 2;
            if (bx > x + 310) break;
        }
        g2.setFont(new Font("Consolas", Font.BOLD, 11));
        g2.setColor(new Color(71, 85, 105));
        g2.drawString("E-TKT: " + ticket.getETicketNumber() + "   |   SSR: " + ticket.getSsrCode().name(), x + 26, y + 314);

        String grp = ticket.getBoardingGroup().isBlank() ? "CHECK-IN BEKLİYOR" : ticket.getBoardingGroup();
        g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
        g2.setColor(AeroUI.INK);
        g2.drawString(grp, splitX - 220, y + 275);
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        g2.setColor(new Color(71, 85, 105));
        g2.drawString("Terminal: " + flight.getTerminal() + " | Kontuar: " + flight.getCheckInCounter(), splitX - 220, y + 295);
        g2.drawString("Ödenen: " + String.format("%.2f TL", ticket.getTotalPrice()), splitX - 220, y + 313);

        // Sag Kupon (Stub) Icerigi
        int sx = splitX + 18;
        drawField(g2, sx, y + 84, "YOLCU", ticket.getPassenger().getFullName(), new Color(15, 23, 42), false);
        drawField(g2, sx, y + 132, "ROTA", originCode + " -> " + destCode + " (" + flight.getFlightNumber() + ")", new Color(15, 23, 42), true);
        drawField(g2, sx, y + 180, "KAPI", flight.getGate(), new Color(185, 28, 28), true);
        drawField(g2, sx + 95, y + 180, "KOLTUK", ticket.getSeatNumber(), new Color(185, 28, 28), true);
        drawField(g2, sx, y + 228, "PNR", ticket.getPnr(), new Color(2, 132, 199), true);
        drawField(g2, sx + 95, y + 228, "SEQ", seqStr, new Color(15, 23, 42), true);
        drawField(g2, sx, y + 276, "BAGAJ ETİKETİ", bagTag, new Color(51, 65, 85), false);

        // Yirtma centikleri (ust ve alt yarim daire)
        g2.setClip(oldClip);
        g2.setColor(Theme.BG_DARK);
        g2.fillOval(splitX - 10, y - 10, 20, 20);
        g2.fillOval(splitX - 10, y + h - 10, 20, 20);

        g2.dispose();
    }

    private void drawField(Graphics2D g2, int x, int y, String label, String value, Color valColor, boolean large) {
        g2.setColor(new Color(100, 116, 139));
        g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
        g2.drawString(label, x, y);

        g2.setColor(valColor);
        g2.setFont(new Font(large ? "Consolas" : "Segoe UI", Font.BOLD, large ? 17 : 13));
        String v = value == null ? "-" : value;
        if (v.length() > 20) v = v.substring(0, 19) + "…";
        g2.drawString(v, x, y + (large ? 20 : 18));
    }

    private Color statusColor(String status) {
        String u = status.toUpperCase();
        if (u.contains("BİNDİ") || u.contains("CHECK-IN")) return new Color(5, 150, 105);
        if (u.contains("İPTAL")) return new Color(220, 38, 38);
        return new Color(217, 119, 6);
    }
}
