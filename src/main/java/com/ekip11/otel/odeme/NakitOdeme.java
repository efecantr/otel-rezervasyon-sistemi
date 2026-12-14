package com.ekip11.otel.odeme;

/** Concrete Strategy: Nakit ödeme. Ek bilgi istemez, %5 nakit indirimi uygular. */
public class NakitOdeme implements IOdemeStratejisi {

    private static final double NAKIT_INDIRIM_ORANI = 0.05;

    @Override
    public String getAd() {
        return "Nakit";
    }

    @Override
    public String detayEtiketi() {
        return null;
    }

    @Override
    public void detayDogrula(String detay) {
        // Nakit ödemede doğrulanacak ek bilgi yoktur.
    }

    @Override
    public double tahsilEdilecekTutar(double tutar) {
        return Math.round(tutar * (1 - NAKIT_INDIRIM_ORANI) * 100.0) / 100.0;
    }

    @Override
    public String aciklamaOlustur(double tutar, double tahsilEdilen, String detay) {
        return "Nakit ödeme (%5 nakit indirimi uygulandı)";
    }

    @Override
    public String toString() {
        return getAd() + " (%5 indirim)";
    }
}
