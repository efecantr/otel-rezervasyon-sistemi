package com.ekip11.otel.factory;

import com.ekip11.otel.model.DeluxeOda;
import com.ekip11.otel.model.Oda;
import com.ekip11.otel.model.OdaTipi;
import com.ekip11.otel.model.StandartOda;
import com.ekip11.otel.model.SuitOda;

/**
 * TASARIM DESENİ: FACTORY
 *
 * Product          : Oda (abstract class)
 * Concrete Product : StandartOda, DeluxeOda, SuitOda
 * Factory          : OdaFactory
 * Client           : OdaDAO (veritabanı satırından nesne üretir), OtelYonetimFacade (yeni oda eklerken)
 *
 * Veritabanında oda tipi yalnızca "STANDART / DELUXE / SUIT" metni olarak tutulur.
 * Bu metinden doğru alt sınıfın üretilmesi bilgisi TEK bir yerde toplanır; istemci
 * kodlar "new StandartOda()" gibi somut sınıflara bağımlı olmaz. Yeni bir oda tipi
 * eklendiğinde yalnızca yeni alt sınıf ve bu fabrika değişir.
 */
public final class OdaFactory {

    private OdaFactory() {
    }

    public static Oda odaOlustur(String tipKodu) {
        if (tipKodu == null) {
            throw new IllegalArgumentException("Oda tipi boş olamaz!");
        }

        if (tipKodu.equalsIgnoreCase("STANDART")) {
            return new StandartOda();
        } else if (tipKodu.equalsIgnoreCase("DELUXE")) {
            return new DeluxeOda();
        } else if (tipKodu.equalsIgnoreCase("SUIT")) {
            return new SuitOda();
        } else {
            throw new IllegalArgumentException("Geçersiz oda tipi: " + tipKodu);
        }
    }

    public static Oda odaOlustur(OdaTipi tip) {
        if (tip == null) {
            throw new IllegalArgumentException("Oda tipi boş olamaz!");
        }
        return odaOlustur(tip.name());
    }

    /** Fabrika ile üretip temel alanları doldurur. */
    public static Oda odaOlustur(OdaTipi tip, String odaNo, int kapasite, double gecelikFiyat, String ozellikler) {
        Oda oda = odaOlustur(tip);
        oda.setOdaNo(odaNo);
        oda.setKapasite(kapasite);
        oda.setGecelikFiyat(gecelikFiyat);
        oda.setOzellikler(ozellikler == null || ozellikler.trim().isEmpty()
                ? oda.varsayilanOzellikler() : ozellikler.trim());
        return oda;
    }
}
