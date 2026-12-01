package com.aeroops.model;

public enum FarePackage {
    ECO_FLY("EcoFly", "Economy", 1.00, 15, 0.30, false, 1.0),
    EXTRA_FLY("ExtraFly", "Economy", 1.25, 20, 0.70, true, 1.25),
    PRIME_FLY("PrimeFly", "Economy", 1.50, 25, 0.90, true, 1.50),
    BUSINESS("Business Class", "Business", 2.60, 35, 1.00, true, 2.00);

    private final String displayName;
    private final String cabinClass;
    private final double priceMultiplier;
    private final int includedBaggageKg;
    private final double refundRate;
    private final boolean freeStandardSeat;
    private final double mileMultiplier;

    FarePackage(String displayName, String cabinClass, double priceMultiplier,
                int includedBaggageKg, double refundRate, boolean freeStandardSeat, double mileMultiplier) {
        this.displayName = displayName;
        this.cabinClass = cabinClass;
        this.priceMultiplier = priceMultiplier;
        this.includedBaggageKg = includedBaggageKg;
        this.refundRate = refundRate;
        this.freeStandardSeat = freeStandardSeat;
        this.mileMultiplier = mileMultiplier;
    }

    public String getDisplayName() { return displayName; }
    public String getCabinClass() { return cabinClass; }
    public double getPriceMultiplier() { return priceMultiplier; }
    public int getIncludedBaggageKg() { return includedBaggageKg; }
    public double getRefundRate() { return refundRate; }
    public boolean isFreeStandardSeat() { return freeStandardSeat; }
    public double getMileMultiplier() { return mileMultiplier; }
    public boolean isBusiness() { return this == BUSINESS; }

    @Override
    public String toString() {
        return String.format("%s (%s | %d KG Bagaj | İade %%%d)",
                displayName, cabinClass, includedBaggageKg, (int) (refundRate * 100));
    }
}
