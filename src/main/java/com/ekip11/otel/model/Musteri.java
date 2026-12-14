package com.ekip11.otel.model;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/**
 * Otel müşterisi. Yalnızca kendi profili, kendi rezervasyonları ve oda arama yetkisine sahiptir.
 */
public class Musteri extends Kullanici {

    public static final String ROL = "MUSTERI";

    private static final Set<Yetki> YETKILER = Collections.unmodifiableSet(
            EnumSet.of(Yetki.PROFIL_YONET, Yetki.ODA_ARA, Yetki.KENDI_REZERVASYONU));

    public Musteri() {
        super();
    }

    @Override
    public String getRol() {
        return ROL;
    }

    @Override
    public String getRolAdi() {
        return "Müşteri";
    }

    @Override
    protected Set<Yetki> getYetkiler() {
        return YETKILER;
    }

    @Override
    public String numaraOnEki() {
        return "M";
    }
}
