package com.ekip11.otel.dao;

import com.ekip11.otel.factory.OdaFactory;
import com.ekip11.otel.model.Oda;
import com.ekip11.otel.model.OdaDurumu;
import com.ekip11.otel.model.OdaTipi;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** "odalar" tablosu için CRUD işlemleri. Satırlar OdaFactory ile doğru alt sınıfa çevrilir. */
public class OdaDAO extends TemelDAO<Oda> {

    @Override
    protected Oda satirdanNesneye(ResultSet rs) throws SQLException {
        Oda oda = OdaFactory.odaOlustur(rs.getString("tip"));
        oda.setId(rs.getInt("id"));
        oda.setOdaNo(rs.getString("oda_no"));
        oda.setKapasite(rs.getInt("kapasite"));
        oda.setGecelikFiyat(rs.getDouble("gecelik_fiyat"));
        oda.setOzellikler(rs.getString("ozellikler"));
        oda.setDurum(OdaDurumu.valueOf(rs.getString("durum")));
        return oda;
    }

    public Oda ekle(Oda oda) {
        int id = ekleVeIdAl("INSERT INTO odalar (oda_no, tip, kapasite, gecelik_fiyat, ozellikler, durum) VALUES (?,?,?,?,?,?)",
                oda.getOdaNo(), oda.getTip().name(), oda.getKapasite(), oda.getGecelikFiyat(), oda.getOzellikler(),
                oda.getDurum().name());
        oda.setId(id);
        return oda;
    }

    public void guncelle(Oda oda) {
        guncelle("UPDATE odalar SET oda_no = ?, tip = ?, kapasite = ?, gecelik_fiyat = ?, ozellikler = ?, durum = ? WHERE id = ?",
                oda.getOdaNo(), oda.getTip().name(), oda.getKapasite(), oda.getGecelikFiyat(), oda.getOzellikler(),
                oda.getDurum().name(), oda.getId());
    }

    public void durumGuncelle(int odaId, OdaDurumu durum) {
        guncelle("UPDATE odalar SET durum = ? WHERE id = ?", durum.name(), odaId);
    }

    public void sil(int id) {
        guncelle("DELETE FROM odalar WHERE id = ?", id);
    }

    public Oda idIleBul(int id) {
        return tekil("SELECT * FROM odalar WHERE id = ?", id);
    }

    public Oda odaNoIleBul(String odaNo) {
        return tekil("SELECT * FROM odalar WHERE oda_no = ?", odaNo);
    }

    public List<Oda> tumu() {
        return liste("SELECT * FROM odalar ORDER BY oda_no");
    }

    /** Oda no (içerir), oda tipi ve en az kapasite kriterlerine göre arama. Null kriter atlanır. */
    public List<Oda> ara(String odaNo, OdaTipi tip, Integer minKapasite) {
        StringBuilder sql = new StringBuilder("SELECT * FROM odalar WHERE 1=1");
        List<Object> p = new ArrayList<>();
        if (odaNo != null && !odaNo.trim().isEmpty()) {
            sql.append(" AND oda_no LIKE ?");
            p.add("%" + odaNo.trim() + "%");
        }
        if (tip != null) {
            sql.append(" AND tip = ?");
            p.add(tip.name());
        }
        if (minKapasite != null) {
            sql.append(" AND kapasite >= ?");
            p.add(minKapasite);
        }
        sql.append(" ORDER BY oda_no");
        return liste(sql.toString(), p.toArray());
    }

    public Map<OdaDurumu, Integer> durumSayilari() {
        Map<OdaDurumu, Integer> sayilar = new EnumMap<>(OdaDurumu.class);
        for (OdaDurumu d : OdaDurumu.values()) {
            sayilar.put(d, sayi("SELECT COUNT(*) FROM odalar WHERE durum = ?", d.name()));
        }
        return sayilar;
    }
}
