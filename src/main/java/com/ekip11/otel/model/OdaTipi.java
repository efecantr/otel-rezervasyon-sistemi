package com.ekip11.otel.model;

/** Otelde bulunan oda tipleri. Her tip için OdaFactory ayrı bir Oda alt sınıfı üretir. */
public enum OdaTipi {
    STANDART("Standart"),
    DELUXE("Deluxe"),
    SUIT("Suit");

    private final String ad;

    OdaTipi(String ad) {
        this.ad = ad;
    }

    public String getAd() {
        return ad;
    }

    @Override
    public String toString() {
        return ad;
    }
}
