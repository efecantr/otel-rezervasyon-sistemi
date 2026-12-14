package com.ekip11.otel.arayuz;

import com.ekip11.otel.model.Kullanici;
import com.ekip11.otel.model.Musteri;
import com.ekip11.otel.model.Personel;
import com.ekip11.otel.servis.OtelYonetimFacade;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;

/**
 * Giriş ve müşteri kayıt ekranı. Başarılı girişte kullanıcının rolüne göre
 * Müşteri Paneli veya Personel Paneli açılır.
 */
public class GirisEkrani extends JFrame {

    private final OtelYonetimFacade facade;

    private final JTextField kimlikAlani = Arayuz.metinAlani("E-posta veya müşteri / personel no", 24);
    private final JPasswordField sifreAlani = new JPasswordField(24);
    private final JTabbedPane sekmeler = new JTabbedPane();

    public GirisEkrani(OtelYonetimFacade facade) {
        super("Otel Rezervasyon ve Müşteri Takip Sistemi - Giriş");
        this.facade = facade;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(980, 620);
        setMinimumSize(new Dimension(900, 580));
        setLocationRelativeTo(null);

        JPanel kok = new JPanel(new BorderLayout());
        kok.add(tanitimPaneli(), BorderLayout.WEST);
        kok.add(formAlani(), BorderLayout.CENTER);
        setContentPane(kok);
    }

    // ------------------------------------------------------------------ Sol tanıtım paneli

    private JPanel tanitimPaneli() {
        JPanel p = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, Arayuz.ANA_KOYU, 0, getHeight(), Arayuz.ANA_RENK));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        p.setPreferredSize(new Dimension(400, 0));
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(48, 40, 36, 32));

        p.add(beyaz("OTEL YÖNETİMİ", 14f, Font.BOLD, new Color(0xA5F3FC)));
        p.add(Box.createVerticalStrut(10));
        p.add(beyaz("<html>Otel Rezervasyon ve<br>Müşteri Takip Sistemi</html>", 26f, Font.BOLD, Color.WHITE));
        p.add(Box.createVerticalStrut(18));
        p.add(beyaz("<html><div style='width:250px'>Müşteriler tarih ve oda tipine göre müsait odaları arar, "
                + "rezervasyon oluşturur ve takip eder. Personel; müşteri, oda, rezervasyon, "
                + "check-in/check-out ve ödeme işlemlerini yönetir.</div></html>", 13f, Font.PLAIN, new Color(0xE0F2FE)));
        p.add(Box.createVerticalGlue());
        p.add(beyaz("Hazır demo hesapları", 13f, Font.BOLD, Color.WHITE));
        p.add(Box.createVerticalStrut(6));
        p.add(beyaz("<html>Personel: <b>P1001</b> / personel123<br>"
                + "Müşteri: <b>M1003</b> / musteri123<br>"
                + "(e-posta ile de giriş yapılabilir)</html>", 12.5f, Font.PLAIN, new Color(0xE0F2FE)));
        p.add(Box.createVerticalStrut(18));
        p.add(beyaz("PRJ-4  •  EKİP.11  •  Yazılım Mimarisi ve Tasarımı", 11.5f, Font.PLAIN, new Color(0x99F6E4)));
        return p;
    }

    private JLabel beyaz(String metin, float boyut, int stil, Color renk) {
        JLabel l = new JLabel(metin);
        l.setFont(l.getFont().deriveFont(stil, boyut));
        l.setForeground(renk);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    // ------------------------------------------------------------------ Sağ form alanı

    private JPanel formAlani() {
        JPanel dis = new JPanel(new GridBagLayout());
        dis.setBackground(Arayuz.ARKA_PLAN);

        JPanel kart = Arayuz.kart();
        kart.setLayout(new BorderLayout());
        kart.setPreferredSize(new Dimension(440, 500));
        sekmeler.addTab("Giriş Yap", girisSekmesi());
        sekmeler.addTab("Kayıt Ol", kayitSekmesi());
        kart.add(sekmeler, BorderLayout.CENTER);
        dis.add(kart);
        return dis;
    }

    private JPanel girisSekmesi() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(22, 8, 8, 8));

        sifreAlani.putClientProperty("JTextField.placeholderText", "Şifre");
        sifreAlani.putClientProperty("JPasswordField.showRevealButton", true);

        JButton girisButonu = Arayuz.anaButon("Giriş Yap");
        girisButonu.addActionListener(e -> girisYap());
        getRootPane().setDefaultButton(girisButonu);

        JButton demoMusteri = Arayuz.buton("Demo müşteri");
        demoMusteri.addActionListener(e -> demoDoldur("M1003", "musteri123"));
        JButton demoPersonel = Arayuz.buton("Demo personel");
        demoPersonel.addActionListener(e -> demoDoldur("P1001", "personel123"));

        Arayuz.Form form = new Arayuz.Form()
                .tamSatir(Arayuz.baslik("Hoş geldiniz", 22f))
                .tamSatir(Arayuz.soluk("Hesabınıza giriş yapın"))
                .ekle("Kullanıcı", kimlikAlani)
                .ekle("Şifre", sifreAlani)
                .tamSatir(girisButonu)
                .tamSatir(Arayuz.satir(FlowLayout.CENTER, Arayuz.soluk("Hızlı doldur:"), demoMusteri, demoPersonel))
                .esnekBosluk();
        p.add(form.getPanel(), BorderLayout.CENTER);
        return p;
    }

    private JPanel kayitSekmesi() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(16, 8, 8, 8));

        final JTextField ad = Arayuz.metinAlani("Adınız", 18);
        final JTextField soyad = Arayuz.metinAlani("Soyadınız", 18);
        final JTextField eposta = Arayuz.metinAlani("ad@ornek.com", 18);
        final JTextField telefon = Arayuz.metinAlani("05XXXXXXXXX", 18);
        final JPasswordField sifre = new JPasswordField(18);
        final JPasswordField sifreTekrar = new JPasswordField(18);
        sifre.putClientProperty("JTextField.placeholderText", "En az 6 karakter");

        JButton kayitButonu = Arayuz.anaButon("Kayıt Ol");
        kayitButonu.addActionListener(e -> Arayuz.guvenli(this, () -> {
            Musteri m = facade.musteriKaydiOl(ad.getText(), soyad.getText(), eposta.getText(), telefon.getText(),
                    new String(sifre.getPassword()), new String(sifreTekrar.getPassword()));
            Arayuz.bilgi(this, "Kaydınız oluşturuldu.\nMüşteri numaranız: " + m.getKullaniciNo()
                    + "\nE-posta adresiniz veya müşteri numaranızla giriş yapabilirsiniz.");
            kimlikAlani.setText(m.getKullaniciNo());
            sifreAlani.setText("");
            for (JTextField t : new JTextField[]{ad, soyad, eposta, telefon, sifre, sifreTekrar}) {
                t.setText("");
            }
            sekmeler.setSelectedIndex(0);
            sifreAlani.requestFocusInWindow();
        }));

        Arayuz.Form form = new Arayuz.Form()
                .tamSatir(Arayuz.baslik("Yeni müşteri hesabı", 18f))
                .ekle("Ad", ad)
                .ekle("Soyad", soyad)
                .ekle("E-posta", eposta)
                .ekle("Telefon", telefon)
                .ekle("Şifre", sifre)
                .ekle("Şifre (tekrar)", sifreTekrar)
                .tamSatir(kayitButonu)
                .esnekBosluk();
        p.add(form.getPanel(), BorderLayout.CENTER);
        return p;
    }

    private void demoDoldur(String kimlik, String sifre) {
        kimlikAlani.setText(kimlik);
        sifreAlani.setText(sifre);
    }

    private void girisYap() {
        Arayuz.guvenli(this, () -> {
            Kullanici k = facade.girisYap(kimlikAlani.getText(), new String(sifreAlani.getPassword()));
            JFrame panel = (k instanceof Personel) ? new PersonelPaneli(facade) : new MusteriPaneli(facade);
            panel.setVisible(true);
            dispose();
        });
    }
}
