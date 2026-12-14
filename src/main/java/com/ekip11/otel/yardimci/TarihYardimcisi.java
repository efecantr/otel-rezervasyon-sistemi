package com.ekip11.otel.yardimci;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Tarihlerin veritabanında (ISO metin) ve ekranda (gg.aa.yyyy) gösterimi ile
 * para biçimlendirmesi için ortak yardımcı metotlar.
 */
public final class TarihYardimcisi {

    private static final DateTimeFormatter DB_ZAMAN = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter EKRAN_TARIH = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final DateTimeFormatter EKRAN_ZAMAN = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private static final Locale TR = new Locale("tr", "TR");

    private TarihYardimcisi() {
    }

    public static String dbTarih(LocalDate tarih) {
        return tarih == null ? null : tarih.toString(); // yyyy-MM-dd
    }

    public static LocalDate dbTarihOku(String metin) {
        return metin == null ? null : LocalDate.parse(metin);
    }

    public static String dbZaman(LocalDateTime zaman) {
        return zaman == null ? null : zaman.format(DB_ZAMAN);
    }

    public static LocalDateTime dbZamanOku(String metin) {
        return metin == null ? null : LocalDateTime.parse(metin, DB_ZAMAN);
    }

    public static String ekran(LocalDate tarih) {
        return tarih == null ? "-" : tarih.format(EKRAN_TARIH);
    }

    public static String ekran(LocalDateTime zaman) {
        return zaman == null ? "-" : zaman.format(EKRAN_ZAMAN);
    }

    public static String para(double tutar) {
        NumberFormat nf = NumberFormat.getNumberInstance(TR);
        nf.setMinimumFractionDigits(2);
        nf.setMaximumFractionDigits(2);
        return nf.format(tutar) + " ₺";
    }
}
