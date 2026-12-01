package com.aeroops.model;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class Flight {
    private final String flightNumber;
    private final String airline;
    private final String origin;
    private final String destination;
    private final String departureDate;
    private final String scheduledTime;
    private int delayMinutes;
    private String gate;
    private String terminal;
    private String checkInCounter;
    private final AircraftType aircraftType;
    private final double basePrice;
    private final int distanceMiles;
    private FlightStatus status;
    private final Set<String> occupiedSeats = new HashSet<>();

    public Flight(String flightNumber, String airline, String origin, String destination,
                  String departureDate, String scheduledTime, int delayMinutes,
                  String gate, String terminal, String checkInCounter,
                  AircraftType aircraftType, double basePrice, int distanceMiles, FlightStatus status) {
        this.flightNumber = flightNumber.toUpperCase();
        this.airline = airline;
        this.origin = origin;
        this.destination = destination;
        this.departureDate = departureDate;
        this.scheduledTime = scheduledTime;
        this.delayMinutes = Math.max(0, delayMinutes);
        this.gate = gate;
        this.terminal = terminal;
        this.checkInCounter = checkInCounter;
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
    public void setGate(String gate) { this.gate = gate; }
    public void setTerminal(String terminal) { this.terminal = terminal; }
    public void setCheckInCounter(String checkInCounter) { this.checkInCounter = checkInCounter; }
    public void setStatus(FlightStatus status) { this.status = status; }

    public Set<String> getOccupiedSeats() {
        return Collections.unmodifiableSet(occupiedSeats);
    }

    public boolean isSeatOccupied(String seat) {
        return occupiedSeats.contains(seat.toUpperCase());
    }

    public boolean occupySeat(String seat) {
        if (seat == null || seat.isBlank()) return false;
        return occupiedSeats.add(seat.toUpperCase());
    }

    public void releaseSeat(String seat) {
        if (seat != null) {
            occupiedSeats.remove(seat.toUpperCase());
        }
    }

    public int getBookedCount() {
        return occupiedSeats.size();
    }

    public int getTotalCapacity() {
        return aircraftType.getTotalCapacity();
    }

    public int getAvailableSeats() {
        return Math.max(0, getTotalCapacity() - occupiedSeats.size());
    }

    public double getLoadFactorPercent() {
        if (getTotalCapacity() == 0) return 0.0;
        return (occupiedSeats.size() * 100.0) / getTotalCapacity();
    }

    public double getYieldMultiplier() {
        double lf = getLoadFactorPercent();
        if (lf >= 90.0) return 1.60;
        if (lf >= 75.0) return 1.35;
        if (lf >= 50.0) return 1.15;
        return 1.00;
    }

    public double getCurrentDynamicBasePrice() {
        return Math.round(basePrice * getYieldMultiplier());
    }

    public String getEstimatedTime() {
        if (delayMinutes <= 0) return scheduledTime;
        try {
            LocalTime t = LocalTime.parse(scheduledTime, DateTimeFormatter.ofPattern("HH:mm"));
            return t.plusMinutes(delayMinutes).format(DateTimeFormatter.ofPattern("HH:mm"));
        } catch (Exception e) {
            return scheduledTime + " (+" + delayMinutes + "dk)";
        }
    }

    public boolean isInternational() {
        return terminal != null && terminal.toLowerCase().contains("dış");
    }

    public String getAirlineAccountingPrefix() {
        if (flightNumber.startsWith("TK")) return "235";
        if (flightNumber.startsWith("PC")) return "624";
        if (flightNumber.startsWith("VF")) return "204";
        if (flightNumber.startsWith("LH")) return "220";
        if (flightNumber.startsWith("BA")) return "125";
        if (flightNumber.startsWith("EK")) return "176";
        return "999";
    }

    public boolean isBusinessSeat(String seat) {
        try {
            int row = Integer.parseInt(seat.replaceAll("[^0-9]", ""));
            return row >= 1 && row <= aircraftType.getBusinessRows();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isExitRowSeat(String seat) {
        try {
            int row = Integer.parseInt(seat.replaceAll("[^0-9]", ""));
            return row == aircraftType.getExitRowNumber();
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public String toString() {
        return String.format("%s | %s -> %s | %s %s | %.0f TL (%s)",
                flightNumber, origin, destination, departureDate, getEstimatedTime(),
                getCurrentDynamicBasePrice(), status.getLabel());
    }
}
