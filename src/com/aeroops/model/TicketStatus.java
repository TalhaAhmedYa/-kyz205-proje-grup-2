package com.aeroops.model;

public enum TicketStatus {
    BOOKED("Rezerve"),
    CHECKED_IN("Check-in Tamam"),
    BOARDED("Uçağa Bindi"),
    NO_SHOW("Uçuşa Gelmedi"),
    CANCELLED("İptal / İade");

    private final String label;

    TicketStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
