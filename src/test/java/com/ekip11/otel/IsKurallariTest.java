package com.ekip11.otel;

import com.ekip11.otel.durum.GirisYapildiDurumu;
import com.ekip11.otel.durum.IptalEdildiDurumu;
import com.ekip11.otel.durum.OnaylandiDurumu;
import com.ekip11.otel.durum.TamamlandiDurumu;
import com.ekip11.otel.factory.KullaniciFactory;
import com.ekip11.otel.factory.OdaFactory;
import com.ekip11.otel.istisna.IsKuraliIstisnasi;
import com.ekip11.otel.istisna.YetkisizIslemIstisnasi;
import com.ekip11.otel.model.DeluxeOda;
import com.ekip11.otel.model.Musteri;
import com.ekip11.otel.model.Oda;
import com.ekip11.otel.model.OdaAramaSonucu;
import com.ekip11.otel.model.OdaDurumu;
import com.ekip11.otel.model.OdaTipi;
import com.ekip11.otel.model.Odeme;
import com.ekip11.otel.model.Personel;
import com.ekip11.otel.model.Rezervasyon;
import com.ekip11.otel.model.StandartOda;
import com.ekip11.otel.model.SuitOda;
import com.ekip11.otel.odeme.HavaleOdeme;
import com.ekip11.otel.odeme.KrediKartiOdeme;
import com.ekip11.otel.odeme.NakitOdeme;
import com.ekip11.otel.servis.OtelYonetimFacade;
import com.ekip11.otel.veritabani.VeritabaniYoneticisi;
import org.junit.BeforeClass;
import org.junit.Test;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * PRJ-4 iş kuralları ve tasarım desenlerinin otomatik testleri.
 * Ayrı bir test veritabanı (target/test-otel.db) kullanılır; gerçek otel.db etkilenmez.
 */
public class IsKurallariTest {

    private static final String TEST_DB = "target/test-otel.db";
    private static OtelYonetimFacade facade;
    private static int odaSayaci = 900;

    private static final LocalDate BUGUN = LocalDate.now();

    @BeforeClass
    public static void hazirla() {
        new File(TEST_DB).delete();
        System.setProperty("otel.db", TEST_DB);
        facade = new OtelYonetimFacade();
    }

    // ------------------------------------------------------------------ yardımcılar

    private static void personelGirisi() {
        facade.girisYap("P1001", "personel123");
    }

    private static void musteriGirisi() {
        facade.girisYap("ali@ornek.com", "musteri123");
    }

    private static Oda yeniOda(OdaTipi tip, int kapasite, double fiyat) {
        personelGirisi();
        return facade.odaEkle(String.valueOf(odaSayaci++), tip, kapasite, fiyat, null);
    }

    private static int musteriId(String kimlik) {
        facade.girisYap(kimlik, "musteri123");
        return facade.getAktifKullanici().getId();
    }

    private static void beklenenHata(Class<? extends RuntimeException> tur, Runnable islem) {
        try {
            islem.run();
            fail(tur.getSimpleName() + " bekleniyordu");
        } catch (RuntimeException e) {
            assertTrue("Beklenen: " + tur.getSimpleName() + ", gelen: " + e, tur.isInstance(e));
        }
    }

    // ------------------------------------------------------------------ Singleton & Factory

    @Test
    public void singleton_herZamanAyniOrnek() {
        assertSame(VeritabaniYoneticisi.getInstance(), VeritabaniYoneticisi.getInstance());
        assertSame(VeritabaniYoneticisi.getInstance().getBaglanti(), VeritabaniYoneticisi.getInstance().getBaglanti());
    }

    @Test
    public void factory_tipeGoreDogruAltSinifiUretir() {
        assertTrue(OdaFactory.odaOlustur("STANDART") instanceof StandartOda);
        assertTrue(OdaFactory.odaOlustur("deluxe") instanceof DeluxeOda);
        assertTrue(OdaFactory.odaOlustur(OdaTipi.SUIT) instanceof SuitOda);
        assertTrue(KullaniciFactory.kullaniciOlustur("MUSTERI") instanceof Musteri);
        assertTrue(KullaniciFactory.kullaniciOlustur("PERSONEL") instanceof Personel);
        beklenenHata(IllegalArgumentException.class, () -> OdaFactory.odaOlustur("KRAL_DAIRESI"));
    }

    @Test
    public void abstractOda_tipeGoreAzamiKapasiteUygulanir() {
        personelGirisi();
        beklenenHata(IsKuraliIstisnasi.class, () -> facade.odaEkle("X1", OdaTipi.STANDART, 4, 1000, null));
        Oda suit = yeniOda(OdaTipi.SUIT, 6, 5000);
        assertEquals(OdaTipi.SUIT, suit.getTip());
        assertEquals(new SuitOda().varsayilanOzellikler(), suit.getOzellikler());
    }

    // ------------------------------------------------------------------ Rezervasyon kuralları

    @Test
    public void tutar_geceSayisiCarpiGecelikFiyat() {
        Oda oda = yeniOda(OdaTipi.DELUXE, 3, 2000);
        musteriGirisi();
        Rezervasyon r = facade.rezervasyonOlustur(oda.getId(), BUGUN.plusDays(40), BUGUN.plusDays(43), 2);
        assertEquals(3, r.geceSayisi());
        assertEquals(6000.0, r.getToplamTutar(), 0.001);
        assertEquals(OnaylandiDurumu.KOD, r.getDurum().getKod());
    }

    @Test
    public void tarih_cikisGiristenSonraOlmali_veGecmisOlamaz() {
        Oda oda = yeniOda(OdaTipi.STANDART, 2, 1000);
        musteriGirisi();
        beklenenHata(IsKuraliIstisnasi.class, () -> facade.rezervasyonOlustur(oda.getId(), BUGUN.plusDays(5), BUGUN.plusDays(5), 1));
        beklenenHata(IsKuraliIstisnasi.class, () -> facade.rezervasyonOlustur(oda.getId(), BUGUN.plusDays(5), BUGUN.plusDays(3), 1));
        beklenenHata(IsKuraliIstisnasi.class, () -> facade.rezervasyonOlustur(oda.getId(), BUGUN.minusDays(2), BUGUN.plusDays(1), 1));
    }

    @Test
    public void kapasite_asilamaz() {
        Oda oda = yeniOda(OdaTipi.STANDART, 2, 1000);
        musteriGirisi();
        beklenenHata(IsKuraliIstisnasi.class, () -> facade.rezervasyonOlustur(oda.getId(), BUGUN.plusDays(1), BUGUN.plusDays(2), 3));
    }

    @Test
    public void tarihCakismasi_engellenir_cikisGunuYeniGirisOlabilir() {
        Oda oda = yeniOda(OdaTipi.STANDART, 2, 1000);
        musteriGirisi();
        facade.rezervasyonOlustur(oda.getId(), BUGUN.plusDays(20), BUGUN.plusDays(23), 2);
        beklenenHata(IsKuraliIstisnasi.class, () -> facade.rezervasyonOlustur(oda.getId(), BUGUN.plusDays(22), BUGUN.plusDays(25), 1));
        beklenenHata(IsKuraliIstisnasi.class, () -> facade.rezervasyonOlustur(oda.getId(), BUGUN.plusDays(18), BUGUN.plusDays(30), 1));
        Rezervasyon ardisik = facade.rezervasyonOlustur(oda.getId(), BUGUN.plusDays(23), BUGUN.plusDays(25), 1);
        assertTrue(ardisik.getId() > 0);

        List<OdaAramaSonucu> sonuc = facade.musaitOdaAra(BUGUN.plusDays(21), BUGUN.plusDays(22), 1, OdaTipi.STANDART);
        for (OdaAramaSonucu s : sonuc) {
            if (s.getOda().getId() == oda.getId()) {
                assertFalse("Dolu oda müsait görünmemeli", s.isUygun());
            }
        }
    }

    @Test
    public void bakimdakiOda_rezerveEdilemez() {
        Oda oda = yeniOda(OdaTipi.STANDART, 2, 1000);
        personelGirisi();
        facade.odaDurumuDegistir(oda.getId(), OdaDurumu.BAKIMDA);
        musteriGirisi();
        beklenenHata(IsKuraliIstisnasi.class, () -> facade.rezervasyonOlustur(oda.getId(), BUGUN.plusDays(1), BUGUN.plusDays(2), 1));
    }

    // ------------------------------------------------------------------ State + Observer

    @Test
    public void yasamDongusu_checkIn_odeme_checkOut_odaDurumlari() {
        Oda oda = yeniOda(OdaTipi.DELUXE, 3, 2500);
        int musteri = musteriId("zeynep@ornek.com");
        personelGirisi();
        Rezervasyon r = facade.musteriAdinaRezervasyonOlustur(musteri, oda.getId(), BUGUN, BUGUN.plusDays(2), 2);
        assertEquals(OdaDurumu.REZERVE, facade.odaGetir(oda.getId()).getDurum()); // Observer

        facade.checkIn(r.getId());
        assertEquals(GirisYapildiDurumu.KOD, facade.rezervasyonDetayi(r.getId()).getDurum().getKod());
        assertEquals(OdaDurumu.DOLU, facade.odaGetir(oda.getId()).getDurum());

        // State: tekrar check-in ve iptal geçersiz
        beklenenHata(IsKuraliIstisnasi.class, () -> facade.checkIn(r.getId()));
        beklenenHata(IsKuraliIstisnasi.class, () -> facade.rezervasyonIptal(r.getId()));
        // Ödeme tamamlanmadan check-out yapılamaz
        beklenenHata(IsKuraliIstisnasi.class, () -> facade.checkOut(r.getId()));

        facade.odemeAl(r.getId(), 5000, new KrediKartiOdeme(), "4242 4242 4242 4242");
        facade.checkOut(r.getId());
        assertEquals(TamamlandiDurumu.KOD, facade.rezervasyonDetayi(r.getId()).getDurum().getKod());
        assertEquals(OdaDurumu.TEMIZLIKTE, facade.odaGetir(oda.getId()).getDurum());

        // Tamamlanmış rezervasyon iptal edilemez, ödeme alınamaz
        beklenenHata(IsKuraliIstisnasi.class, () -> facade.rezervasyonIptal(r.getId()));
        beklenenHata(IsKuraliIstisnasi.class, () -> facade.odemeAl(r.getId(), 10, new NakitOdeme(), null));

        // Temizlik bitince oda tekrar müsait
        assertEquals(OdaDurumu.MUSAIT, facade.odaDurumuDegistir(oda.getId(), OdaDurumu.MUSAIT));
    }

    @Test
    public void iptal_odayiMusaitYapar_veTarihleriSerbestBirakir() {
        Oda oda = yeniOda(OdaTipi.STANDART, 2, 1200);
        musteriGirisi();
        Rezervasyon r = facade.rezervasyonOlustur(oda.getId(), BUGUN.plusDays(10), BUGUN.plusDays(12), 2);
        assertEquals(OdaDurumu.REZERVE, facade.odaGetir(oda.getId()).getDurum());

        facade.rezervasyonIptal(r.getId());
        assertEquals(IptalEdildiDurumu.KOD, facade.rezervasyonDetayi(r.getId()).getDurum().getKod());
        assertEquals(OdaDurumu.MUSAIT, facade.odaGetir(oda.getId()).getDurum());
        // İptal edilen rezervasyonda tahsil edilecek borç kalmaz
        assertEquals(0, facade.rezervasyonDetayi(r.getId()).kalanTutar(), 0.001);
        assertEquals("—", facade.rezervasyonDetayi(r.getId()).odemeDurumu());

        // İptal edilen rezervasyona check-in yapılamaz
        personelGirisi();
        beklenenHata(IsKuraliIstisnasi.class, () -> facade.checkIn(r.getId()));

        // Aynı tarihler tekrar rezerve edilebilir
        musteriGirisi();
        assertTrue(facade.rezervasyonOlustur(oda.getId(), BUGUN.plusDays(10), BUGUN.plusDays(12), 2).getId() > 0);
    }

    @Test
    public void checkIn_girisTarihiGelmedenYapilamaz() {
        Oda oda = yeniOda(OdaTipi.STANDART, 2, 1000);
        musteriGirisi();
        Rezervasyon r = facade.rezervasyonOlustur(oda.getId(), BUGUN.plusDays(3), BUGUN.plusDays(4), 1);
        personelGirisi();
        beklenenHata(IsKuraliIstisnasi.class, () -> facade.checkIn(r.getId()));
        assertEquals(OnaylandiDurumu.KOD, facade.rezervasyonDetayi(r.getId()).getDurum().getKod());
    }

    @Test
    public void observer_musteriyeBildirimUretir() {
        Oda oda = yeniOda(OdaTipi.STANDART, 2, 1000);
        musteriGirisi();
        int once = facade.bildirimlerim().size();
        facade.rezervasyonOlustur(oda.getId(), BUGUN.plusDays(50), BUGUN.plusDays(51), 1);
        assertEquals(once + 1, facade.bildirimlerim().size());
        assertTrue(facade.bildirimlerim().get(0).getMesaj().contains("oluşturuldu"));
    }

    @Test
    public void rezervasyonGuncelleme_kurallarYenidenUygulanir() {
        Oda oda1 = yeniOda(OdaTipi.STANDART, 2, 1000);
        Oda oda2 = yeniOda(OdaTipi.DELUXE, 3, 2000);
        int musteri = musteriId("can@ornek.com");
        personelGirisi();
        Rezervasyon a = facade.musteriAdinaRezervasyonOlustur(musteri, oda1.getId(), BUGUN.plusDays(30), BUGUN.plusDays(32), 2);
        Rezervasyon b = facade.musteriAdinaRezervasyonOlustur(musteri, oda2.getId(), BUGUN.plusDays(30), BUGUN.plusDays(32), 2);
        // b'yi a ile çakışacak şekilde oda1'e taşımak engellenir
        beklenenHata(IsKuraliIstisnasi.class, () -> facade.rezervasyonGuncelle(b.getId(), oda1.getId(), BUGUN.plusDays(31), BUGUN.plusDays(33), 2));
        // a'yı oda2'nin boş tarihlerine taşımak: tutar yeniden hesaplanır, eski oda müsait olur
        Rezervasyon guncel = facade.rezervasyonGuncelle(a.getId(), oda2.getId(), BUGUN.plusDays(35), BUGUN.plusDays(38), 3);
        assertEquals(6000.0, guncel.getToplamTutar(), 0.001);
        assertEquals(OdaDurumu.MUSAIT, facade.odaGetir(oda1.getId()).getDurum());
    }

    // ------------------------------------------------------------------ Strategy

    @Test
    public void strategy_odemeYontemleriFarkliKurallarUygular() {
        Oda oda = yeniOda(OdaTipi.STANDART, 2, 1000);
        int musteri = musteriId("can@ornek.com");
        personelGirisi();
        Rezervasyon r = facade.musteriAdinaRezervasyonOlustur(musteri, oda.getId(), BUGUN.plusDays(60), BUGUN.plusDays(62), 1);

        Odeme nakit = facade.odemeAl(r.getId(), 1000, new NakitOdeme(), null);
        assertEquals(1000.0, nakit.getTutar(), 0.001);
        assertEquals(950.0, nakit.getTahsilEdilen(), 0.001); // %5 nakit indirimi

        beklenenHata(IsKuraliIstisnasi.class, () -> facade.odemeAl(r.getId(), 500, new KrediKartiOdeme(), "1234"));
        beklenenHata(IsKuraliIstisnasi.class, () -> facade.odemeAl(r.getId(), 500, new HavaleOdeme(), "DE123"));
        beklenenHata(IsKuraliIstisnasi.class, () -> facade.odemeAl(r.getId(), 1500, new NakitOdeme(), null)); // borçtan fazla

        Odeme havale = facade.odemeAl(r.getId(), 1000, new HavaleOdeme(), "TR12 0006 2000 0000 0012 3456 78");
        assertEquals(1000.0, havale.getTahsilEdilen(), 0.001);
        assertEquals("Ödendi", facade.rezervasyonDetayi(r.getId()).odemeDurumu());

        facade.odemeSil(havale.getId());
        assertEquals("Kısmi Ödendi", facade.rezervasyonDetayi(r.getId()).odemeDurumu());
    }

    // ------------------------------------------------------------------ Rol bazlı yetki & izolasyon

    @Test
    public void musteri_yalnizcaKendiKayitlarinaErisir() {
        Oda oda = yeniOda(OdaTipi.STANDART, 2, 1000);
        facade.girisYap("zeynep@ornek.com", "musteri123");
        Rezervasyon zeyneninki = facade.rezervasyonOlustur(oda.getId(), BUGUN.plusDays(70), BUGUN.plusDays(71), 1);

        musteriGirisi(); // Ali
        beklenenHata(YetkisizIslemIstisnasi.class, () -> facade.rezervasyonDetayi(zeyneninki.getId()));
        beklenenHata(YetkisizIslemIstisnasi.class, () -> facade.rezervasyonIptal(zeyneninki.getId()));
        beklenenHata(YetkisizIslemIstisnasi.class, () -> facade.musterileriAra(""));
        beklenenHata(YetkisizIslemIstisnasi.class, () -> facade.checkIn(zeyneninki.getId()));
        for (Rezervasyon r : facade.rezervasyonlarim()) {
            assertEquals(facade.getAktifKullanici().getId(), r.getMusteriId());
        }
        facade.cikisYap();
        beklenenHata(YetkisizIslemIstisnasi.class, () -> facade.rezervasyonlarim());
    }

    @Test
    public void kayit_girisSifreDegistirme() {
        facade.cikisYap();
        Musteri m = facade.musteriKaydiOl("Deniz", "Yıldız", "deniz@test.com", "05551112233", "gizli123", "gizli123");
        assertTrue(m.getKullaniciNo().startsWith("M"));
        beklenenHata(IsKuraliIstisnasi.class, () -> facade.musteriKaydiOl("A", "B", "deniz@test.com", "05551112233", "gizli123", "gizli123"));
        beklenenHata(IsKuraliIstisnasi.class, () -> facade.musteriKaydiOl("A", "B", "yeni@test.com", "123", "gizli123", "gizli123"));

        facade.girisYap(m.getKullaniciNo(), "gizli123");
        beklenenHata(IsKuraliIstisnasi.class, () -> facade.sifreDegistir("yanlis", "yeni1234", "yeni1234"));
        facade.sifreDegistir("gizli123", "yeni1234", "yeni1234");
        facade.cikisYap();
        beklenenHata(IsKuraliIstisnasi.class, () -> facade.girisYap("deniz@test.com", "gizli123"));
        facade.girisYap("deniz@test.com", "yeni1234");
        facade.profilGuncelle("Deniz", "Yıldırım", "deniz@test.com", "05551112244");
        assertEquals("Yıldırım", facade.getAktifKullanici().getSoyad());
    }

    @Test
    public void silme_iliskiliKayitVarsaEngellenir() {
        personelGirisi();
        Musteri m = facade.personelMusteriKaydet("Silinecek", "Kişi", "sil@test.com", "05559998877", "abc12345", "abc12345");
        Oda oda = yeniOda(OdaTipi.STANDART, 2, 1000);
        facade.musteriAdinaRezervasyonOlustur(m.getId(), oda.getId(), BUGUN.plusDays(80), BUGUN.plusDays(81), 1);
        beklenenHata(IsKuraliIstisnasi.class, () -> facade.musteriSil(m.getId()));
        beklenenHata(IsKuraliIstisnasi.class, () -> facade.odaSil(oda.getId()));

        Musteri bos = facade.personelMusteriKaydet("Bos", "Kayit", "bos@test.com", "05559998866", "abc12345", "abc12345");
        facade.musteriSil(bos.getId());
        assertTrue(facade.musterileriAra("bos@test.com").isEmpty());
    }

    // ------------------------------------------------------------------ Kalıcılık

    @Test
    public void kalicilik_verilerDosyayaYazilir() throws Exception {
        Oda oda = yeniOda(OdaTipi.SUIT, 4, 4000);
        musteriGirisi();
        Rezervasyon r = facade.rezervasyonOlustur(oda.getId(), BUGUN.plusDays(90), BUGUN.plusDays(91), 2);
        // Uygulamadan bağımsız, yeni bir JDBC bağlantısıyla dosyadan okunur ("kapat-aç" benzetimi)
        try (Connection c = DriverManager.getConnection("jdbc:sqlite:" + TEST_DB);
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT toplam_tutar, durum FROM rezervasyonlar WHERE id = " + r.getId())) {
            assertTrue(rs.next());
            assertEquals(4000.0, rs.getDouble(1), 0.001);
            assertEquals("ONAYLANDI", rs.getString(2));
        }
    }
}
