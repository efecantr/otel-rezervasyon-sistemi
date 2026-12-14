package com.ekip11.otel.odeme;

import com.ekip11.otel.istisna.IsKuraliIstisnasi;

import java.util.concurrent.ThreadLocalRandom;

/** Concrete Strategy: Havale/EFT ile ödeme (TR IBAN doğrulaması, referans numarası üretimi). */
public class HavaleOdeme implements IOdemeStratejisi {

    @Override
    public String getAd() {
        return "Havale/EFT";
    }

    @Override
    public String detayEtiketi() {
        return "Gönderen IBAN (TR + 24 hane)";
    }

    @Override
    public void detayDogrula(String detay) {
        String iban = temizle(detay);
        if (!iban.matches("TR\\d{24}")) {
            throw new IsKuraliIstisnasi("IBAN 'TR' ile başlamalı ve ardından 24 rakam içermelidir.");
        }
    }

    @Override
    public double tahsilEdilecekTutar(double tutar) {
        return tutar;
    }

    @Override
    public String aciklamaOlustur(double tutar, double tahsilEdilen, String detay) {
        String iban = temizle(detay);
        int referans = ThreadLocalRandom.current().nextInt(100000, 1000000);
        return "IBAN TR** **** **** " + iban.substring(iban.length() - 4) + " hesabından havale. Referans: HV-" + referans;
    }

    private String temizle(String detay) {
        return detay == null ? "" : detay.replaceAll("\\s", "").toUpperCase();
    }

    @Override
    public String toString() {
        return getAd();
    }
}
