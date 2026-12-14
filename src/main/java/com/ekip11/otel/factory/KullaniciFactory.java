package com.ekip11.otel.factory;

import com.ekip11.otel.model.Kullanici;
import com.ekip11.otel.model.Musteri;
import com.ekip11.otel.model.Personel;

/**
 * TASARIM DESENİ: FACTORY
 *
 * Product          : Kullanici (abstract class)
 * Concrete Product : Musteri, Personel
 * Client           : KullaniciDAO
 *
 * "kullanicilar" tablosundaki "rol" sütununa göre doğru Kullanici alt sınıfını üretir.
 * Giriş ekranı, gelen nesnenin Musteri mi Personel mi olduğunu bilmeden
 * Kullanici referansı üzerinden çalışır (polimorfizm).
 */
public final class KullaniciFactory {

    private KullaniciFactory() {
    }

    public static Kullanici kullaniciOlustur(String rol) {
        if (rol == null) {
            throw new IllegalArgumentException("Kullanıcı rolü boş olamaz!");
        }

        if (rol.equalsIgnoreCase(Musteri.ROL)) {
            return new Musteri();
        } else if (rol.equalsIgnoreCase(Personel.ROL)) {
            return new Personel();
        } else {
            throw new IllegalArgumentException("Geçersiz kullanıcı rolü: " + rol);
        }
    }
}
