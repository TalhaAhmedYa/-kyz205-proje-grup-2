package com.aeroops.model;

public class Passenger {
    private final String fullName;
    private final String documentNo;
    private final String nationality;
    private final String passportExpiry; // YYYY-MM-DD
    private final String visaStatus;     // EXEMPT, VALID_VISA, VISA_REQUIRED, PENDING
    private final String email;
    private final String phone;
    private final String passengerType;
    private final String milesCardNo;
    private final LoyaltyTier loyaltyTier;

    public Passenger(String fullName, String documentNo, String email, String phone,
                     String passengerType, String milesCardNo, LoyaltyTier loyaltyTier) {
        this(fullName, documentNo, "TR", "2030-12-31", "EXEMPT", email, phone, passengerType, milesCardNo, loyaltyTier);
    }

    public Passenger(String fullName, String documentNo, String nationality, String passportExpiry, String visaStatus,
                     String email, String phone, String passengerType, String milesCardNo, LoyaltyTier loyaltyTier) {
        this.fullName = fullName.trim();
        this.documentNo = documentNo.trim().toUpperCase();
        this.nationality = (nationality == null || nationality.isBlank()) ? "TR" : nationality.trim().toUpperCase();
        this.passportExpiry = (passportExpiry == null || passportExpiry.isBlank()) ? "2030-12-31" : passportExpiry.trim();
        this.visaStatus = (visaStatus == null || visaStatus.isBlank()) ? "EXEMPT" : visaStatus.trim().toUpperCase();
        this.email = email == null ? "" : email.trim();
        this.phone = phone == null ? "" : phone.trim();
        this.passengerType = passengerType == null ? "ADT" : passengerType;
        this.milesCardNo = milesCardNo == null ? "" : milesCardNo.trim().toUpperCase();
        this.loyaltyTier = loyaltyTier == null ? LoyaltyTier.NONE : loyaltyTier;
    }

    public String getFullName() { return fullName; }
    public String getDocumentNo() { return documentNo; }
    public String getNationality() { return nationality; }
    public String getPassportExpiry() { return passportExpiry; }
    public String getVisaStatus() { return visaStatus; }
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
