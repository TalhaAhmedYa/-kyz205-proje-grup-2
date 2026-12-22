package com.aeroops.storage;

import com.aeroops.model.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class DataStore {
    private static final Path DATA_DIR = Paths.get("aeroops_data");
    private static final Path FLIGHTS_FILE = DATA_DIR.resolve("flights.csv");
    private static final Path TICKETS_FILE = DATA_DIR.resolve("tickets.csv");
    private static final Path LOYALTY_FILE = DATA_DIR.resolve("loyalty_members.csv");
    private static final Path AUDIT_FILE = DATA_DIR.resolve("audit_log.txt");
    private static final Path BP_DIR = DATA_DIR.resolve("boarding_passes");
    private static final Path EXPORT_DIR = DATA_DIR.resolve("exports");

    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public DataStore() {
        try {
            Files.createDirectories(DATA_DIR);
            Files.createDirectories(BP_DIR);
            Files.createDirectories(EXPORT_DIR);
        } catch (IOException e) {
            System.err.println("Veri klasörü oluşturulamadı: " + e.getMessage());
        }
    }

    private String clean(String s) {
        return s == null ? "" : s.replace("|", "/").replace("\n", " ").replace("\r", "");
    }

    public void appendAuditLog(String actor, String action, String details) {
        String line = String.format("[%s] [%-8s] [%-14s] %s%n",
                LocalDateTime.now().format(TS_FMT), actor, action, details);
        try {
            Files.writeString(AUDIT_FILE, line, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ignored) {}
    }

    public List<String> readAuditLogs() {
        if (!Files.exists(AUDIT_FILE)) return new ArrayList<>();
        try {
            return Files.readAllLines(AUDIT_FILE, StandardCharsets.UTF_8);
        } catch (IOException e) {
            return List.of("Log dosyası okunamadı: " + e.getMessage());
        }
    }

    public void saveFlights(Collection<Flight> flights) {
        List<String> lines = new ArrayList<>();
        lines.add("flightNumber|airline|origin|destination|date|time|delay|gate|terminal|counter|aircraft|basePrice|distance|status|occupiedSeats");
        for (Flight f : flights) {
            String seats = String.join(",", f.getOccupiedSeats());
            lines.add(String.join("|",
                    clean(f.getFlightNumber()),
                    clean(f.getAirline()),
                    clean(f.getOrigin()),
                    clean(f.getDestination()),
                    clean(f.getDepartureDate()),
                    clean(f.getScheduledTime()),
                    String.valueOf(f.getDelayMinutes()),
                    clean(f.getGate()),
                    clean(f.getTerminal()),
                    clean(f.getCheckInCounter()),
                    f.getAircraftType().name(),
                    String.valueOf(f.getBasePrice()),
                    String.valueOf(f.getDistanceMiles()),
                    f.getStatus().name(),
                    seats
            ));
        }
        try {
            Files.write(FLIGHTS_FILE, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Uçuşlar kaydedilemedi: " + e.getMessage());
        }
    }

    public List<Flight> loadFlights() {
        List<Flight> result = new ArrayList<>();
        if (!Files.exists(FLIGHTS_FILE)) return result;
        try {
            List<String> lines = Files.readAllLines(FLIGHTS_FILE, StandardCharsets.UTF_8);
            for (int i = 1; i < lines.size(); i++) {
                String[] p = lines.get(i).split("\\|", -1);
                if (p.length < 15) continue;
                Flight f = new Flight(
                        p[0], p[1], p[2], p[3], p[4], p[5],
                        Integer.parseInt(p[6]), p[7], p[8], p[9],
                        AircraftType.valueOf(p[10]),
                        Double.parseDouble(p[11]),
                        Integer.parseInt(p[12]),
                        FlightStatus.valueOf(p[13])
                );
                if (!p[14].isBlank()) {
                    for (String seat : p[14].split(",")) {
                        if (!seat.isBlank()) f.occupySeat(seat.trim());
                    }
                }
                result.add(f);
            }
        } catch (Exception e) {
            System.err.println("Uçuşlar yüklenemedi: " + e.getMessage());
        }
        return result;
    }

    public void saveTickets(Collection<Ticket> tickets) {
        List<String> lines = new ArrayList<>();
        lines.add("pnr|eTicket|flightNo|leg2Flight|leg2Seat|tripType|name|doc|nat|exp|visa|email|phone|paxType|milesNo|tier|farePkg|seat|extraBag|bagTag|ssr|baseFare|taxes|ancillary|discount|total|refunded|voucher|milesEarned|status|createdAt|checkedInAt|boardedAt|seq|group");
        for (Ticket t : tickets) {
            Passenger pax = t.getPassenger();
            lines.add(String.join("|",
                    clean(t.getPnr()),
                    clean(t.getETicketNumber()),
                    clean(t.getFlightNumber()),
                    clean(t.getReturnOrConnectingFlight()),
                    clean(t.getReturnOrConnectingSeat()),
                    clean(t.getTripType()),
                    clean(pax.getFullName()),
                    clean(pax.getDocumentNo()),
                    clean(pax.getNationality()),
                    clean(pax.getPassportExpiry()),
                    clean(pax.getVisaStatus()),
                    clean(pax.getEmail()),
                    clean(pax.getPhone()),
                    clean(pax.getPassengerType()),
                    clean(pax.getMilesCardNo()),
                    pax.getLoyaltyTier().name(),
                    t.getFarePackage().name(),
                    clean(t.getSeatNumber()),
                    String.valueOf(t.getExtraBaggageKg()),
                    clean(t.getBaggageTagId()),
                    t.getSsrCode().name(),
                    String.valueOf(t.getBaseFare()),
                    String.valueOf(t.getTaxesAndFees()),
                    String.valueOf(t.getAncillaryFees()),
                    String.valueOf(t.getDiscountAmount()),
                    String.valueOf(t.getTotalPrice()),
                    String.valueOf(t.getRefundedAmount()),
                    String.valueOf(t.getCompensationVoucher()),
                    String.valueOf(t.getMilesEarned()),
                    t.getStatus().name(),
                    clean(t.getCreatedAt()),
                    clean(t.getCheckedInAt()),
                    clean(t.getBoardedAt()),
                    String.valueOf(t.getBoardingSequenceNo()),
                    clean(t.getBoardingGroup())
            ));
        }
        try {
            Files.write(TICKETS_FILE, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Biletler kaydedilemedi: " + e.getMessage());
        }
    }

    public List<Ticket> loadTickets() {
        List<Ticket> result = new ArrayList<>();
        if (!Files.exists(TICKETS_FILE)) return result;
        try {
            List<String> lines = Files.readAllLines(TICKETS_FILE, StandardCharsets.UTF_8);
            for (int i = 1; i < lines.size(); i++) {
                String[] p = lines.get(i).split("\\|", -1);
                if (p.length >= 35) {
                    Passenger pax = new Passenger(p[6], p[7], p[8], p[9], p[10], p[11], p[12], p[13], p[14], LoyaltyTier.valueOf(p[15]));
                    Ticket t = new Ticket(
                            p[0], p[1], p[2], p[3], p[4], p[5], pax,
                            FarePackage.valueOf(p[16]), p[17], Integer.parseInt(p[18]), p[19],
                            SsrCode.valueOf(p[20]),
                            Double.parseDouble(p[21]), Double.parseDouble(p[22]),
                            Double.parseDouble(p[23]), Double.parseDouble(p[24]),
                            Double.parseDouble(p[25]), Double.parseDouble(p[26]),
                            Double.parseDouble(p[27]), Integer.parseInt(p[28]),
                            TicketStatus.valueOf(p[29]), p[30], p[31], p[32],
                            Integer.parseInt(p[33]), p[34]
                    );
                    result.add(t);
                } else if (p.length >= 28) {
                    Passenger pax = new Passenger(p[3], p[4], p[5], p[6], p[7], p[8], LoyaltyTier.valueOf(p[9]));
                    Ticket t = new Ticket(
                            p[0], p[1], p[2], pax,
                            FarePackage.valueOf(p[10]), p[11], Integer.parseInt(p[12]), p[13],
                            SsrCode.valueOf(p[14]),
                            Double.parseDouble(p[15]), Double.parseDouble(p[16]),
                            Double.parseDouble(p[17]), Double.parseDouble(p[18]),
                            Double.parseDouble(p[19]), Double.parseDouble(p[20]),
                            Integer.parseInt(p[21]), TicketStatus.valueOf(p[22]),
                            p[23], p[24], p[25], Integer.parseInt(p[26]), p[27]
                    );
                    result.add(t);
                }

            }
        } catch (Exception e) {
            System.err.println("Biletler yüklenemedi: " + e.getMessage());
        }
        return result;
    }

    public void saveLoyaltyMembers(Collection<LoyaltyMember> members) {
        List<String> lines = new ArrayList<>();
        lines.add("cardNumber|fullName|tier|milesBalance");
        for (LoyaltyMember m : members) {
            lines.add(String.join("|",
                    clean(m.getCardNumber()),
                    clean(m.getFullName()),
                    m.getTier().name(),
                    String.valueOf(m.getMilesBalance())
            ));
        }
        try {
            Files.write(LOYALTY_FILE, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Sadakat üyeleri kaydedilemedi: " + e.getMessage());
        }
    }

    public List<LoyaltyMember> loadLoyaltyMembers() {
        List<LoyaltyMember> result = new ArrayList<>();
        if (!Files.exists(LOYALTY_FILE)) return result;
        try {
            List<String> lines = Files.readAllLines(LOYALTY_FILE, StandardCharsets.UTF_8);
            for (int i = 1; i < lines.size(); i++) {
                String[] p = lines.get(i).split("\\|", -1);
                if (p.length < 4) continue;
                result.add(new LoyaltyMember(p[0], p[1], LoyaltyTier.valueOf(p[2]), Integer.parseInt(p[3])));
            }
        } catch (Exception e) {
            System.err.println("Sadakat üyeleri yüklenemedi: " + e.getMessage());
        }
        return result;
    }

    public Path exportBoardingPassHtml(Ticket ticket, Flight flight) throws IOException {
        Path outFile = BP_DIR.resolve("BP_" + ticket.getPnr() + ".html");
        String originCode = flight.getOrigin().split(" ")[0];
        String destCode = flight.getDestination().split(" ")[0];
        String seqStr = ticket.getBoardingSequenceNo() > 0
                ? String.format("%03d", ticket.getBoardingSequenceNo()) : "BEKLEMEDE";
        String bagTag = ticket.getBaggageTagId().isBlank() ? "KABİN BAGAJI" : ticket.getBaggageTagId();
        String group = ticket.getBoardingGroup().isBlank() ? "GENEL" : ticket.getBoardingGroup();
        String lounge = ticket.getFarePackage().isBusiness() || ticket.getPassenger().getLoyaltyTier().hasLoungeAccess()
                ? "CIP LOUNGE ERİŞİMİ VAR" : "STANDART BİNİŞ";

        StringBuilder bars = new StringBuilder();
        String seed = ticket.getPnr() + ticket.getETicketNumber();
        for (int i = 0; i < 42; i++) {
            int w = ((seed.charAt(i % seed.length()) + i * 7) % 3) + 1;
            bars.append("<span style=\"display:inline-block;height:48px;width:").append(w * 2)
                .append("px;background:#111;margin-right:2px;\"></span>");
        }

        String html = """
                <!DOCTYPE html>
                <html lang="tr">
                <head>
                  <meta charset="UTF-8">
                  <title>Biniş Kartı - %s</title>
                  <style>
                    body { font-family: Segoe UI, Arial, sans-serif; background: #eef5fa; display: flex; justify-content: center; align-items: center; min-height: 100vh; margin: 0; color: #0f172a; }
                    .pass { display: flex; background: #ffffff; border-radius: 16px; overflow: hidden; box-shadow: 0 24px 60px rgba(17,58,94,0.13); width: 880px; }
                    .main { flex: 2.3; padding: 28px 32px; border-right: 2px dashed #cbd5e1; position: relative; }
                    .stub { flex: 1; padding: 28px 24px; background: #e3f2fb; }
                    .header { display: flex; justify-content: space-between; align-items: center; border-bottom: 2px solid #0f172a; padding-bottom: 12px; margin-bottom: 18px; }
                    .airline { font-size: 20px; font-weight: 800; color: #0b3b75; letter-spacing: 0.5px; }
                    .badge { background: #dc2626; color: #fff; padding: 4px 10px; border-radius: 6px; font-size: 12px; font-weight: 700; }
                    .route { display: flex; align-items: center; justify-content: space-between; margin: 16px 0 22px 0; }
                    .iata { font-size: 42px; font-weight: 900; color: #0f172a; line-height: 1; }
                    .city { font-size: 12px; color: #64748b; margin-top: 4px; }
                    .plane { font-size: 26px; color: #0284c7; font-weight: bold; }
                    .grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 14px; margin-bottom: 18px; }
                    .lbl { font-size: 10px; text-transform: uppercase; color: #64748b; font-weight: 700; letter-spacing: 0.6px; }
                    .val { font-size: 14px; font-weight: 700; color: #0f172a; margin-top: 3px; }
                    .highlight { color: #b91c1c; font-size: 19px; }
                    .barcode-box { margin-top: 16px; padding-top: 12px; border-top: 1px solid #e2e8f0; display: flex; justify-content: space-between; align-items: center; }
                    .print-btn { position: fixed; top: 20px; right: 20px; background: #d73927; color: #fff; border: none; padding: 10px 18px; border-radius: 8px; cursor: pointer; font-weight: bold; }
                    @media screen and (max-width: 780px) {
                      body { align-items:flex-start; padding:72px 12px 24px; }
                      .pass { display:block; width:100%%; }
                      .main,.stub { padding:18px; border:none; }
                      .grid { grid-template-columns:repeat(2,minmax(0,1fr)); }
                      .val { overflow-wrap:anywhere; }
                      .barcode-box { flex-wrap:wrap; }
                      .plane {font-size:14px;}
                      .iata {font-size:30px;}
                    }
                    @media print { .print-btn { display: none; } body { background: #fff; } .pass { box-shadow: none; border: 1px solid #ccc; } }
                  </style>
                </head>
                <body>
                  <button class="print-btn" onclick="window.print()">Biniş Kartını Yazdır (PDF)</button>
                  <div class="pass">
                    <div class="main">
                      <div class="header">
                        <div class="airline">%s   /   Biniş kartı</div>
                        <div class="badge">%s</div>
                      </div>
                      <div class="route">
                        <div><div class="iata">%s</div><div class="city">%s</div></div>
                        <div class="plane">✈ ─────── ✈</div>
                        <div style="text-align:right;"><div class="iata">%s</div><div class="city">%s</div></div>
                      </div>
                      <div class="grid">
                        <div><div class="lbl">Yolcu Adı</div><div class="val">%s</div></div>
                        <div><div class="lbl">Uçuş No</div><div class="val">%s</div></div>
                        <div><div class="lbl">Tarih / Saat</div><div class="val">%s %s</div></div>
                        <div><div class="lbl">Durum</div><div class="val">%s</div></div>
                        <div><div class="lbl">Kapı (Gate)</div><div class="val highlight">%s</div></div>
                        <div><div class="lbl">Koltuk (Seat)</div><div class="val highlight">%s</div></div>
                        <div><div class="lbl">Biniş Grubu</div><div class="val">%s</div></div>
                        <div><div class="lbl">Sıra (SEQ)</div><div class="val">#%s</div></div>
                      </div>
                      <div class="grid">
                        <div><div class="lbl">PNR Kodu</div><div class="val">%s</div></div>
                        <div><div class="lbl">E-Bilet No</div><div class="val">%s</div></div>
                        <div><div class="lbl">Bagaj / Etiket</div><div class="val">%d KG | %s</div></div>
                        <div><div class="lbl">Özel Talep (SSR)</div><div class="val">%s</div></div>
                      </div>
                      <div class="barcode-box">
                        <div>%s</div>
                        <div style="text-align:right;font-size:11px;color:#475569;">
                          <div><strong>%s</strong></div>
                          <div>Terminal: %s | Kontuar: %s</div>
                          <div>Uçak: %s</div>
                        </div>
                      </div>
                    </div>
                    <div class="stub">
                      <div class="header"><div class="airline" style="font-size:15px;">BİNİŞ KUPONU</div></div>
                      <div style="margin-bottom:12px;"><div class="lbl">Yolcu</div><div class="val">%s</div></div>
                      <div style="margin-bottom:12px;"><div class="lbl">Rota</div><div class="val">%s → %s</div></div>
                      <div style="margin-bottom:12px;"><div class="lbl">Uçuş / Saat</div><div class="val">%s | %s</div></div>
                      <div style="display:flex;justify-content:space-between;margin-bottom:12px;">
                        <div><div class="lbl">Kapı</div><div class="val highlight">%s</div></div>
                        <div><div class="lbl">Koltuk</div><div class="val highlight">%s</div></div>
                        <div><div class="lbl">SEQ</div><div class="val">#%s</div></div>
                      </div>
                      <div style="margin-bottom:12px;"><div class="lbl">PNR</div><div class="val">%s</div></div>
                      <div style="margin-bottom:12px;"><div class="lbl">Bagaj Etiketi</div><div class="val">%s</div></div>
                      <div style="font-size:11px;color:#64748b;margin-top:20px;">Kapılar kalkıştan 20 dk önce kapanır. AeroOps DCS tarafından üretilmiştir.</div>
                    </div>
                  </div>
                </body>
                </html>
                """.formatted(
                ticket.getPnr(),
                flight.getAirline(), ticket.getFarePackage().getDisplayName().toUpperCase(),
                originCode, flight.getOrigin(), destCode, flight.getDestination(),
                ticket.getPassenger().getFullName(), flight.getFlightNumber(),
                flight.getDepartureDate(), flight.getEstimatedTime(), ticket.getStatus().getLabel(),
                flight.getGate(), ticket.getSeatNumber(), group, seqStr,
                ticket.getPnr(), ticket.getETicketNumber(), ticket.getTotalBaggageAllowanceKg(), bagTag,
                ticket.getSsrCode().name(), bars.toString(), lounge,
                flight.getTerminal(), flight.getCheckInCounter(), flight.getAircraftType().getModelName(),
                ticket.getPassenger().getFullName(), originCode, destCode,
                flight.getFlightNumber(), flight.getEstimatedTime(),
                flight.getGate(), ticket.getSeatNumber(), seqStr, ticket.getPnr(), bagTag
        );

        Files.writeString(outFile, html, StandardCharsets.UTF_8);
        return outFile;
    }

    public Path exportManifestCsv(String flightFilter, List<Ticket> tickets) throws IOException {
        String name = (flightFilter == null || flightFilter.equals("TÜMÜ")) ? "TUM_UCUSLAR" : flightFilter;
        Path outFile = EXPORT_DIR.resolve("Manifesto_" + name + "_" + System.currentTimeMillis() + ".csv");
        StringBuilder sb = new StringBuilder();
        sb.append('\uFEFF');
        sb.append("PNR;E-Bilet No;Ucus No;Yolcu Adi;TC/Pasaport;Tip;Paket;Koltuk;Bagaj(KG);Bagaj Etiketi;SSR;Toplam(TL);Durum;SEQ;Olusturma\n");
        for (Ticket t : tickets) {
            sb.append(String.join(";",
                    t.getPnr(), t.getETicketNumber(), t.getFlightNumber(),
                    t.getPassenger().getFullName(), t.getPassenger().getDocumentNo(),
                    t.getPassenger().getPassengerType(), t.getFarePackage().getDisplayName(),
                    t.getSeatNumber(), String.valueOf(t.getTotalBaggageAllowanceKg()),
                    t.getBaggageTagId(), t.getSsrCode().name(),
                    String.format(Locale.US, "%.2f", t.getTotalPrice()),
                    t.getStatus().getLabel(),
                    String.valueOf(t.getBoardingSequenceNo()),
                    t.getCreatedAt()
            )).append("\n");
        }
        Files.writeString(outFile, sb.toString(), StandardCharsets.UTF_8);
        return outFile;
    }
}
