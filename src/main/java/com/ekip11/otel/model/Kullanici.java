package com.ekip11.otel.model;

import com.ekip11.otel.yardimci.SifreYardimcisi;

import java.time.LocalDate;
import java.util.Set;

/**
 * ABSTRACT CLASS 1: Kullanici
 *
 * Müşteri ve personelin ORTAK ÖZELLİKLERİNİ (kimlik, iletişim, şifre) ve
 * ORTAK DAVRANIŞLARINI (şifre doğrulama, yetki kontrolü, ad-soyad) tek yerde toplar.
 * Role göre değişen kısımlar soyut metotlarla alt sınıflara bırakılmıştır:
 *  - getRol()         : veritabanında saklanan rol kodu
 *  - getRolAdi()      : ekranda gösterilen rol adı
 *  - getYetkiler()    : rolün sahip olduğu yetkiler (rol bazlı yetkilendirme)
 *  - numaraOnEki()    : müşteri/personel numarasının ön eki (M / P)
 *
 * yetkiliMi() somut bir "şablon" metottur: kontrolü bir kez burada yazar,
 * hangi yetkilerin geçerli olduğunu alt sınıf belirler. Böylece rol kontrolü
 * için kod içinde "if (rol == MUSTERI) ... else if (rol == PERSONEL)" yazılmaz.
 */
public abstract class Kullanici {

    private int id;
    private String kullaniciNo;
    private String ad;
    private String soyad;
    private String eposta;
    private String telefon;
    private String sifreHash;
    private LocalDate kayitTarihi;

    protected Kullanici() {
    }

    // ---- Soyut (alt sınıfın doldurmak zorunda olduğu) davranışlar ----

    public abstract String getRol();

    public abstract String getRolAdi();

    protected abstract Set<Yetki> getYetkiler();

    public abstract String numaraOnEki();

    // ---- Ortak (somut) davranışlar ----

    public boolean yetkiliMi(Yetki yetki) {
        return getYetkiler().contains(yetki);
    }

    public boolean sifreDogruMu(String sifre) {
        return SifreYardimcisi.dogrula(sifre, sifreHash);
    }

    public String getAdSoyad() {
        return ad + " " + soyad;
    }

    /** Kayıttan sonra veritabanı kimliğine göre M1003 / P1001 gibi numara üretir. */
    public String numaraUret() {
        return numaraOnEki() + (1000 + id);
    }

    // ---- Getter / Setter (Encapsulation) ----

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getKullaniciNo() {
        return kullaniciNo;
    }

    public void setKullaniciNo(String kullaniciNo) {
        this.kullaniciNo = kullaniciNo;
    }

    public String getAd() {
        return ad;
    }

    public void setAd(String ad) {
        this.ad = ad;
    }

    public String getSoyad() {
        return soyad;
    }

    public void setSoyad(String soyad) {
        this.soyad = soyad;
    }

    public String getEposta() {
        return eposta;
    }

    public void setEposta(String eposta) {
        this.eposta = eposta;
    }

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        this.telefon = telefon;
    }

    public String getSifreHash() {
        return sifreHash;
    }

    public void setSifreHash(String sifreHash) {
        this.sifreHash = sifreHash;
    }

    public LocalDate getKayitTarihi() {
        return kayitTarihi;
    }

    public void setKayitTarihi(LocalDate kayitTarihi) {
        this.kayitTarihi = kayitTarihi;
    }

    @Override
    public String toString() {
        return getAdSoyad() + " (" + kullaniciNo + ")";
    }
}
