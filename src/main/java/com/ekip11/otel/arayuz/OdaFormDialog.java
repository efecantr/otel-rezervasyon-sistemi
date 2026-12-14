package com.ekip11.otel.arayuz;

import com.ekip11.otel.model.Oda;
import com.ekip11.otel.model.OdaTipi;
import com.ekip11.otel.servis.OtelYonetimFacade;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.Window;

/**
 * Oda ekleme / güncelleme formu. Oda tipi seçildiğinde Factory ile o tipin nesnesi üretilip
 * varsayılan özellikleri ve azami kapasitesi forma yansıtılır.
 */
public class OdaFormDialog extends FormDialog {

    private final OtelYonetimFacade facade;
    private final Oda duzenlenen;

    private final JTextField odaNo = new JTextField(10);
    private final JComboBox<OdaTipi> tip = new JComboBox<>(OdaTipi.values());
    private final JSpinner kapasite = Arayuz.sayiSecici(2, 1, 10);
    private final JSpinner fiyat = Arayuz.tutarSecici(1500, 1, 1000000, 50);
    private final JTextArea ozellikler = new JTextArea(3, 30);
    private final JLabel kapasiteIpucu = Arayuz.soluk(" ");
    private String sonVarsayilan = "";

    public OdaFormDialog(Window sahip, OtelYonetimFacade facade, Oda duzenlenen) {
        super(sahip, duzenlenen == null ? "Yeni Oda" : "Oda Düzenle - " + duzenlenen.getOdaNo());
        this.facade = facade;
        this.duzenlenen = duzenlenen;

        ozellikler.setLineWrap(true);
        ozellikler.setWrapStyleWord(true);
        tip.addActionListener(e -> tipDegisti());

        if (duzenlenen != null) {
            odaNo.setText(duzenlenen.getOdaNo());
            tip.setSelectedItem(duzenlenen.getTip());
            kapasite.setValue(duzenlenen.getKapasite());
            fiyat.setValue(duzenlenen.getGecelikFiyat());
            ozellikler.setText(duzenlenen.getOzellikler());
            sonVarsayilan = facade.odaSablonu(duzenlenen.getTip()).varsayilanOzellikler();
        }
        tipDegisti();

        Arayuz.Form form = new Arayuz.Form()
                .ekle("Oda No", odaNo)
                .ekle("Oda Tipi", tip)
                .ekle("Kapasite", kapasite)
                .tamSatir(kapasiteIpucu)
                .ekle("Gecelik Fiyat (₺)", fiyat)
                .ekle("Özellikler", new JScrollPane(ozellikler));
        olustur(form.getPanel(), duzenlenen == null ? "Odayı Ekle" : "Güncelle");
    }

    /** Factory: seçilen tipe ait nesne üretilir, tipe özgü bilgiler forma yansıtılır. */
    private void tipDegisti() {
        OdaTipi secili = (OdaTipi) tip.getSelectedItem();
        Oda sablon = facade.odaSablonu(secili);
        kapasiteIpucu.setText(secili.getAd() + " oda en fazla " + sablon.maksimumKapasite() + " kişiliktir.");
        String mevcut = ozellikler.getText().trim();
        if (mevcut.isEmpty() || mevcut.equals(sonVarsayilan)) {
            ozellikler.setText(sablon.varsayilanOzellikler());
        }
        sonVarsayilan = sablon.varsayilanOzellikler();
    }

    @Override
    protected void kaydet() {
        OdaTipi secili = (OdaTipi) tip.getSelectedItem();
        if (duzenlenen == null) {
            facade.odaEkle(odaNo.getText(), secili, Arayuz.sayi(kapasite), Arayuz.tutar(fiyat), ozellikler.getText());
        } else {
            facade.odaGuncelle(duzenlenen.getId(), odaNo.getText(), secili, Arayuz.sayi(kapasite), Arayuz.tutar(fiyat),
                    ozellikler.getText());
        }
    }
}
