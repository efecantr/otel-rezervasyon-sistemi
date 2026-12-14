package com.ekip11.otel.model;

/**
 * Odanın anlık (fiziksel/operasyonel) durumu.
 * Tarih bazlı müsaitlik ayrıca rezervasyon tarihleri üzerinden kontrol edilir;
 * "rezervasyonaAcik" false olan bir oda (Bakımda) hiçbir tarih için rezerve edilemez.
 */
public enum OdaDurumu {
    MUSAIT("Müsait", true),
    REZERVE("Rezerve", true),
    DOLU("Dolu", true),
    TEMIZLIKTE("Temizlikte", true),
    BAKIMDA("Bakımda", false);

    private final String ad;
    private final boolean rezervasyonaAcik;

    OdaDurumu(String ad, boolean rezervasyonaAcik) {
        this.ad = ad;
        this.rezervasyonaAcik = rezervasyonaAcik;
    }

    public String getAd() {
        return ad;
    }

    public boolean isRezervasyonaAcik() {
        return rezervasyonaAcik;
    }

    @Override
    public String toString() {
        return ad;
    }
}
