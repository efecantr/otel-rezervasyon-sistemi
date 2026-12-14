package com.ekip11.otel.gozlemci;

import com.ekip11.otel.dao.BildirimDAO;
import com.ekip11.otel.model.Bildirim;
import com.ekip11.otel.model.Rezervasyon;
import com.ekip11.otel.yardimci.TarihYardimcisi;

/**
 * Concrete Observer: Her rezervasyon olayında ilgili müşteriye bir bildirim kaydı oluşturur.
 * Müşteri, panelindeki "Bildirimlerim" sekmesinde personelin yaptığı işlemleri (check-in,
 * ödeme vb.) bu sayede görür.
 */
public class BildirimGozlemcisi implements IRezervasyonGozlemcisi {

    private final BildirimDAO bildirimDAO;

    public BildirimGozlemcisi(BildirimDAO bildirimDAO) {
        this.bildirimDAO = bildirimDAO;
    }

    @Override
    public void guncelle(RezervasyonOlayi olay) {
        Rezervasyon r = olay.getRezervasyon();
        String mesaj = String.format(olay.getTip().getMesajSablonu(),
                r.getId(),
                r.getOdaNo(),
                TarihYardimcisi.ekran(r.getGirisTarihi()),
                TarihYardimcisi.ekran(r.getCikisTarihi()),
                TarihYardimcisi.para(r.kalanTutar()));

        Bildirim b = new Bildirim();
        b.setKullaniciId(r.getMusteriId());
        b.setRezervasyonId(r.getId());
        b.setOlay(olay.getTip().name());
        b.setMesaj(mesaj);
        b.setZaman(olay.getZaman());
        b.setOkundu(false);
        bildirimDAO.ekle(b);
    }
}
