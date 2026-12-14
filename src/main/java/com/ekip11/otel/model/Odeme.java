package com.ekip11.otel.model;

import java.time.LocalDateTime;

/**
 * Bir rezervasyon için alınan ödeme kaydı (simülasyon).
 * tutar        : rezervasyon borcundan düşülen tutar
 * tahsilEdilen : ödeme yönteminin (Strategy) kuralı uygulandıktan sonra fiilen tahsil edilen tutar
 */
public class Odeme {

    private int id;
    private int rezervasyonId;
    private double tutar;
    private double tahsilEdilen;
    private String yontem;
    private String aciklama;
    private LocalDateTime odemeZamani;
    private Integer personelId;

    // Listeleme için JOIN bilgileri
    private String musteriAdSoyad;
    private String odaNo;
    private String personelAdSoyad;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getRezervasyonId() {
        return rezervasyonId;
    }

    public void setRezervasyonId(int rezervasyonId) {
        this.rezervasyonId = rezervasyonId;
    }

    public double getTutar() {
        return tutar;
    }

    public void setTutar(double tutar) {
        this.tutar = tutar;
    }

    public double getTahsilEdilen() {
        return tahsilEdilen;
    }

    public void setTahsilEdilen(double tahsilEdilen) {
        this.tahsilEdilen = tahsilEdilen;
    }

    public String getYontem() {
        return yontem;
    }

    public void setYontem(String yontem) {
        this.yontem = yontem;
    }

    public String getAciklama() {
        return aciklama;
    }

    public void setAciklama(String aciklama) {
        this.aciklama = aciklama;
    }

    public LocalDateTime getOdemeZamani() {
        return odemeZamani;
    }

    public void setOdemeZamani(LocalDateTime odemeZamani) {
        this.odemeZamani = odemeZamani;
    }

    public Integer getPersonelId() {
        return personelId;
    }

    public void setPersonelId(Integer personelId) {
        this.personelId = personelId;
    }

    public String getMusteriAdSoyad() {
        return musteriAdSoyad;
    }

    public void setMusteriAdSoyad(String musteriAdSoyad) {
        this.musteriAdSoyad = musteriAdSoyad;
    }

    public String getOdaNo() {
        return odaNo;
    }

    public void setOdaNo(String odaNo) {
        this.odaNo = odaNo;
    }

    public String getPersonelAdSoyad() {
        return personelAdSoyad;
    }

    public void setPersonelAdSoyad(String personelAdSoyad) {
        this.personelAdSoyad = personelAdSoyad;
    }
}
