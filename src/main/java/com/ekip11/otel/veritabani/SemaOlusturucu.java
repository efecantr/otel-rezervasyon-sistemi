package com.ekip11.otel.veritabani;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * İlişkisel veritabanı şeması (ER modeli). Tablolar yoksa oluşturulur,
 * varsa dokunulmaz; böylece uygulama kapatılıp açıldığında veriler korunur.
 *
 * kullanicilar 1 --- N rezervasyonlar N --- 1 odalar
 * rezervasyonlar 1 --- N odemeler
 * kullanicilar 1 --- N bildirimler
 */
class SemaOlusturucu {

    private static final String[] TABLOLAR = {
            "CREATE TABLE IF NOT EXISTS kullanicilar ("
                    + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + " kullanici_no TEXT UNIQUE,"
                    + " rol TEXT NOT NULL CHECK (rol IN ('MUSTERI','PERSONEL')),"
                    + " ad TEXT NOT NULL,"
                    + " soyad TEXT NOT NULL,"
                    + " eposta TEXT NOT NULL UNIQUE,"
                    + " telefon TEXT NOT NULL,"
                    + " sifre_hash TEXT NOT NULL,"
                    + " gorev TEXT,"
                    + " kayit_tarihi TEXT NOT NULL)",

            "CREATE TABLE IF NOT EXISTS odalar ("
                    + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + " oda_no TEXT NOT NULL UNIQUE,"
                    + " tip TEXT NOT NULL CHECK (tip IN ('STANDART','DELUXE','SUIT')),"
                    + " kapasite INTEGER NOT NULL CHECK (kapasite > 0),"
                    + " gecelik_fiyat REAL NOT NULL CHECK (gecelik_fiyat > 0),"
                    + " ozellikler TEXT,"
                    + " durum TEXT NOT NULL DEFAULT 'MUSAIT')",

            "CREATE TABLE IF NOT EXISTS rezervasyonlar ("
                    + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + " musteri_id INTEGER NOT NULL REFERENCES kullanicilar(id) ON DELETE RESTRICT,"
                    + " oda_id INTEGER NOT NULL REFERENCES odalar(id) ON DELETE RESTRICT,"
                    + " giris_tarihi TEXT NOT NULL,"
                    + " cikis_tarihi TEXT NOT NULL,"
                    + " kisi_sayisi INTEGER NOT NULL CHECK (kisi_sayisi > 0),"
                    + " toplam_tutar REAL NOT NULL,"
                    + " durum TEXT NOT NULL,"
                    + " olusturan_id INTEGER REFERENCES kullanicilar(id) ON DELETE SET NULL,"
                    + " olusturma_zamani TEXT NOT NULL,"
                    + " check_in_zamani TEXT,"
                    + " check_out_zamani TEXT,"
                    + " CHECK (cikis_tarihi > giris_tarihi))",

            "CREATE TABLE IF NOT EXISTS odemeler ("
                    + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + " rezervasyon_id INTEGER NOT NULL REFERENCES rezervasyonlar(id) ON DELETE CASCADE,"
                    + " tutar REAL NOT NULL CHECK (tutar > 0),"
                    + " tahsil_edilen REAL NOT NULL,"
                    + " yontem TEXT NOT NULL,"
                    + " aciklama TEXT,"
                    + " odeme_zamani TEXT NOT NULL,"
                    + " personel_id INTEGER REFERENCES kullanicilar(id) ON DELETE SET NULL)",

            "CREATE TABLE IF NOT EXISTS bildirimler ("
                    + " id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + " kullanici_id INTEGER NOT NULL REFERENCES kullanicilar(id) ON DELETE CASCADE,"
                    + " rezervasyon_id INTEGER REFERENCES rezervasyonlar(id) ON DELETE SET NULL,"
                    + " olay TEXT NOT NULL,"
                    + " mesaj TEXT NOT NULL,"
                    + " zaman TEXT NOT NULL,"
                    + " okundu INTEGER NOT NULL DEFAULT 0)",

            "CREATE INDEX IF NOT EXISTS ix_rez_oda_tarih ON rezervasyonlar(oda_id, giris_tarihi, cikis_tarihi)",
            "CREATE INDEX IF NOT EXISTS ix_rez_musteri ON rezervasyonlar(musteri_id)",
            "CREATE INDEX IF NOT EXISTS ix_odeme_rez ON odemeler(rezervasyon_id)",
            "CREATE INDEX IF NOT EXISTS ix_bildirim_kullanici ON bildirimler(kullanici_id)"
    };

    private final Connection baglanti;

    SemaOlusturucu(Connection baglanti) {
        this.baglanti = baglanti;
    }

    void tablolariOlustur() throws SQLException {
        try (Statement st = baglanti.createStatement()) {
            for (String sql : TABLOLAR) {
                st.execute(sql);
            }
        }
    }
}
