package com.ekip11.otel.durum;

import com.ekip11.otel.istisna.IsKuraliIstisnasi;
import com.ekip11.otel.model.OdaDurumu;
import com.ekip11.otel.model.Rezervasyon;

/**
 * Konaklama bitmiş, check-out yapılmış (geçmiş konaklama).
 * Son durumdur: hiçbir geçişe izin vermez.
 */
public class TamamlandiDurumu extends RezervasyonDurumu {

    public static final String KOD = "TAMAMLANDI";

    @Override
    public String getKod() {
        return KOD;
    }

    @Override
    public String getAd() {
        return "Tamamlandı";
    }

    @Override
    public void iptalEt(Rezervasyon rezervasyon) {
        throw new IsKuraliIstisnasi("Tamamlanmış bir konaklama iptal edilemez.");
    }

    @Override
    public OdaDurumu odaDurumunuBelirle(OdaDurumu mevcut, boolean odadaBaskaAktifRezervasyonVar) {
        // Misafir çıktıktan sonra oda temizliğe alınır; personel temizlik bitince odayı açar.
        return OdaDurumu.TEMIZLIKTE;
    }
}
