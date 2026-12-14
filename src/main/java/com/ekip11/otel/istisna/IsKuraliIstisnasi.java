package com.ekip11.otel.istisna;

/**
 * Bir iş kuralı ihlal edildiğinde fırlatılır (ör. tarih çakışması, kapasite aşımı,
 * geçersiz durum geçişi). Mesajı doğrudan kullanıcıya gösterilecek şekilde yazılır.
 */
public class IsKuraliIstisnasi extends RuntimeException {

    public IsKuraliIstisnasi(String mesaj) {
        super(mesaj);
    }
}
