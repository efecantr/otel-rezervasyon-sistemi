package com.ekip11.otel.durum;

import com.ekip11.otel.istisna.IsKuraliIstisnasi;
import com.ekip11.otel.model.OdaDurumu;
import com.ekip11.otel.model.Rezervasyon;

import java.time.LocalDateTime;

/**
 * Misafir otele giriş yapmış (konaklıyor).
 * Geçerli geçiş: check-out -> Tamamlandi. İptal edilemez, tekrar check-in yapılamaz.
 */
public class GirisYapildiDurumu extends RezervasyonDurumu {

    public static final String KOD = "GIRIS_YAPILDI";

    @Override
    public String getKod() {
        return KOD;
    }

    @Override
    public String getAd() {
        return "Konaklıyor";
    }

    @Override
    public void checkIn(Rezervasyon rezervasyon) {
        throw new IsKuraliIstisnasi("Bu rezervasyon için zaten check-in yapılmış.");
    }

    @Override
    public void checkOut(Rezervasyon rezervasyon) {
        rezervasyon.setCheckOutZamani(LocalDateTime.now().withNano(0));
        rezervasyon.setDurum(new TamamlandiDurumu());
    }

    @Override
    public void iptalEt(Rezervasyon rezervasyon) {
        throw new IsKuraliIstisnasi("Konaklaması başlamış bir rezervasyon iptal edilemez; check-out yapılmalıdır.");
    }

    @Override
    public boolean odemeKabulEder() {
        return true;
    }

    @Override
    public boolean odemeKaydiSilinebilir() {
        return true;
    }

    @Override
    public boolean odayiMesgulEder() {
        return true;
    }

    @Override
    public OdaDurumu odaDurumunuBelirle(OdaDurumu mevcut, boolean odadaBaskaAktifRezervasyonVar) {
        return OdaDurumu.DOLU;
    }
}
