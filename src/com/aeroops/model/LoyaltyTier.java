package com.aeroops.model;

public enum LoyaltyTier {
    NONE("Standart", 0.0, 1.0, false, false),
    CLASSIC("Classic", 0.02, 1.0, false, false),
    CLASSIC_PLUS("Classic Plus", 0.05, 1.15, true, false),
    ELITE("Elite", 0.10, 1.35, true, true),
    ELITE_PLUS("Elite Plus", 0.15, 1.50, true, true);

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
}
