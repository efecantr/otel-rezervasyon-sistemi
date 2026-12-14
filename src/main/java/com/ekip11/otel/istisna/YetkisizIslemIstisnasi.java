package com.ekip11.otel.istisna;

/**
 * Kullanıcının rolünün izin vermediği bir işlem denendiğinde ya da
 * başka bir müşteriye ait veriye erişilmek istendiğinde fırlatılır.
 */
public class YetkisizIslemIstisnasi extends IsKuraliIstisnasi {

    public YetkisizIslemIstisnasi(String mesaj) {
        super(mesaj);
    }
}
