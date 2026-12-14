package com.ekip11.otel.dao;

import com.ekip11.otel.durum.GirisYapildiDurumu;
import com.ekip11.otel.durum.OnaylandiDurumu;
import com.ekip11.otel.durum.RezervasyonDurumu;
import com.ekip11.otel.model.OdaTipi;
import com.ekip11.otel.model.Rezervasyon;
import com.ekip11.otel.model.RezervasyonFiltresi;
import com.ekip11.otel.yardimci.TarihYardimcisi;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * "rezervasyonlar" tablosu için CRUD ve iş kuralı sorguları (tarih çakışması, aktif rezervasyon).
 * Durum sütunu RezervasyonDurumu.koddanOlustur ile State nesnesine çevrilir.
 */
public class RezervasyonDAO extends TemelDAO<Rezervasyon> {

    private static final String TEMEL_SORGU =
            "SELECT r.*, o.oda_no, o.tip AS oda_tipi,"
                    + " k.ad || ' ' || k.soyad AS musteri_ad_soyad, k.kullanici_no AS musteri_no,"
                    + " COALESCE((SELECT SUM(p.tutar) FROM odemeler p WHERE p.rezervasyon_id = r.id), 0) AS odenen"
                    + " FROM rezervasyonlar r"
                    + " JOIN odalar o ON o.id = r.oda_id"
                    + " JOIN kullanicilar k ON k.id = r.musteri_id";

    @Override
    protected Rezervasyon satirdanNesneye(ResultSet rs) throws SQLException {
        Rezervasyon r = new Rezervasyon();
        r.setId(rs.getInt("id"));
        r.setMusteriId(rs.getInt("musteri_id"));
        r.setOdaId(rs.getInt("oda_id"));
        r.setGirisTarihi(TarihYardimcisi.dbTarihOku(rs.getString("giris_tarihi")));
        r.setCikisTarihi(TarihYardimcisi.dbTarihOku(rs.getString("cikis_tarihi")));
        r.setKisiSayisi(rs.getInt("kisi_sayisi"));
        r.setToplamTutar(rs.getDouble("toplam_tutar"));
        r.setDurum(RezervasyonDurumu.koddanOlustur(rs.getString("durum")));
        r.setOlusturanId(nullOlabilirInt(rs, "olusturan_id"));
        r.setOlusturmaZamani(TarihYardimcisi.dbZamanOku(rs.getString("olusturma_zamani")));
        r.setCheckInZamani(TarihYardimcisi.dbZamanOku(rs.getString("check_in_zamani")));
        r.setCheckOutZamani(TarihYardimcisi.dbZamanOku(rs.getString("check_out_zamani")));
        r.setOdaNo(rs.getString("oda_no"));
        r.setOdaTipi(OdaTipi.valueOf(rs.getString("oda_tipi")));
        r.setMusteriAdSoyad(rs.getString("musteri_ad_soyad"));
        r.setMusteriNo(rs.getString("musteri_no"));
        r.setOdenenTutar(rs.getDouble("odenen"));
        return r;
    }

    public Rezervasyon ekle(Rezervasyon r) {
        int id = ekleVeIdAl("INSERT INTO rezervasyonlar (musteri_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi,"
                        + " toplam_tutar, durum, olusturan_id, olusturma_zamani) VALUES (?,?,?,?,?,?,?,?,?)",
                r.getMusteriId(), r.getOdaId(), TarihYardimcisi.dbTarih(r.getGirisTarihi()),
                TarihYardimcisi.dbTarih(r.getCikisTarihi()), r.getKisiSayisi(), r.getToplamTutar(),
                r.getDurum().getKod(), r.getOlusturanId(), TarihYardimcisi.dbZaman(r.getOlusturmaZamani()));
        r.setId(id);
        return r;
    }

    public void guncelle(Rezervasyon r) {
        guncelle("UPDATE rezervasyonlar SET oda_id = ?, giris_tarihi = ?, cikis_tarihi = ?, kisi_sayisi = ?,"
                        + " toplam_tutar = ?, durum = ?, check_in_zamani = ?, check_out_zamani = ? WHERE id = ?",
                r.getOdaId(), TarihYardimcisi.dbTarih(r.getGirisTarihi()), TarihYardimcisi.dbTarih(r.getCikisTarihi()),
                r.getKisiSayisi(), r.getToplamTutar(), r.getDurum().getKod(),
                TarihYardimcisi.dbZaman(r.getCheckInZamani()), TarihYardimcisi.dbZaman(r.getCheckOutZamani()), r.getId());
    }

    public Rezervasyon idIleBul(int id) {
        return tekil(TEMEL_SORGU + " WHERE r.id = ?", id);
    }

    public List<Rezervasyon> musteriyeGore(int musteriId) {
        return liste(TEMEL_SORGU + " WHERE r.musteri_id = ? ORDER BY r.giris_tarihi DESC", musteriId);
    }

    public List<Rezervasyon> musteriyeVeDurumaGore(int musteriId, String durumKodu) {
        return liste(TEMEL_SORGU + " WHERE r.musteri_id = ? AND r.durum = ? ORDER BY r.giris_tarihi DESC",
                musteriId, durumKodu);
    }

    /** Personel ekranı: tarih aralığı, müşteri, oda no, oda tipi ve durum filtreleri. */
    public List<Rezervasyon> filtrele(RezervasyonFiltresi f) {
        StringBuilder sql = new StringBuilder(TEMEL_SORGU + " WHERE 1=1");
        List<Object> p = new ArrayList<>();
        if (f.getBaslangic() != null) {           // konaklaması aralıkla kesişenler
            sql.append(" AND r.cikis_tarihi > ?");
            p.add(TarihYardimcisi.dbTarih(f.getBaslangic()));
        }
        if (f.getBitis() != null) {
            sql.append(" AND r.giris_tarihi <= ?");
            p.add(TarihYardimcisi.dbTarih(f.getBitis()));
        }
        if (f.getMusteriMetni() != null && !f.getMusteriMetni().trim().isEmpty()) {
            String kalip = "%" + f.getMusteriMetni().trim() + "%";
            sql.append(" AND (k.ad LIKE ? OR k.soyad LIKE ? OR (k.ad || ' ' || k.soyad) LIKE ? OR k.kullanici_no LIKE ?)");
            p.add(kalip);
            p.add(kalip);
            p.add(kalip);
            p.add(kalip);
        }
        if (f.getOdaNo() != null && !f.getOdaNo().trim().isEmpty()) {
            sql.append(" AND o.oda_no LIKE ?");
            p.add("%" + f.getOdaNo().trim() + "%");
        }
        if (f.getOdaTipi() != null) {
            sql.append(" AND o.tip = ?");
            p.add(f.getOdaTipi().name());
        }
        if (f.getDurumKodu() != null) {
            sql.append(" AND r.durum = ?");
            p.add(f.getDurumKodu());
        }
        if (f.getMusteriId() != null) {
            sql.append(" AND r.musteri_id = ?");
            p.add(f.getMusteriId());
        }
        sql.append(" ORDER BY r.giris_tarihi DESC, r.id DESC");
        return liste(sql.toString(), p.toArray());
    }

    /**
     * İş kuralı: Aynı oda için tarih aralıkları çakışan aktif rezervasyon var mı?
     * İki aralık [g1,c1) ve [g2,c2) şu koşulda çakışır: g1 < c2 VE c1 > g2.
     * (Bir misafirin çıkış günü, diğerinin giriş günü olabilir.)
     */
    public boolean cakismaVarMi(int odaId, LocalDate giris, LocalDate cikis, int haricRezervasyonId) {
        List<String> aktif = RezervasyonDurumu.aktifDurumKodlari();
        List<Object> p = new ArrayList<>();
        p.add(odaId);
        p.add(haricRezervasyonId);
        p.addAll(aktif);
        p.add(TarihYardimcisi.dbTarih(cikis));
        p.add(TarihYardimcisi.dbTarih(giris));
        return sayi("SELECT COUNT(*) FROM rezervasyonlar WHERE oda_id = ? AND id <> ?"
                + " AND durum IN (" + yerTutucular(aktif.size()) + ")"
                + " AND giris_tarihi < ? AND cikis_tarihi > ?", p.toArray()) > 0;
    }

    /** Verilen tarih aralığında aktif rezervasyonu bulunan (dolu) odaların kimlikleri. */
    public Set<Integer> cakisanOdaIdleri(LocalDate giris, LocalDate cikis) {
        List<String> aktif = RezervasyonDurumu.aktifDurumKodlari();
        List<Object> p = new ArrayList<>(aktif);
        p.add(TarihYardimcisi.dbTarih(cikis));
        p.add(TarihYardimcisi.dbTarih(giris));
        List<Rezervasyon> cakisanlar = liste(TEMEL_SORGU + " WHERE r.durum IN (" + yerTutucular(aktif.size()) + ")"
                + " AND r.giris_tarihi < ? AND r.cikis_tarihi > ?", p.toArray());
        Set<Integer> idler = new HashSet<>();
        for (Rezervasyon r : cakisanlar) {
            idler.add(r.getOdaId());
        }
        return idler;
    }

    public boolean odadaBaskaAktifRezervasyonVarMi(int odaId, int haricRezervasyonId) {
        List<String> aktif = RezervasyonDurumu.aktifDurumKodlari();
        List<Object> p = new ArrayList<>();
        p.add(odaId);
        p.add(haricRezervasyonId);
        p.addAll(aktif);
        return sayi("SELECT COUNT(*) FROM rezervasyonlar WHERE oda_id = ? AND id <> ? AND durum IN ("
                + yerTutucular(aktif.size()) + ")", p.toArray()) > 0;
    }

    /** Odada şu an konaklayan (check-in yapmış) başka bir misafir var mı? */
    public boolean odadaKonaklayanVarMi(int odaId, int haricRezervasyonId) {
        return sayi("SELECT COUNT(*) FROM rezervasyonlar WHERE oda_id = ? AND id <> ? AND durum = ?",
                odaId, haricRezervasyonId, GirisYapildiDurumu.KOD) > 0;
    }

    public int odayaAitRezervasyonSayisi(int odaId) {
        return sayi("SELECT COUNT(*) FROM rezervasyonlar WHERE oda_id = ?", odaId);
    }

    public int musteriyeAitRezervasyonSayisi(int musteriId) {
        return sayi("SELECT COUNT(*) FROM rezervasyonlar WHERE musteri_id = ?", musteriId);
    }

    public int bugunGirisBekleyenSayisi() {
        return sayi("SELECT COUNT(*) FROM rezervasyonlar WHERE durum = ? AND giris_tarihi <= ? AND cikis_tarihi > ?",
                OnaylandiDurumu.KOD, TarihYardimcisi.dbTarih(LocalDate.now()), TarihYardimcisi.dbTarih(LocalDate.now()));
    }

    public int bugunCikisBekleyenSayisi() {
        return sayi("SELECT COUNT(*) FROM rezervasyonlar WHERE durum = ? AND cikis_tarihi <= ?",
                GirisYapildiDurumu.KOD, TarihYardimcisi.dbTarih(LocalDate.now()));
    }
}
