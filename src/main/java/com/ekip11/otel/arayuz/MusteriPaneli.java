package com.ekip11.otel.arayuz;

import com.ekip11.otel.gozlemci.IRezervasyonGozlemcisi;
import com.ekip11.otel.gozlemci.RezervasyonOlayi;
import com.ekip11.otel.model.Bildirim;
import com.ekip11.otel.model.Kullanici;
import com.ekip11.otel.model.OdaAramaSonucu;
import com.ekip11.otel.model.Rezervasyon;
import com.ekip11.otel.servis.OtelYonetimFacade;
import com.ekip11.otel.yardimci.TarihYardimcisi;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;

/**
 * Müşteri paneli. Müşteri yalnızca KENDİ profilini, rezervasyonlarını, geçmiş konaklamalarını
 * ve bildirimlerini görür (veriler facade'da aktif kullanıcının kimliğiyle sorgulanır).
 *
 * Panel bir Observer'dır: rezervasyon olayı yayınlandığında listelerini kendiliğinden yeniler.
 */
public class MusteriPaneli extends JFrame implements IRezervasyonGozlemcisi {

    private static final int SEKME_BILDIRIM = 3;

    private final OtelYonetimFacade facade;
    private final JTabbedPane sekmeler = new JTabbedPane();
    private final UstBant ustBant;

    private final ListeTabloModeli<Rezervasyon> rezervasyonModeli = new ListeTabloModeli<Rezervasyon>()
            .sayi("No", 50, Rezervasyon::getId)
            .metin("Oda", 60, Rezervasyon::getOdaNo)
            .metin("Oda Tipi", 80, r -> r.getOdaTipi().getAd())
            .tarih("Giriş", 95, Rezervasyon::getGirisTarihi)
            .tarih("Çıkış", 95, Rezervasyon::getCikisTarihi)
            .sayi("Gece", 50, Rezervasyon::geceSayisi)
            .sayi("Kişi", 50, Rezervasyon::getKisiSayisi)
            .para("Toplam", 110, Rezervasyon::getToplamTutar)
            .para("Ödenen", 110, Rezervasyon::getOdenenTutar)
            .durum("Ödeme", 100, Rezervasyon::odemeDurumu)
            .durum("Durum", 100, r -> r.getDurum().getAd());
    private final JTable rezervasyonTablosu = Arayuz.tablo(rezervasyonModeli);

    private final ListeTabloModeli<Rezervasyon> gecmisModeli = new ListeTabloModeli<Rezervasyon>()
            .sayi("No", 50, Rezervasyon::getId)
            .metin("Oda", 60, Rezervasyon::getOdaNo)
            .metin("Oda Tipi", 90, r -> r.getOdaTipi().getAd())
            .tarih("Giriş", 100, Rezervasyon::getGirisTarihi)
            .tarih("Çıkış", 100, Rezervasyon::getCikisTarihi)
            .sayi("Gece", 50, Rezervasyon::geceSayisi)
            .sayi("Kişi", 50, Rezervasyon::getKisiSayisi)
            .para("Ücret", 120, Rezervasyon::getToplamTutar)
            .zaman("Check-out", 130, Rezervasyon::getCheckOutZamani);
    private final JTable gecmisTablosu = Arayuz.tablo(gecmisModeli);
    private final JLabel gecmisOzeti = Arayuz.soluk(" ");

    private final ListeTabloModeli<Bildirim> bildirimModeli = new ListeTabloModeli<Bildirim>()
            .zaman("Tarih", 130, Bildirim::getZaman)
            .durum("", 50, b -> b.isOkundu() ? "" : "Yeni")
            .metin("Bildirim", 650, Bildirim::getMesaj);
    private final JTable bildirimTablosu = Arayuz.tablo(bildirimModeli);

    private final JTextField profilAd = new JTextField(20);
    private final JTextField profilSoyad = new JTextField(20);
    private final JTextField profilEposta = new JTextField(20);
    private final JTextField profilTelefon = new JTextField(20);
    private final JLabel profilNo = new JLabel();
    private final JLabel profilKayit = new JLabel();

    public MusteriPaneli(OtelYonetimFacade facade) {
        super("Müşteri Paneli - Otel Rezervasyon Sistemi");
        this.facade = facade;
        Kullanici k = facade.getAktifKullanici();

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(1180, 720);
        setMinimumSize(new Dimension(1000, 620));
        setLocationRelativeTo(null);

        JButton cikis = Arayuz.buton("Çıkış Yap");
        cikis.addActionListener(e -> oturumuKapat());
        ustBant = new UstBant("Hoş geldiniz, " + k.getAdSoyad(), altBaslik(), cikis);

        sekmeler.addTab("Oda Ara & Rezervasyon", new OdaAramaPaneli(facade, this::rezervasyonYap));
        sekmeler.addTab("Rezervasyonlarım", rezervasyonlarSekmesi());
        sekmeler.addTab("Geçmiş Konaklamalarım", gecmisSekmesi());
        sekmeler.addTab("Bildirimlerim", bildirimSekmesi());
        sekmeler.addTab("Profilim", profilSekmesi());

        JPanel kok = new JPanel(new BorderLayout());
        kok.setBackground(Arayuz.ARKA_PLAN);
        kok.add(ustBant, BorderLayout.NORTH);
        kok.add(sekmeler, BorderLayout.CENTER);
        setContentPane(kok);

        facade.gozlemciEkle(this); // Observer kaydı
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                facade.gozlemciCikar(MusteriPaneli.this);
            }
        });
        tumunuYenile();
    }

    private String altBaslik() {
        Kullanici k = facade.getAktifKullanici();
        return "Müşteri No: " + k.getKullaniciNo() + "   •   " + k.getEposta() + "   •   " + k.getTelefon();
    }

    // ------------------------------------------------------------------ Sekmeler

    private JPanel rezervasyonlarSekmesi() {
        JButton detay = Arayuz.buton("Detay");
        detay.addActionListener(e -> Arayuz.guvenli(this, this::detayGoster));
        JButton iptal = Arayuz.tehlikeButon("Rezervasyonu İptal Et");
        iptal.addActionListener(e -> Arayuz.guvenli(this, this::iptalEt));
        JButton yenile = Arayuz.buton("Yenile");
        yenile.addActionListener(e -> Arayuz.guvenli(this, this::tumunuYenile));

        rezervasyonTablosu.addMouseListener(ciftTiklama(() -> Arayuz.guvenli(this, this::detayGoster)));

        JPanel p = sekmePaneli();
        p.add(Arayuz.soluk("Tüm rezervasyonlarınız. İptal yalnızca 'Onaylandı' durumundaki ve giriş günü gelmemiş rezervasyonlarda yapılabilir."),
                BorderLayout.NORTH);
        p.add(Arayuz.kaydir(rezervasyonTablosu), BorderLayout.CENTER);
        p.add(Arayuz.satir(FlowLayout.RIGHT, yenile, detay, iptal), BorderLayout.SOUTH);
        return p;
    }

    private JPanel gecmisSekmesi() {
        gecmisTablosu.addMouseListener(ciftTiklama(() -> Arayuz.guvenli(this, () -> {
            Rezervasyon r = Arayuz.seciliSatirZorunlu(gecmisTablosu, gecmisModeli, "konaklama");
            new RezervasyonDetayDialog(this, facade, r.getId()).setVisible(true);
        })));
        JPanel p = sekmePaneli();
        p.add(Arayuz.soluk("Check-out yapılarak tamamlanmış konaklamalarınız (detay için çift tıklayın)."), BorderLayout.NORTH);
        p.add(Arayuz.kaydir(gecmisTablosu), BorderLayout.CENTER);
        p.add(gecmisOzeti, BorderLayout.SOUTH);
        return p;
    }

    private JPanel bildirimSekmesi() {
        JButton okundu = Arayuz.buton("Tümünü Okundu İşaretle");
        okundu.addActionListener(e -> Arayuz.guvenli(this, () -> {
            facade.bildirimleriOkunduYap();
            bildirimleriYenile();
        }));
        JPanel p = sekmePaneli();
        p.add(Arayuz.soluk("Rezervasyonlarınızla ilgili işlemler (oluşturma, check-in, ödeme, iptal...) burada bildirilir."),
                BorderLayout.NORTH);
        p.add(Arayuz.kaydir(bildirimTablosu), BorderLayout.CENTER);
        p.add(Arayuz.satir(FlowLayout.RIGHT, okundu), BorderLayout.SOUTH);
        return p;
    }

    private JPanel profilSekmesi() {
        JButton guncelle = Arayuz.anaButon("Bilgileri Güncelle");
        guncelle.addActionListener(e -> Arayuz.guvenli(this, () -> {
            facade.profilGuncelle(profilAd.getText(), profilSoyad.getText(), profilEposta.getText(), profilTelefon.getText());
            Arayuz.bilgi(this, "Profil bilgileriniz güncellendi.");
            profiliDoldur();
        }));

        JPanel profilKart = Arayuz.kart();
        profilKart.setLayout(new BorderLayout());
        profilKart.add(new Arayuz.Form()
                .tamSatir(Arayuz.baslik("Profil Bilgilerim", 16f))
                .ekle("Müşteri No", profilNo)
                .ekle("Kayıt Tarihi", profilKayit)
                .ekle("Ad", profilAd)
                .ekle("Soyad", profilSoyad)
                .ekle("E-posta", profilEposta)
                .ekle("Telefon", profilTelefon)
                .tamSatir(guncelle)
                .esnekBosluk()
                .getPanel(), BorderLayout.CENTER);

        final JPasswordField eski = new JPasswordField(20);
        final JPasswordField yeni = new JPasswordField(20);
        final JPasswordField tekrar = new JPasswordField(20);
        JButton sifreButonu = Arayuz.anaButon("Şifreyi Değiştir");
        sifreButonu.addActionListener(e -> Arayuz.guvenli(this, () -> {
            facade.sifreDegistir(new String(eski.getPassword()), new String(yeni.getPassword()), new String(tekrar.getPassword()));
            eski.setText("");
            yeni.setText("");
            tekrar.setText("");
            Arayuz.bilgi(this, "Şifreniz başarıyla değiştirildi.");
        }));

        JPanel sifreKart = Arayuz.kart();
        sifreKart.setLayout(new BorderLayout());
        sifreKart.add(new Arayuz.Form()
                .tamSatir(Arayuz.baslik("Şifre Değiştir", 16f))
                .ekle("Mevcut şifre", eski)
                .ekle("Yeni şifre", yeni)
                .ekle("Yeni şifre (tekrar)", tekrar)
                .tamSatir(sifreButonu)
                .esnekBosluk()
                .getPanel(), BorderLayout.CENTER);

        JPanel p = new JPanel(new GridLayout(1, 2, 16, 0));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        p.add(profilKart);
        p.add(sifreKart);
        return p;
    }

    // ------------------------------------------------------------------ İşlemler

    private void rezervasyonYap(OdaAramaSonucu secilen, LocalDate giris, LocalDate cikis, int kisi) {
        String ozet = "Oda " + secilen.getOda().getOdaNo() + " (" + secilen.getOda().getTip().getAd() + ")\n"
                + TarihYardimcisi.ekran(giris) + " - " + TarihYardimcisi.ekran(cikis) + "  •  "
                + secilen.getGeceSayisi() + " gece  •  " + kisi + " kişi\n"
                + "Toplam tutar: " + TarihYardimcisi.para(secilen.getToplamTutar())
                + "\n\nRezervasyonu onaylıyor musunuz?";
        if (!Arayuz.onayla(this, ozet)) {
            return;
        }
        Rezervasyon r = facade.rezervasyonOlustur(secilen.getOda().getId(), giris, cikis, kisi);
        Arayuz.bilgi(this, "#" + r.getId() + " numaralı rezervasyonunuz oluşturuldu.\nÖdeme otele girişte resepsiyonda alınacaktır.");
    }

    private void detayGoster() {
        Rezervasyon r = Arayuz.seciliSatirZorunlu(rezervasyonTablosu, rezervasyonModeli, "rezervasyon");
        new RezervasyonDetayDialog(this, facade, r.getId()).setVisible(true);
    }

    private void iptalEt() {
        Rezervasyon r = Arayuz.seciliSatirZorunlu(rezervasyonTablosu, rezervasyonModeli, "rezervasyon");
        if (Arayuz.onayla(this, "#" + r.getId() + " numaralı rezervasyonunuz (Oda " + r.getOdaNo() + ", "
                + TarihYardimcisi.ekran(r.getGirisTarihi()) + ") iptal edilsin mi?")) {
            facade.rezervasyonIptal(r.getId());
            Arayuz.bilgi(this, "Rezervasyonunuz iptal edildi.");
        }
    }

    private void oturumuKapat() {
        facade.gozlemciCikar(this);
        facade.cikisYap();
        dispose();
        new GirisEkrani(facade).setVisible(true);
    }

    // ------------------------------------------------------------------ Yenileme

    private void tumunuYenile() {
        rezervasyonModeli.setSatirlar(facade.rezervasyonlarim());
        gecmisModeli.setSatirlar(facade.gecmisKonaklamalarim());
        double toplam = 0;
        for (Rezervasyon r : gecmisModeli.getSatirlar()) {
            toplam += r.getToplamTutar();
        }
        gecmisOzeti.setText(gecmisModeli.getRowCount() + " konaklama  •  Toplam harcama: " + TarihYardimcisi.para(toplam));
        bildirimleriYenile();
        profiliDoldur();
    }

    private void bildirimleriYenile() {
        bildirimModeli.setSatirlar(facade.bildirimlerim());
        int okunmamis = facade.okunmamisBildirimSayisi();
        sekmeler.setTitleAt(SEKME_BILDIRIM, okunmamis > 0 ? "Bildirimlerim (" + okunmamis + ")" : "Bildirimlerim");
        sekmeler.setForegroundAt(SEKME_BILDIRIM, okunmamis > 0 ? Arayuz.ANA_RENK : null);
    }

    private void profiliDoldur() {
        Kullanici k = facade.getAktifKullanici();
        if (k == null) {
            return;
        }
        profilNo.setText(k.getKullaniciNo());
        profilKayit.setText(TarihYardimcisi.ekran(k.getKayitTarihi()));
        profilAd.setText(k.getAd());
        profilSoyad.setText(k.getSoyad());
        profilEposta.setText(k.getEposta());
        profilTelefon.setText(k.getTelefon());
        ustBant.setAltBaslik(altBaslik());
    }

    /** Observer: bir rezervasyon olayı yayınlandığında ekran kendiliğinden yenilenir. */
    @Override
    public void guncelle(RezervasyonOlayi olay) {
        SwingUtilities.invokeLater(() -> {
            if (facade.getAktifKullanici() != null && isDisplayable()) {
                Arayuz.guvenli(this, this::tumunuYenile);
            }
        });
    }

    // ------------------------------------------------------------------ Yardımcılar

    private JPanel sekmePaneli() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(Arayuz.ARKA_PLAN);
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        return p;
    }

    static MouseAdapter ciftTiklama(Runnable islem) {
        return new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && SwingUtilities.isLeftMouseButton(e)) {
                    islem.run();
                }
            }
        };
    }
}
