package com.ekip11.otel.arayuz;

import com.ekip11.otel.istisna.IsKuraliIstisnasi;
import com.ekip11.otel.istisna.VeriErisimIstisnasi;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerDateModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.UIManager;
import javax.swing.border.Border;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;

/**
 * Arayüz katmanının ortak renkleri, bileşen üreticileri ve mesaj pencereleri.
 * Ekranların aynı görünümde olmasını ve hata mesajlarının tek biçimde gösterilmesini sağlar.
 */
public final class Arayuz {

    public static final Color ANA_RENK = new Color(0x0E7490);
    public static final Color ANA_KOYU = new Color(0x164E63);
    public static final Color ARKA_PLAN = new Color(0xF3F5F8);
    public static final Color KENARLIK = new Color(0xDDE3EA);
    public static final Color YAZI_SOLUK = new Color(0x64748B);
    public static final Color YESIL = new Color(0x15803D);
    public static final Color KIRMIZI = new Color(0xB91C1C);
    public static final Color TURUNCU = new Color(0xB45309);
    public static final Color MAVI = new Color(0x1D4ED8);
    public static final Color GRI = new Color(0x6B7280);

    private Arayuz() {
    }

    public static void temaYukle() {
        FlatLaf.setGlobalExtraDefaults(Collections.singletonMap("@accentColor", "#0E7490"));
        FlatLightLaf.setup();
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 10);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Table.rowHeight", 30);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.intercellSpacing", new Dimension(0, 1));
        UIManager.put("TableHeader.height", 32);
        UIManager.put("TabbedPane.tabHeight", 40);
        UIManager.put("TabbedPane.showTabSeparators", true);
        UIManager.put("ScrollBar.showButtons", false);
        UIManager.put("ScrollBar.width", 12);
    }

    // ------------------------------------------------------------------ Yazılar

    public static JLabel baslik(String metin, float boyut) {
        JLabel l = new JLabel(metin);
        l.setFont(l.getFont().deriveFont(Font.BOLD, boyut));
        return l;
    }

    public static JLabel soluk(String metin) {
        JLabel l = new JLabel(metin);
        l.setForeground(YAZI_SOLUK);
        return l;
    }

    // ------------------------------------------------------------------ Butonlar

    public static JButton anaButon(String metin) {
        return renkliButon(metin, ANA_RENK);
    }

    public static JButton tehlikeButon(String metin) {
        return renkliButon(metin, KIRMIZI);
    }

    public static JButton basariButon(String metin) {
        return renkliButon(metin, YESIL);
    }

    public static JButton buton(String metin) {
        JButton b = new JButton(metin);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMargin(new Insets(6, 14, 6, 14));
        return b;
    }

    private static JButton renkliButon(String metin, Color renk) {
        JButton b = buton(metin);
        b.setBackground(renk);
        b.setForeground(Color.WHITE);
        b.setFont(b.getFont().deriveFont(Font.BOLD));
        return b;
    }

    // ------------------------------------------------------------------ Paneller

    public static JPanel kart() {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setBorder(kartKenarligi());
        return p;
    }

    public static Border kartKenarligi() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(KENARLIK, 1, true),
                BorderFactory.createEmptyBorder(14, 16, 14, 16));
    }

    public static JPanel satir(int hizalama, Component... bilesenler) {
        JPanel p = new JPanel(new FlowLayout(hizalama, 8, 4));
        p.setOpaque(false);
        for (Component c : bilesenler) {
            p.add(c);
        }
        return p;
    }

    public static JScrollPane kaydir(JComponent icerik) {
        JScrollPane sp = new JScrollPane(icerik);
        sp.setBorder(BorderFactory.createLineBorder(KENARLIK));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    // ------------------------------------------------------------------ Giriş alanları

    public static JTextField metinAlani(String ipucu, int sutun) {
        JTextField t = new JTextField(sutun);
        t.putClientProperty("JTextField.placeholderText", ipucu);
        return t;
    }

    public static JSpinner tarihSecici(LocalDate ilkDeger) {
        SpinnerDateModel model = new SpinnerDateModel(tarihtenDate(ilkDeger), null, null, Calendar.DAY_OF_MONTH);
        JSpinner s = new JSpinner(model);
        s.setEditor(new JSpinner.DateEditor(s, "dd.MM.yyyy"));
        s.setPreferredSize(new Dimension(130, s.getPreferredSize().height));
        return s;
    }

    public static LocalDate tarih(JSpinner secici) {
        try {
            secici.commitEdit();
        } catch (ParseException e) {
            throw new IsKuraliIstisnasi("Tarih gg.aa.yyyy biçiminde olmalıdır.");
        }
        Date d = (Date) secici.getValue();
        return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    public static void tarihAta(JSpinner secici, LocalDate tarih) {
        secici.setValue(tarihtenDate(tarih));
    }

    private static Date tarihtenDate(LocalDate tarih) {
        return Date.from(tarih.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    public static JSpinner sayiSecici(int deger, int min, int maks) {
        JSpinner s = new JSpinner(new SpinnerNumberModel(deger, min, maks, 1));
        s.setPreferredSize(new Dimension(80, s.getPreferredSize().height));
        return s;
    }

    public static int sayi(JSpinner secici) {
        try {
            secici.commitEdit();
        } catch (ParseException e) {
            throw new IsKuraliIstisnasi("Geçerli bir sayı giriniz.");
        }
        return ((Number) secici.getValue()).intValue();
    }

    public static JSpinner tutarSecici(double deger, double min, double maks, double adim) {
        JSpinner s = new JSpinner(new SpinnerNumberModel(deger, min, maks, adim));
        s.setEditor(new JSpinner.NumberEditor(s, "0.00"));
        s.setPreferredSize(new Dimension(140, s.getPreferredSize().height));
        return s;
    }

    public static double tutar(JSpinner secici) {
        try {
            secici.commitEdit();
        } catch (ParseException e) {
            throw new IsKuraliIstisnasi("Geçerli bir tutar giriniz.");
        }
        return ((Number) secici.getValue()).doubleValue();
    }

    // ------------------------------------------------------------------ Tablolar

    public static <T> JTable tablo(ListeTabloModeli<T> model) {
        JTable t = new JTable(model);
        t.setAutoCreateRowSorter(true);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setFillsViewportHeight(true);
        t.getTableHeader().setReorderingAllowed(false);
        model.renderlariUygula(t);
        return t;
    }

    public static <T> T seciliSatir(JTable tablo, ListeTabloModeli<T> model) {
        int gorunum = tablo.getSelectedRow();
        if (gorunum < 0) {
            return null;
        }
        return model.satir(tablo.convertRowIndexToModel(gorunum));
    }

    public static <T> T seciliSatirZorunlu(JTable tablo, ListeTabloModeli<T> model, String neSecilmeli) {
        T secili = seciliSatir(tablo, model);
        if (secili == null) {
            throw new IsKuraliIstisnasi("Lütfen listeden bir " + neSecilmeli + " seçiniz.");
        }
        return secili;
    }

    // ------------------------------------------------------------------ Mesajlar

    public static void uyari(Component sahip, String mesaj) {
        JOptionPane.showMessageDialog(sahip, mesaj, "Uyarı", JOptionPane.WARNING_MESSAGE);
    }

    public static void bilgi(Component sahip, String mesaj) {
        JOptionPane.showMessageDialog(sahip, mesaj, "Bilgi", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean onayla(Component sahip, String mesaj) {
        return JOptionPane.showConfirmDialog(sahip, mesaj, "Onay", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    /**
     * Ekrandaki bir işlemi çalıştırır; iş kuralı ihlallerini kullanıcıya anlaşılır bir uyarı olarak,
     * beklenmeyen hataları ise hata penceresiyle gösterir. Uygulama hiçbir hatada kapanmaz.
     */
    public static void guvenli(Component sahip, Runnable islem) {
        try {
            islem.run();
        } catch (IsKuraliIstisnasi e) {
            uyari(sahip, e.getMessage());
        } catch (VeriErisimIstisnasi e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(sahip, "Veritabanı hatası:\n" + e.getMessage(), "Hata", JOptionPane.ERROR_MESSAGE);
        } catch (RuntimeException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(sahip, "Beklenmeyen bir hata oluştu:\n" + e, "Hata", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ------------------------------------------------------------------ Form düzeni

    /** Etiket - alan çiftlerini iki sütunlu GridBagLayout ile hizalar. */
    public static class Form {

        private final JPanel panel = new JPanel(new GridBagLayout());
        private int satir = 0;

        public Form() {
            panel.setOpaque(false);
        }

        public Form ekle(String etiket, JComponent alan) {
            return ekle(new JLabel(etiket), alan);
        }

        public Form ekle(JComponent etiket, JComponent alan) {
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 0;
            c.gridy = satir;
            c.anchor = GridBagConstraints.WEST;
            c.insets = new Insets(5, 0, 5, 12);
            panel.add(etiket, c);

            c = new GridBagConstraints();
            c.gridx = 1;
            c.gridy = satir;
            c.fill = GridBagConstraints.HORIZONTAL;
            c.weightx = 1;
            c.insets = new Insets(5, 0, 5, 0);
            panel.add(alan, c);
            satir++;
            return this;
        }

        public Form tamSatir(JComponent bilesen) {
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 0;
            c.gridy = satir++;
            c.gridwidth = 2;
            c.fill = GridBagConstraints.HORIZONTAL;
            c.weightx = 1;
            c.insets = new Insets(8, 0, 4, 0);
            panel.add(bilesen, c);
            return this;
        }

        public Form esnekBosluk() {
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 0;
            c.gridy = satir++;
            c.weighty = 1;
            c.fill = GridBagConstraints.VERTICAL;
            panel.add(new JLabel(), c);
            return this;
        }

        public JPanel getPanel() {
            return panel;
        }
    }
}
