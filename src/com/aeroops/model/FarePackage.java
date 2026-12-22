package com.aeroops.model;

public enum FarePackage {
    ECO_FLY("EcoFly", "Economy", 15, 0.30, 1.00, 0.75, false, false),
    EXTRA_FLY("ExtraFly", "Economy", 20, 0.70, 1.25, 1.00, true, false),
    PRIME_FLY("PrimeFly", "Economy", 25, 0.90, 1.55, 1.25, true, false),
    BUSINESS("Business Class", "Business", 35, 1.00, 2.45, 2.00, true, true);

    private final String displayName;
    private final String cabinClass;
    private final int includedBaggageKg;
    private final double refundRate;
    private final double priceMultiplier;
    private final double mileMultiplier;
    private final boolean freeStandardSeat;
    private final boolean business;

    FarePackage(String displayName, String cabinClass, int includedBaggageKg,
                double refundRate, double priceMultiplier, double mileMultiplier,
                boolean freeStandardSeat, boolean business) {
        this.displayName = displayName;
        this.cabinClass = cabinClass;
        this.includedBaggageKg = includedBaggageKg;
        this.refundRate = refundRate;
        this.priceMultiplier = priceMultiplier;
        this.mileMultiplier = mileMultiplier;
        this.freeStandardSeat = freeStandardSeat;
        this.business = business;
    }

    public String getDisplayName() { return displayName; }
    public String getCabinClass() { return cabinClass; }
    public int getIncludedBaggageKg() { return includedBaggageKg; }
    public double getRefundRate() { return refundRate; }
    public double getPriceMultiplier() { return priceMultiplier; }
    public double getMileMultiplier() { return mileMultiplier; }
    public boolean isFreeStandardSeat() { return freeStandardSeat; }
    public boolean isBusiness() { return business; }
}
