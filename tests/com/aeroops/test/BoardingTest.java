package com.aeroops.test;

import com.aeroops.model.*;
import com.aeroops.service.AirportService;
import java.nio.file.Files;
import java.nio.file.Path;

public final class BoardingTest {
    private static void check(boolean ok, String scenario) {
        if (!ok) throw new AssertionError(scenario);
        System.out.println("Geçti — " + scenario);
    }

    private static void expectRejection(AirportService service, String code, String pnr, String reason) {
        try {
            service.boardPassengerAtGate(code, pnr);
        } catch (IllegalStateException ex) {
            check(ex.getMessage().startsWith(reason), reason);
            return;
        }
        throw new AssertionError("Biniş reddedilmeliydi. " + reason);
    }

    public static void main(String[] args) {
        if (Files.exists(Path.of("aeroops_data"))) {
            throw new IllegalStateException("Kayıtları korumak için testi boş bir çalışma klasöründe başlatın.");
        }
        AirportService service = new AirportService();
        Flight flight = service.getFlight("AO205");
        check(flight != null && flight.getOrigin().startsWith("ESB") &&
                flight.getDestination().startsWith("BEG") && flight.getGate().equals("D05"), "ESB → BEG, D05");
        Ticket ticket = service.bookTicket("AO205", "Deniz Kaya", "DEMO205", "demo@example.com",
                "05000000000", "ADT", "", FarePackage.EXTRA_FLY, "8A", 0, SsrCode.NONE, 0);
        check(ticket.getTotalPrice() == 4980.0, "ExtraFly 4.980 TL");
        String pnr = ticket.getPnr();
        service = new AirportService();
        check("8A".equals(service.findTicket(pnr).getSeatNumber()), "PNR ile yeniden açma");
        expectRejection(service, "TK2124", pnr, "YANLIŞ KAPI");
        expectRejection(service, "AO205", pnr, "CHECK-IN EKSİK");
        service.checkInTicket(pnr, true);
        service.boardPassengerAtGate("AO205", pnr);
        check(service.findTicket(pnr).getStatus() == TicketStatus.BOARDED, "İlk biniş");
        expectRejection(new AirportService(), "AO205", pnr, "MÜKERRER TARAMA");
    }
}
