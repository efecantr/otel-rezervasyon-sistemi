package com.ekip11.otel.odeme;

import com.ekip11.otel.istisna.IsKuraliIstisnasi;
import com.ekip11.otel.model.Kullanici;
import com.ekip11.otel.model.Odeme;
import com.ekip11.otel.model.Rezervasyon;

import java.time.LocalDateTime;

/**
 * TASARIM DESENİ: STRATEGY - Context
 *
 * Ödeme kaydını oluşturur ama yönteme özgü kuralları bilmez; bunları çalışma zamanında
 * kendisine verilen IOdemeStratejisi nesnesine devreder. Böylece
 * "if (yontem.equals("Nakit")) ... else if (yontem.equals("Kart")) ..." zinciri oluşmaz ve
 * yeni bir ödeme yöntemi eklemek için yalnızca yeni bir strateji sınıfı yazılır.
 */
public class OdemeIslemcisi {

    private IOdemeStratejisi strateji;

    public void setStrateji(IOdemeStratejisi strateji) {
        this.strateji = strateji;
    }

    public IOdemeStratejisi getStrateji() {
        return strateji;
    }

    public Odeme odemeOlustur(Rezervasyon rezervasyon, double tutar, String detay, Kullanici personel) {
        if (strateji == null) {
            throw new IsKuraliIstisnasi("Lütfen bir ödeme yöntemi seçiniz.");
        }
        strateji.detayDogrula(detay);
        double tahsil = strateji.tahsilEdilecekTutar(tutar);

        Odeme odeme = new Odeme();
        odeme.setRezervasyonId(rezervasyon.getId());
        odeme.setTutar(tutar);
        odeme.setTahsilEdilen(tahsil);
        odeme.setYontem(strateji.getAd());
        odeme.setAciklama(strateji.aciklamaOlustur(tutar, tahsil, detay));
        odeme.setOdemeZamani(LocalDateTime.now().withNano(0));
        odeme.setPersonelId(personel == null ? null : personel.getId());
        return odeme;
    }
}
