package com.ekip11.otel.durum;

import com.ekip11.otel.istisna.IsKuraliIstisnasi;
import com.ekip11.otel.model.OdaDurumu;
import com.ekip11.otel.model.Rezervasyon;

import java.time.LocalDateTime;

/**
 * Rezervasyon oluşturulmuş, misafir henüz gelmemiş.
 * Geçerli geçişler: check-in -> GirisYapildi, iptal -> IptalEdildi.
 */
public class OnaylandiDurumu extends RezervasyonDurumu {

    public static final String KOD = "ONAYLANDI";

    @Override
    public String getKod() {
        return KOD;
    }

    @Override
    public String getAd() {
        return "Onaylandı";
    }

    @Override
    public void checkIn(Rezervasyon rezervasyon) {
        rezervasyon.setCheckInZamani(LocalDateTime.now().withNano(0));
        rezervasyon.setDurum(new GirisYapildiDurumu());
    }

    @Override
    public void checkOut(Rezervasyon rezervasyon) {
        throw new IsKuraliIstisnasi("Check-in yapılmamış bir rezervasyon için check-out yapılamaz.");
    }

    @Override
    public void iptalEt(Rezervasyon rezervasyon) {
        rezervasyon.setDurum(new IptalEdildiDurumu());
    }

    @Override
    public void guncellemeyiDogrula() {
        // Onaylı (henüz başlamamış) rezervasyon güncellenebilir.
    }

    @Override
    public boolean odemeKabulEder() {
        return true; // ön ödeme alınabilir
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
        // Boş bir oda ileri tarihli onaylı rezervasyon alınca "Rezerve" görünür;
        // dolu/temizlikte/bakımda olan odanın fiziksel durumu değiştirilmez.
        return mevcut == OdaDurumu.MUSAIT ? OdaDurumu.REZERVE : mevcut;
    }
}
