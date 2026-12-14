package com.ekip11.otel.arayuz;

import com.ekip11.otel.model.Odeme;
import com.ekip11.otel.model.Rezervasyon;
import com.ekip11.otel.servis.OtelYonetimFacade;
import com.ekip11.otel.yardimci.TarihYardimcisi;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;

/** Bir rezervasyonun tüm ayrıntıları ve ödeme geçmişi (müşteri ve personel ortak kullanır). */
public class RezervasyonDetayDialog extends JDialog {

    public RezervasyonDetayDialog(Window sahip, OtelYonetimFacade facade, int rezervasyonId) {
        super(sahip, "Rezervasyon Detayı", ModalityType.APPLICATION_MODAL);
        Rezervasyon r = facade.rezervasyonDetayi(rezervasyonId); // erişim kontrolü facade'da

        JPanel bilgiler = new JPanel(new GridLayout(0, 4, 14, 8));
        bilgiler.setOpaque(false);
        alan(bilgiler, "Rezervasyon No", "#" + r.getId());
        alan(bilgiler, "Durum", r.getDurum().getAd());
        alan(bilgiler, "Müşteri", r.getMusteriAdSoyad() + " (" + r.getMusteriNo() + ")");
        alan(bilgiler, "Oda", r.getOdaNo() + " - " + r.getOdaTipi().getAd());
        alan(bilgiler, "Giriş Tarihi", TarihYardimcisi.ekran(r.getGirisTarihi()));
        alan(bilgiler, "Çıkış Tarihi", TarihYardimcisi.ekran(r.getCikisTarihi()));
        alan(bilgiler, "Konaklama", r.geceSayisi() + " gece, " + r.getKisiSayisi() + " kişi");
        alan(bilgiler, "Oluşturulma", TarihYardimcisi.ekran(r.getOlusturmaZamani()));
        alan(bilgiler, "Toplam Tutar", TarihYardimcisi.para(r.getToplamTutar()));
        alan(bilgiler, "Ödenen", TarihYardimcisi.para(r.getOdenenTutar()));
        alan(bilgiler, "Kalan", TarihYardimcisi.para(r.kalanTutar()));
        alan(bilgiler, "Ödeme Durumu", r.odemeDurumu());
        alan(bilgiler, "Check-in", TarihYardimcisi.ekran(r.getCheckInZamani()));
        alan(bilgiler, "Check-out", TarihYardimcisi.ekran(r.getCheckOutZamani()));

        JPanel ust = Arayuz.kart();
        ust.setLayout(new BorderLayout());
        ust.add(bilgiler, BorderLayout.CENTER);

        ListeTabloModeli<Odeme> odemeModeli = new ListeTabloModeli<Odeme>()
                .zaman("Tarih", 120, Odeme::getOdemeZamani)
                .metin("Yöntem", 90, Odeme::getYontem)
                .para("Tutar", 100, Odeme::getTutar)
                .para("Tahsil Edilen", 110, Odeme::getTahsilEdilen)
                .metin("Açıklama", 330, Odeme::getAciklama);
        odemeModeli.setSatirlar(facade.rezervasyonOdemeleri(rezervasyonId));
        JTable odemeTablosu = Arayuz.tablo(odemeModeli);

        JPanel orta = new JPanel(new BorderLayout(0, 6));
        orta.setOpaque(false);
        orta.add(Arayuz.baslik("Ödeme Geçmişi", 14f), BorderLayout.NORTH);
        orta.add(Arayuz.kaydir(odemeTablosu), BorderLayout.CENTER);

        JButton kapat = Arayuz.buton("Kapat");
        kapat.addActionListener(e -> dispose());

        JPanel kok = new JPanel(new BorderLayout(0, 12));
        kok.setBackground(Arayuz.ARKA_PLAN);
        kok.setBorder(BorderFactory.createEmptyBorder(14, 14, 10, 14));
        kok.add(ust, BorderLayout.NORTH);
        kok.add(orta, BorderLayout.CENTER);
        kok.add(Arayuz.satir(FlowLayout.RIGHT, kapat), BorderLayout.SOUTH);
        setContentPane(kok);
        setSize(new Dimension(860, 520));
        setLocationRelativeTo(sahip);
    }

    private void alan(JPanel panel, String etiket, String deger) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        JLabel e = Arayuz.soluk(etiket);
        e.setFont(e.getFont().deriveFont(11.5f));
        JLabel d = new JLabel(deger);
        d.setFont(d.getFont().deriveFont(Font.BOLD));
        p.add(e, BorderLayout.NORTH);
        p.add(d, BorderLayout.CENTER);
        panel.add(p);
    }
}
