package com.aeroops.model;

public enum SsrCode {
    NONE("Standart (Yok)", 0.0),
    VGML("VGML - Vegan / Vejetaryen Menü", 0.0),
    GFML("GFML - Glutensiz Özel Menü", 0.0),
    CHML("CHML - Çocuk Menüsü", 0.0),
    WCHR("WCHR - Tekerlekli Sandalye Desteği", 0.0),
    UMNR("UMNR - Refakatsiz Çocuk Hizmeti", 750.0),
    PETC("PETC - Kabin İçi Evcil Hayvan (8 KG)", 1250.0);

    private final String description;
    private final double extraFee;

    SsrCode(String description, double extraFee) {
        this.description = description;
        this.extraFee = extraFee;
    }

    public String getDescription() { return description; }
    public double getExtraFee() { return extraFee; }

    @Override
    public String toString() {
        return extraFee > 0 ? description + " (+" + (int) extraFee + " TL)" : description;
    }
}
