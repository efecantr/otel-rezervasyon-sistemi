package com.ekip11.otel.yardimci;

import com.ekip11.otel.istisna.IsKuraliIstisnasi;

import java.util.regex.Pattern;

/**
 * Kullanıcıdan gelen form verilerinin biçim kontrolleri.
 * Hatalı veride kullanıcıya gösterilecek mesajla IsKuraliIstisnasi fırlatır.
 */
public final class Dogrulayici {

    private static final Pattern EPOSTA = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern TELEFON = Pattern.compile("^0?5\\d{9}$|^0?[2-4]\\d{9}$");

    private Dogrulayici() {
    }

    public static String zorunlu(String deger, String alanAdi) {
        if (deger == null || deger.trim().isEmpty()) {
            throw new IsKuraliIstisnasi(alanAdi + " boş bırakılamaz.");
        }
        return deger.trim();
    }

    public static String eposta(String eposta) {
        String e = zorunlu(eposta, "E-posta").toLowerCase();
        if (!EPOSTA.matcher(e).matches()) {
            throw new IsKuraliIstisnasi("Geçerli bir e-posta adresi giriniz (ör. ad@ornek.com).");
        }
        return e;
    }

    public static String telefon(String telefon) {
        String t = zorunlu(telefon, "Telefon").replaceAll("[\\s()-]", "");
        if (!TELEFON.matcher(t).matches()) {
            throw new IsKuraliIstisnasi("Telefon numarası 10 haneli olmalıdır (ör. 05321234567).");
        }
        return t.startsWith("0") ? t : "0" + t;
    }

    public static void yeniSifre(String sifre, String tekrar) {
        if (sifre == null || sifre.length() < 6) {
            throw new IsKuraliIstisnasi("Şifre en az 6 karakter olmalıdır.");
        }
        if (!sifre.equals(tekrar)) {
            throw new IsKuraliIstisnasi("Şifre ve şifre tekrarı aynı olmalıdır.");
        }
    }
}
