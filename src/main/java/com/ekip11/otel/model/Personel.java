package com.ekip11.otel.model;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/**
 * Otel personeli. Müşteri, oda, rezervasyon, konaklama (check-in/out) ve ödeme işlemlerini yönetir.
 */
public class Personel extends Kullanici {

    public static final String ROL = "PERSONEL";

    private static final Set<Yetki> YETKILER = Collections.unmodifiableSet(EnumSet.of(
            Yetki.PROFIL_YONET, Yetki.ODA_ARA, Yetki.MUSTERI_YONET, Yetki.ODA_YONET,
            Yetki.REZERVASYON_YONET, Yetki.KONAKLAMA_YONET, Yetki.ODEME_YONET));

    private String gorev;

    public Personel() {
        super();
    }

    @Override
    public String getRol() {
        return ROL;
    }

    @Override
    public String getRolAdi() {
        return "Otel Personeli";
    }

    @Override
    protected Set<Yetki> getYetkiler() {
        return YETKILER;
    }

    @Override
    public String numaraOnEki() {
        return "P";
    }

    public String getGorev() {
        return gorev;
    }

    public void setGorev(String gorev) {
        this.gorev = gorev;
    }
}
