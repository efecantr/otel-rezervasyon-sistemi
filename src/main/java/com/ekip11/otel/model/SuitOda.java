package com.ekip11.otel.model;

/** Suit oda: en fazla 6 kişilik, salonlu ve jakuzili oda. */
public class SuitOda extends Oda {

    public SuitOda() {
        super();
    }

    @Override
    public OdaTipi getTip() {
        return OdaTipi.SUIT;
    }

    @Override
    public int maksimumKapasite() {
        return 6;
    }

    @Override
    public String varsayilanOzellikler() {
        return "Oturma salonu, jakuzi, deniz manzarası, minibar, kahve makinesi, Wi-Fi";
    }
}
