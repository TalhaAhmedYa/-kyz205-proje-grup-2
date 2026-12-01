package com.aeroops.model;

public enum TicketStatus {
    BOOKED("REZERVE"),
    CHECKED_IN("CHECK-IN TAMAM"),
    BOARDED("UÇAĞA BİNDİ"),
    CANCELLED("İPTAL EDİLDİ"),
    NO_SHOW("NO-SHOW");

    private final String label;

    TicketStatus(String label) {
        this.label = label;
    }

    public String getLabel() { return label; }

    @Override
    public String toString() { return label; }
}
