package com.aeroops.model;

public class Ticket {
    private final String pnr;
    private final String eTicketNumber;
    private final String flightNumber;
    private final Passenger passenger;
    private final FarePackage farePackage;
    private String seatNumber;
    private int extraBaggageKg;
    private String baggageTagId;
    private final SsrCode ssrCode;
    private final double baseFare;
    private final double taxesAndFees;
    private double ancillaryFees;
    private final double discountAmount;
    private double totalPrice;
    private double refundedAmount;
    private final int milesEarned;
    private TicketStatus status;
    private final String createdAt;
    private String checkedInAt;
    private String boardedAt;
    private int boardingSequenceNo;
    private String boardingGroup;

    public Ticket(String pnr, String eTicketNumber, String flightNumber, Passenger passenger,
                  FarePackage farePackage, String seatNumber, int extraBaggageKg, String baggageTagId,
                  SsrCode ssrCode, double baseFare, double taxesAndFees, double ancillaryFees,
                  double discountAmount, double totalPrice, double refundedAmount, int milesEarned,
                  TicketStatus status, String createdAt, String checkedInAt, String boardedAt,
                  int boardingSequenceNo, String boardingGroup) {
        this.pnr = pnr;
        this.eTicketNumber = eTicketNumber;
        this.flightNumber = flightNumber;
        this.passenger = passenger;
        this.farePackage = farePackage;
        this.seatNumber = seatNumber;
        this.extraBaggageKg = extraBaggageKg;
        this.baggageTagId = baggageTagId == null ? "" : baggageTagId;
        this.ssrCode = ssrCode == null ? SsrCode.NONE : ssrCode;
        this.baseFare = baseFare;
        this.taxesAndFees = taxesAndFees;
        this.ancillaryFees = ancillaryFees;
        this.discountAmount = discountAmount;
        this.totalPrice = totalPrice;
        this.refundedAmount = refundedAmount;
        this.milesEarned = milesEarned;
        this.status = status;
        this.createdAt = createdAt;
        this.checkedInAt = checkedInAt == null ? "" : checkedInAt;
        this.boardedAt = boardedAt == null ? "" : boardedAt;
        this.boardingSequenceNo = boardingSequenceNo;
        this.boardingGroup = boardingGroup == null ? "" : boardingGroup;
    }

    public String getPnr() { return pnr; }
    public String getETicketNumber() { return eTicketNumber; }
    public String getFlightNumber() { return flightNumber; }
    public Passenger getPassenger() { return passenger; }
    public FarePackage getFarePackage() { return farePackage; }
    public String getSeatNumber() { return seatNumber; }
    public int getExtraBaggageKg() { return extraBaggageKg; }
    public String getBaggageTagId() { return baggageTagId; }
    public SsrCode getSsrCode() { return ssrCode; }
    public double getBaseFare() { return baseFare; }
    public double getTaxesAndFees() { return taxesAndFees; }
    public double getAncillaryFees() { return ancillaryFees; }
    public double getDiscountAmount() { return discountAmount; }
    public double getTotalPrice() { return totalPrice; }
    public double getRefundedAmount() { return refundedAmount; }
    public int getMilesEarned() { return milesEarned; }
    public TicketStatus getStatus() { return status; }
    public String getCreatedAt() { return createdAt; }
    public String getCheckedInAt() { return checkedInAt; }
    public String getBoardedAt() { return boardedAt; }
    public int getBoardingSequenceNo() { return boardingSequenceNo; }
    public String getBoardingGroup() { return boardingGroup; }

    public int getTotalBaggageAllowanceKg() {
        return farePackage.getIncludedBaggageKg() + extraBaggageKg;
    }

    public void setSeatNumber(String seatNumber) { this.seatNumber = seatNumber; }
    public void addExtraBaggage(int addKg, double fee) {
        this.extraBaggageKg += addKg;
        this.ancillaryFees += fee;
        this.totalPrice += fee;
    }
    public void setBaggageTagId(String baggageTagId) { this.baggageTagId = baggageTagId; }
    public void setStatus(TicketStatus status) { this.status = status; }
    public void setCheckedInAt(String checkedInAt) { this.checkedInAt = checkedInAt; }
    public void setBoardedAt(String boardedAt) { this.boardedAt = boardedAt; }
    public void setBoardingSequenceNo(int seq) { this.boardingSequenceNo = seq; }
    public void setBoardingGroup(String group) { this.boardingGroup = group; }
    public void setRefundedAmount(double refundedAmount) { this.refundedAmount = refundedAmount; }
}
