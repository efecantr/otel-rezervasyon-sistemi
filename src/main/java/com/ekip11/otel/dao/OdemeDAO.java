package com.ekip11.otel.dao;

import com.ekip11.otel.model.Odeme;
import com.ekip11.otel.yardimci.TarihYardimcisi;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/** "odemeler" tablosu için CRUD işlemleri. */
public class OdemeDAO extends TemelDAO<Odeme> {

    private static final String TEMEL_SORGU =
            "SELECT p.*, k.ad || ' ' || k.soyad AS musteri_ad_soyad, o.oda_no,"
                    + " pk.ad || ' ' || pk.soyad AS personel_ad_soyad"
                    + " FROM odemeler p"
                    + " JOIN rezervasyonlar r ON r.id = p.rezervasyon_id"
                    + " JOIN kullanicilar k ON k.id = r.musteri_id"
                    + " JOIN odalar o ON o.id = r.oda_id"
                    + " LEFT JOIN kullanicilar pk ON pk.id = p.personel_id";

    @Override
    protected Odeme satirdanNesneye(ResultSet rs) throws SQLException {
        Odeme o = new Odeme();
        o.setId(rs.getInt("id"));
        o.setRezervasyonId(rs.getInt("rezervasyon_id"));
        o.setTutar(rs.getDouble("tutar"));
        o.setTahsilEdilen(rs.getDouble("tahsil_edilen"));
        o.setYontem(rs.getString("yontem"));
        o.setAciklama(rs.getString("aciklama"));
        o.setOdemeZamani(TarihYardimcisi.dbZamanOku(rs.getString("odeme_zamani")));
        o.setPersonelId(nullOlabilirInt(rs, "personel_id"));
        o.setMusteriAdSoyad(rs.getString("musteri_ad_soyad"));
        o.setOdaNo(rs.getString("oda_no"));
        o.setPersonelAdSoyad(rs.getString("personel_ad_soyad"));
        return o;
    }

    public Odeme ekle(Odeme o) {
        int id = ekleVeIdAl("INSERT INTO odemeler (rezervasyon_id, tutar, tahsil_edilen, yontem, aciklama, odeme_zamani, personel_id)"
                        + " VALUES (?,?,?,?,?,?,?)",
                o.getRezervasyonId(), o.getTutar(), o.getTahsilEdilen(), o.getYontem(), o.getAciklama(),
                TarihYardimcisi.dbZaman(o.getOdemeZamani()), o.getPersonelId());
        o.setId(id);
        return o;
    }

    public void sil(int id) {
        guncelle("DELETE FROM odemeler WHERE id = ?", id);
    }

    public Odeme idIleBul(int id) {
        return tekil(TEMEL_SORGU + " WHERE p.id = ?", id);
    }

    public List<Odeme> rezervasyonaGore(int rezervasyonId) {
        return liste(TEMEL_SORGU + " WHERE p.rezervasyon_id = ? ORDER BY p.odeme_zamani DESC", rezervasyonId);
    }

    public List<Odeme> musteriyeGore(int musteriId) {
        return liste(TEMEL_SORGU + " WHERE r.musteri_id = ? ORDER BY p.odeme_zamani DESC", musteriId);
    }

    /** Müşteri adı, oda no, yöntem veya rezervasyon no ile arama. */
    public List<Odeme> ara(String metin) {
        String kalip = "%" + (metin == null ? "" : metin.trim()) + "%";
        return liste(TEMEL_SORGU + " WHERE (k.ad || ' ' || k.soyad) LIKE ? OR o.oda_no LIKE ? OR p.yontem LIKE ?"
                + " OR CAST(p.rezervasyon_id AS TEXT) LIKE ? ORDER BY p.odeme_zamani DESC", kalip, kalip, kalip, kalip);
    }
}
