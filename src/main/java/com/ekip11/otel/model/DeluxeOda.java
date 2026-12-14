package com.ekip11.otel.model;

/** Deluxe oda: en fazla 3 kişilik, minibar ve manzaralı oda. */
public class DeluxeOda extends Oda {

    public DeluxeOda() {
        super();
    }

    @Override
    public OdaTipi getTip() {
        return OdaTipi.DELUXE;
    }

    @Override
    public int maksimumKapasite() {
        return 3;
    }

    @Override
    public String varsayilanOzellikler() {
        return "Geniş çift kişilik yatak, minibar, klima, şehir manzarası, Wi-Fi";
    }
}
