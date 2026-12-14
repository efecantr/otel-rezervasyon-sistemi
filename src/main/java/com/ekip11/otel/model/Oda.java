package com.ekip11.otel.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * ABSTRACT CLASS 2: Oda
 *
 * Tüm oda tiplerinin ORTAK ÖZELLİKLERİNİ (oda no, kapasite, gecelik fiyat, özellikler, durum)
 * ve ORTAK DAVRANIŞLARINI toplar:
 *  - toplamTutarHesapla(): "gece sayısı × gecelik fiyat" iş kuralı TEK yerde uygulanır,
 *  - kapasiteYeterliMi(): kişi sayısı kapasiteyi aşmamalıdır,
 *  - rezervasyonaAcikMi(): bakımdaki oda rezerve edilemez.
 *
 * Tipe göre değişen bilgiler soyut metotlarla alt sınıflara bırakılmıştır:
 *  - getTip()                : StandartOda / DeluxeOda / SuitOda
 *  - maksimumKapasite()      : o tipte bir odaya tanımlanabilecek en fazla kişi sayısı
 *  - varsayilanOzellikler()  : yeni oda eklenirken forma gelen hazır özellik metni
 */
public abstract class Oda {

    private int id;
    private String odaNo;
    private int kapasite;
    private double gecelikFiyat;
    private String ozellikler;
    private OdaDurumu durum = OdaDurumu.MUSAIT;

    protected Oda() {
    }

    // ---- Soyut davranışlar ----

    public abstract OdaTipi getTip();

    public abstract int maksimumKapasite();

    public abstract String varsayilanOzellikler();

    // ---- Ortak davranışlar ----

    public long geceSayisi(LocalDate giris, LocalDate cikis) {
        return ChronoUnit.DAYS.between(giris, cikis);
    }

    /** İş kuralı: Toplam tutar = konaklama süresi (gece) × gecelik fiyat. */
    public double toplamTutarHesapla(LocalDate giris, LocalDate cikis) {
        return geceSayisi(giris, cikis) * gecelikFiyat;
    }

    public boolean kapasiteYeterliMi(int kisiSayisi) {
        return kisiSayisi > 0 && kisiSayisi <= kapasite;
    }

    public boolean rezervasyonaAcikMi() {
        return durum.isRezervasyonaAcik();
    }

    // ---- Getter / Setter ----

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getOdaNo() {
        return odaNo;
    }

    public void setOdaNo(String odaNo) {
        this.odaNo = odaNo;
    }

    public int getKapasite() {
        return kapasite;
    }

    public void setKapasite(int kapasite) {
        this.kapasite = kapasite;
    }

    public double getGecelikFiyat() {
        return gecelikFiyat;
    }

    public void setGecelikFiyat(double gecelikFiyat) {
        this.gecelikFiyat = gecelikFiyat;
    }

    public String getOzellikler() {
        return ozellikler;
    }

    public void setOzellikler(String ozellikler) {
        this.ozellikler = ozellikler;
    }

    public OdaDurumu getDurum() {
        return durum;
    }

    public void setDurum(OdaDurumu durum) {
        this.durum = durum;
    }

    @Override
    public String toString() {
        return "Oda " + odaNo + " - " + getTip().getAd() + " (" + kapasite + " kişilik)";
    }
}
