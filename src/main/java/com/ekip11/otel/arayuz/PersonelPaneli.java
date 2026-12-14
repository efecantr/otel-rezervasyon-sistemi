package com.ekip11.otel.arayuz;

import com.ekip11.otel.durum.RezervasyonDurumu;
import com.ekip11.otel.gozlemci.IRezervasyonGozlemcisi;
import com.ekip11.otel.gozlemci.RezervasyonOlayi;
import com.ekip11.otel.model.Kullanici;
import com.ekip11.otel.model.Musteri;
import com.ekip11.otel.model.Oda;
import com.ekip11.otel.model.OdaDurumu;
import com.ekip11.otel.model.OdaTipi;
import com.ekip11.otel.model.Odeme;
import com.ekip11.otel.model.Personel;
import com.ekip11.otel.model.Rezervasyon;
import com.ekip11.otel.model.RezervasyonFiltresi;
import com.ekip11.otel.servis.OtelYonetimFacade;
import com.ekip11.otel.yardimci.TarihYardimcisi;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.util.Map;

/**
 * Otel personeli paneli: rezervasyon (filtreleme, müşteri adına rezervasyon, güncelleme,
 * check-in / check-out, iptal, ödeme), müşteri yönetimi, oda yönetimi ve ödeme kayıtları.
 *
 * Panel bir Observer'dır: herhangi bir rezervasyon olayında listeler ve üstteki doluluk
 * özeti kendiliğinden yenilenir.
 */
public class PersonelPaneli extends JFrame implements IRezervasyonGozlemcisi {

    private final OtelYonetimFacade facade;
    private final JLabel ozetEtiketi = new JLabel();

    // ---------------- Rezervasyonlar
    private final JCheckBox tarihFiltresi = new JCheckBox("Tarih aralığı:");
    private final JSpinner filtreBaslangic = Arayuz.tarihSecici(LocalDate.now());
    private final JSpinner filtreBitis = Arayuz.tarihSecici(LocalDate.now().plusDays(30));
    private final JTextField filtreMusteri = Arayuz.metinAlani("Ad, soyad veya müşteri no", 14);
    private final JTextField filtreOdaNo = Arayuz.metinAlani("Oda no", 5);
    private final JComboBox<Object> filtreOdaTipi = new JComboBox<>();
    private final JComboBox<Object> filtreDurum = new JComboBox<>();
    private final ListeTabloModeli<Rezervasyon> rezervasyonModeli = new ListeTabloModeli<Rezervasyon>()
            .sayi("No", 45, Rezervasyon::getId)
            .metin("Müşteri", 130, Rezervasyon::getMusteriAdSoyad)
            .metin("Müşteri No", 75, Rezervasyon::getMusteriNo)
            .metin("Oda", 45, Rezervasyon::getOdaNo)
            .metin("Tip", 65, r -> r.getOdaTipi().getAd())
            .tarih("Giriş", 85, Rezervasyon::getGirisTarihi)
            .tarih("Çıkış", 85, Rezervasyon::getCikisTarihi)
            .sayi("Kişi", 40, Rezervasyon::getKisiSayisi)
            .para("Toplam", 95, Rezervasyon::getToplamTutar)
            .para("Kalan", 95, Rezervasyon::kalanTutar)
            .durum("Ödeme", 90, Rezervasyon::odemeDurumu)
            .durum("Durum", 90, r -> r.getDurum().getAd());
    private final JTable rezervasyonTablosu = Arayuz.tablo(rezervasyonModeli);
    private final JLabel rezervasyonSayisi = Arayuz.soluk(" ");

    // ---------------- Müşteriler
    private final JTextField musteriArama = Arayuz.metinAlani("Ad, soyad, telefon veya müşteri no ile ara", 28);
    private final ListeTabloModeli<Musteri> musteriModeli = new ListeTabloModeli<Musteri>()
            .metin("Müşteri No", 80, Kullanici::getKullaniciNo)
            .metin("Ad", 110, Kullanici::getAd)
            .metin("Soyad", 110, Kullanici::getSoyad)
            .metin("E-posta", 190, Kullanici::getEposta)
            .metin("Telefon", 110, Kullanici::getTelefon)
            .tarih("Kayıt Tarihi", 100, Kullanici::getKayitTarihi);
    private final JTable musteriTablosu = Arayuz.tablo(musteriModeli);

    // ---------------- Odalar
    private final JTextField odaNoArama = Arayuz.metinAlani("Oda no", 6);
    private final JComboBox<Object> odaTipiArama = new JComboBox<>();
    private final JSpinner odaKapasiteArama = Arayuz.sayiSecici(1, 1, 6);
    private final ListeTabloModeli<Oda> odaModeli = new ListeTabloModeli<Oda>()
            .metin("Oda No", 60, Oda::getOdaNo)
            .metin("Tip", 75, o -> o.getTip().getAd())
            .sayi("Kapasite", 65, Oda::getKapasite)
            .para("Gecelik Fiyat", 105, Oda::getGecelikFiyat)
            .metin("Özellikler", 420, Oda::getOzellikler)
            .durum("Durum", 95, o -> o.getDurum().getAd());
    private final JTable odaTablosu = Arayuz.tablo(odaModeli);

    // ---------------- Ödemeler
    private final JTextField odemeArama = Arayuz.metinAlani("Müşteri, oda no, yöntem veya rezervasyon no", 26);
    private final ListeTabloModeli<Odeme> odemeModeli = new ListeTabloModeli<Odeme>()
            .sayi("No", 45, Odeme::getId)
            .zaman("Tarih", 115, Odeme::getOdemeZamani)
            .sayi("Rez. No", 55, Odeme::getRezervasyonId)
            .metin("Müşteri", 120, Odeme::getMusteriAdSoyad)
            .metin("Oda", 45, Odeme::getOdaNo)
            .metin("Yöntem", 80, Odeme::getYontem)
            .para("Tutar", 95, Odeme::getTutar)
            .para("Tahsil Edilen", 100, Odeme::getTahsilEdilen)
            .metin("Açıklama", 280, Odeme::getAciklama)
            .metin("Personel", 110, Odeme::getPersonelAdSoyad);
    private final JTable odemeTablosu = Arayuz.tablo(odemeModeli);

    public PersonelPaneli(OtelYonetimFacade facade) {
        super("Personel Paneli - Otel Rezervasyon Sistemi");
        this.facade = facade;
        Kullanici k = facade.getAktifKullanici();
        String gorev = k instanceof Personel ? ((Personel) k).getGorev() : "Personel";

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(1320, 800);
        setMinimumSize(new Dimension(1100, 650));
        setLocationRelativeTo(null);

        JButton cikis = Arayuz.buton("Çıkış Yap");
        cikis.addActionListener(e -> oturumuKapat());
        ozetEtiketi.setForeground(Color.WHITE);
        UstBant ustBant = new UstBant("Otel Yönetim Paneli", k.getAdSoyad() + "  •  " + gorev + "  •  " + k.getKullaniciNo(),
                ozetEtiketi, cikis);

        JTabbedPane sekmeler = new JTabbedPane();
        sekmeler.addTab("Rezervasyonlar", rezervasyonSekmesi());
        sekmeler.addTab("Müşteriler", musteriSekmesi());
        sekmeler.addTab("Odalar", odaSekmesi());
        sekmeler.addTab("Ödemeler", odemeSekmesi());

        JPanel kok = new JPanel(new BorderLayout());
        kok.setBackground(Arayuz.ARKA_PLAN);
        kok.add(ustBant, BorderLayout.NORTH);
        kok.add(sekmeler, BorderLayout.CENTER);
        setContentPane(kok);

        facade.gozlemciEkle(this); // Observer kaydı
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                facade.gozlemciCikar(PersonelPaneli.this);
            }
        });
        tumunuYenile();
    }

    // =====================================================================
    // Rezervasyonlar sekmesi
    // =====================================================================

    private JPanel rezervasyonSekmesi() {
        filtreOdaTipi.addItem("Tüm tipler");
        for (OdaTipi t : OdaTipi.values()) {
            filtreOdaTipi.addItem(t);
        }
        filtreDurum.addItem("Tüm durumlar");
        for (RezervasyonDurumu d : facade.rezervasyonDurumlari()) {
            filtreDurum.addItem(d);
        }
        tarihFiltresi.setOpaque(false);
        tarihFiltresi.addActionListener(e -> tarihAlanlariniGuncelle());
        tarihAlanlariniGuncelle();

        JButton filtrele = Arayuz.anaButon("Filtrele");
        filtrele.addActionListener(e -> Arayuz.guvenli(this, this::rezervasyonlariYenile));
        JButton temizle = Arayuz.buton("Temizle");
        temizle.addActionListener(e -> Arayuz.guvenli(this, () -> {
            tarihFiltresi.setSelected(false);
            tarihAlanlariniGuncelle();
            filtreMusteri.setText("");
            filtreOdaNo.setText("");
            filtreOdaTipi.setSelectedIndex(0);
            filtreDurum.setSelectedIndex(0);
            rezervasyonlariYenile();
        }));
        filtreMusteri.addActionListener(e -> Arayuz.guvenli(this, this::rezervasyonlariYenile));
        filtreOdaNo.addActionListener(e -> Arayuz.guvenli(this, this::rezervasyonlariYenile));

        JPanel filtreler = Arayuz.kart();
        filtreler.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 2));
        filtreler.add(tarihFiltresi);
        filtreler.add(filtreBaslangic);
        filtreler.add(new JLabel("-"));
        filtreler.add(filtreBitis);
        filtreler.add(new JLabel("Müşteri:"));
        filtreler.add(filtreMusteri);
        filtreler.add(new JLabel("Oda:"));
        filtreler.add(filtreOdaNo);
        filtreler.add(filtreOdaTipi);
        filtreler.add(filtreDurum);
        filtreler.add(filtrele);
        filtreler.add(temizle);

        JButton yeni = Arayuz.anaButon("+ Yeni Rezervasyon");
        yeni.addActionListener(e -> Arayuz.guvenli(this, () -> new RezervasyonOlusturDialog(this, facade, null).goster()));
        JButton detay = Arayuz.buton("Detay");
        detay.addActionListener(e -> Arayuz.guvenli(this, this::rezervasyonDetayi));
        JButton guncelle = Arayuz.buton("Güncelle");
        guncelle.addActionListener(e -> Arayuz.guvenli(this, this::rezervasyonGuncelle));
        JButton checkIn = Arayuz.basariButon("Check-in");
        checkIn.addActionListener(e -> Arayuz.guvenli(this, this::checkIn));
        JButton checkOut = Arayuz.anaButon("Check-out");
        checkOut.addActionListener(e -> Arayuz.guvenli(this, this::checkOut));
        JButton odeme = Arayuz.buton("Ödeme Al");
        odeme.addActionListener(e -> Arayuz.guvenli(this, this::odemeAl));
        JButton iptal = Arayuz.tehlikeButon("İptal Et");
        iptal.addActionListener(e -> Arayuz.guvenli(this, this::rezervasyonIptal));

        rezervasyonTablosu.addMouseListener(MusteriPaneli.ciftTiklama(() -> Arayuz.guvenli(this, this::rezervasyonDetayi)));

        JPanel alt = new JPanel(new BorderLayout());
        alt.setOpaque(false);
        alt.add(rezervasyonSayisi, BorderLayout.WEST);
        alt.add(Arayuz.satir(FlowLayout.RIGHT, yeni, detay, guncelle, odeme, checkIn, checkOut, iptal), BorderLayout.EAST);

        JPanel p = sekmePaneli();
        p.add(filtreler, BorderLayout.NORTH);
        p.add(Arayuz.kaydir(rezervasyonTablosu), BorderLayout.CENTER);
        p.add(alt, BorderLayout.SOUTH);
        return p;
    }

    private void tarihAlanlariniGuncelle() {
        filtreBaslangic.setEnabled(tarihFiltresi.isSelected());
        filtreBitis.setEnabled(tarihFiltresi.isSelected());
    }

    private void rezervasyonlariYenile() {
        RezervasyonFiltresi f = new RezervasyonFiltresi()
                .setMusteriMetni(filtreMusteri.getText())
                .setOdaNo(filtreOdaNo.getText());
        if (tarihFiltresi.isSelected()) {
            f.setBaslangic(Arayuz.tarih(filtreBaslangic)).setBitis(Arayuz.tarih(filtreBitis));
        }
        Object tip = filtreOdaTipi.getSelectedItem();
        if (tip instanceof OdaTipi) {
            f.setOdaTipi((OdaTipi) tip);
        }
        Object durum = filtreDurum.getSelectedItem();
        if (durum instanceof RezervasyonDurumu) {
            f.setDurumKodu(((RezervasyonDurumu) durum).getKod());
        }
        rezervasyonModeli.setSatirlar(facade.rezervasyonlariFiltrele(f));
        rezervasyonSayisi.setText(rezervasyonModeli.getRowCount() + " rezervasyon listeleniyor  •  çift tıklayarak detay açabilirsiniz");
    }

    private Rezervasyon seciliRezervasyon() {
        return Arayuz.seciliSatirZorunlu(rezervasyonTablosu, rezervasyonModeli, "rezervasyon");
    }

    private void rezervasyonDetayi() {
        new RezervasyonDetayDialog(this, facade, seciliRezervasyon().getId()).setVisible(true);
    }

    private void rezervasyonGuncelle() {
        Rezervasyon r = facade.rezervasyonDetayi(seciliRezervasyon().getId());
        r.getDurum().guncellemeyiDogrula(); // State: yalnızca "Onaylandı" durumunda güncellenebilir
        if (new RezervasyonGuncelleDialog(this, facade, r).goster()) {
            Arayuz.bilgi(this, "#" + r.getId() + " numaralı rezervasyon güncellendi.");
        }
    }

    private void checkIn() {
        Rezervasyon r = seciliRezervasyon();
        if (Arayuz.onayla(this, "#" + r.getId() + " - " + r.getMusteriAdSoyad() + " için Oda " + r.getOdaNo()
                + "'e check-in yapılsın mı?")) {
            facade.checkIn(r.getId());
            Arayuz.bilgi(this, "Check-in tamamlandı. Oda " + r.getOdaNo() + " artık 'Dolu'.");
        }
    }

    private void checkOut() {
        Rezervasyon r = seciliRezervasyon();
        if (Arayuz.onayla(this, "#" + r.getId() + " - " + r.getMusteriAdSoyad() + " için check-out yapılsın mı?")) {
            facade.checkOut(r.getId());
            Arayuz.bilgi(this, "Check-out tamamlandı. Oda " + r.getOdaNo() + " temizliğe alındı.");
        }
    }

    private void odemeAl() {
        Rezervasyon r = facade.rezervasyonDetayi(seciliRezervasyon().getId());
        if (!r.getDurum().odemeKabulEder()) {
            Arayuz.uyari(this, "'" + r.getDurum().getAd() + "' durumundaki rezervasyon için ödeme alınamaz.");
            return;
        }
        if (r.kalanTutar() == 0) {
            Arayuz.bilgi(this, "#" + r.getId() + " numaralı rezervasyonun ödemesi tamamlanmış.");
            return;
        }
        if (new OdemeDialog(this, facade, r).goster()) {
            Arayuz.bilgi(this, "Ödeme kaydedildi.");
        }
    }

    private void rezervasyonIptal() {
        Rezervasyon r = seciliRezervasyon();
        if (Arayuz.onayla(this, "#" + r.getId() + " - " + r.getMusteriAdSoyad() + " (Oda " + r.getOdaNo() + ", "
                + TarihYardimcisi.ekran(r.getGirisTarihi()) + ") rezervasyonu iptal edilsin mi?")) {
            facade.rezervasyonIptal(r.getId());
            Arayuz.bilgi(this, "Rezervasyon iptal edildi.");
        }
    }

    // =====================================================================
    // Müşteriler sekmesi
    // =====================================================================

    private JPanel musteriSekmesi() {
        JButton ara = Arayuz.anaButon("Ara");
        ara.addActionListener(e -> Arayuz.guvenli(this, this::musterileriYenile));
        musteriArama.addActionListener(e -> Arayuz.guvenli(this, this::musterileriYenile));

        JButton yeni = Arayuz.anaButon("+ Yeni Müşteri");
        yeni.addActionListener(e -> Arayuz.guvenli(this, () -> {
            if (new MusteriFormDialog(this, facade, null).goster()) {
                musterileriYenile();
            }
        }));
        JButton detay = Arayuz.buton("Detay");
        detay.addActionListener(e -> Arayuz.guvenli(this, this::musteriDetayi));
        JButton duzenle = Arayuz.buton("Düzenle");
        duzenle.addActionListener(e -> Arayuz.guvenli(this, () -> {
            Musteri m = seciliMusteri();
            if (new MusteriFormDialog(this, facade, m).goster()) {
                musterileriYenile();
            }
        }));
        JButton rezervasyon = Arayuz.buton("Adına Rezervasyon");
        rezervasyon.addActionListener(e -> Arayuz.guvenli(this,
                () -> new RezervasyonOlusturDialog(this, facade, seciliMusteri()).goster()));
        JButton sil = Arayuz.tehlikeButon("Sil");
        sil.addActionListener(e -> Arayuz.guvenli(this, () -> {
            Musteri m = seciliMusteri();
            if (Arayuz.onayla(this, m.getAdSoyad() + " (" + m.getKullaniciNo() + ") kaydı kalıcı olarak silinsin mi?")) {
                facade.musteriSil(m.getId());
                musterileriYenile();
                Arayuz.bilgi(this, "Müşteri kaydı silindi.");
            }
        }));
        musteriTablosu.addMouseListener(MusteriPaneli.ciftTiklama(() -> Arayuz.guvenli(this, this::musteriDetayi)));

        JPanel ust = Arayuz.kart();
        ust.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 2));
        ust.add(musteriArama);
        ust.add(ara);

        JPanel p = sekmePaneli();
        p.add(ust, BorderLayout.NORTH);
        p.add(Arayuz.kaydir(musteriTablosu), BorderLayout.CENTER);
        p.add(Arayuz.satir(FlowLayout.RIGHT, yeni, detay, duzenle, rezervasyon, sil), BorderLayout.SOUTH);
        return p;
    }

    private Musteri seciliMusteri() {
        return Arayuz.seciliSatirZorunlu(musteriTablosu, musteriModeli, "müşteri");
    }

    private void musteriDetayi() {
        new MusteriDetayDialog(this, facade, seciliMusteri().getId()).setVisible(true);
    }

    private void musterileriYenile() {
        musteriModeli.setSatirlar(facade.musterileriAra(musteriArama.getText()));
    }

    // =====================================================================
    // Odalar sekmesi
    // =====================================================================

    private JPanel odaSekmesi() {
        odaTipiArama.addItem("Tüm tipler");
        for (OdaTipi t : OdaTipi.values()) {
            odaTipiArama.addItem(t);
        }
        JButton ara = Arayuz.anaButon("Ara");
        ara.addActionListener(e -> Arayuz.guvenli(this, this::odalariYenile));
        odaNoArama.addActionListener(e -> Arayuz.guvenli(this, this::odalariYenile));

        JButton yeni = Arayuz.anaButon("+ Yeni Oda");
        yeni.addActionListener(e -> Arayuz.guvenli(this, () -> {
            if (new OdaFormDialog(this, facade, null).goster()) {
                odalariYenile();
            }
        }));
        JButton duzenle = Arayuz.buton("Düzenle");
        duzenle.addActionListener(e -> Arayuz.guvenli(this, () -> {
            if (new OdaFormDialog(this, facade, seciliOda()).goster()) {
                odalariYenile();
            }
        }));
        JButton durum = Arayuz.buton("Durum Değiştir");
        durum.addActionListener(e -> Arayuz.guvenli(this, this::odaDurumuDegistir));
        JButton sil = Arayuz.tehlikeButon("Sil");
        sil.addActionListener(e -> Arayuz.guvenli(this, () -> {
            Oda o = seciliOda();
            if (Arayuz.onayla(this, "Oda " + o.getOdaNo() + " kalıcı olarak silinsin mi?")) {
                facade.odaSil(o.getId());
                odalariYenile();
                Arayuz.bilgi(this, "Oda silindi.");
            }
        }));

        JPanel ust = Arayuz.kart();
        ust.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 2));
        ust.add(new JLabel("Oda no:"));
        ust.add(odaNoArama);
        ust.add(new JLabel("Tip:"));
        ust.add(odaTipiArama);
        ust.add(new JLabel("En az kapasite:"));
        ust.add(odaKapasiteArama);
        ust.add(ara);

        JPanel p = sekmePaneli();
        p.add(ust, BorderLayout.NORTH);
        p.add(Arayuz.kaydir(odaTablosu), BorderLayout.CENTER);
        p.add(Arayuz.satir(FlowLayout.RIGHT, yeni, duzenle, durum, sil), BorderLayout.SOUTH);
        return p;
    }

    private Oda seciliOda() {
        return Arayuz.seciliSatirZorunlu(odaTablosu, odaModeli, "oda");
    }

    private void odaDurumuDegistir() {
        Oda o = seciliOda();
        Object[] secenekler = facade.elleAtanabilirOdaDurumlari().toArray();
        Object secim = JOptionPane.showInputDialog(this,
                "Oda " + o.getOdaNo() + " (şu an: " + o.getDurum().getAd() + ")\nYeni durum:\n"
                        + "('Rezerve' ve 'Dolu' durumları rezervasyon işlemleriyle otomatik atanır.)",
                "Oda Durumu", JOptionPane.QUESTION_MESSAGE, null, secenekler, secenekler[0]);
        if (secim == null) {
            return;
        }
        OdaDurumu istenen = (OdaDurumu) secim;
        OdaDurumu uygulanan = facade.odaDurumuDegistir(o.getId(), istenen);
        odalariYenile();
        ozetiYenile();
        if (uygulanan != istenen) {
            Arayuz.bilgi(this, "Odaya ait onaylı rezervasyon bulunduğu için durum '" + uygulanan.getAd() + "' olarak ayarlandı.");
        }
    }

    private void odalariYenile() {
        Object tip = odaTipiArama.getSelectedItem();
        int minKapasite = Arayuz.sayi(odaKapasiteArama);
        odaModeli.setSatirlar(facade.odalariAra(odaNoArama.getText(), tip instanceof OdaTipi ? (OdaTipi) tip : null,
                minKapasite > 1 ? minKapasite : null));
    }

    // =====================================================================
    // Ödemeler sekmesi
    // =====================================================================

    private JPanel odemeSekmesi() {
        JButton ara = Arayuz.anaButon("Ara");
        ara.addActionListener(e -> Arayuz.guvenli(this, this::odemeleriYenile));
        odemeArama.addActionListener(e -> Arayuz.guvenli(this, this::odemeleriYenile));
        JButton sil = Arayuz.tehlikeButon("Ödeme Kaydını İptal Et");
        sil.addActionListener(e -> Arayuz.guvenli(this, () -> {
            Odeme o = Arayuz.seciliSatirZorunlu(odemeTablosu, odemeModeli, "ödeme");
            if (Arayuz.onayla(this, "#" + o.getId() + " numaralı " + TarihYardimcisi.para(o.getTutar())
                    + " tutarındaki ödeme kaydı iptal edilip silinsin mi?")) {
                facade.odemeSil(o.getId());
                Arayuz.bilgi(this, "Ödeme kaydı iptal edildi.");
            }
        }));

        JPanel ust = Arayuz.kart();
        ust.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 2));
        ust.add(odemeArama);
        ust.add(ara);
        JLabel not = Arayuz.soluk("Yeni ödeme, Rezervasyonlar sekmesinde 'Ödeme Al' ile kaydedilir.");

        JPanel alt = new JPanel(new BorderLayout());
        alt.setOpaque(false);
        alt.add(not, BorderLayout.WEST);
        alt.add(Arayuz.satir(FlowLayout.RIGHT, sil), BorderLayout.EAST);

        JPanel p = sekmePaneli();
        p.add(ust, BorderLayout.NORTH);
        p.add(Arayuz.kaydir(odemeTablosu), BorderLayout.CENTER);
        p.add(alt, BorderLayout.SOUTH);
        return p;
    }

    private void odemeleriYenile() {
        odemeModeli.setSatirlar(facade.odemeleriAra(odemeArama.getText()));
    }

    // =====================================================================
    // Genel
    // =====================================================================

    private void ozetiYenile() {
        Map<OdaDurumu, Integer> s = facade.odaDurumOzeti();
        ozetEtiketi.setText("<html><div style='text-align:right'>"
                + "<b>Müsait</b> " + s.get(OdaDurumu.MUSAIT)
                + " &nbsp; <b>Rezerve</b> " + s.get(OdaDurumu.REZERVE)
                + " &nbsp; <b>Dolu</b> " + s.get(OdaDurumu.DOLU)
                + " &nbsp; <b>Temizlikte</b> " + s.get(OdaDurumu.TEMIZLIKTE)
                + " &nbsp; <b>Bakımda</b> " + s.get(OdaDurumu.BAKIMDA)
                + "<br>Bugün giriş bekleyen: <b>" + facade.bugunGirisBekleyenSayisi()
                + "</b> &nbsp; Çıkış bekleyen: <b>" + facade.cikisBekleyenSayisi() + "</b></div></html>");
        ozetEtiketi.setFont(ozetEtiketi.getFont().deriveFont(Font.PLAIN, 12.5f));
        ozetEtiketi.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 16));
    }

    private void tumunuYenile() {
        rezervasyonlariYenile();
        musterileriYenile();
        odalariYenile();
        odemeleriYenile();
        ozetiYenile();
    }

    /** Observer: rezervasyon olaylarında tüm listeler ve özet kendiliğinden yenilenir. */
    @Override
    public void guncelle(RezervasyonOlayi olay) {
        SwingUtilities.invokeLater(() -> {
            if (facade.getAktifKullanici() != null && isDisplayable()) {
                Arayuz.guvenli(this, this::tumunuYenile);
            }
        });
    }

    private void oturumuKapat() {
        facade.gozlemciCikar(this);
        facade.cikisYap();
        dispose();
        new GirisEkrani(facade).setVisible(true);
    }

    private JPanel sekmePaneli() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(Arayuz.ARKA_PLAN);
        p.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        return p;
    }
}
