package com.ekip11.otel.model;

/** Standart oda: en fazla 2 kişilik, temel donanımlı oda. */
public class StandartOda extends Oda {

    public StandartOda() {
        super();
    }

    @Override
    public OdaTipi getTip() {
        return OdaTipi.STANDART;
    }

    @Override
    public int maksimumKapasite() {
        return 2;
    }

    @Override
    public String varsayilanOzellikler() {
        return "Çift kişilik yatak, LED TV, Wi-Fi, duşakabin";
    }
}
