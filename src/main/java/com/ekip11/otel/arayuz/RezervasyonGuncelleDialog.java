package com.ekip11.otel.arayuz;

import com.ekip11.otel.istisna.IsKuraliIstisnasi;
import com.ekip11.otel.model.Oda;
import com.ekip11.otel.model.Rezervasyon;
import com.ekip11.otel.servis.OtelYonetimFacade;
import com.ekip11.otel.yardimci.TarihYardimcisi;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JSpinner;
import java.awt.Font;
import java.awt.Window;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

/** Onaylı rezervasyonun oda, tarih ve kişi sayısının güncellenmesi (tüm iş kuralları yeniden uygulanır). */
public class RezervasyonGuncelleDialog extends FormDialog {

    private final OtelYonetimFacade facade;
    private final Rezervasyon rezervasyon;

    private final JComboBox<Oda> odaSecici = new JComboBox<>();
    private final JSpinner giris;
    private final JSpinner cikis;
    private final JSpinner kisi;
    private final JLabel tutarOnizleme = new JLabel();

    public RezervasyonGuncelleDialog(Window sahip, OtelYonetimFacade facade, Rezervasyon rezervasyon) {
        super(sahip, "Rezervasyon Güncelle - #" + rezervasyon.getId());
        this.facade = facade;
        this.rezervasyon = rezervasyon;

        for (Oda o : facade.tumOdalar()) {
            odaSecici.addItem(o);
            if (o.getId() == rezervasyon.getOdaId()) {
                odaSecici.setSelectedItem(o);
            }
        }
        giris = Arayuz.tarihSecici(rezervasyon.getGirisTarihi());
        cikis = Arayuz.tarihSecici(rezervasyon.getCikisTarihi());
        kisi = Arayuz.sayiSecici(rezervasyon.getKisiSayisi(), 1, 6);
        tutarOnizleme.setFont(tutarOnizleme.getFont().deriveFont(Font.BOLD));
        tutarOnizleme.setForeground(Arayuz.ANA_RENK);

        odaSecici.addActionListener(e -> onizle());
        giris.addChangeListener(e -> onizle());
        cikis.addChangeListener(e -> onizle());
        onizle();

        Arayuz.Form form = new Arayuz.Form()
                .ekle("Müşteri", new JLabel(rezervasyon.getMusteriAdSoyad() + " (" + rezervasyon.getMusteriNo() + ")"))
                .ekle("Oda", odaSecici)
                .ekle("Giriş Tarihi", giris)
                .ekle("Çıkış Tarihi", cikis)
                .ekle("Kişi Sayısı", kisi)
                .ekle("Ödenen", new JLabel(TarihYardimcisi.para(rezervasyon.getOdenenTutar())))
                .ekle("Yeni Toplam", tutarOnizleme);
        olustur(form.getPanel(), "Güncelle");
    }

    /** Oda'nın ortak tutar hesabı (gece × fiyat) ile yeni toplam önizlenir. */
    private void onizle() {
        Oda oda = (Oda) odaSecici.getSelectedItem();
        LocalDate g = tarihOku(giris);
        LocalDate c = tarihOku(cikis);
        if (oda == null || !c.isAfter(g)) {
            tutarOnizleme.setText("-");
            return;
        }
        tutarOnizleme.setText(oda.geceSayisi(g, c) + " gece × " + TarihYardimcisi.para(oda.getGecelikFiyat())
                + " = " + TarihYardimcisi.para(oda.toplamTutarHesapla(g, c)));
    }

    private static LocalDate tarihOku(JSpinner s) {
        Date d = (Date) s.getValue();
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    @Override
    protected void kaydet() {
        Oda oda = (Oda) odaSecici.getSelectedItem();
        if (oda == null) {
            throw new IsKuraliIstisnasi("Lütfen bir oda seçiniz.");
        }
        facade.rezervasyonGuncelle(rezervasyon.getId(), oda.getId(), Arayuz.tarih(giris), Arayuz.tarih(cikis), Arayuz.sayi(kisi));
    }
}
