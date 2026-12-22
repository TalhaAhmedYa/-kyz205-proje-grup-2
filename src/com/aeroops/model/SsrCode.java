package com.aeroops.model;

public enum SsrCode {
    NONE("Standart (Ek Talep Yok)", 0.0),
    WCHR("Tekerlekli Sandalye (WCHR)", 0.0),
    VGML("Vejetaryen Menü (VGML)", 150.0),
    GFML("Glutensiz Menü (GFML)", 0.0),
    CHML("Çocuk Menüsü (CHML)", 0.0),
    AVML("Özel Menü (AVML)", 150.0),
    UMNR("Refakatsiz Çocuk (UMNR)", 450.0),
    PETC("Kabin İçi Evcil Hayvan (PETC)", 850.0),
    EXST("Ekstra Koltuk (EXST)", 1200.0);

    private final String label;
    private final double extraFee;

    SsrCode(String label, double extraFee) {
        this.label = label;
        this.extraFee = extraFee;
    }

    public String getLabel() {
        return label;
    }

    public double getExtraFee() {
        return extraFee;
    }

    @Override
    public String toString() {
        return extraFee > 0 ? label + " (+" + (int) extraFee + " TL)" : label;
    }
}
