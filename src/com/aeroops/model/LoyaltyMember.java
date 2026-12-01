package com.aeroops.model;

public class LoyaltyMember {
    private final String cardNumber;
    private final String fullName;
    private LoyaltyTier tier;
    private int milesBalance;

    public LoyaltyMember(String cardNumber, String fullName, LoyaltyTier tier, int milesBalance) {
        this.cardNumber = cardNumber.toUpperCase();
        this.fullName = fullName;
        this.tier = tier;
        this.milesBalance = Math.max(0, milesBalance);
    }

    public String getCardNumber() { return cardNumber; }
    public String getFullName() { return fullName; }
    public LoyaltyTier getTier() { return tier; }
    public int getMilesBalance() { return milesBalance; }

    public void addMiles(int miles) {
        if (miles > 0) {
            this.milesBalance += miles;
            recalculateTier();
        }
    }

    public boolean redeemMiles(int miles) {
        if (miles <= 0 || miles > this.milesBalance) return false;
        this.milesBalance -= miles;
        return true;
    }

    private void recalculateTier() {
        if (milesBalance >= 80000) tier = LoyaltyTier.ELITE_PLUS;
        else if (milesBalance >= 40000) tier = LoyaltyTier.ELITE;
        else if (milesBalance >= 20000) tier = LoyaltyTier.CLASSIC_PLUS;
        else if (tier == LoyaltyTier.NONE) tier = LoyaltyTier.CLASSIC;
    }
}
