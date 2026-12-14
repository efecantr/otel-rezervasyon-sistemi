package com.ekip11.otel.arayuz;

import com.ekip11.otel.model.Musteri;
import com.ekip11.otel.servis.OtelYonetimFacade;

import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.Window;

/** Personelin yeni müşteri kaydı oluşturduğu / müşteri bilgisi güncellediği form. */
public class MusteriFormDialog extends FormDialog {

    private final OtelYonetimFacade facade;
    private final Musteri duzenlenen;

    private final JTextField ad = new JTextField(22);
    private final JTextField soyad = new JTextField(22);
    private final JTextField eposta = new JTextField(22);
    private final JTextField telefon = new JTextField(22);
    private final JPasswordField sifre = new JPasswordField(22);
    private final JPasswordField sifreTekrar = new JPasswordField(22);

    private Musteri olusturulan;

    public MusteriFormDialog(Window sahip, OtelYonetimFacade facade, Musteri duzenlenen) {
        super(sahip, duzenlenen == null ? "Yeni Müşteri Kaydı" : "Müşteri Bilgilerini Düzenle");
        this.facade = facade;
        this.duzenlenen = duzenlenen;

        telefon.putClientProperty("JTextField.placeholderText", "05XXXXXXXXX");
        Arayuz.Form form = new Arayuz.Form();
        if (duzenlenen != null) {
            form.ekle("Müşteri No", Arayuz.soluk(duzenlenen.getKullaniciNo()));
            ad.setText(duzenlenen.getAd());
            soyad.setText(duzenlenen.getSoyad());
            eposta.setText(duzenlenen.getEposta());
            telefon.setText(duzenlenen.getTelefon());
        }
        form.ekle("Ad", ad).ekle("Soyad", soyad).ekle("E-posta", eposta).ekle("Telefon", telefon);
        if (duzenlenen == null) {
            sifre.putClientProperty("JTextField.placeholderText", "Müşterinin ilk giriş şifresi");
            form.ekle("Şifre", sifre).ekle("Şifre (tekrar)", sifreTekrar);
        }
        olustur(form.getPanel(), duzenlenen == null ? "Kaydet" : "Güncelle");
    }

    @Override
    protected void kaydet() {
        if (duzenlenen == null) {
            olusturulan = facade.personelMusteriKaydet(ad.getText(), soyad.getText(), eposta.getText(), telefon.getText(),
                    new String(sifre.getPassword()), new String(sifreTekrar.getPassword()));
            Arayuz.bilgi(this, "Müşteri kaydı oluşturuldu. Müşteri No: " + olusturulan.getKullaniciNo());
        } else {
            facade.musteriGuncelle(duzenlenen.getId(), ad.getText(), soyad.getText(), eposta.getText(), telefon.getText());
        }
    }

    public Musteri getOlusturulan() {
        return olusturulan;
    }
}
