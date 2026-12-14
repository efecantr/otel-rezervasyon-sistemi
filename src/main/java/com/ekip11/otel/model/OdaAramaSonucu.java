package com.ekip11.otel.model;

/**
 * Müsait oda aramasında bir odanın, istenen tarih ve kişi sayısına göre uygunluk bilgisi.
 */
public class OdaAramaSonucu {

    private final Oda oda;
    private final boolean uygun;
    private final String uygunlukAciklamasi;
    private final long geceSayisi;
    private final double toplamTutar;

    public OdaAramaSonucu(Oda oda, boolean uygun, String uygunlukAciklamasi, long geceSayisi, double toplamTutar) {
        this.oda = oda;
        this.uygun = uygun;
        this.uygunlukAciklamasi = uygunlukAciklamasi;
        this.geceSayisi = geceSayisi;
        this.toplamTutar = toplamTutar;
    }

    public Oda getOda() {
        return oda;
    }

    public boolean isUygun() {
        return uygun;
    }

    public String getUygunlukAciklamasi() {
        return uygunlukAciklamasi;
    }

    public long getGeceSayisi() {
        return geceSayisi;
    }

    public double getToplamTutar() {
        return toplamTutar;
    }
}
