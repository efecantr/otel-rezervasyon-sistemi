package com.ekip11.otel.odeme;

import com.ekip11.otel.istisna.IsKuraliIstisnasi;

import java.util.concurrent.ThreadLocalRandom;

/** Concrete Strategy: Kredi kartı ile ödeme (16 haneli kart numarası, banka onay kodu simülasyonu). */
public class KrediKartiOdeme implements IOdemeStratejisi {

    @Override
    public String getAd() {
        return "Kredi Kartı";
    }

    @Override
    public String detayEtiketi() {
        return "Kart Numarası (16 hane)";
    }

    @Override
    public void detayDogrula(String detay) {
        String kart = temizle(detay);
        if (!kart.matches("\\d{16}")) {
            throw new IsKuraliIstisnasi("Kart numarası 16 haneli olmalıdır.");
        }
    }

    @Override
    public double tahsilEdilecekTutar(double tutar) {
        return tutar; // Kartta komisyon/indirim yok, tutarın tamamı çekilir.
    }

    @Override
    public String aciklamaOlustur(double tutar, double tahsilEdilen, String detay) {
        String kart = temizle(detay);
        int onayKodu = ThreadLocalRandom.current().nextInt(100000, 1000000);
        return "Kredi kartı **** " + kart.substring(12) + " ile tahsil edildi. Onay kodu: " + onayKodu;
    }

    private String temizle(String detay) {
        return detay == null ? "" : detay.replaceAll("[\\s-]", "");
    }

    @Override
    public String toString() {
        return getAd();
    }
}
