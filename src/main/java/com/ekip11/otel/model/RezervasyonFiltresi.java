package com.ekip11.otel.model;

import java.time.LocalDate;

/**
 * Personelin rezervasyon listesini filtrelemek için kullandığı kriterler.
 * Boş (null) bırakılan kriter filtrelemeye katılmaz.
 */
public class RezervasyonFiltresi {

    private LocalDate baslangic;     // konaklaması bu tarih aralığıyla kesişen rezervasyonlar
    private LocalDate bitis;
    private String musteriMetni;     // ad, soyad veya müşteri no
    private String odaNo;
    private OdaTipi odaTipi;
    private String durumKodu;
    private Integer musteriId;

    public LocalDate getBaslangic() {
        return baslangic;
    }

    public RezervasyonFiltresi setBaslangic(LocalDate baslangic) {
        this.baslangic = baslangic;
        return this;
    }

    public LocalDate getBitis() {
        return bitis;
    }

    public RezervasyonFiltresi setBitis(LocalDate bitis) {
        this.bitis = bitis;
        return this;
    }

    public String getMusteriMetni() {
        return musteriMetni;
    }

    public RezervasyonFiltresi setMusteriMetni(String musteriMetni) {
        this.musteriMetni = musteriMetni;
        return this;
    }

    public String getOdaNo() {
        return odaNo;
    }

    public RezervasyonFiltresi setOdaNo(String odaNo) {
        this.odaNo = odaNo;
        return this;
    }

    public OdaTipi getOdaTipi() {
        return odaTipi;
    }

    public RezervasyonFiltresi setOdaTipi(OdaTipi odaTipi) {
        this.odaTipi = odaTipi;
        return this;
    }

    public String getDurumKodu() {
        return durumKodu;
    }

    public RezervasyonFiltresi setDurumKodu(String durumKodu) {
        this.durumKodu = durumKodu;
        return this;
    }

    public Integer getMusteriId() {
        return musteriId;
    }

    public RezervasyonFiltresi setMusteriId(Integer musteriId) {
        this.musteriId = musteriId;
        return this;
    }
}
