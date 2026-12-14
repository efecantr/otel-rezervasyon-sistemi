package com.ekip11.otel.gozlemci;

/**
 * Yayınlanan rezervasyon olaylarının türleri ve müşteriye gidecek bildirim şablonları.
 * Şablon parametreleri: 1=rezervasyon no, 2=oda no, 3=giriş, 4=çıkış, 5=kalan tutar
 */
public enum OlayTipi {
    REZERVASYON_OLUSTURULDU("Rezervasyon Oluşturuldu",
            "#%1$d numaralı rezervasyonunuz oluşturuldu: Oda %2$s, %3$s - %4$s."),
    REZERVASYON_GUNCELLENDI("Rezervasyon Güncellendi",
            "#%1$d numaralı rezervasyonunuz güncellendi: Oda %2$s, %3$s - %4$s."),
    CHECK_IN("Check-in",
            "#%1$d numaralı rezervasyonunuz için giriş yapıldı. Oda %2$s'de iyi konaklamalar dileriz."),
    CHECK_OUT("Check-out",
            "#%1$d numaralı konaklamanız tamamlandı. Bizi tercih ettiğiniz için teşekkür ederiz."),
    IPTAL("İptal",
            "#%1$d numaralı rezervasyonunuz (Oda %2$s, %3$s - %4$s) iptal edildi."),
    ODEME_ALINDI("Ödeme Alındı",
            "#%1$d numaralı rezervasyonunuz için ödeme kaydedildi. Kalan tutar: %5$s."),
    ODEME_SILINDI("Ödeme İptal",
            "#%1$d numaralı rezervasyonunuza ait bir ödeme kaydı iptal edildi. Kalan tutar: %5$s.");

    private final String ad;
    private final String mesajSablonu;

    OlayTipi(String ad, String mesajSablonu) {
        this.ad = ad;
        this.mesajSablonu = mesajSablonu;
    }

    public String getAd() {
        return ad;
    }

    public String getMesajSablonu() {
        return mesajSablonu;
    }
}
