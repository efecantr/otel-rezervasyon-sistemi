package com.ekip11.otel.gozlemci;

import com.ekip11.otel.dao.OdaDAO;
import com.ekip11.otel.dao.RezervasyonDAO;
import com.ekip11.otel.model.Oda;
import com.ekip11.otel.model.OdaDurumu;
import com.ekip11.otel.model.Rezervasyon;

/**
 * Concrete Observer: Rezervasyonun yeni durumunu odanın durumuna yansıtır.
 *  - rezervasyon oluşturuldu -> Müsait oda "Rezerve"
 *  - check-in                -> "Dolu"
 *  - check-out               -> "Temizlikte"
 *  - iptal                   -> başka aktif rezervasyon yoksa "Müsait"
 * Hangi durumun odaya nasıl yansıyacağı STATE nesnesinde (odaDurumunuBelirle) tanımlıdır;
 * bu gözlemci olay türüne göre if-else yazmaz.
 */
public class OdaDurumGozlemcisi implements IRezervasyonGozlemcisi {

    private final OdaDAO odaDAO;
    private final RezervasyonDAO rezervasyonDAO;

    public OdaDurumGozlemcisi(OdaDAO odaDAO, RezervasyonDAO rezervasyonDAO) {
        this.odaDAO = odaDAO;
        this.rezervasyonDAO = rezervasyonDAO;
    }

    @Override
    public void guncelle(RezervasyonOlayi olay) {
        Rezervasyon r = olay.getRezervasyon();
        Oda oda = odaDAO.idIleBul(r.getOdaId());
        if (oda == null) {
            return;
        }
        boolean baskaAktifVar = rezervasyonDAO.odadaBaskaAktifRezervasyonVarMi(oda.getId(), r.getId());
        OdaDurumu yeniDurum = r.getDurum().odaDurumunuBelirle(oda.getDurum(), baskaAktifVar);
        if (yeniDurum != oda.getDurum()) {
            odaDAO.durumGuncelle(oda.getId(), yeniDurum);
        }
    }
}
