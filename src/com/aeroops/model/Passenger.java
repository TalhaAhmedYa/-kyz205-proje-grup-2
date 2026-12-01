package com.aeroops.model;

public class Passenger {
    private final String fullName;
    private final String documentNo;
    private final String email;
    private final String phone;
    private final String passengerType;
    private final String milesCardNo;
    private final LoyaltyTier loyaltyTier;

    public Passenger(String fullName, String documentNo, String email, String phone,
                     String passengerType, String milesCardNo, LoyaltyTier loyaltyTier) {
        this.fullName = fullName.trim();
        this.documentNo = documentNo.trim().toUpperCase();
        this.email = email == null ? "" : email.trim();
        this.phone = phone == null ? "" : phone.trim();
        this.passengerType = passengerType == null ? "ADT" : passengerType;
        this.milesCardNo = milesCardNo == null ? "" : milesCardNo.trim().toUpperCase();
        this.loyaltyTier = loyaltyTier == null ? LoyaltyTier.NONE : loyaltyTier;
    }

    public String getFullName() { return fullName; }
    public String getDocumentNo() { return documentNo; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getPassengerType() { return passengerType; }
    public String getMilesCardNo() { return milesCardNo; }
    public LoyaltyTier getLoyaltyTier() { return loyaltyTier; }

    public double getPassengerTypeMultiplier() {
        return switch (passengerType) {
            case "CHD" -> 0.75;
            case "INF" -> 0.15;
            default -> 1.00;
        };
    }
}
