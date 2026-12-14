package com.ekip11.otel.arayuz;

import com.ekip11.otel.model.Rezervasyon;
import com.ekip11.otel.odeme.IOdemeStratejisi;
import com.ekip11.otel.servis.OtelYonetimFacade;
import com.ekip11.otel.yardimci.TarihYardimcisi;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import java.awt.Font;
import java.awt.Window;

/**
 * Ödeme kaydı (simülasyon). Yöntem seçildikçe (Strategy) istenen ek bilgi ve
 * tahsil edilecek tutar anında güncellenir.
 */
public class OdemeDialog extends FormDialog {

    private final OtelYonetimFacade facade;
    private final Rezervasyon rezervasyon;

    private final JComboBox<IOdemeStratejisi> yontem;
    private final JSpinner tutar;
    private final JLabel detayEtiketi = new JLabel("Ek bilgi");
    private final JTextField detay = new JTextField(22);
    private final JLabel tahsilEtiketi = new JLabel();

    public OdemeDialog(Window sahip, OtelYonetimFacade facade, Rezervasyon rezervasyon) {
        super(sahip, "Ödeme Al - Rezervasyon #" + rezervasyon.getId());
        this.facade = facade;
        this.rezervasyon = rezervasyon;

        yontem = new JComboBox<>(facade.odemeYontemleri().toArray(new IOdemeStratejisi[0]));
        double kalan = rezervasyon.kalanTutar();
        double azami = Math.max(kalan, 0.01);
        tutar = Arayuz.tutarSecici(azami, 0.01, azami, 100);
        tahsilEtiketi.setFont(tahsilEtiketi.getFont().deriveFont(Font.BOLD, 14f));
        tahsilEtiketi.setForeground(Arayuz.ANA_RENK);

        yontem.addActionListener(e -> onizle());
        tutar.addChangeListener(e -> onizle());

        Arayuz.Form form = new Arayuz.Form()
                .ekle("Müşteri", new JLabel(rezervasyon.getMusteriAdSoyad() + " (" + rezervasyon.getMusteriNo() + ")"))
                .ekle("Oda / Tarih", new JLabel("Oda " + rezervasyon.getOdaNo() + "  •  "
                        + TarihYardimcisi.ekran(rezervasyon.getGirisTarihi()) + " - " + TarihYardimcisi.ekran(rezervasyon.getCikisTarihi())))
                .ekle("Toplam Tutar", new JLabel(TarihYardimcisi.para(rezervasyon.getToplamTutar())))
                .ekle("Ödenen", new JLabel(TarihYardimcisi.para(rezervasyon.getOdenenTutar())))
                .ekle("Kalan Borç", new JLabel(TarihYardimcisi.para(kalan)))
                .ekle("Ödeme Yöntemi", yontem)
                .ekle("Borçtan Düşülecek", tutar)
                .ekle(detayEtiketi, detay)
                .ekle("Tahsil Edilecek", tahsilEtiketi);
        onizle();
        olustur(form.getPanel(), "Ödemeyi Kaydet");
    }

    /** Strategy: seçilen yöntemin istediği bilgi ve tahsil tutarı önizlenir. */
    private void onizle() {
        IOdemeStratejisi s = (IOdemeStratejisi) yontem.getSelectedItem();
        if (s == null) {
            return;
        }
        String etiket = s.detayEtiketi();
        detayEtiketi.setText(etiket == null ? "Ek bilgi" : etiket);
        detay.setEnabled(etiket != null);
        detay.putClientProperty("JTextField.placeholderText", etiket == null ? "Bu yöntem ek bilgi gerektirmez" : "");
        if (etiket == null) {
            detay.setText("");
        }
        detay.repaint();
        double t = ((Number) tutar.getValue()).doubleValue();
        tahsilEtiketi.setText(TarihYardimcisi.para(s.tahsilEdilecekTutar(t)));
    }

    @Override
    protected void kaydet() {
        facade.odemeAl(rezervasyon.getId(), Arayuz.tutar(tutar), (IOdemeStratejisi) yontem.getSelectedItem(), detay.getText());
    }
}
