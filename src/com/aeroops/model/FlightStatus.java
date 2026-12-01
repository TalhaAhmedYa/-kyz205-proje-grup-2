package com.aeroops.model;

public enum FlightStatus {
    ON_TIME("ZAMANINDA"),
    CHECK_IN_OPEN("CHECK-IN AÇIK"),
    BOARDING("BİNİŞ BAŞLADI"),
    LAST_CALL("SON ÇAĞRI"),
    GATE_CLOSED("KAPI KAPANDI"),
    DELAYED("RÖTARLI"),
    DEPARTED("KALKIŞ YAPTI"),
    CANCELLED("İPTAL");

    private final String label;

    FlightStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
