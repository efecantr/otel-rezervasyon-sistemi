package com.ekip11.otel.odeme;

/**
 * TASARIM DESENİ: STRATEGY - Strategy arayüzü.
 *
 * Her ödeme yönteminin kendine özgü kuralları vardır: hangi bilgiyi istediği,
 * bu bilgiyi nasıl doğruladığı, tahsil edilecek tutarı nasıl hesapladığı ve
 * makbuz açıklamasını nasıl oluşturduğu. Bu kurallar ayrı sınıflarda tutulur ve
 * ödeme anında seçilen strateji OdemeIslemcisi'ne verilir.
 */
public interface IOdemeStratejisi {

    /** Ekranda ve veritabanında görünen yöntem adı. */
    String getAd();

    /** Yöntemin kullanıcıdan istediği ek bilgi etiketi; gerekmiyorsa null. */
    String detayEtiketi();

    /** Ek bilgiyi doğrular; geçersizse IsKuraliIstisnasi fırlatır. */
    void detayDogrula(String detay);

    /** Borçtan düşülecek tutar için fiilen tahsil edilecek tutarı hesaplar. */
    double tahsilEdilecekTutar(double tutar);

    /** Ödeme kaydına yazılacak makbuz açıklaması. */
    String aciklamaOlustur(double tutar, double tahsilEdilen, String detay);
}
