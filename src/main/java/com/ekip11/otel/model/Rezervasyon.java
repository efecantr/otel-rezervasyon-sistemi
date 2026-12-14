package com.ekip11.otel.model;

import com.ekip11.otel.durum.IptalEdildiDurumu;
import com.ekip11.otel.durum.OnaylandiDurumu;
import com.ekip11.otel.durum.RezervasyonDurumu;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Rezervasyon kaydı. STATE deseninde "Context" rolündedir:
 * check-in, check-out ve iptal isteklerini kendisi karar vermeden
 * o anki durum nesnesine (RezervasyonDurumu) devreder.
 */
public class Rezervasyon {

    private static final double KURUS_TOLERANSI = 0.009;

    private int id;
    private int musteriId;
    private int odaId;
    private LocalDate girisTarihi;
    private LocalDate cikisTarihi;
    private int kisiSayisi;
    private double toplamTutar;
    private RezervasyonDurumu durum = new OnaylandiDurumu();
    private Integer olusturanId;
    private LocalDateTime olusturmaZamani;
    private LocalDateTime checkInZamani;
    private LocalDateTime checkOutZamani;

    // Listeleme ekranları için JOIN ile doldurulan bilgiler
    private String musteriAdSoyad;
    private String musteriNo;
    private String odaNo;
    private OdaTipi odaTipi;
    private double odenenTutar;

    // ---- STATE: davranış mevcut durum nesnesine devredilir ----

    public void checkIn() {
        durum.checkIn(this);
    }

    public void checkOut() {
        durum.checkOut(this);
    }

    public void iptalEt() {
        durum.iptalEt(this);
    }

    // ---- Yardımcı hesaplamalar ----

    public long geceSayisi() {
        return ChronoUnit.DAYS.between(girisTarihi, cikisTarihi);
    }

    /**
     * Tahsil edilecek borç. Ödeme kabul etmeyen (iptal edilmiş / tamamlanmış)
     * rezervasyonda borç kalmaz; karar yine durum nesnesine sorulur.
     */
    public double kalanTutar() {
        if (!durum.odemeKabulEder()) {
            return 0;
        }
        double kalan = toplamTutar - odenenTutar;
        return kalan < KURUS_TOLERANSI ? 0 : kalan;
    }

    public String odemeDurumu() {
        if (IptalEdildiDurumu.KOD.equals(durum.getKod())) {
            return odenenTutar > KURUS_TOLERANSI ? "İade Edilecek" : "—";
        }
        if (kalanTutar() == 0) {
            return "Ödendi";
        }
        return odenenTutar > 0 ? "Kısmi Ödendi" : "Ödenmedi";
    }

    // ---- Getter / Setter ----

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getMusteriId() {
        return musteriId;
    }

    public void setMusteriId(int musteriId) {
        this.musteriId = musteriId;
    }

    public int getOdaId() {
        return odaId;
    }

    public void setOdaId(int odaId) {
        this.odaId = odaId;
    }

    public LocalDate getGirisTarihi() {
        return girisTarihi;
    }

    public void setGirisTarihi(LocalDate girisTarihi) {
        this.girisTarihi = girisTarihi;
    }

    public LocalDate getCikisTarihi() {
        return cikisTarihi;
    }

    public void setCikisTarihi(LocalDate cikisTarihi) {
        this.cikisTarihi = cikisTarihi;
    }

    public int getKisiSayisi() {
        return kisiSayisi;
    }

    public void setKisiSayisi(int kisiSayisi) {
        this.kisiSayisi = kisiSayisi;
    }

    public double getToplamTutar() {
        return toplamTutar;
    }

    public void setToplamTutar(double toplamTutar) {
        this.toplamTutar = toplamTutar;
    }

    public RezervasyonDurumu getDurum() {
        return durum;
    }

    /** Durum nesneleri geçiş yaparken bu metodu çağırır. */
    public void setDurum(RezervasyonDurumu durum) {
        this.durum = durum;
    }

    public Integer getOlusturanId() {
        return olusturanId;
    }

    public void setOlusturanId(Integer olusturanId) {
        this.olusturanId = olusturanId;
    }

    public LocalDateTime getOlusturmaZamani() {
        return olusturmaZamani;
    }

    public void setOlusturmaZamani(LocalDateTime olusturmaZamani) {
        this.olusturmaZamani = olusturmaZamani;
    }

    public LocalDateTime getCheckInZamani() {
        return checkInZamani;
    }

    public void setCheckInZamani(LocalDateTime checkInZamani) {
        this.checkInZamani = checkInZamani;
    }

    public LocalDateTime getCheckOutZamani() {
        return checkOutZamani;
    }

    public void setCheckOutZamani(LocalDateTime checkOutZamani) {
        this.checkOutZamani = checkOutZamani;
    }

    public String getMusteriAdSoyad() {
        return musteriAdSoyad;
    }

    public void setMusteriAdSoyad(String musteriAdSoyad) {
        this.musteriAdSoyad = musteriAdSoyad;
    }

    public String getMusteriNo() {
        return musteriNo;
    }

    public void setMusteriNo(String musteriNo) {
        this.musteriNo = musteriNo;
    }

    public String getOdaNo() {
        return odaNo;
    }

    public void setOdaNo(String odaNo) {
        this.odaNo = odaNo;
    }

    public OdaTipi getOdaTipi() {
        return odaTipi;
    }

    public void setOdaTipi(OdaTipi odaTipi) {
        this.odaTipi = odaTipi;
    }

    public double getOdenenTutar() {
        return odenenTutar;
    }

    public void setOdenenTutar(double odenenTutar) {
        this.odenenTutar = odenenTutar;
    }
}
