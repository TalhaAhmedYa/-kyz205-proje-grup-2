package com.aeroops.model;

public class LoyaltyMember {
    private final String cardNumber;
    private final String fullName;
    private final LoyaltyTier tier;
    private int milesBalance;

    public LoyaltyMember(String cardNumber, String fullName, LoyaltyTier tier, int milesBalance) {
        this.cardNumber = cardNumber;
        this.fullName = fullName;
        this.tier = tier;
        this.milesBalance = milesBalance;
    }

    public String getCardNumber() { return cardNumber; }
    public String getFullName() { return fullName; }
    public LoyaltyTier getTier() { return tier; }
    public int getMilesBalance() { return milesBalance; }

    public void addMiles(int miles) {
        if (miles > 0) this.milesBalance += miles;
    }

    public void redeemMiles(int miles) {
        if (miles > 0 && miles <= this.milesBalance) {
            this.milesBalance -= miles;
        }
    }
}
