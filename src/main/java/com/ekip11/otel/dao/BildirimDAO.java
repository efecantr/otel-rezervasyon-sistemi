package com.ekip11.otel.dao;

import com.ekip11.otel.model.Bildirim;
import com.ekip11.otel.yardimci.TarihYardimcisi;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/** "bildirimler" tablosu: Observer ile üretilen müşteri bildirimleri. */
public class BildirimDAO extends TemelDAO<Bildirim> {

    @Override
    protected Bildirim satirdanNesneye(ResultSet rs) throws SQLException {
        Bildirim b = new Bildirim();
        b.setId(rs.getInt("id"));
        b.setKullaniciId(rs.getInt("kullanici_id"));
        b.setRezervasyonId(nullOlabilirInt(rs, "rezervasyon_id"));
        b.setOlay(rs.getString("olay"));
        b.setMesaj(rs.getString("mesaj"));
        b.setZaman(TarihYardimcisi.dbZamanOku(rs.getString("zaman")));
        b.setOkundu(rs.getInt("okundu") == 1);
        return b;
    }

    public Bildirim ekle(Bildirim b) {
        int id = ekleVeIdAl("INSERT INTO bildirimler (kullanici_id, rezervasyon_id, olay, mesaj, zaman, okundu) VALUES (?,?,?,?,?,?)",
                b.getKullaniciId(), b.getRezervasyonId(), b.getOlay(), b.getMesaj(),
                TarihYardimcisi.dbZaman(b.getZaman()), b.isOkundu() ? 1 : 0);
        b.setId(id);
        return b;
    }

    public List<Bildirim> kullaniciyaGore(int kullaniciId) {
        return liste("SELECT * FROM bildirimler WHERE kullanici_id = ? ORDER BY zaman DESC, id DESC", kullaniciId);
    }

    public int okunmamisSayisi(int kullaniciId) {
        return sayi("SELECT COUNT(*) FROM bildirimler WHERE kullanici_id = ? AND okundu = 0", kullaniciId);
    }

    public void tumunuOkunduYap(int kullaniciId) {
        guncelle("UPDATE bildirimler SET okundu = 1 WHERE kullanici_id = ?", kullaniciId);
    }
}
