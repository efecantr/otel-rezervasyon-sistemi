package com.ekip11.otel.servis;

import com.ekip11.otel.dao.BildirimDAO;
import com.ekip11.otel.dao.KullaniciDAO;
import com.ekip11.otel.dao.OdaDAO;
import com.ekip11.otel.dao.OdemeDAO;
import com.ekip11.otel.dao.RezervasyonDAO;
import com.ekip11.otel.durum.RezervasyonDurumu;
import com.ekip11.otel.durum.TamamlandiDurumu;
import com.ekip11.otel.factory.OdaFactory;
import com.ekip11.otel.gozlemci.BildirimGozlemcisi;
import com.ekip11.otel.gozlemci.IRezervasyonGozlemcisi;
import com.ekip11.otel.gozlemci.IslemGunluguGozlemcisi;
import com.ekip11.otel.gozlemci.OdaDurumGozlemcisi;
import com.ekip11.otel.gozlemci.OlayTipi;
import com.ekip11.otel.gozlemci.RezervasyonOlayYoneticisi;
import com.ekip11.otel.gozlemci.RezervasyonOlayi;
import com.ekip11.otel.istisna.IsKuraliIstisnasi;
import com.ekip11.otel.istisna.YetkisizIslemIstisnasi;
import com.ekip11.otel.model.Bildirim;
import com.ekip11.otel.model.Kullanici;
import com.ekip11.otel.model.Musteri;
import com.ekip11.otel.model.Oda;
import com.ekip11.otel.model.OdaAramaSonucu;
import com.ekip11.otel.model.OdaDurumu;
import com.ekip11.otel.model.OdaTipi;
import com.ekip11.otel.model.Odeme;
import com.ekip11.otel.model.Rezervasyon;
import com.ekip11.otel.model.RezervasyonFiltresi;
import com.ekip11.otel.model.Yetki;
import com.ekip11.otel.odeme.HavaleOdeme;
import com.ekip11.otel.odeme.IOdemeStratejisi;
import com.ekip11.otel.odeme.KrediKartiOdeme;
import com.ekip11.otel.odeme.NakitOdeme;
import com.ekip11.otel.odeme.OdemeIslemcisi;
import com.ekip11.otel.veritabani.VeritabaniYoneticisi;
import com.ekip11.otel.yardimci.Dogrulayici;
import com.ekip11.otel.yardimci.SifreYardimcisi;
import com.ekip11.otel.yardimci.TarihYardimcisi;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * TASARIM DESENİ: FACADE
 *
 * Arayüz katmanı (GirisEkrani, MusteriPaneli, PersonelPaneli) yalnızca bu sınıfla konuşur.
 * Arkadaki alt sistemler — DAO'lar (veri erişimi), State (rezervasyon durumları),
 * Observer (olay yayını), Strategy (ödeme yöntemleri), Factory (nesne üretimi) ve
 * Singleton (veritabanı) — ekranlardan gizlenir.
 *
 * Bütün İŞ KURALLARI ve ROL BAZLI YETKİ kontrolleri burada uygulanır; böylece bir kural
 * hem müşteri hem personel ekranında aynı şekilde geçerli olur ve ekranlar sadeleşir.
 * Facade olmasaydı her ekran butonu 4-5 farklı sınıfı doğru sırayla çağırmak zorunda kalırdı.
 */
public class OtelYonetimFacade {

    private static final int AZAMI_GECE = 60;

    private final KullaniciDAO kullaniciDAO = new KullaniciDAO();
    private final OdaDAO odaDAO = new OdaDAO();
    private final RezervasyonDAO rezervasyonDAO = new RezervasyonDAO();
    private final OdemeDAO odemeDAO = new OdemeDAO();
    private final BildirimDAO bildirimDAO = new BildirimDAO();

    private final RezervasyonOlayYoneticisi olayYoneticisi = new RezervasyonOlayYoneticisi();
    private final OdemeIslemcisi odemeIslemcisi = new OdemeIslemcisi();
    private final List<IOdemeStratejisi> odemeYontemleri = Collections.unmodifiableList(
            Arrays.<IOdemeStratejisi>asList(new KrediKartiOdeme(), new NakitOdeme(), new HavaleOdeme()));

    private Kullanici aktifKullanici;

    public OtelYonetimFacade() {
        VeritabaniYoneticisi.getInstance(); // Singleton: şema + örnek veri hazırlanır
        olayYoneticisi.gozlemciEkle(new OdaDurumGozlemcisi(odaDAO, rezervasyonDAO));
        olayYoneticisi.gozlemciEkle(new BildirimGozlemcisi(bildirimDAO));
        olayYoneticisi.gozlemciEkle(new IslemGunluguGozlemcisi());
    }

    // =====================================================================
    // Gözlemci kaydı (ekranlar olaylarda kendini yenilemek için abone olur)
    // =====================================================================

    public void gozlemciEkle(IRezervasyonGozlemcisi gozlemci) {
        olayYoneticisi.gozlemciEkle(gozlemci);
    }

    public void gozlemciCikar(IRezervasyonGozlemcisi gozlemci) {
        olayYoneticisi.gozlemciCikar(gozlemci);
    }

    // =====================================================================
    // Oturum
    // =====================================================================

    public Kullanici girisYap(String kimlik, String sifre) {
        String temizKimlik = Dogrulayici.zorunlu(kimlik, "E-posta / kullanıcı numarası");
        Dogrulayici.zorunlu(sifre, "Şifre");
        Kullanici kullanici = kullaniciDAO.kimlikIleBul(temizKimlik);
        if (kullanici == null || !kullanici.sifreDogruMu(sifre)) {
            throw new IsKuraliIstisnasi("E-posta / kullanıcı numarası veya şifre hatalı.");
        }
        aktifKullanici = kullanici;
        return kullanici;
    }

    public void cikisYap() {
        aktifKullanici = null;
    }

    public Kullanici getAktifKullanici() {
        return aktifKullanici;
    }

    // =====================================================================
    // Müşteri kaydı ve profil
    // =====================================================================

    /** Giriş ekranındaki "Kayıt Ol" sekmesi: oturum gerektirmez. */
    public Musteri musteriKaydiOl(String ad, String soyad, String eposta, String telefon, String sifre, String sifreTekrar) {
        return yeniMusteriKaydet(ad, soyad, eposta, telefon, sifre, sifreTekrar);
    }

    /** Personelin yeni müşteri kaydı oluşturması. */
    public Musteri personelMusteriKaydet(String ad, String soyad, String eposta, String telefon, String sifre, String sifreTekrar) {
        yetkiGerekli(Yetki.MUSTERI_YONET);
        return yeniMusteriKaydet(ad, soyad, eposta, telefon, sifre, sifreTekrar);
    }

    private Musteri yeniMusteriKaydet(String ad, String soyad, String eposta, String telefon, String sifre, String sifreTekrar) {
        Musteri m = new Musteri();
        m.setAd(Dogrulayici.zorunlu(ad, "Ad"));
        m.setSoyad(Dogrulayici.zorunlu(soyad, "Soyad"));
        m.setEposta(benzersizEposta(eposta, 0));
        m.setTelefon(Dogrulayici.telefon(telefon));
        Dogrulayici.yeniSifre(sifre, sifreTekrar);
        m.setSifreHash(SifreYardimcisi.hashle(sifre));
        m.setKayitTarihi(LocalDate.now());
        return (Musteri) kullaniciDAO.ekle(m);
    }

    public void profilGuncelle(String ad, String soyad, String eposta, String telefon) {
        Kullanici k = yetkiGerekli(Yetki.PROFIL_YONET);
        String yeniAd = Dogrulayici.zorunlu(ad, "Ad");
        String yeniSoyad = Dogrulayici.zorunlu(soyad, "Soyad");
        String yeniEposta = benzersizEposta(eposta, k.getId());
        String yeniTelefon = Dogrulayici.telefon(telefon);
        k.setAd(yeniAd);
        k.setSoyad(yeniSoyad);
        k.setEposta(yeniEposta);
        k.setTelefon(yeniTelefon);
        kullaniciDAO.guncelle(k);
    }

    public void sifreDegistir(String eskiSifre, String yeniSifre, String yeniSifreTekrar) {
        Kullanici k = yetkiGerekli(Yetki.PROFIL_YONET);
        if (!k.sifreDogruMu(eskiSifre)) {
            throw new IsKuraliIstisnasi("Mevcut şifrenizi yanlış girdiniz.");
        }
        Dogrulayici.yeniSifre(yeniSifre, yeniSifreTekrar);
        if (k.sifreDogruMu(yeniSifre)) {
            throw new IsKuraliIstisnasi("Yeni şifre mevcut şifreyle aynı olamaz.");
        }
        String hash = SifreYardimcisi.hashle(yeniSifre);
        kullaniciDAO.sifreGuncelle(k.getId(), hash);
        k.setSifreHash(hash);
    }

    private String benzersizEposta(String eposta, int haricId) {
        String e = Dogrulayici.eposta(eposta);
        if (kullaniciDAO.epostaKullaniliyorMu(e, haricId)) {
            throw new IsKuraliIstisnasi("Bu e-posta adresi başka bir hesapta kayıtlı.");
        }
        return e;
    }

    // =====================================================================
    // Müşteri yönetimi (personel)
    // =====================================================================

    public List<Musteri> musterileriAra(String metin) {
        yetkiGerekli(Yetki.MUSTERI_YONET);
        return kullaniciDAO.musterileriAra(metin);
    }

    public Musteri musteriGetir(int musteriId) {
        Kullanici k = oturumGerekli();
        if (!k.yetkiliMi(Yetki.MUSTERI_YONET) && k.getId() != musteriId) {
            throw new YetkisizIslemIstisnasi("Başka bir müşterinin bilgilerini görüntüleme yetkiniz yok.");
        }
        return musteriBul(musteriId);
    }

    public void musteriGuncelle(int musteriId, String ad, String soyad, String eposta, String telefon) {
        yetkiGerekli(Yetki.MUSTERI_YONET);
        Musteri m = musteriBul(musteriId);
        m.setAd(Dogrulayici.zorunlu(ad, "Ad"));
        m.setSoyad(Dogrulayici.zorunlu(soyad, "Soyad"));
        m.setEposta(benzersizEposta(eposta, musteriId));
        m.setTelefon(Dogrulayici.telefon(telefon));
        kullaniciDAO.guncelle(m);
    }

    public void musteriSil(int musteriId) {
        yetkiGerekli(Yetki.MUSTERI_YONET);
        Musteri m = musteriBul(musteriId);
        if (rezervasyonDAO.musteriyeAitRezervasyonSayisi(musteriId) > 0) {
            throw new IsKuraliIstisnasi(m.getAdSoyad() + " adlı müşterinin rezervasyon/konaklama geçmişi bulunduğundan "
                    + "kaydı silinemez. (Geçmiş kayıtların bütünlüğü korunur.)");
        }
        kullaniciDAO.sil(musteriId);
    }

    public List<Rezervasyon> musterininRezervasyonlari(int musteriId) {
        yetkiGerekli(Yetki.MUSTERI_YONET);
        return rezervasyonDAO.musteriyeGore(musteriId);
    }

    public List<Rezervasyon> musterininGecmisKonaklamalari(int musteriId) {
        yetkiGerekli(Yetki.MUSTERI_YONET);
        return rezervasyonDAO.musteriyeVeDurumaGore(musteriId, TamamlandiDurumu.KOD);
    }

    public List<Odeme> musterininOdemeleri(int musteriId) {
        yetkiGerekli(Yetki.MUSTERI_YONET);
        return odemeDAO.musteriyeGore(musteriId);
    }

    private Musteri musteriBul(int musteriId) {
        Kullanici k = kullaniciDAO.idIleBul(musteriId);
        if (!(k instanceof Musteri)) {
            throw new IsKuraliIstisnasi("Müşteri kaydı bulunamadı.");
        }
        return (Musteri) k;
    }

    // =====================================================================
    // Oda yönetimi (personel)
    // =====================================================================

    public List<Oda> odalariAra(String odaNo, OdaTipi tip, Integer minKapasite) {
        yetkiGerekli(Yetki.ODA_YONET);
        return odaDAO.ara(odaNo, tip, minKapasite);
    }

    public List<Oda> tumOdalar() {
        oturumGerekli();
        return odaDAO.tumu();
    }

    public Oda odaGetir(int odaId) {
        oturumGerekli();
        return odaBul(odaId);
    }

    /** Factory: seçilen tipe göre doğru Oda alt sınıfını üretir (varsayılan özellikler dahil). */
    public Oda odaSablonu(OdaTipi tip) {
        return OdaFactory.odaOlustur(tip);
    }

    public Oda odaEkle(String odaNo, OdaTipi tip, int kapasite, double gecelikFiyat, String ozellikler) {
        yetkiGerekli(Yetki.ODA_YONET);
        Oda oda = odaBilgileriniDogrulaVeOlustur(odaNo, tip, kapasite, gecelikFiyat, ozellikler, 0);
        oda.setDurum(OdaDurumu.MUSAIT);
        return odaDAO.ekle(oda);
    }

    public void odaGuncelle(int odaId, String odaNo, OdaTipi tip, int kapasite, double gecelikFiyat, String ozellikler) {
        yetkiGerekli(Yetki.ODA_YONET);
        Oda eski = odaBul(odaId);
        // Tip değişebileceği için nesne fabrikadan yeniden üretilir (ör. Standart -> Deluxe).
        Oda yeni = odaBilgileriniDogrulaVeOlustur(odaNo, tip, kapasite, gecelikFiyat, ozellikler, odaId);
        yeni.setId(odaId);
        yeni.setDurum(eski.getDurum());
        odaDAO.guncelle(yeni);
    }

    private Oda odaBilgileriniDogrulaVeOlustur(String odaNo, OdaTipi tip, int kapasite, double gecelikFiyat,
                                               String ozellikler, int haricOdaId) {
        String no = Dogrulayici.zorunlu(odaNo, "Oda numarası");
        if (tip == null) {
            throw new IsKuraliIstisnasi("Oda tipi seçilmelidir.");
        }
        Oda mevcut = odaDAO.odaNoIleBul(no);
        if (mevcut != null && mevcut.getId() != haricOdaId) {
            throw new IsKuraliIstisnasi("Oda " + no + " zaten kayıtlı.");
        }
        Oda oda = OdaFactory.odaOlustur(tip, no, kapasite, gecelikFiyat, ozellikler);
        if (kapasite < 1 || kapasite > oda.maksimumKapasite()) {
            throw new IsKuraliIstisnasi(tip.getAd() + " oda kapasitesi 1 ile " + oda.maksimumKapasite() + " kişi arasında olmalıdır.");
        }
        if (gecelikFiyat <= 0) {
            throw new IsKuraliIstisnasi("Gecelik fiyat sıfırdan büyük olmalıdır.");
        }
        return oda;
    }

    public void odaSil(int odaId) {
        yetkiGerekli(Yetki.ODA_YONET);
        Oda oda = odaBul(odaId);
        if (rezervasyonDAO.odayaAitRezervasyonSayisi(odaId) > 0) {
            throw new IsKuraliIstisnasi("Oda " + oda.getOdaNo() + " için rezervasyon kayıtları bulunduğundan silinemez. "
                    + "Odayı kullanım dışı bırakmak için durumunu 'Bakımda' yapabilirsiniz.");
        }
        odaDAO.sil(odaId);
    }

    /** Personelin elle atayabileceği durumlar. Rezerve ve Dolu, rezervasyon olaylarıyla otomatik atanır. */
    public List<OdaDurumu> elleAtanabilirOdaDurumlari() {
        return Arrays.asList(OdaDurumu.MUSAIT, OdaDurumu.TEMIZLIKTE, OdaDurumu.BAKIMDA);
    }

    /** @return odaya fiilen uygulanan durum (Müsait istenip aktif rezervasyon varsa Rezerve olur) */
    public OdaDurumu odaDurumuDegistir(int odaId, OdaDurumu istenen) {
        yetkiGerekli(Yetki.ODA_YONET);
        Oda oda = odaBul(odaId);
        if (!elleAtanabilirOdaDurumlari().contains(istenen)) {
            throw new IsKuraliIstisnasi("'" + istenen.getAd() + "' durumu rezervasyon işlemleriyle otomatik atanır.");
        }
        if (rezervasyonDAO.odadaKonaklayanVarMi(odaId, 0)) {
            throw new IsKuraliIstisnasi("Oda " + oda.getOdaNo() + "'de konaklayan misafir var; önce check-out yapılmalıdır.");
        }
        OdaDurumu uygulanan = istenen;
        if (istenen == OdaDurumu.MUSAIT && rezervasyonDAO.odadaBaskaAktifRezervasyonVarMi(odaId, 0)) {
            uygulanan = OdaDurumu.REZERVE;
        }
        odaDAO.durumGuncelle(odaId, uygulanan);
        return uygulanan;
    }

    public Map<OdaDurumu, Integer> odaDurumOzeti() {
        yetkiGerekli(Yetki.ODA_YONET);
        return odaDAO.durumSayilari();
    }

    public int bugunGirisBekleyenSayisi() {
        yetkiGerekli(Yetki.KONAKLAMA_YONET);
        return rezervasyonDAO.bugunGirisBekleyenSayisi();
    }

    public int cikisBekleyenSayisi() {
        yetkiGerekli(Yetki.KONAKLAMA_YONET);
        return rezervasyonDAO.bugunCikisBekleyenSayisi();
    }

    private Oda odaBul(int odaId) {
        Oda oda = odaDAO.idIleBul(odaId);
        if (oda == null) {
            throw new IsKuraliIstisnasi("Oda kaydı bulunamadı.");
        }
        return oda;
    }

    // =====================================================================
    // Müsait oda arama (müşteri ve personel)
    // =====================================================================

    public List<OdaAramaSonucu> musaitOdaAra(LocalDate giris, LocalDate cikis, int kisiSayisi, OdaTipi tip) {
        yetkiGerekli(Yetki.ODA_ARA);
        tarihleriDogrula(giris, cikis);
        if (kisiSayisi < 1) {
            throw new IsKuraliIstisnasi("Kişi sayısı en az 1 olmalıdır.");
        }
        Set<Integer> doluOdalar = rezervasyonDAO.cakisanOdaIdleri(giris, cikis);
        List<OdaAramaSonucu> sonuclar = new ArrayList<>();
        for (Oda oda : odaDAO.ara(null, tip, null)) {
            if (!oda.kapasiteYeterliMi(kisiSayisi)) {
                continue; // kişi sayısı kriterine uymayan oda listelenmez
            }
            boolean uygun = false;
            String aciklama;
            if (!oda.rezervasyonaAcikMi()) {
                aciklama = "Bakımda";
            } else if (doluOdalar.contains(oda.getId())) {
                aciklama = "Bu tarihlerde dolu";
            } else {
                uygun = true;
                aciklama = "Müsait";
            }
            sonuclar.add(new OdaAramaSonucu(oda, uygun, aciklama, oda.geceSayisi(giris, cikis),
                    oda.toplamTutarHesapla(giris, cikis)));
        }
        sonuclar.sort(Comparator.comparing((OdaAramaSonucu s) -> !s.isUygun())
                .thenComparing(s -> s.getOda().getGecelikFiyat())
                .thenComparing(s -> s.getOda().getOdaNo()));
        return sonuclar;
    }

    // =====================================================================
    // Rezervasyon
    // =====================================================================

    /** Müşterinin kendi adına rezervasyon oluşturması. */
    public Rezervasyon rezervasyonOlustur(int odaId, LocalDate giris, LocalDate cikis, int kisiSayisi) {
        Kullanici musteri = yetkiGerekli(Yetki.KENDI_REZERVASYONU);
        return rezervasyonKaydet(musteri.getId(), odaId, giris, cikis, kisiSayisi);
    }

    /** Personelin müşteri adına rezervasyon oluşturması. */
    public Rezervasyon musteriAdinaRezervasyonOlustur(int musteriId, int odaId, LocalDate giris, LocalDate cikis, int kisiSayisi) {
        yetkiGerekli(Yetki.REZERVASYON_YONET);
        musteriBul(musteriId);
        return rezervasyonKaydet(musteriId, odaId, giris, cikis, kisiSayisi);
    }

    private Rezervasyon rezervasyonKaydet(int musteriId, int odaId, LocalDate giris, LocalDate cikis, int kisiSayisi) {
        tarihleriDogrula(giris, cikis);
        Oda oda = odaBul(odaId);
        odaUygunlugunuDogrula(oda, giris, cikis, kisiSayisi, 0);

        Rezervasyon r = new Rezervasyon(); // başlangıç durumu: OnaylandiDurumu
        r.setMusteriId(musteriId);
        r.setOdaId(odaId);
        r.setGirisTarihi(giris);
        r.setCikisTarihi(cikis);
        r.setKisiSayisi(kisiSayisi);
        r.setToplamTutar(oda.toplamTutarHesapla(giris, cikis)); // gece × gecelik fiyat
        r.setOlusturanId(aktifKullanici.getId());
        r.setOlusturmaZamani(LocalDateTime.now().withNano(0));
        rezervasyonDAO.ekle(r);

        Rezervasyon kayitli = rezervasyonDAO.idIleBul(r.getId());
        olayYayinla(OlayTipi.REZERVASYON_OLUSTURULDU, kayitli);
        return kayitli;
    }

    /** Personel: onaylı (henüz başlamamış) rezervasyonun oda/tarih/kişi bilgisini günceller. */
    public Rezervasyon rezervasyonGuncelle(int rezervasyonId, int odaId, LocalDate giris, LocalDate cikis, int kisiSayisi) {
        yetkiGerekli(Yetki.REZERVASYON_YONET);
        Rezervasyon r = rezervasyonBul(rezervasyonId);
        r.getDurum().guncellemeyiDogrula(); // State: yalnızca "Onaylandı" durumunda izin verilir
        tarihleriDogrula(giris, cikis);
        Oda oda = odaBul(odaId);
        odaUygunlugunuDogrula(oda, giris, cikis, kisiSayisi, rezervasyonId);

        double yeniTutar = oda.toplamTutarHesapla(giris, cikis);
        if (yeniTutar + 0.009 < r.getOdenenTutar()) {
            throw new IsKuraliIstisnasi("Yeni tutar (" + TarihYardimcisi.para(yeniTutar) + ") ödenmiş tutardan ("
                    + TarihYardimcisi.para(r.getOdenenTutar()) + ") az olamaz. Önce ödeme kaydını düzeltiniz.");
        }
        int eskiOdaId = r.getOdaId();
        r.setOdaId(odaId);
        r.setGirisTarihi(giris);
        r.setCikisTarihi(cikis);
        r.setKisiSayisi(kisiSayisi);
        r.setToplamTutar(yeniTutar);
        rezervasyonDAO.guncelle(r);

        Rezervasyon kayitli = rezervasyonDAO.idIleBul(rezervasyonId);
        olayYayinla(OlayTipi.REZERVASYON_GUNCELLENDI, kayitli);
        if (eskiOdaId != odaId) {
            bosalanOdayiDuzelt(eskiOdaId);
        }
        return kayitli;
    }

    /** Rezervasyonu başka odaya taşınan odanın "Rezerve" durumunu gerekirse "Müsait"e çevirir. */
    private void bosalanOdayiDuzelt(int odaId) {
        Oda oda = odaDAO.idIleBul(odaId);
        if (oda != null && oda.getDurum() == OdaDurumu.REZERVE
                && !rezervasyonDAO.odadaBaskaAktifRezervasyonVarMi(odaId, 0)) {
            odaDAO.durumGuncelle(odaId, OdaDurumu.MUSAIT);
        }
    }

    private void tarihleriDogrula(LocalDate giris, LocalDate cikis) {
        if (giris == null || cikis == null) {
            throw new IsKuraliIstisnasi("Giriş ve çıkış tarihleri seçilmelidir.");
        }
        if (!cikis.isAfter(giris)) {
            throw new IsKuraliIstisnasi("Çıkış tarihi giriş tarihinden sonra olmalıdır.");
        }
        if (giris.isBefore(LocalDate.now())) {
            throw new IsKuraliIstisnasi("Giriş tarihi geçmiş bir tarih olamaz.");
        }
        if (giris.plusDays(AZAMI_GECE).isBefore(cikis)) {
            throw new IsKuraliIstisnasi("Tek rezervasyonda en fazla " + AZAMI_GECE + " gece konaklanabilir.");
        }
    }

    private void odaUygunlugunuDogrula(Oda oda, LocalDate giris, LocalDate cikis, int kisiSayisi, int haricRezervasyonId) {
        if (!oda.rezervasyonaAcikMi()) {
            throw new IsKuraliIstisnasi("Oda " + oda.getOdaNo() + " şu an '" + oda.getDurum().getAd()
                    + "' durumunda olduğu için rezerve edilemez.");
        }
        if (kisiSayisi < 1) {
            throw new IsKuraliIstisnasi("Kişi sayısı en az 1 olmalıdır.");
        }
        if (!oda.kapasiteYeterliMi(kisiSayisi)) {
            throw new IsKuraliIstisnasi("Kişi sayısı (" + kisiSayisi + ") oda kapasitesini (" + oda.getKapasite() + ") aşıyor.");
        }
        if (rezervasyonDAO.cakismaVarMi(oda.getId(), giris, cikis, haricRezervasyonId)) {
            throw new IsKuraliIstisnasi("Oda " + oda.getOdaNo() + " seçilen tarihlerde başka bir rezervasyonla çakışıyor.");
        }
    }

    public List<Rezervasyon> rezervasyonlarim() {
        Kullanici k = yetkiGerekli(Yetki.KENDI_REZERVASYONU);
        return rezervasyonDAO.musteriyeGore(k.getId());
    }

    public List<Rezervasyon> gecmisKonaklamalarim() {
        Kullanici k = yetkiGerekli(Yetki.KENDI_REZERVASYONU);
        return rezervasyonDAO.musteriyeVeDurumaGore(k.getId(), TamamlandiDurumu.KOD);
    }

    /** Müşteri yalnızca kendi rezervasyonunu, personel tüm rezervasyonları görebilir. */
    public Rezervasyon rezervasyonDetayi(int rezervasyonId) {
        return erisilebilirRezervasyon(rezervasyonId);
    }

    public List<Odeme> rezervasyonOdemeleri(int rezervasyonId) {
        erisilebilirRezervasyon(rezervasyonId);
        return odemeDAO.rezervasyonaGore(rezervasyonId);
    }

    public void rezervasyonIptal(int rezervasyonId) {
        Kullanici k = oturumGerekli();
        Rezervasyon r = erisilebilirRezervasyon(rezervasyonId);
        if (!k.yetkiliMi(Yetki.REZERVASYON_YONET) && !r.getGirisTarihi().isAfter(LocalDate.now())) {
            throw new IsKuraliIstisnasi("Giriş günü gelmiş rezervasyonlar online iptal edilemez; lütfen resepsiyonla iletişime geçiniz.");
        }
        r.iptalEt(); // State: geçersizse (ör. Konaklıyor / Tamamlandı) istisna fırlatır
        rezervasyonDAO.guncelle(r);
        olayYayinla(OlayTipi.IPTAL, r);
    }

    public List<Rezervasyon> rezervasyonlariFiltrele(RezervasyonFiltresi filtre) {
        yetkiGerekli(Yetki.REZERVASYON_YONET);
        return rezervasyonDAO.filtrele(filtre == null ? new RezervasyonFiltresi() : filtre);
    }

    public List<RezervasyonDurumu> rezervasyonDurumlari() {
        return RezervasyonDurumu.tumDurumlar();
    }

    private Rezervasyon erisilebilirRezervasyon(int rezervasyonId) {
        Kullanici k = oturumGerekli();
        Rezervasyon r = rezervasyonBul(rezervasyonId);
        if (k.yetkiliMi(Yetki.REZERVASYON_YONET)) {
            return r;
        }
        if (!k.yetkiliMi(Yetki.KENDI_REZERVASYONU) || r.getMusteriId() != k.getId()) {
            throw new YetkisizIslemIstisnasi("Bu rezervasyona erişim yetkiniz yok.");
        }
        return r;
    }

    private Rezervasyon rezervasyonBul(int rezervasyonId) {
        Rezervasyon r = rezervasyonDAO.idIleBul(rezervasyonId);
        if (r == null) {
            throw new IsKuraliIstisnasi("Rezervasyon kaydı bulunamadı.");
        }
        return r;
    }

    // =====================================================================
    // Check-in / Check-out (personel)
    // =====================================================================

    public Rezervasyon checkIn(int rezervasyonId) {
        yetkiGerekli(Yetki.KONAKLAMA_YONET);
        Rezervasyon r = rezervasyonBul(rezervasyonId);
        r.checkIn(); // State: yalnızca "Onaylandı" durumunda geçerli; aksi halde istisna

        LocalDate bugun = LocalDate.now();
        if (r.getGirisTarihi().isAfter(bugun)) {
            throw new IsKuraliIstisnasi("Giriş tarihi (" + TarihYardimcisi.ekran(r.getGirisTarihi())
                    + ") gelmeden check-in yapılamaz.");
        }
        if (!r.getCikisTarihi().isAfter(bugun)) {
            throw new IsKuraliIstisnasi("Çıkış tarihi geçmiş bir rezervasyon için check-in yapılamaz.");
        }
        Oda oda = odaBul(r.getOdaId());
        if (!oda.rezervasyonaAcikMi()) {
            throw new IsKuraliIstisnasi("Oda " + oda.getOdaNo() + " bakımda. Rezervasyonu başka bir odaya taşıyınız.");
        }
        if (rezervasyonDAO.odadaKonaklayanVarMi(oda.getId(), r.getId())) {
            throw new IsKuraliIstisnasi("Oda " + oda.getOdaNo() + "'de henüz check-out yapmamış bir misafir var.");
        }
        rezervasyonDAO.guncelle(r);
        olayYayinla(OlayTipi.CHECK_IN, r);
        return r;
    }

    public Rezervasyon checkOut(int rezervasyonId) {
        yetkiGerekli(Yetki.KONAKLAMA_YONET);
        Rezervasyon r = rezervasyonBul(rezervasyonId);
        double kalan = r.kalanTutar(); // geçişten önce okunur: "Tamamlandı" durumunda borç 0 görünür
        r.checkOut(); // State: yalnızca "Konaklıyor" durumunda geçerli
        if (kalan > 0) {
            throw new IsKuraliIstisnasi("Check-out öncesinde kalan " + TarihYardimcisi.para(kalan)
                    + " tahsil edilmelidir.");
        }
        rezervasyonDAO.guncelle(r);
        olayYayinla(OlayTipi.CHECK_OUT, r);
        return r;
    }

    // =====================================================================
    // Ödeme (personel) - Strategy
    // =====================================================================

    public List<IOdemeStratejisi> odemeYontemleri() {
        return odemeYontemleri;
    }

    public Odeme odemeAl(int rezervasyonId, double tutar, IOdemeStratejisi yontem, String detay) {
        Kullanici personel = yetkiGerekli(Yetki.ODEME_YONET);
        Rezervasyon r = rezervasyonBul(rezervasyonId);
        if (!r.getDurum().odemeKabulEder()) {
            throw new IsKuraliIstisnasi("'" + r.getDurum().getAd() + "' durumundaki rezervasyon için ödeme alınamaz.");
        }
        double yuvarlanmis = Math.round(tutar * 100.0) / 100.0;
        if (yuvarlanmis <= 0) {
            throw new IsKuraliIstisnasi("Ödeme tutarı sıfırdan büyük olmalıdır.");
        }
        if (yuvarlanmis > r.kalanTutar() + 0.009) {
            throw new IsKuraliIstisnasi("Ödeme tutarı kalan borçtan (" + TarihYardimcisi.para(r.kalanTutar()) + ") fazla olamaz.");
        }
        odemeIslemcisi.setStrateji(yontem); // çalışma zamanında strateji seçimi
        Odeme odeme = odemeIslemcisi.odemeOlustur(r, yuvarlanmis, detay, personel);
        odemeDAO.ekle(odeme);

        olayYayinla(OlayTipi.ODEME_ALINDI, rezervasyonDAO.idIleBul(rezervasyonId));
        return odemeDAO.idIleBul(odeme.getId());
    }

    public List<Odeme> odemeleriAra(String metin) {
        yetkiGerekli(Yetki.ODEME_YONET);
        return odemeDAO.ara(metin);
    }

    public void odemeSil(int odemeId) {
        yetkiGerekli(Yetki.ODEME_YONET);
        Odeme odeme = odemeDAO.idIleBul(odemeId);
        if (odeme == null) {
            throw new IsKuraliIstisnasi("Ödeme kaydı bulunamadı.");
        }
        Rezervasyon r = rezervasyonBul(odeme.getRezervasyonId());
        if (!r.getDurum().odemeKaydiSilinebilir()) {
            throw new IsKuraliIstisnasi("'" + r.getDurum().getAd() + "' durumundaki rezervasyonun ödeme kaydı silinemez.");
        }
        odemeDAO.sil(odemeId);
        olayYayinla(OlayTipi.ODEME_SILINDI, rezervasyonDAO.idIleBul(r.getId()));
    }

    // =====================================================================
    // Bildirimler (Observer çıktısı)
    // =====================================================================

    public List<Bildirim> bildirimlerim() {
        return bildirimDAO.kullaniciyaGore(oturumGerekli().getId());
    }

    public int okunmamisBildirimSayisi() {
        return bildirimDAO.okunmamisSayisi(oturumGerekli().getId());
    }

    public void bildirimleriOkunduYap() {
        bildirimDAO.tumunuOkunduYap(oturumGerekli().getId());
    }

    // =====================================================================
    // Yardımcılar
    // =====================================================================

    private void olayYayinla(OlayTipi tip, Rezervasyon rezervasyon) {
        olayYoneticisi.bildir(new RezervasyonOlayi(tip, rezervasyon, aktifKullanici));
    }

    private Kullanici oturumGerekli() {
        if (aktifKullanici == null) {
            throw new YetkisizIslemIstisnasi("Bu işlem için giriş yapmalısınız.");
        }
        return aktifKullanici;
    }

    /** Rol bazlı yetkilendirme: yetki kontrolü polimorfik olarak Kullanici alt sınıfına sorulur. */
    private Kullanici yetkiGerekli(Yetki yetki) {
        Kullanici k = oturumGerekli();
        if (!k.yetkiliMi(yetki)) {
            throw new YetkisizIslemIstisnasi("Bu işlem için yetkiniz bulunmamaktadır.");
        }
        return k;
    }
}
