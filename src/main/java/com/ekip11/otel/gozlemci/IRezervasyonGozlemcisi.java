package com.ekip11.otel.gozlemci;

/**
 * TASARIM DESENİ: OBSERVER - Observer arayüzü.
 * Rezervasyon olaylarından haberdar olmak isteyen her bileşen bu arayüzü uygular.
 */
public interface IRezervasyonGozlemcisi {

    void guncelle(RezervasyonOlayi olay);
}
