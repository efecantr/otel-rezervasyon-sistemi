package com.ekip11.otel.arayuz;

import com.ekip11.otel.model.Musteri;
import com.ekip11.otel.model.Odeme;
import com.ekip11.otel.model.Rezervasyon;
import com.ekip11.otel.servis.OtelYonetimFacade;
import com.ekip11.otel.yardimci.TarihYardimcisi;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;
import java.util.List;

/** Personel: müşteri detayında rezervasyonlar, geçmiş konaklamalar ve ödeme durumları. */
public class MusteriDetayDialog extends JDialog {

    public MusteriDetayDialog(Window sahip, OtelYonetimFacade facade, int musteriId) {
        super(sahip, "Müşteri Detayı", ModalityType.APPLICATION_MODAL);
        Musteri m = facade.musteriGetir(musteriId);
        List<Rezervasyon> rezervasyonlar = facade.musterininRezervasyonlari(musteriId);
        List<Rezervasyon> gecmis = facade.musterininGecmisKonaklamalari(musteriId);
        List<Odeme> odemeler = facade.musterininOdemeleri(musteriId);

        double toplamBorc = 0;
        double toplamOdenen = 0;
        for (Rezervasyon r : rezervasyonlar) {
            if (r.getDurum().odemeKabulEder()) {
                toplamBorc += r.kalanTutar();
            }
            toplamOdenen += r.getOdenenTutar();
        }

        JPanel bilgiler = new JPanel(new GridLayout(2, 4, 16, 8));
        bilgiler.setOpaque(false);
        alan(bilgiler, "Müşteri", m.getAdSoyad() + " (" + m.getKullaniciNo() + ")");
        alan(bilgiler, "E-posta", m.getEposta());
        alan(bilgiler, "Telefon", m.getTelefon());
        alan(bilgiler, "Kayıt Tarihi", TarihYardimcisi.ekran(m.getKayitTarihi()));
        alan(bilgiler, "Rezervasyon Sayısı", String.valueOf(rezervasyonlar.size()));
        alan(bilgiler, "Geçmiş Konaklama", String.valueOf(gecmis.size()));
        alan(bilgiler, "Toplam Ödenen", TarihYardimcisi.para(toplamOdenen));
        alan(bilgiler, "Açık Bakiye", TarihYardimcisi.para(toplamBorc));
        JPanel ust = Arayuz.kart();
        ust.setLayout(new BorderLayout());
        ust.add(bilgiler, BorderLayout.CENTER);

        ListeTabloModeli<Rezervasyon> rezModeli = rezervasyonModeli();
        rezModeli.setSatirlar(rezervasyonlar);
        ListeTabloModeli<Rezervasyon> gecmisModeli = rezervasyonModeli();
        gecmisModeli.setSatirlar(gecmis);
        ListeTabloModeli<Odeme> odemeModeli = new ListeTabloModeli<Odeme>()
                .zaman("Tarih", 120, Odeme::getOdemeZamani)
                .sayi("Rez. No", 60, Odeme::getRezervasyonId)
                .metin("Oda", 50, Odeme::getOdaNo)
                .metin("Yöntem", 90, Odeme::getYontem)
                .para("Tutar", 100, Odeme::getTutar)
                .para("Tahsil Edilen", 100, Odeme::getTahsilEdilen)
                .metin("Açıklama", 300, Odeme::getAciklama);
        odemeModeli.setSatirlar(odemeler);

        final JTable rezTablo = Arayuz.tablo(rezModeli);
        rezTablo.addMouseListener(MusteriPaneli.ciftTiklama(() -> Arayuz.guvenli(this, () -> {
            Rezervasyon r = Arayuz.seciliSatirZorunlu(rezTablo, rezModeli, "rezervasyon");
            new RezervasyonDetayDialog(this, facade, r.getId()).setVisible(true);
        })));

        JTabbedPane sekmeler = new JTabbedPane();
        sekmeler.addTab("Rezervasyonlar (" + rezervasyonlar.size() + ")", Arayuz.kaydir(rezTablo));
        sekmeler.addTab("Geçmiş Konaklamalar (" + gecmis.size() + ")", Arayuz.kaydir(Arayuz.tablo(gecmisModeli)));
        sekmeler.addTab("Ödemeler (" + odemeler.size() + ")", Arayuz.kaydir(Arayuz.tablo(odemeModeli)));

        JButton kapat = Arayuz.buton("Kapat");
        kapat.addActionListener(e -> dispose());

        JPanel kok = new JPanel(new BorderLayout(0, 12));
        kok.setBackground(Arayuz.ARKA_PLAN);
        kok.setBorder(BorderFactory.createEmptyBorder(14, 14, 10, 14));
        kok.add(ust, BorderLayout.NORTH);
        kok.add(sekmeler, BorderLayout.CENTER);
        kok.add(Arayuz.satir(FlowLayout.RIGHT, kapat), BorderLayout.SOUTH);
        setContentPane(kok);
        setSize(1000, 600);
        setLocationRelativeTo(sahip);
    }

    private static ListeTabloModeli<Rezervasyon> rezervasyonModeli() {
        return new ListeTabloModeli<Rezervasyon>()
                .sayi("No", 50, Rezervasyon::getId)
                .metin("Oda", 50, Rezervasyon::getOdaNo)
                .metin("Tip", 70, r -> r.getOdaTipi().getAd())
                .tarih("Giriş", 90, Rezervasyon::getGirisTarihi)
                .tarih("Çıkış", 90, Rezervasyon::getCikisTarihi)
                .sayi("Kişi", 45, Rezervasyon::getKisiSayisi)
                .para("Toplam", 100, Rezervasyon::getToplamTutar)
                .para("Ödenen", 100, Rezervasyon::getOdenenTutar)
                .durum("Ödeme", 95, Rezervasyon::odemeDurumu)
                .durum("Durum", 95, r -> r.getDurum().getAd());
    }

    private void alan(JPanel panel, String etiket, String deger) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        JLabel d = new JLabel(deger);
        d.setFont(d.getFont().deriveFont(Font.BOLD));
        p.add(Arayuz.soluk(etiket), BorderLayout.NORTH);
        p.add(d, BorderLayout.CENTER);
        panel.add(p);
    }
}
