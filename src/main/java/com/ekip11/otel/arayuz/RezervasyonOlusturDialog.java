package com.ekip11.otel.arayuz;

import com.ekip11.otel.model.Musteri;
import com.ekip11.otel.model.OdaAramaSonucu;
import com.ekip11.otel.model.Rezervasyon;
import com.ekip11.otel.servis.OtelYonetimFacade;
import com.ekip11.otel.yardimci.TarihYardimcisi;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.time.LocalDate;

/** Personelin müşteri adına rezervasyon oluşturduğu pencere: müşteri seçimi + müsait oda arama. */
public class RezervasyonOlusturDialog extends JDialog {

    private final OtelYonetimFacade facade;
    private final JComboBox<Musteri> musteriSecici = new JComboBox<>();
    private boolean olusturuldu;

    public RezervasyonOlusturDialog(Window sahip, OtelYonetimFacade facade, Musteri onSecili) {
        super(sahip, "Müşteri Adına Rezervasyon", ModalityType.APPLICATION_MODAL);
        this.facade = facade;

        musterileriYukle(onSecili);
        musteriSecici.setPreferredSize(new Dimension(320, musteriSecici.getPreferredSize().height));
        JButton yeniMusteri = Arayuz.buton("+ Yeni Müşteri");
        yeniMusteri.addActionListener(e -> Arayuz.guvenli(this, () -> {
            MusteriFormDialog d = new MusteriFormDialog(this, facade, null);
            if (d.goster()) {
                musterileriYukle(d.getOlusturulan());
            }
        }));

        JPanel ust = Arayuz.kart();
        ust.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 2));
        ust.add(new JLabel("Müşteri:"));
        ust.add(musteriSecici);
        ust.add(yeniMusteri);

        JButton kapat = Arayuz.buton("Kapat");
        kapat.addActionListener(e -> dispose());

        JPanel kok = new JPanel(new BorderLayout(0, 4));
        kok.setBackground(Arayuz.ARKA_PLAN);
        kok.setBorder(BorderFactory.createEmptyBorder(12, 12, 10, 12));
        kok.add(ust, BorderLayout.NORTH);
        kok.add(new OdaAramaPaneli(facade, this::rezervasyonYap), BorderLayout.CENTER);
        kok.add(Arayuz.satir(FlowLayout.RIGHT, kapat), BorderLayout.SOUTH);
        setContentPane(kok);
        setSize(1100, 620);
        setLocationRelativeTo(sahip);
    }

    private void musterileriYukle(Musteri secilecek) {
        musteriSecici.removeAllItems();
        for (Musteri m : facade.musterileriAra("")) {
            musteriSecici.addItem(m);
            if (secilecek != null && m.getId() == secilecek.getId()) {
                musteriSecici.setSelectedItem(m);
            }
        }
    }

    private void rezervasyonYap(OdaAramaSonucu secilen, LocalDate giris, LocalDate cikis, int kisi) {
        Musteri m = (Musteri) musteriSecici.getSelectedItem();
        if (m == null) {
            Arayuz.uyari(this, "Lütfen rezervasyonun yapılacağı müşteriyi seçiniz.");
            return;
        }
        String ozet = "Müşteri: " + m.getAdSoyad() + " (" + m.getKullaniciNo() + ")\n"
                + "Oda " + secilen.getOda().getOdaNo() + " (" + secilen.getOda().getTip().getAd() + ")\n"
                + TarihYardimcisi.ekran(giris) + " - " + TarihYardimcisi.ekran(cikis) + "  •  "
                + secilen.getGeceSayisi() + " gece  •  " + kisi + " kişi\n"
                + "Toplam tutar: " + TarihYardimcisi.para(secilen.getToplamTutar()) + "\n\nRezervasyon oluşturulsun mu?";
        if (!Arayuz.onayla(this, ozet)) {
            return;
        }
        Rezervasyon r = facade.musteriAdinaRezervasyonOlustur(m.getId(), secilen.getOda().getId(), giris, cikis, kisi);
        olusturuldu = true;
        Arayuz.bilgi(this, "#" + r.getId() + " numaralı rezervasyon oluşturuldu.");
    }

    public boolean goster() {
        setVisible(true);
        return olusturuldu;
    }
}
