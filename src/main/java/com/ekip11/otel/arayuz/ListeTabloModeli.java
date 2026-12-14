package com.ekip11.otel.arayuz;

import com.ekip11.otel.yardimci.TarihYardimcisi;

import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Herhangi bir model listesini JTable'da göstermek için genel tablo modeli.
 * Her sütun, satır nesnesinden değeri okuyan bir fonksiyonla tanımlanır.
 */
public class ListeTabloModeli<T> extends AbstractTableModel {

    private static final Map<String, Color> DURUM_RENKLERI = new HashMap<>();

    static {
        DURUM_RENKLERI.put("Müsait", Arayuz.YESIL);
        DURUM_RENKLERI.put("Rezerve", Arayuz.MAVI);
        DURUM_RENKLERI.put("Dolu", Arayuz.KIRMIZI);
        DURUM_RENKLERI.put("Temizlikte", Arayuz.TURUNCU);
        DURUM_RENKLERI.put("Bakımda", Arayuz.GRI);
        DURUM_RENKLERI.put("Onaylandı", Arayuz.MAVI);
        DURUM_RENKLERI.put("Konaklıyor", Arayuz.YESIL);
        DURUM_RENKLERI.put("Tamamlandı", Arayuz.GRI);
        DURUM_RENKLERI.put("İptal Edildi", Arayuz.KIRMIZI);
        DURUM_RENKLERI.put("Ödendi", Arayuz.YESIL);
        DURUM_RENKLERI.put("Kısmi Ödendi", Arayuz.TURUNCU);
        DURUM_RENKLERI.put("Ödenmedi", Arayuz.KIRMIZI);
        DURUM_RENKLERI.put("İade Edilecek", Arayuz.TURUNCU);
        DURUM_RENKLERI.put("Bu tarihlerde dolu", Arayuz.KIRMIZI);
        DURUM_RENKLERI.put("Yeni", Arayuz.MAVI);
    }

    private enum Tur { METIN, SAYI, PARA, TARIH, ZAMAN, DURUM }

    private static class Kolon<T> {
        final String ad;
        final Function<T, Object> deger;
        final Tur tur;
        final int genislik;

        Kolon(String ad, Function<T, Object> deger, Tur tur, int genislik) {
            this.ad = ad;
            this.deger = deger;
            this.tur = tur;
            this.genislik = genislik;
        }
    }

    private final List<Kolon<T>> kolonlar = new ArrayList<>();
    private List<T> satirlar = new ArrayList<>();

    public ListeTabloModeli<T> metin(String ad, int genislik, Function<T, Object> deger) {
        kolonlar.add(new Kolon<>(ad, deger, Tur.METIN, genislik));
        return this;
    }

    public ListeTabloModeli<T> sayi(String ad, int genislik, Function<T, Object> deger) {
        kolonlar.add(new Kolon<>(ad, deger, Tur.SAYI, genislik));
        return this;
    }

    public ListeTabloModeli<T> para(String ad, int genislik, Function<T, Object> deger) {
        kolonlar.add(new Kolon<>(ad, deger, Tur.PARA, genislik));
        return this;
    }

    public ListeTabloModeli<T> tarih(String ad, int genislik, Function<T, Object> deger) {
        kolonlar.add(new Kolon<>(ad, deger, Tur.TARIH, genislik));
        return this;
    }

    public ListeTabloModeli<T> zaman(String ad, int genislik, Function<T, Object> deger) {
        kolonlar.add(new Kolon<>(ad, deger, Tur.ZAMAN, genislik));
        return this;
    }

    public ListeTabloModeli<T> durum(String ad, int genislik, Function<T, Object> deger) {
        kolonlar.add(new Kolon<>(ad, deger, Tur.DURUM, genislik));
        return this;
    }

    public void setSatirlar(List<T> yeniSatirlar) {
        this.satirlar = yeniSatirlar == null ? new ArrayList<T>() : new ArrayList<>(yeniSatirlar);
        fireTableDataChanged();
    }

    public List<T> getSatirlar() {
        return Collections.unmodifiableList(satirlar);
    }

    public T satir(int modelIndeksi) {
        return satirlar.get(modelIndeksi);
    }

    @Override
    public int getRowCount() {
        return satirlar.size();
    }

    @Override
    public int getColumnCount() {
        return kolonlar.size();
    }

    @Override
    public String getColumnName(int sutun) {
        return kolonlar.get(sutun).ad;
    }

    @Override
    public Class<?> getColumnClass(int sutun) {
        Tur tur = kolonlar.get(sutun).tur;
        if (tur == Tur.SAYI) {
            return Integer.class;
        }
        if (tur == Tur.PARA) {
            return Double.class;
        }
        if (tur == Tur.TARIH) {
            return LocalDate.class;
        }
        if (tur == Tur.ZAMAN) {
            return LocalDateTime.class;
        }
        return String.class;
    }

    @Override
    public Object getValueAt(int satirNo, int sutun) {
        return kolonlar.get(sutun).deger.apply(satirlar.get(satirNo));
    }

    /** Sütun genişliklerini ve tipine göre biçimlendiricileri (para, tarih, renkli durum) uygular. */
    void renderlariUygula(JTable tablo) {
        for (int i = 0; i < kolonlar.size(); i++) {
            Kolon<T> k = kolonlar.get(i);
            if (k.genislik > 0) {
                tablo.getColumnModel().getColumn(i).setPreferredWidth(k.genislik);
            }
            tablo.getColumnModel().getColumn(i).setCellRenderer(renderer(k.tur));
        }
    }

    private static TableCellRenderer renderer(final Tur tur) {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Object gosterim = value;
                if (value instanceof Double && tur == Tur.PARA) {
                    gosterim = TarihYardimcisi.para((Double) value);
                } else if (value instanceof LocalDate) {
                    gosterim = TarihYardimcisi.ekran((LocalDate) value);
                } else if (value instanceof LocalDateTime) {
                    gosterim = TarihYardimcisi.ekran((LocalDateTime) value);
                } else if (value == null) {
                    gosterim = "-";
                }
                JLabel l = (JLabel) super.getTableCellRendererComponent(table, gosterim, isSelected, hasFocus, row, column);
                l.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 8, 0, 8));
                l.setHorizontalAlignment(tur == Tur.PARA || tur == Tur.SAYI ? SwingConstants.RIGHT : SwingConstants.LEFT);
                l.setFont(table.getFont());
                if (tur == Tur.DURUM && !isSelected) {
                    Color renk = DURUM_RENKLERI.get(String.valueOf(value));
                    l.setForeground(renk == null ? table.getForeground() : renk);
                    l.setFont(table.getFont().deriveFont(Font.BOLD));
                } else if (!isSelected) {
                    l.setForeground(table.getForeground());
                }
                return l;
            }
        };
    }
}
