package com.aeroops.model;

public enum LoyaltyTier {
    NONE("Üye Değil", 0.0, 0.0, false, false),
    CLASSIC("Classic", 0.03, 1.0, false, false),
    CLASSIC_PLUS("Classic Plus", 0.06, 1.25, true, false),
    ELITE("Elite", 0.10, 1.50, true, true),
    ELITE_PLUS("Elite Plus", 0.15, 2.00, true, true);

    private final String label;
    private final double discountRate;
    private final double earnMultiplier;
    private final boolean priorityBoarding;
    private final boolean loungeAccess;

    LoyaltyTier(String label, double discountRate, double earnMultiplier,
                boolean priorityBoarding, boolean loungeAccess) {
        this.label = label;
        this.discountRate = discountRate;
        this.earnMultiplier = earnMultiplier;
        this.priorityBoarding = priorityBoarding;
        this.loungeAccess = loungeAccess;
    }

    public String getLabel() { return label; }
    public double getDiscountRate() { return discountRate; }
    public double getEarnMultiplier() { return earnMultiplier; }
    public boolean hasPriorityBoarding() { return priorityBoarding; }
    public boolean hasLoungeAccess() { return loungeAccess; }

    @Override
    public String toString() {
        return label;
    }
}
