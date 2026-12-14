package com.ekip11.otel.veritabani;

import com.ekip11.otel.yardimci.SifreYardimcisi;
import com.ekip11.otel.yardimci.TarihYardimcisi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Veritabanı ilk kez oluşturulduğunda (kullanıcı tablosu boşsa) sunumda kullanılabilecek
 * örnek personel, müşteri, oda, rezervasyon ve ödeme kayıtlarını ekler.
 * Tarihler "bugün"e göre hesaplanır; böylece her an check-in / check-out denenebilir.
 *
 * Hazır hesaplar:
 *   Personel : P1001 veya personel@otel.com  / personel123
 *   Müdür    : P1002 veya mudur@otel.com     / mudur123
 *   Müşteri  : M1003 veya ali@ornek.com      / musteri123
 *   Müşteri  : M1004 veya zeynep@ornek.com   / musteri123
 *   Müşteri  : M1005 veya can@ornek.com      / musteri123
 */
class OrnekVeriYukleyici {

    private final Connection baglanti;

    OrnekVeriYukleyici(Connection baglanti) {
        this.baglanti = baglanti;
    }

    void gerekirseYukle() throws SQLException {
        try (Statement st = baglanti.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM kullanicilar")) {
            if (rs.next() && rs.getInt(1) > 0) {
                return; // Veri zaten var: kalıcı veriler korunur, tekrar yüklenmez.
            }
        }

        boolean eskiOtomatik = baglanti.getAutoCommit();
        baglanti.setAutoCommit(false);
        try {
            yukle();
            baglanti.commit();
        } catch (SQLException e) {
            baglanti.rollback();
            throw e;
        } finally {
            baglanti.setAutoCommit(eskiOtomatik);
        }
    }

    private void yukle() throws SQLException {
        LocalDate bugun = LocalDate.now();
        LocalDateTime simdi = LocalDateTime.now().withNano(0);

        int ayse = kullanici("P1001", "PERSONEL", "Ayşe", "Yılmaz", "personel@otel.com", "05321112233", "personel123", "Resepsiyon Görevlisi", bugun.minusMonths(6));
        int mehmet = kullanici("P1002", "PERSONEL", "Mehmet", "Demir", "mudur@otel.com", "05324445566", "mudur123", "Otel Müdürü", bugun.minusYears(2));
        int ali = kullanici("M1003", "MUSTERI", "Ali", "Kaya", "ali@ornek.com", "05051234567", "musteri123", null, bugun.minusMonths(2));
        int zeynep = kullanici("M1004", "MUSTERI", "Zeynep", "Çelik", "zeynep@ornek.com", "05069876543", "musteri123", null, bugun.minusMonths(1));
        int can = kullanici("M1005", "MUSTERI", "Can", "Arslan", "can@ornek.com", "05541239876", "musteri123", null, bugun.minusDays(15));

        int o101 = oda("101", "STANDART", 2, 1500, "Çift kişilik yatak, LED TV, Wi-Fi, duşakabin", "MUSAIT");
        int o102 = oda("102", "STANDART", 2, 1500, "İki tek kişilik yatak, LED TV, Wi-Fi, duşakabin", "REZERVE");
        int o103 = oda("103", "STANDART", 1, 1200, "Tek kişilik yatak, çalışma masası, Wi-Fi", "MUSAIT");
        oda("104", "STANDART", 2, 1500, "Çift kişilik yatak, LED TV, Wi-Fi (klima arızası)", "BAKIMDA");
        int o201 = oda("201", "DELUXE", 3, 2500, "Geniş çift kişilik yatak + çekyat, minibar, klima, şehir manzarası", "MUSAIT");
        int o202 = oda("202", "DELUXE", 2, 2300, "King size yatak, minibar, klima, balkon", "DOLU");
        oda("203", "DELUXE", 3, 2500, "Çift kişilik yatak + tek yatak, minibar, klima", "TEMIZLIKTE");
        int o301 = oda("301", "SUIT", 4, 4500, "Oturma salonu, jakuzi, deniz manzarası, minibar, kahve makinesi", "REZERVE");
        oda("302", "SUIT", 6, 6000, "İki yatak odası, salon, mutfak köşesi, deniz manzarası, jakuzi", "MUSAIT");

        // Geçmiş (tamamlanmış) konaklamalar
        int r1 = rezervasyon(ali, o201, bugun.minusDays(20), bugun.minusDays(17), 2, 7500, "TAMAMLANDI", ali,
                simdi.minusDays(30), simdi.minusDays(20).withHour(14), simdi.minusDays(17).withHour(11));
        odeme(r1, 7500, 7500, "Kredi Kartı", "Kredi kartı **** 4242 ile tahsil edildi. Onay kodu: 583920", simdi.minusDays(17).withHour(10), ayse);

        int r6 = rezervasyon(can, o103, bugun.minusDays(10), bugun.minusDays(8), 1, 2400, "TAMAMLANDI", mehmet,
                simdi.minusDays(12), simdi.minusDays(10).withHour(15), simdi.minusDays(8).withHour(11));
        odeme(r6, 2400, 2400, "Havale/EFT", "IBAN TR** **** **** 1234 hesabından havale. Referans: HV-208311", simdi.minusDays(11), mehmet);

        // Şu an konaklayan misafir (check-out denemesi için)
        int r3 = rezervasyon(zeynep, o202, bugun.minusDays(1), bugun.plusDays(2), 2, 6900, "GIRIS_YAPILDI", zeynep,
                simdi.minusDays(7), simdi.minusDays(1).withHour(14), null);
        odeme(r3, 2300, 2185, "Nakit", "Nakit ödeme (%5 nakit indirimi uygulandı)", simdi.minusDays(1).withHour(14), ayse);

        // Bugün giriş yapacak misafir (check-in denemesi için)
        rezervasyon(can, o102, bugun, bugun.plusDays(3), 2, 4500, "ONAYLANDI", ayse, simdi.minusDays(3), null, null);

        // İleri tarihli onaylı rezervasyon (müşteri iptal denemesi için)
        int r2 = rezervasyon(ali, o301, bugun.plusDays(10), bugun.plusDays(13), 3, 13500, "ONAYLANDI", ali,
                simdi.minusDays(2), null, null);

        // İptal edilmiş rezervasyon
        int r5 = rezervasyon(zeynep, o101, bugun.plusDays(5), bugun.plusDays(7), 2, 3000, "IPTAL_EDILDI", zeynep,
                simdi.minusDays(5), null, null);

        bildirim(ali, r1, "CHECK_OUT", "#" + r1 + " numaralı konaklamanız tamamlandı. Bizi tercih ettiğiniz için teşekkür ederiz.", simdi.minusDays(17), true);
        bildirim(ali, r2, "REZERVASYON_OLUSTURULDU", "#" + r2 + " numaralı rezervasyonunuz oluşturuldu: Oda 301, "
                + TarihYardimcisi.ekran(bugun.plusDays(10)) + " - " + TarihYardimcisi.ekran(bugun.plusDays(13)) + ".", simdi.minusDays(2), false);
        bildirim(zeynep, r5, "IPTAL", "#" + r5 + " numaralı rezervasyonunuz iptal edildi.", simdi.minusDays(4), true);
        bildirim(zeynep, r3, "CHECK_IN", "#" + r3 + " numaralı rezervasyonunuz için giriş yapıldı. Oda 202'de iyi konaklamalar dileriz.", simdi.minusDays(1), false);
    }

    private int kullanici(String no, String rol, String ad, String soyad, String eposta, String telefon,
                          String sifre, String gorev, LocalDate kayit) throws SQLException {
        return ekle("INSERT INTO kullanicilar (kullanici_no, rol, ad, soyad, eposta, telefon, sifre_hash, gorev, kayit_tarihi)"
                        + " VALUES (?,?,?,?,?,?,?,?,?)",
                no, rol, ad, soyad, eposta, telefon, SifreYardimcisi.hashle(sifre), gorev, TarihYardimcisi.dbTarih(kayit));
    }

    private int oda(String no, String tip, int kapasite, double fiyat, String ozellik, String durum) throws SQLException {
        return ekle("INSERT INTO odalar (oda_no, tip, kapasite, gecelik_fiyat, ozellikler, durum) VALUES (?,?,?,?,?,?)",
                no, tip, kapasite, fiyat, ozellik, durum);
    }

    private int rezervasyon(int musteri, int oda, LocalDate giris, LocalDate cikis, int kisi, double tutar, String durum,
                            int olusturan, LocalDateTime olusturma, LocalDateTime checkIn, LocalDateTime checkOut) throws SQLException {
        return ekle("INSERT INTO rezervasyonlar (musteri_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, toplam_tutar,"
                        + " durum, olusturan_id, olusturma_zamani, check_in_zamani, check_out_zamani) VALUES (?,?,?,?,?,?,?,?,?,?,?)",
                musteri, oda, TarihYardimcisi.dbTarih(giris), TarihYardimcisi.dbTarih(cikis), kisi, tutar, durum, olusturan,
                TarihYardimcisi.dbZaman(olusturma), TarihYardimcisi.dbZaman(checkIn), TarihYardimcisi.dbZaman(checkOut));
    }

    private void odeme(int rez, double tutar, double tahsil, String yontem, String aciklama, LocalDateTime zaman, int personel) throws SQLException {
        ekle("INSERT INTO odemeler (rezervasyon_id, tutar, tahsil_edilen, yontem, aciklama, odeme_zamani, personel_id) VALUES (?,?,?,?,?,?,?)",
                rez, tutar, tahsil, yontem, aciklama, TarihYardimcisi.dbZaman(zaman), personel);
    }

    private void bildirim(int kullanici, int rez, String olay, String mesaj, LocalDateTime zaman, boolean okundu) throws SQLException {
        ekle("INSERT INTO bildirimler (kullanici_id, rezervasyon_id, olay, mesaj, zaman, okundu) VALUES (?,?,?,?,?,?)",
                kullanici, rez, olay, mesaj, TarihYardimcisi.dbZaman(zaman), okundu ? 1 : 0);
    }

    private int ekle(String sql, Object... parametreler) throws SQLException {
        try (PreparedStatement ps = baglanti.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            for (int i = 0; i < parametreler.length; i++) {
                ps.setObject(i + 1, parametreler[i]);
            }
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }
}
