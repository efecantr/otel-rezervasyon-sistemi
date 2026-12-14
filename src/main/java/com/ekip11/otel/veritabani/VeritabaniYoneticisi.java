package com.ekip11.otel.veritabani;

import com.ekip11.otel.istisna.VeriErisimIstisnasi;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * TASARIM DESENİ: SINGLETON
 *
 * Uygulamanın tamamı tek bir SQLite veritabanı dosyası (otel.db) ile çalışır.
 * Bağlantının açılması, foreign key desteğinin etkinleştirilmesi, tabloların
 * oluşturulması ve örnek verilerin yüklenmesi yalnızca BİR KEZ yapılmalıdır.
 *
 * Her DAO kendi "new Connection" nesnesini açsaydı; şema tekrar tekrar kontrol edilir,
 * aynı dosyaya birden fazla bağlantı açılır ve SQLite'ta "database is locked" hataları
 * oluşabilirdi. Singleton ile:
 *  - constructor private'tır, dışarıdan "new" ile nesne üretilemez,
 *  - tek örnek static alanda tutulur,
 *  - getInstance() ile her yerden aynı örneğe erişilir.
 */
public final class VeritabaniYoneticisi {

    private static final String VARSAYILAN_DOSYA = "otel.db";

    private static VeritabaniYoneticisi instance;

    private final Connection baglanti;
    private final String dosyaYolu;

    private VeritabaniYoneticisi() {
        // Test veya farklı ortam için: -Dotel.db=baska.db
        this.dosyaYolu = System.getProperty("otel.db", VARSAYILAN_DOSYA);
        try {
            Class.forName("org.sqlite.JDBC");
            this.baglanti = DriverManager.getConnection("jdbc:sqlite:" + dosyaYolu);
            try (Statement st = baglanti.createStatement()) {
                st.execute("PRAGMA foreign_keys = ON");
            }
            new SemaOlusturucu(baglanti).tablolariOlustur();
            new OrnekVeriYukleyici(baglanti).gerekirseYukle();
        } catch (ClassNotFoundException | SQLException e) {
            throw new VeriErisimIstisnasi("Veritabanı başlatılamadı: " + e.getMessage(), e);
        }
    }

    public static synchronized VeritabaniYoneticisi getInstance() {
        if (instance == null) {
            instance = new VeritabaniYoneticisi();
        }
        return instance;
    }

    public Connection getBaglanti() {
        return baglanti;
    }

    public String getDosyaYolu() {
        return dosyaYolu;
    }

    public synchronized void kapat() {
        try {
            if (!baglanti.isClosed()) {
                baglanti.close();
            }
        } catch (SQLException e) {
            System.err.println("Veritabanı kapatılırken hata: " + e.getMessage());
        }
    }
}
