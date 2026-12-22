package com.aeroops.model;

public enum FlightStatus {
    ON_TIME("Zamanında"),
    CHECK_IN_OPEN("Check-in Açık"),
    BOARDING("Biniş Başladı"),
    LAST_CALL("Son Çağrı"),
    DELAYED("Rötarlı"),
    GATE_CLOSED("Kapı Kapandı"),
    DEPARTED("Kalktı"),
    CANCELLED("İptal");

    private final String label;

    FlightStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
