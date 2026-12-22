package com.aeroops.service;

import com.aeroops.model.*;
import com.aeroops.storage.DataStore;

import java.io.IOException;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class AirportService {
    private static final String PNR_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final String ADMIN_PASSWORD = "admin123";

    private final SecureRandom random = new SecureRandom();
    private final DataStore dataStore;
    private final Map<String, Flight> flights = new LinkedHashMap<>();
    private final Map<String, Ticket> tickets = new LinkedHashMap<>();
    private final Map<String, LoyaltyMember> loyaltyMembers = new LinkedHashMap<>();

    public AirportService() {
        this.dataStore = new DataStore();
        loadOrSeedData();
    }

    private void loadOrSeedData() {
        List<Flight> loadedFlights = dataStore.loadFlights();
        List<Ticket> loadedTickets = dataStore.loadTickets();
        List<LoyaltyMember> loadedMembers = dataStore.loadLoyaltyMembers();

        for (LoyaltyMember m : loadedMembers) loyaltyMembers.put(m.getCardNumber(), m);
        for (Flight f : loadedFlights) flights.put(f.getFlightNumber(), f);
        for (Ticket t : loadedTickets) tickets.put(t.getPnr(), t);

        if (loyaltyMembers.isEmpty()) {
            seedLoyaltyMembers();
            dataStore.saveLoyaltyMembers(loyaltyMembers.values());
        }
        if (flights.isEmpty()) {
            seedFlightsAndSampleTickets();
            persistAll();
        }
        // Add the classroom route to both new and previously saved profiles.
        if (!flights.containsKey("AO205")) {
            addFlightInternal(new Flight("AO205", "AeroOps", "ESB - Ankara", "BEG - Belgrad",
                    LocalDate.now().toString(), "07:45", 0, "D05", "Dış Hatlar", "E01-E04",
                    AircraftType.A321_NEO, 3200.0, 715, FlightStatus.CHECK_IN_OPEN));
            dataStore.saveFlights(flights.values());
        }
    }
    private void seedLoyaltyMembers() {
        addMemberInternal(new LoyaltyMember("TK100001", "Ahmet Yılmaz", LoyaltyTier.ELITE_PLUS, 92400));
        addMemberInternal(new LoyaltyMember("TK100002", "Zeynep Kaya", LoyaltyTier.ELITE, 48500));
        addMemberInternal(new LoyaltyMember("TK100003", "Mehmet Demir", LoyaltyTier.CLASSIC_PLUS, 24300));
        addMemberInternal(new LoyaltyMember("TK100004", "Elif Arslan", LoyaltyTier.CLASSIC, 8200));
    }

    private void addMemberInternal(LoyaltyMember m) {
        loyaltyMembers.put(m.getCardNumber(), m);
    }

    private void seedFlightsAndSampleTickets() {
        String today = LocalDate.now().toString();
        String tomorrow = LocalDate.now().plusDays(1).toString();
        String day2 = LocalDate.now().plusDays(2).toString();
        String day3 = LocalDate.now().plusDays(3).toString();
        String day4 = LocalDate.now().plusDays(4).toString();
        String day5 = LocalDate.now().plusDays(5).toString();

        // İç Hatlar (Türkiye geneli)
        addFlightInternal(new Flight("TK2124", "Turkish Airlines", "ESB - Ankara", "IST - İstanbul",
                today, "08:30", 0, "A04", "İç Hatlar", "B10-B14", AircraftType.A321_NEO, 1450.0, 220, FlightStatus.BOARDING));
        addFlightInternal(new Flight("PC2662", "Pegasus Airlines", "ESB - Ankara", "AYT - Antalya",
                today, "11:40", 25, "A09", "İç Hatlar", "C04-C06", AircraftType.B737_800, 1180.0, 240, FlightStatus.DELAYED));
        addFlightInternal(new Flight("TK2152", "Turkish Airlines", "IST - İstanbul", "ADB - İzmir",
                today, "10:15", 0, "A02", "İç Hatlar", "B01-B05", AircraftType.A321_NEO, 1320.0, 215, FlightStatus.CHECK_IN_OPEN));
        addFlightInternal(new Flight("VF3108", "AJet", "SAW - İstanbul Sabiha Gökçen", "TZX - Trabzon",
                today, "14:00", 0, "B06", "İç Hatlar", "D01-D04", AircraftType.B737_800, 1290.0, 460, FlightStatus.ON_TIME));
        addFlightInternal(new Flight("PC2810", "Pegasus Airlines", "ADB - İzmir", "GZT - Gaziantep",
                tomorrow, "09:50", 0, "A12", "İç Hatlar", "C07-C10", AircraftType.B737_800, 1420.0, 520, FlightStatus.ON_TIME));
        addFlightInternal(new Flight("TK2418", "Turkish Airlines", "IST - İstanbul", "DLM - Dalaman",
                tomorrow, "12:30", 0, "A07", "İç Hatlar", "B15-B18", AircraftType.A321_NEO, 1590.0, 310, FlightStatus.ON_TIME));
        addFlightInternal(new Flight("VF3220", "AJet", "ESB - Ankara", "BJV - Bodrum",
                day3, "15:10", 0, "B03", "İç Hatlar", "D05-D08", AircraftType.B737_800, 1540.0, 330, FlightStatus.ON_TIME));

        // Dış Hatlar (Avrupa & Orta Doğu)
        addFlightInternal(new Flight("TK1985", "Turkish Airlines", "IST - İstanbul", "LHR - Londra",
                today, "13:15", 0, "F12", "Dış Hatlar", "G01-G08", AircraftType.B787_9, 6800.0, 1550, FlightStatus.CHECK_IN_OPEN));
        addFlightInternal(new Flight("VF3012", "AJet", "ESB - Ankara", "BER - Berlin",
                today, "16:20", 0, "B02", "Dış Hatlar", "D12-D15", AircraftType.B737_800, 3950.0, 1260, FlightStatus.ON_TIME));
        addFlightInternal(new Flight("LH1305", "Lufthansa", "IST - İstanbul", "FRA - Frankfurt",
                today, "18:05", 0, "D07", "Dış Hatlar", "H10-H14", AircraftType.A321_NEO, 5900.0, 1160, FlightStatus.ON_TIME));
        addFlightInternal(new Flight("TK1821", "Turkish Airlines", "IST - İstanbul", "AMS - Amsterdam",
                tomorrow, "10:40", 0, "F05", "Dış Hatlar", "G09-G14", AircraftType.A321_NEO, 6250.0, 1380, FlightStatus.ON_TIME));
        addFlightInternal(new Flight("TK1827", "Turkish Airlines", "IST - İstanbul", "CDG - Paris",
                tomorrow, "16:50", 0, "F14", "Dış Hatlar", "G15-G20", AircraftType.B787_9, 6600.0, 1410, FlightStatus.ON_TIME));
        addFlightInternal(new Flight("PC1190", "Pegasus Airlines", "SAW - İstanbul Sabiha Gökçen", "FCO - Roma",
                day2, "11:20", 0, "C11", "Dış Hatlar", "E01-E06", AircraftType.B737_800, 4450.0, 860, FlightStatus.ON_TIME));
        addFlightInternal(new Flight("EK0122", "Emirates", "IST - İstanbul", "DXB - Dubai",
                tomorrow, "20:05", 0, "C18", "Dış Hatlar", "K01-K06", AircraftType.B787_9, 11200.0, 1870, FlightStatus.ON_TIME));
        addFlightInternal(new Flight("QR0240", "Qatar Airways", "IST - İstanbul", "DOH - Doha",
                day2, "19:10", 0, "D15", "Dış Hatlar", "J01-J05", AircraftType.A350_900, 10800.0, 1690, FlightStatus.ON_TIME));

        // Kıtalararası (Amerika & Asya)
        addFlightInternal(new Flight("TK0001", "Turkish Airlines", "IST - İstanbul", "JFK - New York",
                tomorrow, "14:45", 0, "G02", "Dış Hatlar", "E01-E12", AircraftType.A350_900, 18500.0, 5020, FlightStatus.ON_TIME));
        addFlightInternal(new Flight("TK0060", "Turkish Airlines", "IST - İstanbul", "SIN - Singapur",
                day4, "13:30", 0, "G08", "Dış Hatlar", "H01-H08", AircraftType.B787_9, 19400.0, 5410, FlightStatus.ON_TIME));
        addFlightInternal(new Flight("TK0198", "Turkish Airlines", "IST - İstanbul", "HND - Tokyo",
                day5, "01:25", 0, "G11", "Dış Hatlar", "H09-H16", AircraftType.A350_900, 22800.0, 5580, FlightStatus.ON_TIME));

        Flight tk2124 = flights.get("TK2124");
        for (String s : new String[]{"1A", "1C", "2D", "5A", "5B", "5C", "6D", "7F", "10A", "10B"}) {
            tk2124.occupySeat(s);
        }
        Flight tk1985 = flights.get("TK1985");
        for (String s : new String[]{"1A", "2F", "7A", "7B", "8C", "12A", "12F"}) {
            tk1985.occupySeat(s);
        }

        try {
            Ticket t1 = bookTicket("TK2124", "Ahmet Yılmaz", "12345678901", "ahmet@mail.com", "05551112233",
                    "ADT", "TK100001", FarePackage.BUSINESS, "1D", 10, SsrCode.NONE, 0);
            checkInTicket(t1.getPnr(), true);

            bookTicket("TK1985", "Zeynep Kaya", "U84729103", "zeynep@mail.com", "05554445566",
                    "ADT", "TK100002", FarePackage.EXTRA_FLY, "8A", 0, SsrCode.VGML, 0);
        } catch (Exception ignored) {}

        dataStore.appendAuditLog("SYSTEM", "INIT", "AeroOps sistemi varsayılan uçuş ve örnek biletlerle başlatıldı.");
    }

    private void addFlightInternal(Flight f) {
        flights.put(f.getFlightNumber(), f);
    }

    public void persistAll() {
        dataStore.saveFlights(flights.values());
        dataStore.saveTickets(tickets.values());
        dataStore.saveLoyaltyMembers(loyaltyMembers.values());
    }

    public boolean verifyAdminPassword(String password) {
        boolean ok = ADMIN_PASSWORD.equals(password);
        dataStore.appendAuditLog("ADMIN", ok ? "LOGIN_OK" : "LOGIN_FAIL",
                ok ? "Yönetici OCC paneline giriş yapıldı." : "Hatalı yönetici şifresi denemesi.");
        return ok;
    }

    public List<Flight> getAllFlights() {
        return new ArrayList<>(flights.values());
    }

    public Flight getFlight(String flightNumber) {
        return flights.get(flightNumber.toUpperCase());
    }

    public List<Ticket> getAllTickets() {
        return new ArrayList<>(tickets.values());
    }

    public List<Ticket> getTicketsByFlight(String flightNumber) {
        return tickets.values().stream()
                .filter(t -> t.getFlightNumber().equalsIgnoreCase(flightNumber))
                .collect(Collectors.toList());
    }

    public LoyaltyMember findLoyaltyMember(String cardNo) {
        if (cardNo == null || cardNo.isBlank()) return null;
        return loyaltyMembers.get(cardNo.trim().toUpperCase());
    }

    public LoyaltyMember registerLoyaltyMember(String fullName) {
        String cardNo = "TK" + (100005 + loyaltyMembers.size());
        LoyaltyMember m = new LoyaltyMember(cardNo, fullName, LoyaltyTier.CLASSIC, 1000);
        loyaltyMembers.put(cardNo, m);
        dataStore.saveLoyaltyMembers(loyaltyMembers.values());
        dataStore.appendAuditLog("PSS", "FFP_REGISTER", "Yeni Miles&Smiles üyesi: " + cardNo + " (" + fullName + ")");
        return m;
    }

    public record PriceBreakdown(
            double dynamicBaseFare,
            double taxesAndFees,
            double seatFee,
            double baggageFee,
            double ssrFee,
            double tierDiscount,
            double milesDiscount,
            double totalPayable,
            int estimatedMilesToEarn
    ) {
        public double ancillaryTotal() {
            return seatFee + baggageFee + ssrFee;
        }
        public double discountTotal() {
            return tierDiscount + milesDiscount;
        }
    }

    public PriceBreakdown calculatePrice(Flight flight, FarePackage farePkg, String passengerType,
                                         String selectedSeat, int extraBaggageKg, SsrCode ssr,
                                         LoyaltyMember member, int milesToRedeem) {
        double paxMult = switch (passengerType) {
            case "CHD" -> 0.75;
            case "INF" -> 0.15;
            default -> 1.00;
        };

        double base = Math.round(flight.getCurrentDynamicBasePrice() * farePkg.getPriceMultiplier() * paxMult);
        double taxes = flight.isInternational() ? 980.0 : 290.0;
        if ("INF".equals(passengerType)) taxes = Math.round(taxes * 0.25);

        double seatFee = 0.0;
        if (selectedSeat != null && !selectedSeat.isBlank() && !farePkg.isBusiness()) {
            if (flight.isExitRowSeat(selectedSeat)) {
                seatFee = 450.0;
            } else if (!farePkg.isFreeStandardSeat()) {
                seatFee = 180.0;
            }
        }

        double baggageFee = (extraBaggageKg / 10.0) * (flight.isInternational() ? 650.0 : 350.0);
        double ssrFee = ssr == null ? 0.0 : ssr.getExtraFee();

        double tierDiscount = 0.0;
        double earnMult = 1.0;
        if (member != null) {
            tierDiscount = Math.round(base * member.getTier().getDiscountRate());
            earnMult = member.getTier().getEarnMultiplier();
        }

        double milesDiscount = 0.0;
        if (member != null && milesToRedeem > 0) {
            int usable = Math.min(milesToRedeem, member.getMilesBalance());
            milesDiscount = Math.floor(usable / 100.0) * 25.0;
        }

        double subtotal = base + taxes + seatFee + baggageFee + ssrFee;
        double maxDiscount = Math.max(0, subtotal - taxes);
        double totalDiscount = Math.min(tierDiscount + milesDiscount, maxDiscount);
        double total = Math.max(taxes, Math.round(subtotal - totalDiscount));

        int earnedMiles = member != null
                ? (int) Math.round(flight.getDistanceMiles() * farePkg.getMileMultiplier() * earnMult)
                : 0;

        return new PriceBreakdown(base, taxes, seatFee, baggageFee, ssrFee,
                tierDiscount, Math.max(0, totalDiscount - tierDiscount), total, earnedMiles);
    }

    public Ticket bookTicket(String flightNumber, String fullName, String docNo, String email, String phone,
                             String passengerType, String milesCardNo, FarePackage farePkg, String seatNumber,
                             int extraBaggageKg, SsrCode ssr, int milesToRedeem) {
        Flight flight = flights.get(flightNumber.toUpperCase());
        if (flight == null) throw new IllegalArgumentException("Uçuş bulunamadı.");
        if (flight.getStatus() == FlightStatus.CANCELLED || flight.getStatus() == FlightStatus.DEPARTED
                || flight.getStatus() == FlightStatus.GATE_CLOSED) {
            throw new IllegalStateException("Bu uçuş satışa kapalıdır (" + flight.getStatus().getLabel() + ").");
        }
        if (fullName == null || fullName.isBlank()) throw new IllegalArgumentException("Yolcu adı boş olamaz.");
        if (docNo == null || docNo.isBlank()) throw new IllegalArgumentException("TC / Pasaport numarası boş olamaz.");
        if (seatNumber == null || seatNumber.isBlank()) throw new IllegalArgumentException("Lütfen koltuk haritasından koltuk seçiniz.");
        if (flight.isSeatOccupied(seatNumber)) throw new IllegalStateException("Seçilen koltuk (" + seatNumber + ") dolu.");

        boolean isBusSeat = flight.isBusinessSeat(seatNumber);
        if (farePkg.isBusiness() && !isBusSeat) {
            throw new IllegalArgumentException("Business paket için Business kabininden (1-" + flight.getAircraftType().getBusinessRows() + ") koltuk seçmelisiniz.");
        }
        if (!farePkg.isBusiness() && isBusSeat) {
            throw new IllegalArgumentException("Economy paket ile Business koltuğu seçilemez.");
        }

        LoyaltyMember member = findLoyaltyMember(milesCardNo);
        LoyaltyTier tier = member != null ? member.getTier() : LoyaltyTier.NONE;

        PriceBreakdown pb = calculatePrice(flight, farePkg, passengerType, seatNumber, extraBaggageKg, ssr, member, milesToRedeem);

        if (member != null && milesToRedeem > 0) {
            member.redeemMiles(Math.min(milesToRedeem, member.getMilesBalance()));
        }
        if (member != null && pb.estimatedMilesToEarn() > 0) {
            member.addMiles(pb.estimatedMilesToEarn());
        }

        flight.occupySeat(seatNumber);

        String pnr = generateUniquePnr();
        String eTicket = generateETicketNumber(flight);
        String createdAt = LocalDateTime.now().format(TS_FMT);

        Passenger passenger = new Passenger(fullName, docNo, email, phone, passengerType,
                member != null ? member.getCardNumber() : "", tier);

        Ticket ticket = new Ticket(
                pnr, eTicket, flight.getFlightNumber(), passenger, farePkg, seatNumber.toUpperCase(),
                extraBaggageKg, "", ssr, pb.dynamicBaseFare(), pb.taxesAndFees(),
                pb.ancillaryTotal(), pb.discountTotal(), pb.totalPayable(), 0.0,
                pb.estimatedMilesToEarn(), TicketStatus.BOOKED, createdAt, "", "", 0, ""
        );

        tickets.put(pnr, ticket);
        persistAll();
        dataStore.appendAuditLog("PSS", "BOOK_TICKET",
                String.format("PNR=%s | Uçuş=%s | Yolcu=%s | Koltuk=%s | Tutar=%.2f TL",
                        pnr, flight.getFlightNumber(), fullName, seatNumber, pb.totalPayable()));
        return ticket;
    }

    public Ticket findTicket(String query) {
        if (query == null || query.isBlank()) return null;
        String q = query.trim().toUpperCase();
        if (tickets.containsKey(q)) return tickets.get(q);
        for (Ticket t : tickets.values()) {
            if (t.getETicketNumber().equalsIgnoreCase(q) || t.getPassenger().getDocumentNo().equalsIgnoreCase(q)) {
                return t;
            }
        }
        return null;
    }

    public void changeSeat(String pnr, String newSeat) {
        Ticket t = tickets.get(pnr.toUpperCase());
        if (t == null) throw new IllegalArgumentException("Bilet bulunamadı.");
        if (t.getStatus() == TicketStatus.CANCELLED || t.getStatus() == TicketStatus.NO_SHOW
                || t.getStatus() == TicketStatus.BOARDED) {
            throw new IllegalStateException("Bu biletin koltuğu değiştirilemez (" + t.getStatus().getLabel() + ").");
        }
        Flight f = flights.get(t.getFlightNumber());
        if (f.isSeatOccupied(newSeat)) throw new IllegalStateException("Koltuk dolu: " + newSeat);
        if (t.getFarePackage().isBusiness() != f.isBusinessSeat(newSeat)) {
            throw new IllegalArgumentException("Sadece kendi kabin sınıfınız içindeki koltuklara geçebilirsiniz.");
        }
        String oldSeat = t.getSeatNumber();
        f.releaseSeat(oldSeat);
        f.occupySeat(newSeat);
        t.setSeatNumber(newSeat.toUpperCase());
        persistAll();
        dataStore.appendAuditLog("DCS", "SEAT_CHANGE", "PNR=" + pnr + " | " + oldSeat + " -> " + newSeat);
    }

    public void addBaggageAndGenerateTag(String pnr, int addKg) {
        Ticket t = tickets.get(pnr.toUpperCase());
        if (t == null) throw new IllegalArgumentException("Bilet bulunamadı.");
        if (t.getStatus() == TicketStatus.NO_SHOW) throw new IllegalStateException("Uçuşa gelmeyen yolcunun kaydı kapalıdır.");
        if (t.getStatus() == TicketStatus.CANCELLED) throw new IllegalStateException("İptal edilmiş bilete bagaj eklenemez.");
        Flight f = flights.get(t.getFlightNumber());

        double fee = (addKg / 10.0) * (f.isInternational() ? 650.0 : 350.0);
        if (addKg > 0) {
            t.addExtraBaggage(addKg, fee);
        }
        if (t.getBaggageTagId().isBlank()) {
            t.setBaggageTagId(generateIataBaggageTag(f));
        }
        persistAll();
        dataStore.appendAuditLog("BHS", "BAGGAGE_DROP",
                "PNR=" + pnr + " | +" + addKg + "KG | Tag=" + t.getBaggageTagId());
    }

    public void checkInTicket(String pnr, boolean dropBaggage) {
        Ticket t = tickets.get(pnr.toUpperCase());
        if (t == null) throw new IllegalArgumentException("Bilet bulunamadı.");
        if (t.getStatus() == TicketStatus.NO_SHOW) throw new IllegalStateException("Uçuşa gelmeyen yolcunun kaydı kapalıdır.");
        if (t.getStatus() == TicketStatus.CANCELLED) throw new IllegalStateException("İptal edilmiş bilet check-in yapılamaz.");
        if (t.getStatus() == TicketStatus.BOARDED) throw new IllegalStateException("Yolcu zaten uçağa binmiş.");
        if (t.getStatus() == TicketStatus.CHECKED_IN) throw new IllegalStateException("Check-in zaten tamamlanmış.");

        Flight f = flights.get(t.getFlightNumber());
        if (f.getStatus() == FlightStatus.CANCELLED || f.getStatus() == FlightStatus.DEPARTED
                || f.getStatus() == FlightStatus.GATE_CLOSED) {
            throw new IllegalStateException("Uçuş check-in'e kapalıdır: " + f.getStatus().getLabel());
        }

        long seq = tickets.values().stream()
                .filter(x -> x.getFlightNumber().equals(f.getFlightNumber()) && x.getBoardingSequenceNo() > 0)
                .count() + 1;

        t.setBoardingSequenceNo((int) seq);
        t.setBoardingGroup(determineBoardingGroup(t));
        t.setCheckedInAt(LocalDateTime.now().format(TS_FMT));
        t.setStatus(TicketStatus.CHECKED_IN);

        if (dropBaggage && t.getBaggageTagId().isBlank()) {
            t.setBaggageTagId(generateIataBaggageTag(f));
        }

        persistAll();
        dataStore.appendAuditLog("DCS", "CHECK_IN",
                "PNR=" + pnr + " | SEQ=" + seq + " | Group=" + t.getBoardingGroup());
    }

    private String determineBoardingGroup(Ticket t) {
        if (t.getFarePackage().isBusiness() || t.getPassenger().getLoyaltyTier().hasPriorityBoarding()) {
            return "GROUP 1 (ÖNCELİKLİ)";
        }
        String seat = t.getSeatNumber();
        if (seat.endsWith("A") || seat.endsWith("F")) return "GROUP 2 (CAM KENARI)";
        if (seat.endsWith("B") || seat.endsWith("E")) return "GROUP 3 (ORTA)";
        return "GROUP 4 (KORİDOR)";
    }

    public String boardPassengerAtGate(String flightNumber, String scanCode) {
        Ticket t = findTicket(scanCode);
        if (t == null) {
            dataStore.appendAuditLog("GATE", "BOARD_REJECT", "Tanımsız PNR/Bilet: " + scanCode);
            throw new IllegalArgumentException("GEÇERSİZ BİNİŞ KARTI: Sistemde kayıt bulunamadı.");
        }
        if (!t.getFlightNumber().equalsIgnoreCase(flightNumber)) {
            dataStore.appendAuditLog("GATE", "BOARD_REJECT", "Yanlış kapı: " + t.getPnr() + " -> " + flightNumber);
            throw new IllegalStateException("YANLIŞ KAPI! Bu bilet " + t.getFlightNumber() + " seferine aittir.");
        }
        if (t.getStatus() == TicketStatus.CANCELLED) {
            throw new IllegalStateException("İPTAL EDİLMİŞ BİLET! Uçağa kabul edilemez.");
        }
        if (t.getStatus() == TicketStatus.BOARDED) {
            throw new IllegalStateException("MÜKERRER TARAMA! Yolcu zaten uçağa binmiş (" + t.getBoardedAt() + ").");
        }
        if (t.getStatus() != TicketStatus.CHECKED_IN) {
            throw new IllegalStateException("CHECK-IN EKSİK! Yolcu önce DCS kontuarından check-in yapmalıdır.");
        }

        t.setStatus(TicketStatus.BOARDED);
        t.setBoardedAt(LocalDateTime.now().format(TS_FMT));
        persistAll();
        dataStore.appendAuditLog("GATE", "BOARD_OK",
                "Uçuş=" + flightNumber + " | PNR=" + t.getPnr() + " | Yolcu=" + t.getPassenger().getFullName());
        return t.getPassenger().getFullName() + " | Koltuk: " + t.getSeatNumber() + " | SEQ #" + t.getBoardingSequenceNo();
    }

    public double cancelTicket(String pnr) {
        Ticket t = tickets.get(pnr.toUpperCase());
        if (t == null) throw new IllegalArgumentException("Bilet bulunamadı.");
        if (t.getStatus() == TicketStatus.NO_SHOW) throw new IllegalStateException("Uçuşa gelmeyen yolcunun kaydı kapalıdır.");
        if (t.getStatus() == TicketStatus.CANCELLED) throw new IllegalStateException("Bilet zaten iptal edilmiş.");
        if (t.getStatus() == TicketStatus.BOARDED) throw new IllegalStateException("Uçağa binmiş yolcunun bileti iptal edilemez.");

        Flight f = flights.get(t.getFlightNumber());
        if (f != null) {
            f.releaseSeat(t.getSeatNumber());
        }

        double refund = Math.round(t.getTotalPrice() * t.getFarePackage().getRefundRate());
        t.setRefundedAmount(refund);
        t.setStatus(TicketStatus.CANCELLED);
        persistAll();
        dataStore.appendAuditLog("DCS", "CANCEL_TICKET",
                String.format("PNR=%s | İade=%.2f TL (Oran %%%d)",
                        pnr, refund, (int) (t.getFarePackage().getRefundRate() * 100)));
        return refund;
    }

    public void addFlight(Flight flight) {
        if (flights.containsKey(flight.getFlightNumber())) {
            throw new IllegalArgumentException("Bu uçuş numarası zaten mevcut: " + flight.getFlightNumber());
        }
        flights.put(flight.getFlightNumber(), flight);
        persistAll();
        dataStore.appendAuditLog("OCC", "ADD_FLIGHT",
                flight.getFlightNumber() + " (" + flight.getOrigin() + " -> " + flight.getDestination() + ")");
    }

    public void updateFlightOperations(String flightNumber, FlightStatus newStatus, int delayMin,
                                       String newGate, String newCounter) {
        Flight f = flights.get(flightNumber.toUpperCase());
        if (f == null) throw new IllegalArgumentException("Uçuş bulunamadı.");
        f.setStatus(newStatus);
        f.setDelayMinutes(delayMin);
        f.setGate(newGate);
        f.setCheckInCounter(newCounter);
        persistAll();
        dataStore.appendAuditLog("OCC", "UPDATE_FLIGHT",
                String.format("%s | Durum=%s | Rötar=%ddk | Kapı=%s | Kontuar=%s",
                        flightNumber, newStatus.getLabel(), delayMin, newGate, newCounter));
    }

    public Path generateBoardingPassHtml(String pnr) throws IOException {
        Ticket t = tickets.get(pnr.toUpperCase());
        if (t == null) throw new IllegalArgumentException("Bilet bulunamadı.");
        Flight f = flights.get(t.getFlightNumber());
        return dataStore.exportBoardingPassHtml(t, f);
    }

    public Path exportManifestCsv(String flightFilter) throws IOException {
        List<Ticket> list = (flightFilter == null || flightFilter.equals("TÜMÜ"))
                ? getAllTickets()
                : getTicketsByFlight(flightFilter);
        Path p = dataStore.exportManifestCsv(flightFilter, list);
        dataStore.appendAuditLog("OCC", "EXPORT_CSV", "Manifesto dışa aktarıldı: " + p.getFileName());
        return p;
    }

    public List<String> getAuditLogs() {
        return dataStore.readAuditLogs();
    }

    private String generateUniquePnr() {
        String pnr;
        do {
            StringBuilder sb = new StringBuilder(6);
            for (int i = 0; i < 6; i++) {
                sb.append(PNR_CHARS.charAt(random.nextInt(PNR_CHARS.length())));
            }
            pnr = sb.toString();
        } while (tickets.containsKey(pnr));
        return pnr;
    }

    private String generateETicketNumber(Flight f) {
        StringBuilder sb = new StringBuilder(f.getAirlineAccountingPrefix()).append("-");
        for (int i = 0; i < 10; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }

    private String generateIataBaggageTag(Flight f) {
        StringBuilder sb = new StringBuilder("0").append(f.getAirlineAccountingPrefix());
        for (int i = 0; i < 6; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }

    public void validateApis(Flight flight, String nationality, String passportExpiry, String visaStatus) {
        if (!flight.isInternational()) return;
        String nat = (nationality == null || nationality.isBlank()) ? "" : nationality.trim().toUpperCase();
        String exp = (passportExpiry == null || passportExpiry.isBlank()) ? "" : passportExpiry.trim();
        String visa = (visaStatus == null || visaStatus.isBlank()) ? "" : visaStatus.trim().toUpperCase();

        if (nat.length() < 2) {
            throw new IllegalArgumentException("APIS Hatası: Dış hat uçuşu için yolcu uyruğu (ISO kodu) zorunludur.");
        }
        try {
            java.time.LocalDate expDate = java.time.LocalDate.parse(exp);
            java.time.LocalDate flightDate = java.time.LocalDate.parse(flight.getDepartureDate());
            if (expDate.isBefore(flightDate.plusMonths(3))) {
                throw new IllegalArgumentException("APIS Hatası: Dış hat uçuşu için pasaport geçerliliği uçuş tarihinden en az 3 ay sonrasına kadar olmalıdır.");
            }
        } catch (java.time.format.DateTimeParseException e) {
            throw new IllegalArgumentException("APIS Hatası: Pasaport son kullanma tarihi YYYY-AA-GG formatında olmalıdır.");
        }
        if (!"TR".equals(nat) && "VISA_REQUIRED".equals(visa)) {
            throw new IllegalArgumentException("APIS / SITA Timatic Uyarısı: " + nat + " uyruğu için vize doğrulaması eksik.");
        }
    }

    public String checkMinimumConnectingTime(Flight leg1, Flight leg2, String tripType) {
        if (leg1 == null || leg2 == null) return "Tek bacak";
        boolean isIntl = leg1.isInternational() || leg2.isInternational();
        int requiredMin = isIntl ? 90 : 45;
        if ("ROUND_TRIP".equals(tripType)) {
            return "GIDIŞ-DÖNÜŞ OK (MCT gerekmez)";
        }
        try {
            java.time.LocalTime t1 = java.time.LocalTime.parse(leg1.getEstimatedTime(), java.time.format.DateTimeFormatter.ofPattern("HH:mm"));
            java.time.LocalTime t2 = java.time.LocalTime.parse(leg2.getEstimatedTime(), java.time.format.DateTimeFormatter.ofPattern("HH:mm"));
            long diff = java.time.Duration.between(t1, t2).toMinutes();
            if (diff < 0) diff += 24 * 60;
            if (diff < requiredMin) {
                throw new IllegalArgumentException("MCT İHLALİ: Bağlantılı uçuş için en az " + requiredMin + " dk aktarma süresi gerekir (Mevcut: " + diff + " dk).");
            }
            return "MCT UYGUN (" + diff + " dk >= " + requiredMin + " dk)";
        } catch (IllegalArgumentException iae) {
            throw iae;
        } catch (Exception e) {
            return "MCT KONTROL EDİLDİ";
        }
    }

    public Ticket bookTicketExtended(String flightNumber, String leg2FlightNo, String leg2Seat, String tripType,
                                     String fullName, String docNo, String nationality, String passportExpiry, String visaStatus,
                                     String email, String phone, String passengerType, String milesCardNo,
                                     FarePackage farePkg, String seatNumber, int extraBaggageKg, SsrCode ssr, int milesToRedeem) {
        Flight flight = flights.get(flightNumber.toUpperCase());
        if (flight == null) throw new IllegalArgumentException("Uçuş bulunamadı.");
        validateApis(flight, nationality, passportExpiry, visaStatus);

        Flight leg2 = null;
        if (leg2FlightNo != null && !leg2FlightNo.isBlank() && !"YOK".equalsIgnoreCase(leg2FlightNo)) {
            leg2 = flights.get(leg2FlightNo.toUpperCase());
            if (leg2 == null) throw new IllegalArgumentException("2. bacak uçuş bulunamadı.");
            checkMinimumConnectingTime(flight, leg2, tripType);
            if (leg2Seat != null && !leg2Seat.isBlank()) {
                if (leg2.isSeatOccupied(leg2Seat)) throw new IllegalStateException("2. bacak koltuğu dolu: " + leg2Seat);
                leg2.occupySeat(leg2Seat);
            }
        }

        Ticket t = bookTicket(flightNumber, fullName, docNo, email, phone, passengerType, milesCardNo,
                farePkg, seatNumber, extraBaggageKg, ssr, milesToRedeem);

        LoyaltyMember member = findLoyaltyMember(milesCardNo);
        double leg2Fare = 0;
        if (leg2 != null) {
            leg2Fare = Math.round(leg2.getCurrentDynamicBasePrice() * farePkg.getPriceMultiplier() * 0.85);
            if (member != null) {
                member.addMiles((int) Math.round(leg2.getDistanceMiles() * farePkg.getMileMultiplier()));
            }
        }

        Passenger enrichedPax = new Passenger(fullName, docNo, nationality, passportExpiry, visaStatus,
                email, phone, passengerType, member != null ? member.getCardNumber() : "",
                member != null ? member.getTier() : LoyaltyTier.NONE);

        Ticket enriched = new Ticket(
                t.getPnr(), t.getETicketNumber(), t.getFlightNumber(),
                leg2 != null ? leg2.getFlightNumber() : "",
                leg2Seat == null ? "" : leg2Seat.toUpperCase(),
                tripType == null ? "ONE_WAY" : tripType,
                enrichedPax, t.getFarePackage(), t.getSeatNumber(), t.getExtraBaggageKg(),
                t.getBaggageTagId(), t.getSsrCode(), t.getBaseFare(), t.getTaxesAndFees(),
                t.getAncillaryFees() + leg2Fare, t.getDiscountAmount(), t.getTotalPrice() + leg2Fare,
                t.getRefundedAmount(), t.getCompensationVoucher(), t.getMilesEarned(),
                t.getStatus(), t.getCreatedAt(), t.getCheckedInAt(), t.getBoardedAt(),
                t.getBoardingSequenceNo(), t.getBoardingGroup()
        );
        tickets.put(t.getPnr(), enriched);
        persistAll();
        dataStore.appendAuditLog("APIS/PSS", "BOOK_EXT",
                "PNR=" + t.getPnr() + " | Trip=" + tripType + " | Nat=" + nationality + " | Visa=" + visaStatus);
        return enriched;
    }

    public double upsellTicketPackage(String pnr, FarePackage targetPackage) {
        Ticket t = tickets.get(pnr.toUpperCase());
        if (t == null) throw new IllegalArgumentException("Bilet bulunamadı.");
        if (t.getStatus() == TicketStatus.CANCELLED || t.getStatus() == TicketStatus.NO_SHOW
                || t.getStatus() == TicketStatus.BOARDED) {
            throw new IllegalStateException("Bu bilet için paket yükseltmesi yapılamaz.");
        }
        if (targetPackage.getPriceMultiplier() <= t.getFarePackage().getPriceMultiplier()) {
            throw new IllegalArgumentException("Yalnızca daha üst bir pakete yükseltme yapılabilir.");
        }
        Flight f = flights.get(t.getFlightNumber());
        double diff = Math.round((targetPackage.getPriceMultiplier() - t.getFarePackage().getPriceMultiplier())
                * f.getCurrentDynamicBasePrice() * 0.65);
        t.applyUpsell(targetPackage, diff);
        persistAll();
        dataStore.appendAuditLog("DCS", "UPSELL",
                "PNR=" + pnr + " | " + targetPackage.getDisplayName() + " | +" + diff + " TL");
        return diff;
    }

    public String involuntaryReroute(String pnr, String newFlightNumber, boolean voluntary) {
        Ticket t = tickets.get(pnr.toUpperCase());
        if (t == null) throw new IllegalArgumentException("Bilet bulunamadı.");
        if (t.getStatus() == TicketStatus.NO_SHOW) throw new IllegalStateException("Uçuşa gelmeyen yolcunun kaydı kapalıdır.");
        Flight oldF = flights.get(t.getFlightNumber());
        Flight newF = flights.get(newFlightNumber.toUpperCase());
        if (newF == null) throw new IllegalArgumentException("Hedef uçuş bulunamadı.");
        if (oldF != null) oldF.releaseSeat(t.getSeatNumber());

        String rerouteSeat = "14C";
        for (String cand : new String[]{"14A", "14B", "14C", "14D", "15A", "15C", "16D"}) {
            if (!newF.isSeatOccupied(cand)) {
                rerouteSeat = cand;
                break;
            }
        }
        newF.occupySeat(rerouteSeat);
        t.setSeatNumber(rerouteSeat);

        double voucher = voluntary ? 1500.0 : 2500.0;
        int bonusMiles = voluntary ? 3000 : 5000;
        t.addCompensationVoucher(voucher);

        LoyaltyMember m = findLoyaltyMember(t.getPassenger().getMilesCardNo());
        if (m != null) m.addMiles(bonusMiles);

        Ticket rerouted = new Ticket(
                t.getPnr(), t.getETicketNumber(), newF.getFlightNumber(),
                t.getReturnOrConnectingFlight(), t.getReturnOrConnectingSeat(), t.getTripType(),
                t.getPassenger(), t.getFarePackage(), rerouteSeat, t.getExtraBaggageKg(),
                t.getBaggageTagId(), t.getSsrCode(), t.getBaseFare(), t.getTaxesAndFees(),
                t.getAncillaryFees(), t.getDiscountAmount(), t.getTotalPrice(),
                t.getRefundedAmount(), t.getCompensationVoucher(), t.getMilesEarned() + bonusMiles,
                t.getStatus(), t.getCreatedAt(), t.getCheckedInAt(), t.getBoardedAt(),
                t.getBoardingSequenceNo(), t.getBoardingGroup()
        );
        tickets.put(t.getPnr(), rerouted);
        persistAll();
        dataStore.appendAuditLog("OCC", voluntary ? "VDB_REROUTE" : "IDB_REROUTE",
                "PNR=" + pnr + " -> " + newF.getFlightNumber() + " | Voucher=" + voucher + " TL | +" + bonusMiles + " Mil");
        return newF.getFlightNumber() + " (" + rerouteSeat + ") | Tazminat: " + voucher + " TL + " + bonusMiles + " Mil";
    }
}
