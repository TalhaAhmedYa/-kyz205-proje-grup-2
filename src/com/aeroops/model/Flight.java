package com.aeroops.model;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

public class Flight {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private final String flightNumber;
    private final String airline;
    private final String origin;
    private final String destination;
    private final String departureDate;
    private final String scheduledTime;
    private int delayMinutes;
    private String gate;
    private final String terminal;
    private String checkInCounter;
    private final AircraftType aircraftType;
    private final double basePrice;
    private final int distanceMiles;
    private FlightStatus status;
    private final Set<String> occupiedSeats = new LinkedHashSet<>();

    public Flight(String flightNumber, String airline, String origin, String destination,
                  String departureDate, String scheduledTime, int delayMinutes, String gate,
                  String terminal, String checkInCounter, AircraftType aircraftType,
                  double basePrice, int distanceMiles, FlightStatus status) {
        this.flightNumber = flightNumber.trim().toUpperCase();
        this.airline = airline.trim();
        this.origin = origin.trim();
        this.destination = destination.trim();
        this.departureDate = departureDate.trim();
        this.scheduledTime = scheduledTime.trim();
        this.delayMinutes = Math.max(0, delayMinutes);
        this.gate = gate.trim().toUpperCase();
        this.terminal = terminal.trim();
        this.checkInCounter = checkInCounter.trim().toUpperCase();
        this.aircraftType = aircraftType;
        this.basePrice = basePrice;
        this.distanceMiles = distanceMiles;
        this.status = status;
    }

    public String getFlightNumber() { return flightNumber; }
    public String getAirline() { return airline; }
    public String getOrigin() { return origin; }
    public String getDestination() { return destination; }
    public String getDepartureDate() { return departureDate; }
    public String getScheduledTime() { return scheduledTime; }
    public int getDelayMinutes() { return delayMinutes; }
    public String getGate() { return gate; }
    public String getTerminal() { return terminal; }
    public String getCheckInCounter() { return checkInCounter; }
    public AircraftType getAircraftType() { return aircraftType; }
    public double getBasePrice() { return basePrice; }
    public int getDistanceMiles() { return distanceMiles; }
    public FlightStatus getStatus() { return status; }

    public void setDelayMinutes(int delayMinutes) { this.delayMinutes = Math.max(0, delayMinutes); }
    public void setGate(String gate) { this.gate = gate.toUpperCase(); }
    public void setCheckInCounter(String checkInCounter) { this.checkInCounter = checkInCounter.toUpperCase(); }
    public void setStatus(FlightStatus status) { this.status = status; }

    public String getEstimatedTime() {
        try {
            LocalTime t = LocalTime.parse(scheduledTime, TIME_FMT).plusMinutes(delayMinutes);
            return t.format(TIME_FMT);
        } catch (Exception e) {
            return scheduledTime;
        }
    }

    public boolean isInternational() {
        if (terminal.toLowerCase().contains("dış")) return true;
        String[] intlCodes = {"BEG", "LHR", "BER", "FRA", "JFK", "DXB", "AMS", "CDG", "MAD", "FCO", "DOH", "SIN", "HND", "PEK", "SZX"};
        for (String code : intlCodes) {
            if (origin.contains(code) || destination.contains(code)) return true;
        }
        return false;
    }

    public String getAirlineAccountingPrefix() {
        if (airline.toLowerCase().contains("pegasus")) return "624";
        if (airline.toLowerCase().contains("lufthansa")) return "220";
        if (airline.toLowerCase().contains("emirates")) return "176";
        if (airline.toLowerCase().contains("ajet")) return "390";
        return "235";
    }

    public int getTotalCapacity() { return aircraftType.getTotalSeats(); }
    public int getBookedCount() { return occupiedSeats.size(); }
    public double getLoadFactorPercent() {
        return (occupiedSeats.size() * 100.0) / Math.max(1, getTotalCapacity());
    }

    public double getYieldMultiplier() {
        double lf = getLoadFactorPercent();
        if (lf >= 85) return 1.45;
        if (lf >= 65) return 1.25;
        if (lf >= 40) return 1.10;
        return 1.00;
    }

    public double getCurrentDynamicBasePrice() {
        return Math.round(basePrice * getYieldMultiplier());
    }

    public Set<String> getOccupiedSeats() {
        return Collections.unmodifiableSet(occupiedSeats);
    }

    public boolean isSeatOccupied(String seat) {
        return seat != null && occupiedSeats.contains(seat.trim().toUpperCase());
    }

    public void occupySeat(String seat) {
        if (seat != null && !seat.isBlank()) occupiedSeats.add(seat.trim().toUpperCase());
    }

    public void releaseSeat(String seat) {
        if (seat != null) occupiedSeats.remove(seat.trim().toUpperCase());
    }

    public boolean isBusinessSeat(String seat) {
        if (seat == null || seat.length() < 2) return false;
        try {
            int row = Integer.parseInt(seat.substring(0, seat.length() - 1));
            return row <= aircraftType.getBusinessRows();
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public boolean isExitRowSeat(String seat) {
        if (seat == null || seat.length() < 2) return false;
        try {
            int row = Integer.parseInt(seat.substring(0, seat.length() - 1));
            return row == aircraftType.getExitRowNumber();
        } catch (NumberFormatException e) {
            return false;
        }
    }

    @Override
    public String toString() {
        String delayTxt = delayMinutes > 0 ? " (+" + delayMinutes + "dk)" : "";
        return String.format("%s | %s -> %s | %s %s%s | %.0f TL | %s",
                flightNumber, origin, destination, departureDate, getEstimatedTime(),
                delayTxt, getCurrentDynamicBasePrice(), status.getLabel());
    }
}
