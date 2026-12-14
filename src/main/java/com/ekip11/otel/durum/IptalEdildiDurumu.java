package com.ekip11.otel.durum;

import com.ekip11.otel.istisna.IsKuraliIstisnasi;
import com.ekip11.otel.model.OdaDurumu;
import com.ekip11.otel.model.Rezervasyon;

/**
 * Rezervasyon iptal edilmiş. Son durumdur: check-in yapılamaz, tekrar iptal edilemez.
 * Odanın tarihlerini artık meşgul etmez (odayiMesgulEder = false), böylece
 * iptal edilen tarihler yeni rezervasyonlara açılır.
 */
public class IptalEdildiDurumu extends RezervasyonDurumu {

    public static final String KOD = "IPTAL_EDILDI";

    @Override
    public String getKod() {
        return KOD;
    }

    @Override
    public String getAd() {
        return "İptal Edildi";
    }

    @Override
    public void checkIn(Rezervasyon rezervasyon) {
        throw new IsKuraliIstisnasi("İptal edilmiş bir rezervasyon için check-in yapılamaz.");
    }

    @Override
    public void iptalEt(Rezervasyon rezervasyon) {
        throw new IsKuraliIstisnasi("Bu rezervasyon zaten iptal edilmiş.");
    }

    @Override
    public boolean odemeKaydiSilinebilir() {
        return true; // iptal sonrası iade için ödeme kaydı silinebilir
    }

    @Override
    public OdaDurumu odaDurumunuBelirle(OdaDurumu mevcut, boolean odadaBaskaAktifRezervasyonVar) {
        // Oda yalnızca bu rezervasyon yüzünden "Rezerve" görünüyorsa tekrar müsait olur.
        if (mevcut == OdaDurumu.REZERVE && !odadaBaskaAktifRezervasyonVar) {
            return OdaDurumu.MUSAIT;
        }
        return mevcut;
    }
}
