package com.aeroops.model;

public enum AircraftType {
    B737_800("Boeing 737-800", 3, 18, 12),
    A321_NEO("Airbus A321neo", 4, 22, 14),
    B787_9("Boeing 787-9 Dreamliner", 5, 24, 15),
    A350_900("Airbus A350-900", 6, 26, 16);

    private final String modelName;
    private final int businessRows;
    private final int economyRows;
    private final int exitRowNumber;

    AircraftType(String modelName, int businessRows, int economyRows, int exitRowNumber) {
        this.modelName = modelName;
        this.businessRows = businessRows;
        this.economyRows = economyRows;
        this.exitRowNumber = exitRowNumber;
    }

    public String getModelName() { return modelName; }
    public int getBusinessRows() { return businessRows; }
    public int getEconomyRows() { return economyRows; }
    public int getExitRowNumber() { return exitRowNumber; }
    public int getTotalSeats() { return (businessRows * 4) + (economyRows * 6); }
}
