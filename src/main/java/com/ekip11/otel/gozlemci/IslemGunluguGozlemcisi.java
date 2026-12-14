package com.ekip11.otel.gozlemci;

import com.ekip11.otel.model.Rezervasyon;
import com.ekip11.otel.yardimci.TarihYardimcisi;

/**
 * Concrete Observer: Tüm rezervasyon olaylarını konsola işlem günlüğü (log) olarak yazar.
 */
public class IslemGunluguGozlemcisi implements IRezervasyonGozlemcisi {

    @Override
    public void guncelle(RezervasyonOlayi olay) {
        Rezervasyon r = olay.getRezervasyon();
        String islemYapan = olay.getIslemYapan() == null ? "Sistem" : olay.getIslemYapan().getAdSoyad();
        System.out.println("[" + TarihYardimcisi.ekran(olay.getZaman()) + "] "
                + olay.getTip().getAd() + " | Rezervasyon #" + r.getId()
                + " | Oda " + r.getOdaNo()
                + " | Durum: " + r.getDurum().getAd()
                + " | İşlemi yapan: " + islemYapan);
    }
}
