package com.ekip11.otel.arayuz;

import com.ekip11.otel.model.OdaAramaSonucu;
import com.ekip11.otel.model.OdaTipi;
import com.ekip11.otel.servis.OtelYonetimFacade;
import com.ekip11.otel.yardimci.TarihYardimcisi;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.List;

/**
 * Müsait oda arama paneli. Müşteri panelinde ve personelin "müşteri adına rezervasyon"
 * penceresinde ortak kullanılır. Seçilen oda için rezervasyon isteği dışarıya iletilir.
 */
public class OdaAramaPaneli extends JPanel {

    /** Seçilen oda için rezervasyon isteğini karşılayan geri çağırım. */
    public interface RezervasyonIstegi {
        void rezerveEt(OdaAramaSonucu secilen, LocalDate giris, LocalDate cikis, int kisiSayisi);
    }

    private final OtelYonetimFacade facade;
    private final RezervasyonIstegi istek;

    private final JSpinner girisSecici = Arayuz.tarihSecici(LocalDate.now());
    private final JSpinner cikisSecici = Arayuz.tarihSecici(LocalDate.now().plusDays(1));
    private final JSpinner kisiSecici = Arayuz.sayiSecici(1, 1, 6);
    private final JComboBox<Object> tipSecici = new JComboBox<>();
    private final JLabel ozetEtiketi = Arayuz.soluk("Tarih, kişi sayısı ve oda tipi seçip arama yapınız.");

    private final ListeTabloModeli<OdaAramaSonucu> model = new ListeTabloModeli<OdaAramaSonucu>()
            .metin("Oda No", 60, s -> s.getOda().getOdaNo())
            .metin("Oda Tipi", 80, s -> s.getOda().getTip().getAd())
            .metin("Oda Özellikleri", 330, s -> s.getOda().getOzellikler())
            .sayi("Kapasite", 70, s -> s.getOda().getKapasite())
            .para("Gecelik Fiyat", 110, s -> s.getOda().getGecelikFiyat())
            .sayi("Gece", 50, OdaAramaSonucu::getGeceSayisi)
            .para("Toplam Tutar", 120, OdaAramaSonucu::getToplamTutar)
            .durum("Uygunluk", 130, OdaAramaSonucu::getUygunlukAciklamasi);
    private final JTable tablo = Arayuz.tablo(model);

    // Son aramanın kriterleri (kullanıcı sonradan alanları değiştirse de seçilen sonuçla tutarlı kalır)
    private LocalDate sonGiris;
    private LocalDate sonCikis;
    private int sonKisi;

    public OdaAramaPaneli(OtelYonetimFacade facade, RezervasyonIstegi istek) {
        super(new BorderLayout(0, 10));
        this.facade = facade;
        this.istek = istek;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        tipSecici.addItem("Tümü");
        for (OdaTipi t : OdaTipi.values()) {
            tipSecici.addItem(t);
        }

        JButton araButonu = Arayuz.anaButon("Müsait Odaları Ara");
        araButonu.addActionListener(e -> Arayuz.guvenli(this, this::ara));

        JPanel kriterler = Arayuz.kart();
        kriterler.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 2));
        kriterler.add(new JLabel("Giriş:"));
        kriterler.add(girisSecici);
        kriterler.add(new JLabel("Çıkış:"));
        kriterler.add(cikisSecici);
        kriterler.add(new JLabel("Kişi:"));
        kriterler.add(kisiSecici);
        kriterler.add(new JLabel("Oda tipi:"));
        kriterler.add(tipSecici);
        kriterler.add(araButonu);

        JButton rezerveButonu = Arayuz.basariButon("Seçili Odayı Rezerve Et");
        rezerveButonu.addActionListener(e -> Arayuz.guvenli(this, this::rezerveEt));

        JPanel alt = new JPanel(new BorderLayout());
        alt.setOpaque(false);
        alt.add(ozetEtiketi, BorderLayout.WEST);
        alt.add(Arayuz.satir(FlowLayout.RIGHT, rezerveButonu), BorderLayout.EAST);

        add(kriterler, BorderLayout.NORTH);
        add(Arayuz.kaydir(tablo), BorderLayout.CENTER);
        add(alt, BorderLayout.SOUTH);
    }

    private void ara() {
        LocalDate giris = Arayuz.tarih(girisSecici);
        LocalDate cikis = Arayuz.tarih(cikisSecici);
        int kisi = Arayuz.sayi(kisiSecici);
        Object secim = tipSecici.getSelectedItem();
        OdaTipi tip = secim instanceof OdaTipi ? (OdaTipi) secim : null;

        List<OdaAramaSonucu> sonuclar = facade.musaitOdaAra(giris, cikis, kisi, tip);
        sonGiris = giris;
        sonCikis = cikis;
        sonKisi = kisi;
        model.setSatirlar(sonuclar);

        long musait = sonuclar.stream().filter(OdaAramaSonucu::isUygun).count();
        ozetEtiketi.setText(TarihYardimcisi.ekran(giris) + " - " + TarihYardimcisi.ekran(cikis) + " • "
                + kisi + " kişi • " + musait + " müsait oda (" + sonuclar.size() + " oda listelendi)");
    }

    private void rezerveEt() {
        OdaAramaSonucu secilen = Arayuz.seciliSatirZorunlu(tablo, model, "oda");
        if (!secilen.isUygun()) {
            Arayuz.uyari(this, "Oda " + secilen.getOda().getOdaNo() + " seçilen tarihlerde rezerve edilemez ("
                    + secilen.getUygunlukAciklamasi() + ").");
            return;
        }
        istek.rezerveEt(secilen, sonGiris, sonCikis, sonKisi);
        ara(); // uygunluk bilgisi güncellensin
    }

    public void temizle() {
        model.setSatirlar(null);
        ozetEtiketi.setText("Tarih, kişi sayısı ve oda tipi seçip arama yapınız.");
    }
}
