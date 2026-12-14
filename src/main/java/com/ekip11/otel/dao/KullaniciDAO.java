package com.ekip11.otel.dao;

import com.ekip11.otel.factory.KullaniciFactory;
import com.ekip11.otel.model.Kullanici;
import com.ekip11.otel.model.Musteri;
import com.ekip11.otel.model.Personel;
import com.ekip11.otel.yardimci.TarihYardimcisi;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** "kullanicilar" tablosu için CRUD işlemleri. Satırlar KullaniciFactory ile nesneye çevrilir. */
public class KullaniciDAO extends TemelDAO<Kullanici> {

    @Override
    protected Kullanici satirdanNesneye(ResultSet rs) throws SQLException {
        Kullanici k = KullaniciFactory.kullaniciOlustur(rs.getString("rol"));
        k.setId(rs.getInt("id"));
        k.setKullaniciNo(rs.getString("kullanici_no"));
        k.setAd(rs.getString("ad"));
        k.setSoyad(rs.getString("soyad"));
        k.setEposta(rs.getString("eposta"));
        k.setTelefon(rs.getString("telefon"));
        k.setSifreHash(rs.getString("sifre_hash"));
        k.setKayitTarihi(TarihYardimcisi.dbTarihOku(rs.getString("kayit_tarihi")));
        if (k instanceof Personel) {
            ((Personel) k).setGorev(rs.getString("gorev"));
        }
        return k;
    }

    /** Kaydı ekler, veritabanı kimliğine göre müşteri/personel numarasını üretip yazar. */
    public Kullanici ekle(Kullanici k) {
        String gorev = k instanceof Personel ? ((Personel) k).getGorev() : null;
        int id = ekleVeIdAl("INSERT INTO kullanicilar (rol, ad, soyad, eposta, telefon, sifre_hash, gorev, kayit_tarihi)"
                        + " VALUES (?,?,?,?,?,?,?,?)",
                k.getRol(), k.getAd(), k.getSoyad(), k.getEposta(), k.getTelefon(), k.getSifreHash(), gorev,
                TarihYardimcisi.dbTarih(k.getKayitTarihi()));
        k.setId(id);
        k.setKullaniciNo(k.numaraUret());
        guncelle("UPDATE kullanicilar SET kullanici_no = ? WHERE id = ?", k.getKullaniciNo(), id);
        return k;
    }

    public Kullanici idIleBul(int id) {
        return tekil("SELECT * FROM kullanicilar WHERE id = ?", id);
    }

    /** Giriş için: e-posta veya müşteri/personel numarası ile arar. */
    public Kullanici kimlikIleBul(String kimlik) {
        return tekil("SELECT * FROM kullanicilar WHERE lower(eposta) = lower(?) OR upper(kullanici_no) = upper(?)",
                kimlik, kimlik);
    }

    public boolean epostaKullaniliyorMu(String eposta, int haricId) {
        return sayi("SELECT COUNT(*) FROM kullanicilar WHERE lower(eposta) = lower(?) AND id <> ?", eposta, haricId) > 0;
    }

    /** Ad, soyad, ad-soyad, telefon, müşteri no veya e-postaya göre müşteri arar. */
    public List<Musteri> musterileriAra(String metin) {
        String kalip = "%" + (metin == null ? "" : metin.trim()) + "%";
        List<Kullanici> sonuc = liste("SELECT * FROM kullanicilar WHERE rol = ? AND ("
                        + " ad LIKE ? OR soyad LIKE ? OR (ad || ' ' || soyad) LIKE ?"
                        + " OR telefon LIKE ? OR kullanici_no LIKE ? OR eposta LIKE ?)"
                        + " ORDER BY ad, soyad",
                Musteri.ROL, kalip, kalip, kalip, kalip, kalip, kalip);
        List<Musteri> musteriler = new ArrayList<>();
        for (Kullanici k : sonuc) {
            musteriler.add((Musteri) k);
        }
        return musteriler;
    }

    public void guncelle(Kullanici k) {
        String gorev = k instanceof Personel ? ((Personel) k).getGorev() : null;
        guncelle("UPDATE kullanicilar SET ad = ?, soyad = ?, eposta = ?, telefon = ?, gorev = ? WHERE id = ?",
                k.getAd(), k.getSoyad(), k.getEposta(), k.getTelefon(), gorev, k.getId());
    }

    public void sifreGuncelle(int id, String sifreHash) {
        guncelle("UPDATE kullanicilar SET sifre_hash = ? WHERE id = ?", sifreHash, id);
    }

    public void sil(int id) {
        guncelle("DELETE FROM kullanicilar WHERE id = ?", id);
    }
}
